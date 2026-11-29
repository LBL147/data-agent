package com.pangruixin.llm.mentor.agentx.eval.targets;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationTargetRegistryTest {

    @Test
    void looksUpByTargetIdAndDbId() {
        EvaluationTarget formula1 = formula1Target();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(formula1));

        assertSame(formula1, registry.requireByTargetId(EvaluationTargetRegistry.FORMULA_1_TARGET_ID));
        assertSame(formula1, registry.requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID));
        assertSame(formula1, registry.require(EvaluationTargetRegistry.FORMULA_1_TARGET_ID));
        assertEquals(List.of(EvaluationTargetRegistry.FORMULA_1_TARGET_ID), registry.knownTargetIds());
        assertEquals(List.of(EvaluationTargetRegistry.FORMULA_1_DB_ID), registry.knownDbIds());
    }

    @Test
    void rejectsUnknownAndBlankIds() {
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(formula1Target()));

        assertThrows(IllegalArgumentException.class,
                () -> registry.requireByTargetId("bird-mini-dev/student_club"));
        assertThrows(IllegalArgumentException.class,
                () -> registry.requireByDbId("student_club"));
        assertThrows(IllegalArgumentException.class,
                () -> registry.requireByTargetId(" "));
        assertThrows(IllegalArgumentException.class,
                () -> registry.requireByDbId(null));
    }

    @Test
    void rejectsDuplicateTargetId() {
        EvaluationTarget first = formula1Target();
        EvaluationTarget duplicate = target(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                "student_club",
                "bird-mini-dev/local-mysql-13307",
                studentClubSchema(),
                13307);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> EvaluationTargetRegistry.of(List.of(first, duplicate)));
        assertTrue(error.getMessage().contains("重复的 targetId"));
    }

    @Test
    void rejectsDuplicateDbId() {
        EvaluationTarget first = formula1Target();
        EvaluationTarget duplicateDb = target(
                "bird-mini-dev/formula_1_alias",
                "formula_1",
                "bird-mini-dev/local-mysql-13307",
                EvaluationTargetRegistry.formula1Schema(),
                13307);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> EvaluationTargetRegistry.of(List.of(first, duplicateDb)));
        assertTrue(error.getMessage().contains("重复的 dbId"));
    }

    @Test
    void allowsSameEndpointForDifferentDatabases() {
        EvaluationTarget formula1 = formula1Target();
        EvaluationTarget studentClub = target(
                "bird-mini-dev/student_club",
                "student_club",
                EvaluationTargetRegistry.FORMULA_1_CONNECTION_PROFILE_ID,
                studentClubSchema(),
                13307);

        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(formula1, studentClub));

        assertSame(formula1, registry.requireByDbId("formula_1"));
        assertSame(studentClub, registry.requireByDbId("student_club"));
        assertEquals(formula1.connectionProfileId(), studentClub.connectionProfileId());
        assertNotEquals(formula1.schema().cacheKey(), studentClub.schema().cacheKey());
    }

    @Test
    void rejectsManagementDatabaseAndPort() {
        EvaluationSchemaRef managementSchema = new EvaluationSchemaRef(
                "dodo-agentx",
                "dodo_agentx",
                "local",
                "mysql-8.0.32",
                Map.of("sys_user", "sys_user"));

        EvaluationTarget management = new EvaluationTarget(
                "dodo-agentx/dodo_agentx",
                "dodo_agentx",
                "management",
                "jdbc:mysql://127.0.0.1:13306/dodo_agentx",
                "bird_ro",
                "unused-password",
                "dodo_agentx",
                "127.0.0.1",
                13306,
                managementSchema);

        assertThrows(IllegalArgumentException.class,
                () -> EvaluationTargetRegistry.of(List.of(management)));
    }

    @Test
    void rejectsNonReadOnlyUser() {
        EvaluationTarget writable = new EvaluationTarget(
                "bird-mini-dev/formula_1_root",
                "formula_1",
                "bird-mini-dev/local-mysql-13307",
                "jdbc:mysql://127.0.0.1:13307/formula_1",
                "root",
                "unused-password",
                "formula_1",
                "127.0.0.1",
                13307,
                EvaluationTargetRegistry.formula1Schema());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> EvaluationTargetRegistry.of(List.of(writable)));
        assertTrue(error.getMessage().contains("只读账号"));
    }

    @Test
    void rejectsPublicHostAndCrossDatabaseUrl() {
        EvaluationSchemaRef formula1Schema = EvaluationTargetRegistry.formula1Schema();

        assertThrows(IllegalArgumentException.class, () -> new EvaluationTarget(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                "formula_1",
                "public",
                "jdbc:mysql://192.0.2.10:13307/formula_1",
                "bird_ro",
                "unused-password",
                "formula_1",
                "192.0.2.10",
                13307,
                formula1Schema));

        assertThrows(IllegalArgumentException.class, () -> new EvaluationTarget(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                "formula_1",
                "cross-db",
                "jdbc:mysql://127.0.0.1:13307/student_club",
                "bird_ro",
                "unused-password",
                "formula_1",
                "127.0.0.1",
                13307,
                formula1Schema));
    }

    @Test
    void formula1MappingIsExplicitIdentity() {
        EvaluationSchemaRef schema = EvaluationTargetRegistry.formula1Schema();

        assertEquals(13, schema.tableMappings().size());
        assertTrue(schema.tableMappings().entrySet().stream()
                .allMatch(entry -> entry.getKey().equals(entry.getValue())));
        assertEquals(Set.of(
                        "circuits",
                        "constructorResults",
                        "constructorStandings",
                        "constructors",
                        "driverStandings",
                        "drivers",
                        "lapTimes",
                        "pitStops",
                        "qualifying",
                        "races",
                        "results",
                        "seasons",
                        "status"),
                schema.physicalTableNames());
        assertFalse(schema.physicalTableNames().contains("student_club"));
        assertEquals(
                "bird-mini-dev/formula_1/minidev1024-20261026/mysql-8.4.0",
                schema.cacheKey());
    }

    @Test
    void studentClubMappingIsExplicitIdentity() {
        EvaluationSchemaRef schema = EvaluationTargetRegistry.studentClubSchema();

        assertEquals(8, schema.tableMappings().size());
        assertTrue(schema.tableMappings().entrySet().stream()
                .allMatch(entry -> entry.getKey().equals(entry.getValue())));
        assertEquals(Set.of(
                        "event",
                        "major",
                        "zip_code",
                        "attendance",
                        "budget",
                        "expense",
                        "income",
                        "member"),
                schema.physicalTableNames());
        assertFalse(schema.physicalTableNames().contains("circuits"));
        assertEquals(
                "bird-mini-dev/student_club/minidev1024-20261026/mysql-8.4.0",
                schema.cacheKey());
    }

    @Test
    void dualRegistryKeepsTargetsAndSchemasSeparate() {
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(
                List.of(formula1Target(), studentClubTarget()));

        assertEquals(
                List.of(
                        EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                        EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID),
                registry.knownTargetIds());
        assertEquals(
                List.of(
                        EvaluationTargetRegistry.FORMULA_1_DB_ID,
                        EvaluationTargetRegistry.STUDENT_CLUB_DB_ID),
                registry.knownDbIds());
        assertSame(
                registry.requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID),
                registry.requireByTargetId(EvaluationTargetRegistry.FORMULA_1_TARGET_ID));
        assertSame(
                registry.requireByDbId(EvaluationTargetRegistry.STUDENT_CLUB_DB_ID),
                registry.requireByTargetId(EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID));
        assertEquals(13307, registry.requireByDbId("formula_1").expectedPort());
        assertEquals(13308, registry.requireByDbId("student_club").expectedPort());
        assertNotEquals(
                registry.requireByDbId("formula_1").schema().cacheKey(),
                registry.requireByDbId("student_club").schema().cacheKey());
        assertTrue(Collections.disjoint(
                registry.requireByDbId("formula_1").schema().physicalTableNames(),
                registry.requireByDbId("student_club").schema().physicalTableNames()));
    }

    @Test
    void targetFromSupportsStudentClubAndRejectsWrongPort() {
        EvaluationTarget studentClub = EvaluationTargetRegistry.targetFrom(
                EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID,
                "jdbc:mysql://127.0.0.1:13308/student_club",
                "bird_ro",
                "unused-password");

        assertEquals(EvaluationTargetRegistry.STUDENT_CLUB_DB_ID, studentClub.dbId());
        assertEquals(13308, studentClub.expectedPort());
        assertEquals(
                EvaluationTargetRegistry.STUDENT_CLUB_CONNECTION_PROFILE_ID,
                studentClub.connectionProfileId());
        assertEquals(8, studentClub.schema().tableMappings().size());

        assertThrows(IllegalArgumentException.class, () ->
                EvaluationTargetRegistry.targetFrom(
                        EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID,
                        "jdbc:mysql://127.0.0.1:13307/student_club",
                        "bird_ro",
                        "unused-password"));
        assertThrows(IllegalArgumentException.class, () ->
                EvaluationTargetRegistry.targetFrom(
                        "bird-mini-dev/superhero",
                        "jdbc:mysql://127.0.0.1:13309/superhero",
                        "bird_ro",
                        "unused-password"));
    }

    @Test
    void rejectsInvalidTableMappings() {
        assertThrows(IllegalArgumentException.class, () -> new EvaluationSchemaRef(
                "bird-mini-dev", "formula_1", "rev", "mysql-8.4.0", Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new EvaluationSchemaRef(
                "bird-mini-dev", "formula_1", "rev", "mysql-8.4.0", Map.of(" ", "x")));
        assertThrows(IllegalArgumentException.class, () -> new EvaluationSchemaRef(
                "bird-mini-dev", "formula_1", "rev", "mysql-8.4.0",
                Map.of("a", "same", "b", "same")));
        assertThrows(IllegalArgumentException.class, () -> new EvaluationSchemaRef(
                "bird-mini-dev", "formula_1", "rev", "mysql-8.4.0",
                Map.of("bad-name", "bad-name")));
    }

    private static EvaluationTarget formula1Target() {
        return target(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                EvaluationTargetRegistry.FORMULA_1_CONNECTION_PROFILE_ID,
                EvaluationTargetRegistry.formula1Schema(),
                13307);
    }

    private static EvaluationTarget studentClubTarget() {
        return target(
                EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID,
                EvaluationTargetRegistry.STUDENT_CLUB_DB_ID,
                EvaluationTargetRegistry.STUDENT_CLUB_CONNECTION_PROFILE_ID,
                EvaluationTargetRegistry.studentClubSchema(),
                13308);
    }

    private static EvaluationTarget target(
            String targetId,
            String dbId,
            String connectionProfileId,
            EvaluationSchemaRef schema,
            int port) {
        return new EvaluationTarget(
                targetId,
                dbId,
                connectionProfileId,
                "jdbc:mysql://127.0.0.1:" + port + "/" + dbId,
                "bird_ro",
                "unused-password",
                dbId,
                "127.0.0.1",
                port,
                schema);
    }

    private static EvaluationSchemaRef studentClubSchema() {
        return new EvaluationSchemaRef(
                "bird-mini-dev",
                "student_club",
                "minidev1024-20261026",
                "mysql-8.4.0",
                Map.of("clubs", "clubs", "members", "members"));
    }
}
