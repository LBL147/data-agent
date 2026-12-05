package com.pangruixin.llm.mentor.agentx.service.permission;

import com.pangruixin.llm.mentor.agentx.common.datascope.DataScopeContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.schema.Table;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/** Scope each user-department membership independently. */
@Component
public class SysUserDeptPermissionRule implements PermissionRule {

    public static final String TABLE = "sys_user_dept";

    @Override
    public Set<String> managedTables() {
        return Set.of(TABLE);
    }

    @Override
    public Expression buildCondition(Table table, DataScopeContext ctx) {
        String qualifier = SqlCondSupport.qualifierOf(table);
        return switch (ctx.scope()) {
            case ALL -> null;
            case SELF -> SqlCondSupport.parseCond(qualifier + ".user_id = " + ctx.userId());
            case DEPT, DEPT_AND_SUB -> {
                if (ctx.deptIdList().isEmpty()) {
                    yield SqlCondSupport.parseCond("1 = 0");
                }
                String departments = ctx.deptIdList().stream().map(String::valueOf).collect(Collectors.joining(", "));
                yield SqlCondSupport.parseCond(qualifier + ".dept_id IN (" + departments + ")");
            }
        };
    }
}
