package com.pangruixin.llm.mentor.agentx.eval.prompt;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaProvider;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationSchemaRef;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdPromptIsolationTest {

    private static final String QUESTION =
            "Which circuit hosted the most Formula 1 races?";
    private static final String EVIDENCE =
            "Use the circuits and races tables.";

    private static final List<String> FORMULA_1_TABLES = List.of(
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
            "status");

    private static final List<String> FORBIDDEN_PROMPT_TOKENS = List.of(
            "sakila",
            "film",
            "rental",
            "payment",
            "staff",
            "store",
            "agentx_",
            "sys_",
            "user_profile",
            "currenttime",
            "skillstool",
            "tool_search",
            "tavily",
            "filesystem",
            "grep",
            "chart",
            "豆豆");

    @Test
    void buildsDeterministicPromptFromTheBoundTarget() {
        EvaluationSchemaSnapshot snapshot = formula1Snapshot();
        BirdPromptBuilder builder = new BirdPromptBuilder(snapshot);

        BirdPrompt prompt = builder.build(QUESTION, EVIDENCE);

        assertEquals("bird-mini-dev/formula_1", prompt.targetId());
        assertEquals("formula_1", prompt.dbId());
        assertEquals(snapshot.schemaHash(), prompt.schemaHash());
        assertEquals(BirdPromptBuilder.CONTRACT_VERSION, prompt.contractVersion());
        assertTrue(prompt.text().contains("target_id: bird-mini-dev/formula_1"));
        assertTrue(prompt.text().contains("db_id: formula_1"));
        assertTrue(prompt.text().contains(
                "schema_hash: " + snapshot.schemaHash()));
        assertTrue(prompt.text().contains(
                "prompt_contract: " + BirdPromptBuilder.CONTRACT_VERSION));
        assertTrue(prompt.text().contains("【DB_ID】 formula_1"));
        for (String table : FORMULA_1_TABLES) {
            assertTrue(prompt.text().contains("# " + table),
                    () -> "prompt 缺少目标表：" + table);
        }
        assertTrue(prompt.text().contains(
                "【Official evidence】\n" + EVIDENCE));
        assertTrue(prompt.text().contains("【Question】\n" + QUESTION));

        assertEquals(prompt, new BirdPromptBuilder(formula1Snapshot())
                .build(QUESTION, EVIDENCE));
    }

    @Test
    void excludesBusinessManagementTimeAndToolContext() {
        BirdPrompt prompt = new BirdPromptBuilder(formula1Snapshot())
                .build(QUESTION);

        String normalized = prompt.text().toLowerCase(Locale.ROOT);
        for (String token : FORBIDDEN_PROMPT_TOKENS) {
            assertFalse(normalized.contains(token),
                    () -> "prompt 泄漏禁用词：" + token);
        }
        assertFalse(normalized.contains("gold"));
        assertFalse(normalized.contains("reference_sql"));
        assertFalse(normalized.contains("answer_sql"));
    }

    @Test
    void omitsBlankEvidenceAndRejectsBlankQuestion() {
        BirdPromptBuilder builder = new BirdPromptBuilder(formula1Snapshot());

        BirdPrompt withoutEvidence = builder.build(QUESTION);
        BirdPrompt blankEvidence = builder.build(QUESTION, "   ");

        assertEquals(withoutEvidence, blankEvidence);
        assertFalse(withoutEvidence.text().contains("【Official evidence】"));
        assertThrows(IllegalArgumentException.class,
                () -> builder.build(null));
        assertThrows(IllegalArgumentException.class,
                () -> builder.build("   "));
    }

    @Test
    void keepsDifferentDbTargetsAndSchemasSeparate() {
        EvaluationSchemaSnapshot formula1 = formula1Snapshot();
        EvaluationSchemaSnapshot studentClub = studentClubSnapshot();

        BirdPrompt formula1Prompt = new BirdPromptBuilder(formula1).build(QUESTION);
        BirdPrompt studentPrompt = new BirdPromptBuilder(studentClub)
                .build("How many members are there?");

        assertNotEquals(formula1Prompt.dbId(), studentPrompt.dbId());
        assertNotEquals(formula1Prompt.schemaHash(), studentPrompt.schemaHash());
        assertTrue(formula1Prompt.text().contains("# circuits"));
        assertFalse(formula1Prompt.text().contains("# member"));
        assertTrue(studentPrompt.text().contains("# member"));
        assertFalse(studentPrompt.text().contains("# circuits"));
    }

    @Test
    void usesOnlyTheDeclaredPromptFacingSchema() {
        EvaluationSchemaSnapshot snapshot = formula1Snapshot();
        BirdPrompt prompt = new BirdPromptBuilder(snapshot).build(QUESTION);
        String providerText = new BirdSchemaProvider(snapshot)
                .describeTables(FORMULA_1_TABLES.stream().sorted().toList());

        assertTrue(prompt.text().contains(providerText));
        assertFalse(prompt.text().contains("p_circuits"));
        assertFalse(prompt.text().contains("dodo_agentx"));
    }

    private static EvaluationSchemaSnapshot formula1Snapshot() {
        EvaluationTarget target = EvaluationTestFixtures.formula1Target();
        EvaluationExecutionContext context = EvaluationExecutionContext.of(target);

        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        FORMULA_1_TABLES.stream()
                .sorted()
                .forEach(table -> tables.put(table, table("")));

        Map<String, Mschema.FieldDef> circuitFields = new LinkedHashMap<>();
        circuitFields.put("circuitId", field("INT", true, false,
                "synthetic circuit identifier"));
        circuitFields.put("name", field("VARCHAR(256)", false, false,
                "synthetic circuit label", "Synthetic Circuit A"));
        tables.put("circuits", table("synthetic circuits table", circuitFields));

        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driverId", field("INT", true, false,
                "synthetic driver identifier"));
        driverFields.put("surname", field("VARCHAR(256)", false, false,
                "synthetic driver surname", "Synthetic Driver One"));
        tables.put("drivers", table("synthetic drivers table", driverFields));

        Map<String, Mschema.FieldDef> statusFields = new LinkedHashMap<>();
        statusFields.put("statusId", field("INT", true, false,
                "synthetic status identifier"));
        statusFields.put("status", field("VARCHAR(256)", false, false,
                "synthetic status label", "Synthetic Status"));
        tables.put("status", table("synthetic status table", statusFields));

        Mschema schema = new Mschema(context.dbId(), tables, List.of());
        return EvaluationSchemaSnapshot.of(
                context,
                schema,
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
    }

    private static EvaluationSchemaSnapshot studentClubSnapshot() {
        EvaluationTarget target = new EvaluationTarget(
                "bird-mini-dev/student_club",
                "student_club",
                "bird-mini-dev/synthetic",
                "jdbc:mysql://127.0.0.1:13307/student_club",
                "bird_ro",
                "unused-password",
                "student_club",
                "127.0.0.1",
                13307,
                new EvaluationSchemaRef(
                        "bird-mini-dev",
                        "student_club",
                        "synthetic-test-only",
                        "mysql-8.4.0",
                        Map.of("member", "member")));
        EvaluationExecutionContext context = EvaluationExecutionContext.of(target);

        Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
        fields.put("member_id", field("INT", true, false,
                "synthetic member identifier"));
        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        tables.put("member", table("synthetic member table", fields));

        Mschema schema = new Mschema(context.dbId(), tables, List.of());
        return EvaluationSchemaSnapshot.of(
                context,
                schema,
                EvaluationSchemaSnapshot.METADATA_ONLY_V1);
    }

    private static Mschema.TableDef table(String comment) {
        return table(comment, Map.of());
    }

    private static Mschema.TableDef table(
            String comment,
            Map<String, Mschema.FieldDef> fields) {
        return new Mschema.TableDef(comment, fields);
    }

    private static Mschema.FieldDef field(
            String type,
            boolean primaryKey,
            boolean nullable,
            String comment,
            String... examples) {
        return new Mschema.FieldDef(
                type, primaryKey, nullable, comment, List.of(examples));
    }
}
