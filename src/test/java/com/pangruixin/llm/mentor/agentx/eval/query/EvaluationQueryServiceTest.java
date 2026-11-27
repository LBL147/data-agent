package com.pangruixin.llm.mentor.agentx.eval.query;

import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.domain.entities.ValidationResult;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EvaluationQueryServiceTest {

    @Test
    void guardRejectionDoesNotOpenTargetOrCallExplain() {
        Fixture fixture = fixture();
        when(fixture.guard.validate("DELETE FROM drivers"))
                .thenReturn(new ValidationResult(false, "仅允许 SELECT/WITH", null));

        EvaluationQueryOutcome outcome = fixture.service.execute(
                fixture.context, "DELETE FROM drivers");

        assertFalse(outcome.guardPassed());
        assertFalse(outcome.explainAllowed());
        assertNull(outcome.guardedSql());
        assertNull(outcome.result());
        assertEquals(0, fixture.opens().get());
        verify(fixture.explainPrecheck, never()).check(any(), any());
        verify(fixture.queryRunner, never()).execute(any(), any());
    }

    @Test
    void blankSqlIsReportedAsGuardRejection() {
        Fixture fixture = fixture();
        when(fixture.guard.validate(""))
                .thenReturn(new ValidationResult(false, "SQL 为空", null));

        EvaluationQueryOutcome outcome = fixture.service.execute(fixture.context, null);

        assertFalse(outcome.guardPassed());
        assertEquals("", outcome.originalSql());
        assertNull(outcome.result());
        assertEquals(0, fixture.opens().get());
        verify(fixture.explainPrecheck, never()).check(any(), any());
        verify(fixture.queryRunner, never()).execute(any(), any());
    }

    @Test
    void explainRejectionDoesNotExecuteJdbc() {
        Fixture fixture = fixture();
        String guardedSql = "SELECT * FROM drivers LIMIT 200";
        when(fixture.guard.validate("SELECT * FROM drivers"))
                .thenReturn(new ValidationResult(true, "OK", guardedSql));
        when(fixture.explainPrecheck.check(same(fixture.dataSource), eq(guardedSql)))
                .thenReturn(ExplainPrecheckService.PrecheckResult.block("计划过重"));

        EvaluationQueryOutcome outcome = fixture.service.execute(
                fixture.context, "SELECT * FROM drivers");

        assertTrue(outcome.guardPassed());
        assertFalse(outcome.explainAllowed());
        assertEquals("计划过重", outcome.explainReason());
        assertNull(outcome.result());
        verify(fixture.queryRunner, never()).execute(any(), any());
    }

    @Test
    void successUsesTheSameTargetDataSourceForExplainAndJdbc() {
        Fixture fixture = fixture();
        String originalSql = "SELECT COUNT(*) FROM circuits";
        String guardedSql = "SELECT COUNT(*) FROM circuits LIMIT 200";
        SqlResult sqlResult = SqlResult.ok(
                guardedSql, List.of("count"), List.of(), List.of(), 1, false, 7);
        when(fixture.guard.validate(originalSql))
                .thenReturn(new ValidationResult(true, "OK", guardedSql));
        when(fixture.explainPrecheck.check(same(fixture.dataSource), eq(guardedSql)))
                .thenReturn(ExplainPrecheckService.PrecheckResult.allow());
        when(fixture.queryRunner.execute(same(fixture.dataSource), eq(guardedSql)))
                .thenReturn(sqlResult);

        EvaluationQueryOutcome outcome = fixture.service.execute(
                fixture.context, originalSql);

        assertTrue(outcome.guardPassed());
        assertTrue(outcome.explainAllowed());
        assertTrue(outcome.executed());
        assertSame(sqlResult, outcome.result());
        assertEquals(fixture.context.targetId(), outcome.targetId());
        assertEquals(fixture.context.dbId(), outcome.dbId());
        assertEquals(fixture.context.schemaKey(), outcome.schemaKey());
        assertEquals(originalSql, outcome.originalSql());
        assertEquals(guardedSql, outcome.guardedSql());

        ArgumentCaptor<javax.sql.DataSource> explainCaptor =
                ArgumentCaptor.forClass(javax.sql.DataSource.class);
        ArgumentCaptor<javax.sql.DataSource> jdbcCaptor =
                ArgumentCaptor.forClass(javax.sql.DataSource.class);
        verify(fixture.explainPrecheck).check(explainCaptor.capture(), eq(guardedSql));
        verify(fixture.queryRunner).execute(jdbcCaptor.capture(), eq(guardedSql));
        assertSame(fixture.dataSource, explainCaptor.getValue());
        assertSame(fixture.dataSource, jdbcCaptor.getValue());
    }

    private static Fixture fixture() {
        var target = EvaluationTestFixtures.formula1Target();
        var registry = EvaluationTestFixtures.registry(target);
        HikariDataSource dataSource = mock(HikariDataSource.class);
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                registry, ignored -> {
                    opens.incrementAndGet();
                    return dataSource;
                });
        SqlSafetyGuard guard = mock(SqlSafetyGuard.class);
        ExplainPrecheckService explainPrecheck = mock(ExplainPrecheckService.class);
        ReadOnlyQueryRunner queryRunner = mock(ReadOnlyQueryRunner.class);
        EvaluationQueryService service = new EvaluationQueryService(
                manager, guard, explainPrecheck, queryRunner);
        return new Fixture(
                EvaluationExecutionContext.of(target), dataSource, manager,
                guard, explainPrecheck, queryRunner, opens, service);
    }

    private record Fixture(
            EvaluationExecutionContext context,
            HikariDataSource dataSource,
            EvaluationDataSourceManager manager,
            SqlSafetyGuard guard,
            ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner,
            AtomicInteger opens,
            EvaluationQueryService service) {
    }
}
