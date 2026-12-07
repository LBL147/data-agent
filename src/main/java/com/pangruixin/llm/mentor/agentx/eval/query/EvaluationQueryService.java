package com.pangruixin.llm.mentor.agentx.eval.query;

import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.domain.entities.ValidationResult;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.JdbcExecution;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;

import javax.sql.DataSource;
import java.util.Objects;

/**
 * Evaluation-only SQL pipeline: Guard, target EXPLAIN, target JDBC execution.
 *
 * <p>Business row-level permission rewriting is intentionally absent. The
 * current {@link SqlSafetyGuard} still applies the configured business row
 * limit; the benchmark-specific policy belongs to a later step.</p>
 */
public final class EvaluationQueryService {

    private final EvaluationDataSourceManager dataSources;
    private final SqlSafetyGuard guard;
    private final ExplainPrecheckService explainPrecheck;
    private final ReadOnlyQueryRunner queryRunner;

    public EvaluationQueryService(
            EvaluationDataSourceManager dataSources,
            SqlSafetyGuard guard,
            ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner) {
        this.dataSources = Objects.requireNonNull(dataSources, "dataSources 不能为空");
        this.guard = Objects.requireNonNull(guard, "guard 不能为空");
        this.explainPrecheck =
                Objects.requireNonNull(explainPrecheck, "explainPrecheck 不能为空");
        this.queryRunner = Objects.requireNonNull(queryRunner, "queryRunner 不能为空");
    }

    public EvaluationQueryOutcome execute(EvaluationExecutionContext context, String sql) {
        return execute(context, sql, JdbcExecution.DIRECT);
    }

    public EvaluationQueryOutcome execute(EvaluationExecutionContext context, String sql, JdbcExecution execution) {
        Objects.requireNonNull(context, "context 不能为空");

        String originalSql = sql == null ? "" : sql;
        ValidationResult validation = guard.validate(originalSql);
        if (!validation.valid()) {
            return EvaluationQueryOutcome.guardRejected(
                    context, originalSql, validation.reason());
        }
        String guardedSql = validation.safeSql();
        if (guardedSql == null || guardedSql.isBlank()) {
            throw new IllegalStateException("Guard 返回通过但未提供安全 SQL");
        }

        DataSource target = dataSources.acquire(context);
        ExplainPrecheckService.PrecheckResult precheck = execution == JdbcExecution.DIRECT
                ? explainPrecheck.check(target, guardedSql) : explainPrecheck.check(target, guardedSql, execution);
        if (!precheck.allowed()) {
            return EvaluationQueryOutcome.explainRejected(
                    context, originalSql, guardedSql, precheck.reason());
        }

        SqlResult result = execution == JdbcExecution.DIRECT
                ? queryRunner.execute(target, guardedSql) : queryRunner.execute(target, guardedSql, execution);
        return EvaluationQueryOutcome.executed(
                context, originalSql, guardedSql, precheck.reason(), result);
    }
}
