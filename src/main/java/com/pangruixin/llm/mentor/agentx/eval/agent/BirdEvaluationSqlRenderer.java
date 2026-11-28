package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryOutcome;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Renders evaluation-only probe results without exposing business formatting
 * rules or treating the probe as a final SQL submission.
 */
public final class BirdEvaluationSqlRenderer {

    public static final int PREVIEW_ROWS = 20;
    private static final int MAX_CELL_LENGTH = 200;

    private BirdEvaluationSqlRenderer() {
    }

    public static String render(EvaluationQueryOutcome outcome) {
        Objects.requireNonNull(outcome, "outcome 不能为空");

        if (!outcome.guardPassed()) {
            return "❌ BIRD 探针 SQL 已拦截（Guard）\n"
                    + "原因：" + outcome.guardReason();
        }
        if (!outcome.explainAllowed()) {
            return "❌ BIRD 探针 SQL 已拦截（EXPLAIN）\n"
                    + "原因：" + outcome.explainReason()
                    + renderGuardedSql(outcome);
        }

        SqlResult result = outcome.result();
        if (result == null) {
            return "❌ BIRD 探针未返回执行结果，已按失败处理。";
        }
        if (!result.success()) {
            return "❌ BIRD 探针执行失败（耗时 " + result.durationMs() + "ms）\n"
                    + "错误：" + truncate(result.error(), 800)
                    + renderGuardedSql(outcome);
        }

        StringBuilder output = new StringBuilder();
        output.append("✅ BIRD 探针查询执行成功\n")
                .append("target_id: ").append(outcome.targetId()).append('\n')
                .append("db_id: ").append(outcome.dbId()).append('\n')
                .append("返回 ").append(result.rowCount()).append(" 行")
                .append(result.truncated() ? "（已达到探针行数上限）" : "")
                .append("，耗时 ").append(result.durationMs()).append("ms\n");
        output.append(renderGuardedSql(outcome));

        if (result.rows().isEmpty()) {
            output.append("\n结果：空结果集（0 行）。");
        } else {
            output.append("\n结果预览（最多 ").append(PREVIEW_ROWS).append(" 行）：\n")
                    .append(renderTable(result.columns(), result.rows()));
            if (result.rowCount() > PREVIEW_ROWS || result.truncated()) {
                output.append("\n⚠ 探针结果不完整；请改写为聚合或更精确的过滤查询，")
                        .append("不要从预览行推算最终答案。");
            }
        }
        output.append("\n注意：这是探索/探针结果，不是最终 SQL 提交；最终提交与 EX 判定由 S3 独立处理。");
        return output.toString();
    }

    private static String renderGuardedSql(EvaluationQueryOutcome outcome) {
        if (outcome.guardedSql() == null || outcome.guardedSql().isBlank()) {
            return "";
        }
        return "\n执行的探针 SQL：\n```sql\n" + outcome.guardedSql() + "\n```";
    }

    private static String renderTable(List<String> columns, List<Map<String, Object>> rows) {
        if (columns.isEmpty()) {
            return "（结果没有列元数据）";
        }
        StringBuilder table = new StringBuilder();
        table.append("| ").append(String.join(" | ", columns)).append(" |\n");
        table.append("|").append("---|".repeat(columns.size())).append('\n');
        int previewCount = Math.min(PREVIEW_ROWS, rows.size());
        for (int i = 0; i < previewCount; i++) {
            Map<String, Object> row = rows.get(i);
            List<String> values = new ArrayList<>(columns.size());
            for (String column : columns) {
                values.add(renderCell(row.get(column)));
            }
            table.append("| ").append(String.join(" | ", values)).append(" |\n");
        }
        return table.toString().trim();
    }

    private static String renderCell(Object value) {
        if (value == null) {
            return "NULL";
        }
        String text = String.valueOf(value)
                .replace("|", "\\|")
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("\t", " ");
        return truncate(text, MAX_CELL_LENGTH);
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength
                ? value
                : value.substring(0, maxLength) + "...";
    }
}
