package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pangruixin.llm.mentor.agentx.eval.query.BirdSqlVerifier;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Supplier;

import static com.pangruixin.llm.mentor.agentx.eval.agent.BirdSingleQuestionIT.DATA;
import static com.pangruixin.llm.mentor.agentx.eval.agent.BirdSingleQuestionIT.JSON;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Explicit entry point for re-scoring a saved model submission. */
class BirdVerifySqlIT {
    private static final String FULL_READ_FIXTURE = """
            WITH RECURSIVE sequence(n) AS (
                SELECT 1 UNION ALL SELECT n + 1 FROM sequence WHERE n < 205
            )
            SELECT %s AS n FROM sequence ORDER BY sequence.n
            """;

    @Test
    void verifySavedSubmission() throws Exception {
        Path runPath = Path.of(System.getProperty("bird.run")).toAbsolutePath().normalize();
        Path reportPath = runPath.resolveSibling("verification-" + UUID.randomUUID() + ".json");
        verifySavedSubmission(runPath, reportPath, EvaluationTargetRegistry::fromEnvironment,
                Boolean.getBoolean("bird.checkCompleteRead"), Boolean.getBoolean("bird.checkComparator"));
    }

    static ObjectNode verifySavedSubmission(Path runPath, Path reportPath, Supplier<EvaluationTargetRegistry> targets,
                                            boolean checkCompleteRead, boolean checkComparator) throws Exception {
        long readStarted = System.nanoTime();
        JsonNode run = JSON.readTree(runPath.toFile());
        int questionId = run.required("question_id").intValue();
        String dbId = run.required("db_id").textValue();
        String runId = run.required("run_id").textValue();
        JsonNode question = BirdSingleQuestionIT.readQuestion(questionId);
        if (!question.required("db_id").asText().equals(dbId)) {
            throw new IllegalArgumentException("Saved submission database does not match the dataset");
        }

        String filename = reportPath.getFileName().toString();
        String verificationId = filename.startsWith("verification-")
                ? filename.substring("verification-".length(), filename.length() - ".json".length())
                : UUID.randomUUID().toString();
        var report = JSON.createObjectNode().put("run_id", runId).put("verification_id", verificationId)
                .put("question_id", questionId).put("db_id", dbId)
                .put("data_revision", run.path("data_revision").asText(null))
                .put("comparator", BirdSqlVerifier.COMPARATOR).put("metric", "experimental_execution_match")
                .put("official_source_commit", officialSourceCommit())
                .put("per_query_timeout_seconds", BirdSqlVerifier.QUERY_TIMEOUT_SECONDS)
                .put("prediction_status", run.required("status").asText())
                .put("status", "unscored").putNull("correct").putNull("error");
        report.putObject("comparison_rules").put("row_order", "ignored").put("duplicate_rows", "ignored")
                .put("column_values", "positional").put("column_labels", "ignored")
                .put("sql_null", "equals only null").put("numeric", "JDBC values compared as decimals")
                .put("empty_results", "two empty row sets match");
        boolean s9 = "s9".equals(run.path("evaluation").asText());
        long start = s9 ? readStarted : System.nanoTime();
        long decisionAt = 0;
        boolean fixturePassed = true;
        try {
            String prediction = run.path("final_sql").textValue();
            report.put("final_sql", prediction);
            if (!"submitted".equals(run.path("status").asText()) || prediction == null || prediction.isBlank()) {
                report.put("error", "No explicit final SQL submission");
                decisionAt = System.nanoTime();
            } else {
                var registry = targets.get();
                var context = EvaluationExecutionContext.of(registry.requireByDbId(dbId));
                if (!context.target().schema().dataRevision().equals(run.path("data_revision").asText())) {
                    throw new IllegalArgumentException("Saved submission data revision does not match the configured target");
                }
                try (var manager = new EvaluationDataSourceManager(registry);
                     var connection = manager.acquire(context).getConnection()) {
                    connection.setReadOnly(true);
                    connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
                    connection.setAutoCommit(false);
                    verifyTarget(connection, dbId, report);
                    String gold = loadGold(questionId, dbId);
                    report.put("gold_sql", gold);
                    verifyPair(connection, report, prediction, gold);
                    decisionAt = System.nanoTime();
                    if (checkCompleteRead) {
                        fixturePassed = checkCompleteRead(connection, report);
                    }
                    if (checkComparator) {
                        fixturePassed = BirdVerifierFixtures.check(connection, report) && fixturePassed;
                    }
                }
            }
        } catch (Exception e) {
            report.put("status", "unscored").putNull("correct");
            report.put("error", e instanceof IllegalArgumentException || e instanceof IllegalStateException
                    ? e.getMessage() : e.getClass().getSimpleName());
            decisionAt = System.nanoTime();
        } finally {
            long end = s9 && decisionAt != 0 ? decisionAt : System.nanoTime();
            report.put("duration_ms", Duration.ofNanos(end - start).toMillis());
            BirdSingleQuestionIT.save(reportPath, report);
            System.out.println("BIRD_VERIFICATION=" + reportPath + " " + report.path("status").asText());
        }
        assertTrue(fixturePassed, "Verifier fixture failed. See the verification record.");
        return report;
    }

    static void verifyPair(Connection connection, ObjectNode report, String prediction, String gold) {
        var predictionResult = BirdSqlVerifier.execute(connection, prediction);
        var goldResult = BirdSqlVerifier.execute(connection, gold);
        writeExecution(report, "prediction", predictionResult);
        writeExecution(report, "gold", goldResult);
        if (!"success".equals(predictionResult.status()) || !"success".equals(goldResult.status())) {
            report.put("status", "unscored").putNull("correct");
            report.put("error", "Prediction execution: " + predictionResult.status()
                    + "; Gold execution: " + goldResult.status());
            return;
        }
        var comparison = BirdSqlVerifier.compare(predictionResult.rows(), goldResult.rows());
        report.put("status", comparison.equal() ? "correct" : "incorrect");
        report.put("correct", comparison.equal()).putNull("error");
        report.set("only_prediction", JSON.valueToTree(comparison.onlyPrediction()));
        report.set("only_gold", JSON.valueToTree(comparison.onlyGold()));
    }

    private static String officialSourceCommit() throws Exception {
        return JSON.readTree(DATA.resolve("manifest.json").toFile()).required("comparator").required("commit").asText();
    }

    private static String loadGold(int questionId, String dbId) throws Exception {
        var matchingSql = new ArrayList<String>();
        try (var lines = Files.newBufferedReader(DATA.resolve("annotations/mini_dev_mysql.jsonl"))) {
            String line;
            while ((line = lines.readLine()) != null) {
                var item = JSON.readTree(line);
                if (questionId == item.required("question_id").intValue() && dbId.equals(item.required("db_id").asText())) {
                    matchingSql.add(item.required("SQL").textValue());
                }
            }
        }
        if (matchingSql.size() != 1 || matchingSql.getFirst() == null || matchingSql.getFirst().isBlank()) {
            throw new IllegalArgumentException("Expected a single non-empty reference SQL for this question and database");
        }
        return matchingSql.getFirst();
    }

    private static void verifyTarget(Connection connection, String dbId, ObjectNode report) throws SQLException {
        try (var statement = connection.createStatement()) {
            statement.setQueryTimeout(5);
            try (var rows = statement.executeQuery("SELECT DATABASE(), SUBSTRING_INDEX(CURRENT_USER(), '@', 1), VERSION()")) {
                if (!rows.next() || !dbId.equals(rows.getString(1)) || !"bird_ro".equals(rows.getString(2))) {
                    throw new IllegalStateException("Unexpected database or account");
                }
                report.put("database_version", rows.getString(3));
            }
        }
    }

    private static void writeExecution(ObjectNode report, String label, BirdSqlVerifier.Execution result) {
        var execution = report.putObject(label).put("status", result.status()).put("error", result.error())
                .put("duration_ms", result.durationMs());
        if (result.rows() != null) {
            execution.put("row_count", result.rows().size());
            execution.set("columns", JSON.valueToTree(result.columns()));
            execution.set("rows", result.rows());
        }
    }

    private static boolean checkCompleteRead(Connection connection, ObjectNode report) {
        var fixture = report.putObject("full_read_fixture");
        var prediction = BirdSqlVerifier.execute(connection, FULL_READ_FIXTURE.formatted("n"));
        var gold = BirdSqlVerifier.execute(connection, FULL_READ_FIXTURE.formatted("CASE WHEN n = 205 THEN 999 ELSE n END"));
        if (prediction.rows() == null || gold.rows() == null) {
            fixture.put("passed", false).put("prediction_error", prediction.error()).put("gold_error", gold.error());
            return false;
        }
        var comparison = BirdSqlVerifier.compare(prediction.rows(), gold.rows());
        var predictionCount = prediction.rows().size();
        var goldCount = gold.rows().size();
        boolean passed = predictionCount == 205 && goldCount == 205 && !comparison.equal()
                && comparison.onlyPrediction().equals(java.util.Set.of(prediction.rows().get(204)))
                && comparison.onlyGold().equals(java.util.Set.of(gold.rows().get(204)));
        fixture.put("passed", passed).put("prediction_rows", predictionCount).put("gold_rows", goldCount);
        fixture.set("only_prediction", JSON.valueToTree(comparison.onlyPrediction()));
        fixture.set("only_gold", JSON.valueToTree(comparison.onlyGold()));
        return passed;
    }
}
