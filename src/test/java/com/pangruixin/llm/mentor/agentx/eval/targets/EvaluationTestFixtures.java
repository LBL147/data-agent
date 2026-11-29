package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.zaxxer.hikari.HikariDataSource;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Test-only access to package-private target registry and pool constructors.
 */
public final class EvaluationTestFixtures {

    private EvaluationTestFixtures() {
    }

    public static EvaluationTarget formula1Target() {
        return new EvaluationTarget(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                EvaluationTargetRegistry.FORMULA_1_CONNECTION_PROFILE_ID,
                "jdbc:mysql://127.0.0.1:13307/formula_1",
                "bird_ro",
                "unused-password",
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                "127.0.0.1",
                13307,
                EvaluationTargetRegistry.formula1Schema());
    }

    public static EvaluationTarget studentClubTarget() {
        return new EvaluationTarget(
                EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID,
                EvaluationTargetRegistry.STUDENT_CLUB_DB_ID,
                EvaluationTargetRegistry.STUDENT_CLUB_CONNECTION_PROFILE_ID,
                "jdbc:mysql://127.0.0.1:13308/student_club",
                "bird_ro",
                "unused-password",
                EvaluationTargetRegistry.STUDENT_CLUB_DB_ID,
                "127.0.0.1",
                13308,
                EvaluationTargetRegistry.studentClubSchema());
    }

    public static EvaluationTarget syntheticTarget(String dbId) {
        return new EvaluationTarget(
                "bird-mini-dev/" + dbId,
                dbId,
                "bird-mini-dev/synthetic",
                "jdbc:mysql://127.0.0.1:13307/" + dbId,
                "bird_ro",
                "unused-password",
                dbId,
                "127.0.0.1",
                13307,
                new EvaluationSchemaRef(
                        "bird-mini-dev",
                        dbId,
                        "synthetic-test-only",
                        "mysql-8.4.0",
                        Map.of("sample", "sample")));
    }

    public static EvaluationTargetRegistry registry(EvaluationTarget... targets) {
        return EvaluationTargetRegistry.of(List.of(targets));
    }

    public static EvaluationDataSourceManager manager(
            EvaluationTargetRegistry registry,
            Function<EvaluationTarget, HikariDataSource> opener) {
        return new EvaluationDataSourceManager(registry, opener);
    }
}
