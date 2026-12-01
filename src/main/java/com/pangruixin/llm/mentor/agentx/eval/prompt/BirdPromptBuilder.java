package com.pangruixin.llm.mentor.agentx.eval.prompt;

import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaProvider;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;

import java.util.List;
import java.util.Objects;

/**
 * Builds a BIRD prompt only from a bound evaluation snapshot and task inputs.
 *
 * <p>This class deliberately has no dependency on Spring, the business system
 * prompt, the glossary, runtime time tools, skills, or any Agent toolset.</p>
 */
public final class BirdPromptBuilder {

    public static final String CONTRACT_VERSION = "bird-prompt-isolation-v2";
    private static final String ANSWER_REQUEST = "Answer the current question using the bound MySQL database.";
    private static final String FINAL_SQL_FORMAT = """

            In your final response return exactly one JSON object with one string field "final_sql"
            containing your single read-only answer query. Do not wrap it in Markdown.
            """.stripTrailing();
    public static final String SUBMIT_SQL_REQUEST = ANSWER_REQUEST + " You may use the tools to explore." + FINAL_SQL_FORMAT;
    public static final String BASELINE_SUBMIT_SQL_REQUEST = ANSWER_REQUEST + FINAL_SQL_FORMAT;
    public static final int MAX_QUESTION_CODE_POINTS = 4_000;
    public static final int MAX_EVIDENCE_CODE_POINTS = 8_000;
    public static final int MAX_PROMPT_CODE_POINTS = 200_000;

    private final EvaluationSchemaSnapshot snapshot;
    private final String schemaText;

    public BirdPromptBuilder(EvaluationSchemaSnapshot snapshot) {
        this.snapshot = Objects.requireNonNull(snapshot, "snapshot 不能为空");

        List<String> canonicalTables = snapshot.context().target().schema()
                .canonicalTableNames().stream()
                .sorted()
                .toList();
        this.schemaText = new BirdSchemaProvider(snapshot).describeTables(canonicalTables);
        if (codePointCount(schemaText) > MAX_PROMPT_CODE_POINTS) {
            throw new IllegalArgumentException(
                    "schemaText 超过提示词预算：最多 "
                            + MAX_PROMPT_CODE_POINTS + " code points");
        }
    }

    public BirdPrompt build(String question) {
        return build(question, null);
    }

    public BirdPrompt build(String question, String evidence) {
        String normalizedQuestion = normalizeRequired(
                question, "question", MAX_QUESTION_CODE_POINTS);
        String normalizedEvidence = normalizeOptional(
                evidence, "evidence", MAX_EVIDENCE_CODE_POINTS);

        StringBuilder text = new StringBuilder(schemaText.length() + 768);
        text.append("你是 BIRD Mini-Dev 的 Text-to-SQL 助手。\n");
        text.append("只处理当前公开评测目标。\n\n");

        text.append("【Target】\n");
        text.append("target_id: ").append(snapshot.context().targetId()).append('\n');
        text.append("db_id: ").append(snapshot.context().dbId()).append('\n');
        text.append("schema_hash: ").append(snapshot.schemaHash()).append('\n');
        text.append("prompt_contract: ").append(CONTRACT_VERSION).append('\n');

        text.append("\n【Schema】\n");
        text.append(schemaText).append('\n');

        if (normalizedEvidence != null) {
            text.append("\n【Official evidence】\n");
            text.append(normalizedEvidence).append('\n');
        }

        text.append("\n【Question】\n");
        text.append(normalizedQuestion).append('\n');

        text.append("\n【Requirements】\n");
        text.append("- 只使用上面【Schema】中存在的表和字段。\n");
        text.append("- evidence 只作为题面补充，不得扩展成未提供的表或字段。\n");
        text.append("- 不索取、猜测或输出标准答案、参考 SQL 或人工审核材料。\n");
        text.append("- 不假设存在额外工具、业务术语表或系统时间。\n");

        String promptText = text.toString();
        if (codePointCount(promptText) > MAX_PROMPT_CODE_POINTS) {
            throw new IllegalArgumentException(
                    "prompt 超过提示词预算：最多 "
                            + MAX_PROMPT_CODE_POINTS + " code points");
        }

        return new BirdPrompt(
                snapshot.context().targetId(),
                snapshot.context().dbId(),
                snapshot.schemaHash(),
                CONTRACT_VERSION,
                promptText);
    }

    private static String normalizeOptional(
            String value, String field, int maxCodePoints) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return normalize(value, field, maxCodePoints);
    }

    private static String normalizeRequired(
            String value, String field, int maxCodePoints) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        return normalize(value, field, maxCodePoints);
    }

    private static String normalize(
            String value, String field, int maxCodePoints) {
        String normalized = value
                .replace("\r\n", "\n")
                .replace('\r', '\n');
        rejectControlCharacters(normalized, field);
        normalized = normalized.strip();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }

        String isolated = normalized
                .replace('【', '[')
                .replace('】', ']');
        int count = codePointCount(isolated);
        if (count > maxCodePoints) {
            throw new IllegalArgumentException(
                    field + " 超过最大长度：最多 "
                            + maxCodePoints + " code points");
        }
        return isolated;
    }

    private static void rejectControlCharacters(String value, String field) {
        for (int offset = 0; offset < value.length(); ) {
            int codePoint = value.codePointAt(offset);
            if (codePoint != '\n' && codePoint != '\t'
                    && Character.isISOControl(codePoint)) {
                throw new IllegalArgumentException(
                        field + " 包含不允许的控制字符 U+"
                                + String.format("%04X", codePoint));
            }
            offset += Character.charCount(codePoint);
        }
    }

    private static int codePointCount(String value) {
        return value.codePointCount(0, value.length());
    }
}
