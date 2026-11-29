package com.pangruixin.llm.mentor.agentx.eval.config;

import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenchmarkBirdConfigTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");

    private final BenchmarkBirdConfigLoader loader = new BenchmarkBirdConfigLoader();

    @Test
    void loadsRepositoryConfig() {
        BenchmarkBirdConfig config = loader.load(CONFIG_PATH);

        assertEquals(BenchmarkBirdConfigLoader.CONFIG_VERSION, config.configVersion());
        assertEquals(BenchmarkBirdConfigLoader.PROFILE, config.profile());
        assertEquals(BenchmarkBirdConfigLoader.DRAFT_STATUS, config.status());

        assertEquals(2, config.targets().size());
        BenchmarkBirdConfig.Target formula1 =
                config.requireTarget(EvaluationTargetRegistry.FORMULA_1_DB_ID);
        BenchmarkBirdConfig.Target studentClub =
                config.requireTarget(EvaluationTargetRegistry.STUDENT_CLUB_DB_ID);
        assertEquals(EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                formula1.targetId());
        assertEquals(EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID,
                studentClub.targetId());
        assertEquals(
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1,
                formula1.schemaPolicy());
        assertEquals(formula1.schemaPolicy(), studentClub.schemaPolicy());
        assertEquals(BirdPromptBuilder.CONTRACT_VERSION,
                formula1.promptContract());
        assertEquals(formula1.promptContract(), studentClub.promptContract());

        assertEquals("bird-mini-dev-text-to-sql", config.prompt().identity());
        assertEquals("allowed", config.prompt().officialEvidence());
        assertEquals("forbidden", config.prompt().businessGlossary());
        assertEquals("forbidden", config.prompt().currentTime());
        assertEquals("forbidden", config.prompt().skills());
        assertEquals("forbidden", config.prompt().sessionFiles());
        assertEquals(BirdPromptBuilder.MAX_PROMPT_CODE_POINTS,
                config.prompt().maxPromptCodePoints());

        assertEquals(Set.of("listTables", "describeTables", "validateSql", "executeSql"),
                Set.copyOf(config.tools().allowed()));
        assertTrue(config.tools().forbidden().containsAll(Set.of(
                "SkillsTool", "tool_search", "Tavily", "FileSystem", "Grep",
                "Bash", "AnalyzeFile", "chart", "TimeTool", "LookupGlossary",
                "calculate")));
        assertEquals(false, config.tools().deferredToolSearch());

        assertTrue(config.sqlPolicy().readOnly());
        assertEquals(false, config.sqlPolicy().allowMultiStatement());
        assertTrue(config.sqlPolicy().dangerousStatementProtection());
        assertEquals(3, config.sqlPolicy().maxJoins().businessDefault());
        assertEquals(3, config.sqlPolicy().maxJoins().benchmarkEffective());
        assertEquals("PENDING_STEP8",
                config.sqlPolicy().maxJoins().verificationStatus());
        assertEquals(200, config.sqlPolicy().limit().probeMaxRows());
        assertEquals(false, config.sqlPolicy().limit().finalSqlAutoLimit());
        assertEquals("PENDING_S3",
                config.sqlPolicy().limit().verificationStatus());
        assertEquals("business_block",
                config.sqlPolicy().explainPrecheck().mode());
        assertEquals(false,
                config.sqlPolicy().explainPrecheck().silentRewrite());
        assertEquals("PENDING_STEP8",
                config.sqlPolicy().explainPrecheck().verificationStatus());

        assertTrue(config.evidence().officialEvidenceAllowed());
        assertEquals(false, config.evidence().goldSqlAllowed());
        assertEquals(3, config.pendingVerification().size());
    }

    @Test
    void rejectsUnknownTopLevelKey() {
        String yaml = validYaml() + "\nunknown_key: true\n";

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> loader.parse(yaml));
        assertTrue(error.getMessage().contains("解析 benchmark-bird 配置失败"));
    }

    @Test
    void rejectsUnknownNestedKey() {
        String yaml = replace(
                validYaml(),
                "    prompt_contract: bird-prompt-isolation-v2\n",
                "    prompt_contract: bird-prompt-isolation-v2\n    unexpected: true\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsMismatchedTarget() {
        String yaml = replace(
                validYaml(), "    db_id: student_club\n", "    db_id: superhero\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsDuplicateTargetId() {
        String yaml = replace(
                validYaml(),
                "  - target_id: bird-mini-dev/student_club\n",
                "  - target_id: bird-mini-dev/formula_1\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsDuplicateDbId() {
        String yaml = replace(
                validYaml(),
                "  - target_id: bird-mini-dev/student_club\n",
                "  - target_id: bird-mini-dev/student_club_alias\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsMissingRequiredTarget() {
        String studentClubBlock =
                "  - target_id: bird-mini-dev/student_club\n"
                        + "    db_id: student_club\n"
                        + "    schema_policy: "
                        + "metadata-plus-official-descriptions-and-target-samples-v1\n"
                        + "    prompt_contract: bird-prompt-isolation-v2\n";
        String yaml = replace(validYaml(), studentClubBlock, "");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsBusinessPromptFlags() {
        String yaml = replace(
                validYaml(),
                "  business_glossary: forbidden\n",
                "  business_glossary: allowed\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsWrongPromptContract() {
        String yaml = replace(
                validYaml(),
                "    prompt_contract: bird-prompt-isolation-v2\n",
                "    prompt_contract: bird-prompt-isolation-v1\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsBusinessToolInAllowedSet() {
        String yaml = replace(
                validYaml(),
                "    - executeSql\n  forbidden:\n",
                "    - executeSql\n    - SkillsTool\n  forbidden:\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsDeferredToolSearch() {
        String yaml = replace(
                validYaml(),
                "  deferred_tool_search: false\n",
                "  deferred_tool_search: true\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsUnsafeSqlPolicy() {
        String readOnlyOff = replace(
                validYaml(), "  read_only: true\n", "  read_only: false\n");
        String autoLimitOn = replace(
                validYaml(),
                "    final_sql_auto_limit: false\n",
                "    final_sql_auto_limit: true\n");

        assertThrows(IllegalArgumentException.class,
                () -> loader.parse(readOnlyOff));
        assertThrows(IllegalArgumentException.class,
                () -> loader.parse(autoLimitOn));
    }

    @Test
    void rejectsGoldSqlAccess() {
        String yaml = replace(
                validYaml(),
                "  gold_sql_allowed: false\n",
                "  gold_sql_allowed: true\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsCredentials() {
        String yaml = validYaml() + "\napi_key: sk-test\n";

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> loader.parse(yaml));
        assertTrue(error.getMessage().contains("敏感字段"));
    }

    @Test
    void rejectsMissingPendingVerification() {
        String yaml = validYaml().replaceAll(
                "(?s)pending_verification:.*$", "pending_verification: []\n");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    @Test
    void rejectsIncompleteJoinDeclaration() {
        String yaml = replace(
                validYaml(), "    benchmark_effective: 3\n", "");

        assertThrows(IllegalArgumentException.class, () -> loader.parse(yaml));
    }

    private static String validYaml() {
        try {
            return Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取测试配置：" + CONFIG_PATH, e);
        }
    }

    private static String replace(String yaml, String from, String to) {
        if (!yaml.contains(from)) {
            throw new IllegalStateException("测试替换目标不存在：" + from);
        }
        return yaml.replace(from, to);
    }
}
