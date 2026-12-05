package com.pangruixin.llm.mentor.agentx.service;

import com.pangruixin.llm.mentor.agentx.common.datascope.DataScopeContext;
import com.pangruixin.llm.mentor.agentx.common.enums.DataScope;
import com.pangruixin.llm.mentor.agentx.service.permission.PermissionRule;
import com.pangruixin.llm.mentor.agentx.service.permission.PermissionRuleRegistry;
import com.pangruixin.llm.mentor.agentx.service.permission.SqlCondSupport;
import com.pangruixin.llm.mentor.agentx.service.permission.SysUserDeptPermissionRule;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionVisitorAdapter;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.ParenthesedExpressionList;
import net.sf.jsqlparser.parser.CCJSqlParser;
import net.sf.jsqlparser.parser.CCJSqlParserConstants;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.parser.StringProvider;
import net.sf.jsqlparser.parser.Token;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.FromItem;
import net.sf.jsqlparser.statement.select.Join;
import net.sf.jsqlparser.statement.select.ParenthesedFromItem;
import net.sf.jsqlparser.statement.select.ParenthesedSelect;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SetOperationList;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 按表规则改写 SELECT。普通连接使用 WHERE，LEFT JOIN 右表使用 ON。
 */
@Component
public class DataScopeRewriter {

    private final PermissionRuleRegistry ruleRegistry;

    public DataScopeRewriter(PermissionRuleRegistry ruleRegistry) {
        this.ruleRegistry = ruleRegistry;
    }

    public boolean accessesUserDepartments(String safeSql) {
        return membershipReferences(safeSql) > 0;
    }

    public String rewrite(String sql, DataScopeContext ctx) {
        validateContext(ctx);
        if (ctx.scope() == DataScope.ALL) {
            return sql;
        }
        try {
            Statement stmt = CCJSqlParserUtil.parse(sql);
            if (!(stmt instanceof Select select)) {
                return sql;
            }
            int references = membershipReferences(sql);
            Set<Table> scopedMemberships = Collections.newSetFromMap(new IdentityHashMap<>());
            walk(select, ctx, scopedMemberships);
            if (references != scopedMemberships.size()) {
                throw new RewriteException("无法确认每处 sys_user_dept 引用已受权限过滤。请使用普通 JOIN 或带别名的子查询。", null);
            }
            return stmt.toString();
        } catch (RewriteException e) {
            throw e;
        } catch (Exception e) {
            throw new RewriteException("数据权限改写失败：" + rootMessage(e), e);
        }
    }

    private static void validateContext(DataScopeContext ctx) {
        if (ctx == null || ctx.userId() == null || ctx.userId() < 1 || ctx.scope() == null) {
            throw new RewriteException("无法确认当前用户的数据权限。", null);
        }
        if ((ctx.scope() == DataScope.DEPT || ctx.scope() == DataScope.DEPT_AND_SUB)
                && (ctx.deptIdList() == null || ctx.deptIdList().stream().anyMatch(Objects::isNull))) {
            throw new RewriteException("无法确认当前用户的部门范围。", null);
        }
    }

    private static int membershipReferences(String safeSql) {
        // 词法计数独立于改写遍历。无法对应到已挂条件的表节点时保守拒绝。
        // 带点号的前缀用于限定列名或库名，末尾的物理表名仍单独计入。
        var lexer = new CCJSqlParser(new StringProvider(safeSql));
        String table = SysUserDeptPermissionRule.TABLE;
        int references = 0;
        Token token = lexer.getNextToken();
        while (token.kind != CCJSqlParserConstants.EOF) {
            Token next = lexer.getNextToken();
            if (!".".equals(next.image) && (table.equalsIgnoreCase(token.image)
                    || ("`" + table + "`").equalsIgnoreCase(token.image)
                    || ("\"" + table + "\"").equalsIgnoreCase(token.image))) {
                references++;
            }
            token = next;
        }
        return references;
    }

    private void walk(Select select, DataScopeContext ctx, Set<Table> scopedMemberships) {
        if (select.getWithItemsList() != null) {
            for (var item : select.getWithItemsList()) {
                if (item.getSelect() != null) {
                    walk(item.getSelect(), ctx, scopedMemberships);
                }
            }
        }
        if (select.getOrderByElements() != null) {
            select.getOrderByElements().forEach(order -> rewriteSubqueries(order.getExpression(), ctx, scopedMemberships));
        }
        if (select instanceof PlainSelect ps) {
            walkFromItem(ps.getFromItem(), ctx, scopedMemberships);
            if (ps.getJoins() != null) {
                for (Join join : ps.getJoins()) {
                    walkFromItem(join.getRightItem(), ctx, scopedMemberships);
                    join.getOnExpressions().forEach(on -> rewriteSubqueries(on, ctx, scopedMemberships));
                }
            }
            ps.getSelectItems().forEach(item -> rewriteSubqueries(item.getExpression(), ctx, scopedMemberships));
            rewriteSubqueries(ps.getWhere(), ctx, scopedMemberships);
            rewriteSubqueries(ps.getHaving(), ctx, scopedMemberships);
            // 先处理用户 SQL 的子查询。规则生成的内部权限子查询自带范围条件。
            injectConditions(ps, ctx, scopedMemberships);
        } else if (select instanceof SetOperationList union) {
            for (Select branch : union.getSelects()) {
                walk(branch, ctx, scopedMemberships);
            }
        } else if (select instanceof ParenthesedSelect nested && nested.getSelect() != null) {
            walk(nested.getSelect(), ctx, scopedMemberships);
        }
    }

    private void walkFromItem(FromItem item, DataScopeContext ctx, Set<Table> scopedMemberships) {
        if (item instanceof ParenthesedSelect nested && nested.getSelect() != null) {
            walk(nested.getSelect(), ctx, scopedMemberships);
        } else if (item instanceof ParenthesedFromItem group) {
            walkFromItem(group.getFromItem(), ctx, scopedMemberships);
            if (group.getJoins() != null) {
                for (Join join : group.getJoins()) {
                    walkFromItem(join.getRightItem(), ctx, scopedMemberships);
                }
            }
        }
    }

    private void injectConditions(PlainSelect select, DataScopeContext ctx, Set<Table> scopedMemberships) {
        List<Join> joins = select.getJoins() == null ? List.of() : select.getJoins();
        if (joins.stream().anyMatch(join -> join.isRight() || join.isFull())
                && (isUserDepartments(select.getFromItem())
                || joins.stream().anyMatch(join -> isUserDepartments(join.getRightItem())))) {
            throw new RewriteException("sys_user_dept 的外连接需要 LEFT JOIN 或先过滤右侧子查询。", null);
        }

        Expression where = select.getWhere();
        if (select.getFromItem() instanceof Table table) {
            where = conjunction(where, condition(table, ctx, scopedMemberships));
        }
        for (Join join : joins) {
            if (!(join.getRightItem() instanceof Table table)) {
                continue;
            }
            Expression rule = condition(table, ctx, scopedMemberships);
            if (rule == null) {
                continue;
            }
            if (join.isLeft()) {
                if (join.getOnExpressions().size() != 1 || join.isNatural()
                        || (join.getUsingColumns() != null && !join.getUsingColumns().isEmpty())) {
                    throw new RewriteException("LEFT JOIN 受权限控制表需要一个明确的 ON 条件。", null);
                }
                join.setOnExpressions(List.of(conjunction(join.getOnExpression(), rule)));
            } else {
                where = conjunction(where, rule);
            }
        }
        select.setWhere(where);
    }

    private Expression condition(Table table, DataScopeContext ctx, Set<Table> scopedMemberships) {
        PermissionRule rule = ruleRegistry.get(SqlCondSupport.pureName(table));
        Expression condition = rule.buildCondition(table, ctx);
        if (condition != null && isUserDepartments(table)) {
            scopedMemberships.add(table);
        }
        return condition;
    }

    private static boolean isUserDepartments(FromItem item) {
        return item instanceof Table table
                && SysUserDeptPermissionRule.TABLE.equalsIgnoreCase(SqlCondSupport.pureName(table));
    }

    private static Expression conjunction(Expression existing, Expression constraint) {
        if (constraint == null) {
            return existing;
        }
        return existing == null ? constraint
                : new AndExpression(new ParenthesedExpressionList<>(existing), constraint);
    }

    private void rewriteSubqueries(Expression expression, DataScopeContext ctx, Set<Table> scopedMemberships) {
        if (expression == null) {
            return;
        }
        expression.accept(new ExpressionVisitorAdapter<Object>() {
            @Override
            public <S> Object visit(Select select, S context) {
                walk(select, ctx, scopedMemberships);
                return null;
            }
        });
    }

    private static String rootMessage(Throwable e) {
        Throwable cur = e;
        Throwable deepest = e;
        while (cur.getCause() != null && cur.getCause() != cur) {
            cur = cur.getCause();
            deepest = cur;
        }
        String msg = deepest.getMessage();
        return msg == null ? deepest.getClass().getSimpleName() : msg;
    }

    public static class RewriteException extends RuntimeException {
        public RewriteException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
