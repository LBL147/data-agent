package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.domain.entities.ValidationResult;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryOutcome;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryService;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaProvider;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Evaluation-only tool surface bound to exactly one BIRD schema snapshot.
 *
 * <p>The tools never use the business schema provider, business userId, data
 * scope rewriter, or business DataSource. The class is deliberately not a
 * Spring bean; the evaluation runtime must construct it explicitly.</p>
 */
public final class BirdEvaluationToolset {

    public static final Set<String> TOOL_NAMES = Set.of(
            "listTables", "describeTables", "validateSql", "executeSql");

    private final EvaluationSchemaSnapshot snapshot;
    private final BirdSchemaProvider schemaProvider;
    private final SqlSafetyGuard guard;
    private final EvaluationQueryService queryService;
    private final ToolCallback[] callbacks;

    private BirdEvaluationToolset(
            EvaluationSchemaSnapshot snapshot,
            SqlSafetyGuard guard,
            EvaluationQueryService queryService) {
        this.snapshot = snapshot;
        this.schemaProvider = new BirdSchemaProvider(snapshot);
        this.guard = guard;
        this.queryService = queryService;
        this.callbacks = ToolCallbacks.from(this);
    }

    public static BirdEvaluationToolset create(
            BenchmarkBirdConfig config,
            EvaluationSchemaSnapshot snapshot,
            EvaluationDataSourceManager dataSources,
            ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner) {
        Objects.requireNonNull(config, "config 不能为空");
        Objects.requireNonNull(snapshot, "snapshot 不能为空");
        Objects.requireNonNull(dataSources, "dataSources 不能为空");
        Objects.requireNonNull(explainPrecheck, "explainPrecheck 不能为空");
        Objects.requireNonNull(queryRunner, "queryRunner 不能为空");

        validateBinding(config, snapshot);
        int probeMaxRows = config.sqlPolicy().limit().probeMaxRows();
        int maxJoins = config.sqlPolicy().maxJoins().benchmarkEffective();
        SqlSafetyGuard guard = new SqlSafetyGuard(probeMaxRows, maxJoins);
        EvaluationQueryService queryService = new EvaluationQueryService(
                dataSources, guard, explainPrecheck, queryRunner);
        return new BirdEvaluationToolset(snapshot, guard, queryService);
    }

    @Tool(name = "listTables",
            description = "列出当前 BIRD 评测目标中的全部表和视图。"
                    + "只展示当前目标快照，不会切换到业务库或其他 db_id。")
    public String listTables() {
        return schemaProvider.listTables();
    }

    @Tool(name = "describeTables",
            description = "查看当前 BIRD 目标指定表的字段、类型、键、注释和受控样例。"
                    + "写探针 SQL 前先核对真实字段；未知表会被拒绝。")
    public String describeTables(
            @ToolParam(description = "当前 BIRD 目标的表名列表")
            List<String> tableNames) {
        return schemaProvider.describeTables(tableNames);
    }

    @Tool(name = "validateSql",
            description = "校验 BIRD 探针 SQL 是否为只读单语句并满足当前评测策略。"
                    + "返回的安全 SQL 可能已按探针行数上限注入或收紧 LIMIT；"
                    + "它不是最终提交 SQL。参数名严格为 sql。")
    public String validateSql(
            @ToolParam(description = "只读 SELECT/WITH 探针 SQL，参数名必须是 sql")
            String sql) {
        ValidationResult result = guard.validate(sql);
        if (!result.valid()) {
            return "❌ BIRD 探针 SQL 校验未通过：\n" + result.reason();
        }
        return "✅ BIRD 探针 SQL 校验通过。安全探针 SQL：\n```sql\n"
                + result.safeSql()
                + "\n```\n注意：探针 LIMIT 不等于最终提交 SQL 的 LIMIT 策略。";
    }

    @Tool(name = "executeSql",
            description = "执行只读 BIRD 探针 SQL，用于探索字段、样例或中间结果。"
                    + "固定绑定当前 BIRD 目标，不接受用户身份参数或目标 ID。"
                    + "参数名严格为 sql；结果不是最终 SQL 提交。")
    public String executeSql(
            @ToolParam(description = "只读 SELECT/WITH 探针 SQL，参数名必须是 sql")
            String sql) {
        try {
            EvaluationQueryOutcome outcome = queryService.execute(
                    snapshot.context(), sql);
            return BirdEvaluationSqlRenderer.render(outcome);
        } catch (RuntimeException e) {
            return "❌ BIRD 探针执行失败（内部错误："
                    + e.getClass().getSimpleName()
                    + "）。未将异常原文或连接信息暴露给模型。";
        }
    }

    public EvaluationSchemaSnapshot snapshot() {
        return snapshot;
    }

    public ToolCallback[] toolCallbacks() {
        return callbacks.clone();
    }

    public Set<String> toolNames() {
        LinkedHashSet<String> names = new LinkedHashSet<>();
        Arrays.stream(callbacks)
                .map(callback -> callback.getToolDefinition().name())
                .forEach(names::add);
        return Set.copyOf(names);
    }

    private static void validateBinding(
            BenchmarkBirdConfig config,
            EvaluationSchemaSnapshot snapshot) {
        BenchmarkBirdConfig.Target target = Objects.requireNonNull(
                config.requireTarget(snapshot.context().dbId()), "配置目标不能为空");
        if (!target.targetId().equals(snapshot.context().targetId())) {
            throw new IllegalArgumentException(
                    "配置 target_id 与 Schema 快照不一致：" + target.targetId()
                            + " != " + snapshot.context().targetId());
        }
        if (!target.dbId().equals(snapshot.context().dbId())) {
            throw new IllegalArgumentException(
                    "配置 db_id 与 Schema 快照不一致：" + target.dbId()
                            + " != " + snapshot.context().dbId());
        }
        if (!target.schemaPolicy().equals(snapshot.artifactPolicy())) {
            throw new IllegalArgumentException(
                    "配置 schema_policy 与 Schema 快照不一致");
        }

        BenchmarkBirdConfig.Tools tools = Objects.requireNonNull(
                config.tools(), "config.tools 不能为空");
        if (tools.allowed() == null
                || !new LinkedHashSet<>(tools.allowed()).equals(TOOL_NAMES)
                || tools.allowed().size() != TOOL_NAMES.size()) {
            throw new IllegalArgumentException(
                    "BIRD 工具白名单必须严格为 " + TOOL_NAMES);
        }
        if (tools.forbidden() == null
                || tools.forbidden().stream().anyMatch(TOOL_NAMES::contains)) {
            throw new IllegalArgumentException("BIRD 工具白名单与禁用列表冲突");
        }
        if (Boolean.TRUE.equals(tools.deferredToolSearch())) {
            throw new IllegalArgumentException("BIRD 评测禁止延迟工具搜索");
        }

        BenchmarkBirdConfig.SqlPolicy sqlPolicy = Objects.requireNonNull(
                config.sqlPolicy(), "config.sql_policy 不能为空");
        if (!Boolean.TRUE.equals(sqlPolicy.readOnly())
                || Boolean.TRUE.equals(sqlPolicy.allowMultiStatement())
                || !Boolean.TRUE.equals(sqlPolicy.dangerousStatementProtection())) {
            throw new IllegalArgumentException("BIRD SQL 只读/单语句/危险语句防护必须开启");
        }
        if (sqlPolicy.maxJoins() == null
                || sqlPolicy.maxJoins().benchmarkEffective() == null
                || sqlPolicy.maxJoins().benchmarkEffective() <= 0) {
            throw new IllegalArgumentException("benchmark_effective JOIN 上限必须大于 0");
        }
        if (sqlPolicy.limit() == null
                || sqlPolicy.limit().probeMaxRows() == null
                || sqlPolicy.limit().probeMaxRows() <= 0) {
            throw new IllegalArgumentException("probe_max_rows 必须大于 0");
        }
        if (Boolean.TRUE.equals(sqlPolicy.limit().finalSqlAutoLimit())) {
            throw new IllegalArgumentException(
                    "最终 SQL 不得由探针工具自动追加 LIMIT；该策略留给 S3");
        }

        BenchmarkBirdConfig.Evidence evidence = Objects.requireNonNull(
                config.evidence(), "config.evidence 不能为空");
        if (Boolean.TRUE.equals(evidence.goldSqlAllowed())) {
            throw new IllegalArgumentException("BIRD 工具集禁止 gold SQL");
        }
    }
}
