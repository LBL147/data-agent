package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.fasterxml.jackson.databind.node.ObjectNode;

import java.sql.Connection;

/** Small read-only MySQL fixtures that exercise the same scoring path as a submission. */
final class BirdVerifierFixtures {
    private static final String TIME_LIMIT_FIXTURE = """
            WITH RECURSIVE numbers(n) AS (
                SELECT 1 UNION ALL SELECT n + 1 FROM numbers WHERE n < 1000
            )
            SELECT /*+ MAX_EXECUTION_TIME(10) */ SUM(CRC32(CONCAT(a.n, ':', b.n))) AS total
            FROM numbers a JOIN numbers b ON a.n <= b.n
            """;

    private BirdVerifierFixtures() {}

    static boolean check(Connection connection, ObjectNode report) {
        var fixtures = report.putObject("comparator_fixtures");
        var duplicates = fixtures.putObject("duplicate_activity");
        BirdVerifySqlIT.verifyPair(connection, duplicates,
                "SELECT 'A' AS activity UNION ALL SELECT 'B' ORDER BY activity",
                "SELECT 'A' AS activity UNION ALL SELECT 'A' UNION ALL SELECT 'B' ORDER BY activity");
        var predictionRows = duplicates.path("prediction").path("rows");
        var goldRows = duplicates.path("gold").path("rows");
        boolean duplicatePassed = duplicates.path("correct").asBoolean()
                && predictionRows.size() == 2 && goldRows.size() == 3
                && predictionRows.get(0).equals(goldRows.get(0))
                && predictionRows.get(0).equals(goldRows.get(1))
                && predictionRows.get(1).equals(goldRows.get(2));
        duplicates.put("passed", duplicatePassed);

        var nullMatch = fixtures.putObject("null_match");
        BirdVerifySqlIT.verifyPair(connection, nullMatch, "SELECT NULL AS activity", "SELECT NULL AS activity");
        boolean nullMatchPassed = nullMatch.path("correct").asBoolean()
                && nullMatch.path("prediction").path("rows").path(0).path(0).isNull()
                && nullMatch.path("gold").path("rows").path(0).path(0).isNull();
        nullMatch.put("passed", nullMatchPassed);

        var nullMismatch = fixtures.putObject("null_mismatch");
        BirdVerifySqlIT.verifyPair(connection, nullMismatch, "SELECT NULL AS activity", "SELECT 'NULL' AS activity");
        boolean nullMismatchPassed = "incorrect".equals(nullMismatch.path("status").asText())
                && nullMismatch.path("only_prediction").path(0).path(0).isNull()
                && "NULL".equals(nullMismatch.path("only_gold").path(0).path(0).asText());
        nullMismatch.put("passed", nullMismatchPassed);

        var timeout = fixtures.putObject("mysql_timeout");
        timeout.put("server_limit_ms", 10);
        BirdVerifySqlIT.verifyPair(connection, timeout, TIME_LIMIT_FIXTURE, "SELECT 0 AS total");
        boolean timeoutPassed = "timeout".equals(timeout.path("prediction").path("status").asText())
                && "success".equals(timeout.path("gold").path("status").asText())
                && timeout.path("correct").isNull() && "unscored".equals(timeout.path("status").asText());
        timeout.put("passed", timeoutPassed);

        boolean passed = duplicatePassed && nullMatchPassed && nullMismatchPassed && timeoutPassed;
        fixtures.put("passed", passed);
        return passed;
    }
}
