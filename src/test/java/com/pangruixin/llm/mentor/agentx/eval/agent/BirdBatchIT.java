package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;

import static com.pangruixin.llm.mentor.agentx.eval.agent.BirdSingleQuestionIT.*;

/** Runs the two fixed S4 groups in one JVM, one question at a time. */
class BirdBatchIT {
    private static final List<String> MODES = List.of("agent", "baseline");

    @Test
    void runBatch() throws Exception {
        String batchId = System.getProperty("bird.batch.id", "");
        if (!batchId.matches("[a-zA-Z0-9][a-zA-Z0-9_-]*")) {
            throw new IllegalArgumentException("Set bird.batch.id to a simple run ID");
        }
        int stopAfter = Integer.getInteger("bird.batch.stopAfterNew", 0);
        Path root = Files.createDirectories(Path.of("eval/runs", batchId));
        try (var channel = FileChannel.open(root.resolve("batch.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lock = channel.tryLock()) {
            if (lock == null) throw new IllegalStateException("This BIRD batch is already running");
            var config = readJson(S4_CONFIG);
            Path dataset = Path.of(config.required("dataset").asText());
            var cases = loadCases(root, dataset);
            var manifest = openManifest(root, config, dataset, cases);

            var targets = EvaluationTargetRegistry.fromDualEnvironment();
            importPilots(cases, manifest.required("pilots"), config, targets);
            writeResults(root, cases);
            if (cases.stream().anyMatch(item -> Files.notExists(item.terminal()))) {
                preflight(targets);
            }

            int newResults = 0;
            for (var item : cases) {
                if (Files.isRegularFile(item.terminal())) {
                    var terminal = readJson(item.terminal());
                    System.out.printf("BIRD_BATCH_SKIP %s q%d %s%n", item.mode(), item.id(), terminal.required("run_id").asText());
                    continue;
                }
                var attempt = findSavedAnswer(item);
                if (attempt == null) {
                    attempt = item.directory().resolve(newRunId(item.id(), item.mode()));
                    runQuestion(item.question(), item.mode(), attempt, () -> targets);
                } else {
                    System.out.printf("BIRD_BATCH_RESUME_ANSWER %s q%d %s%n", item.mode(), item.id(), attempt.getFileName());
                }
                Path result = attempt.resolve("result.json");
                Path verification = attempt.resolve("verification.json");
                if (Files.notExists(verification)) {
                    BirdVerifySqlIT.verifySavedSubmission(result, verification, () -> targets, false, false);
                }
                selectTerminal(item, result, verification, config);
                int saved = writeResults(root, cases);
                var terminal = readJson(item.terminal());
                System.out.printf("BIRD_BATCH_TERMINAL %d/40 %s q%d %s correct=%s %s%n", saved, item.mode(), item.id(),
                        terminal.required("status").asText(), terminal.required("correct"), terminal.required("run_id").asText());
                if (++newResults == stopAfter && saved < cases.size()) {
                    System.out.printf("BIRD_BATCH_PAUSED %d/40%n", saved);
                    return;
                }
            }
            System.out.println("BIRD_BATCH_COMPLETE " + writeResults(root, cases) + "/40");
        }
    }

    private static List<BatchCase> loadCases(Path root, Path dataset) throws Exception {
        var questions = new ArrayList<JsonNode>();
        var questionIds = new HashSet<Integer>();
        for (String line : Files.readAllLines(dataset)) {
            var question = JSON.readTree(line);
            if (!questionIds.add(question.required("question_id").intValue())) {
                throw new IllegalStateException("Duplicate question ID in S4 dataset");
            }
            questions.add(question);
        }
        if (questions.size() != 20) throw new IllegalStateException("S4 requires exactly 20 distinct questions");
        var cases = new ArrayList<BatchCase>(40);
        for (String mode : MODES) {
            for (var question : questions) {
                cases.add(new BatchCase(mode, question, root.resolve(mode).resolve("q" + question.required("question_id").asInt())));
            }
        }
        return cases;
    }

    private static JsonNode openManifest(Path root, JsonNode config, Path dataset, List<BatchCase> cases) throws Exception {
        Path path = root.resolve("batch.json");
        JsonNode previous = Files.exists(path) ? readJson(path) : null;
        var manifest = JSON.createObjectNode().put("run_id", root.getFileName().toString());
        manifest.set("config", config);
        var files = manifest.putObject("input_sha256");
        for (Path file : List.of(dataset, BENCHMARK_CONFIG, DATA.resolve("exports/student_club.snapshot.json"),
                DATA.resolve("exports/formula_1.snapshot.json"))) {
            files.put(portable(file), HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
        }
        var ids = manifest.putArray("question_ids");
        cases.stream().filter(item -> item.mode().equals(MODES.getFirst())).forEach(item -> ids.add(item.id()));
        var pilots = manifest.putObject("pilots");
        for (String mode : MODES) {
            String input = System.getProperty("bird.batch.pilot." + mode);
            if (input != null) {
                pilots.put(mode, portable(Path.of(input).normalize()));
            } else if (previous != null && previous.required("pilots").has(mode)) {
                pilots.set(mode, previous.required("pilots").required(mode));
            }
        }
        if (!pilots.isEmpty() && pilots.size() != MODES.size()) {
            throw new IllegalArgumentException("Supply both pilot verifications or neither");
        }
        if (previous == null) {
            save(path, manifest);
        } else if (!previous.equals(manifest)) {
            throw new IllegalStateException("Batch inputs changed. Use a new run ID for a different experiment");
        }
        return manifest;
    }

    private static void importPilots(List<BatchCase> cases, JsonNode pilots, JsonNode config,
                                     EvaluationTargetRegistry targets) throws Exception {
        int pilotId = config.required("pilot_question_id").asInt();
        for (var item : cases) {
            if (item.id() != pilotId || !pilots.has(item.mode()) || Files.exists(item.terminal())) continue;
            Path verification = Path.of(pilots.required(item.mode()).asText());
            Path result = verification.resolveSibling("result.json");
            var input = readJson(verification.resolveSibling("input.json"));
            var selection = new BenchmarkBirdConfigLoader().load(BENCHMARK_CONFIG);
            var target = EvaluationExecutionContext.of(targets.requireByDbId(item.db()));
            var prompt = BirdEvaluationAgentFactory.buildPrompt(selection, loadSnapshot(target),
                    item.question().required("question").asText(), item.question().required("evidence").asText());
            String request = item.mode().equals("agent") ? BirdPromptBuilder.SUBMIT_SQL_REQUEST : BirdPromptBuilder.BASELINE_SUBMIT_SQL_REQUEST;
            var pilotTools = new HashSet<String>();
            input.required("tools").forEach(tool -> pilotTools.add(tool.required("name").asText()));
            var configuredTools = new HashSet<String>();
            config.required(item.mode()).required("tools").forEach(tool -> configuredTools.add(tool.asText()));
            if (!prompt.text().equals(input.required("system").asText()) || !request.equals(input.required("user").asText())
                    || !configuredTools.equals(pilotTools)) {
                throw new IllegalStateException("Pilot input differs from the batch configuration for " + item.mode());
            }
            Files.createDirectories(item.directory());
            selectTerminal(item, result, verification, config);
            System.out.printf("BIRD_BATCH_IMPORT %s q%d%n", item.mode(), item.id());
        }
    }

    private static void preflight(EvaluationTargetRegistry targets) throws Exception {
        String key = System.getenv("BIRD_EVAL_LLM_API_KEY");
        if (key == null || key.isBlank()) key = System.getenv("DEEPSEEK_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("Missing DeepSeek API key");
        try (var manager = new EvaluationDataSourceManager(targets)) {
            for (String db : targets.knownDbIds()) {
                var context = EvaluationExecutionContext.of(targets.requireByDbId(db));
                try (var conn = manager.acquire(context).getConnection(); var stmt = conn.createStatement()) {
                    stmt.setQueryTimeout(5);
                    try (var rows = stmt.executeQuery("SELECT DATABASE(), SUBSTRING_INDEX(CURRENT_USER(), '@', 1), VERSION()")) {
                        if (!rows.next() || !db.equals(rows.getString(1)) || !"bird_ro".equals(rows.getString(2))
                                || !context.target().schema().engineVersion().equals("mysql-" + rows.getString(3))) {
                            throw new IllegalStateException("Unexpected BIRD database, account or version for " + db);
                        }
                    }
                }
                System.out.println("BIRD_BATCH_PREFLIGHT " + db + " passed");
            }
        }
    }

    static Path findSavedAnswer(BatchCase item) throws Exception {
        Files.createDirectories(item.directory());
        Path saved = null;
        try (var paths = Files.list(item.directory())) {
            for (var attempt : paths.filter(Files::isDirectory).toList()) {
                if (Files.isRegularFile(attempt.resolve("result.json"))) {
                    if (saved != null) throw new IllegalStateException("Multiple unselected model results for " + item.directory());
                    saved = attempt;
                } else if (Files.notExists(attempt.resolve("interrupted.json"))) {
                    save(attempt.resolve("interrupted.json"), JSON.createObjectNode()
                            .put("run_id", attempt.getFileName().toString()).put("question_id", item.id()).put("db_id", item.db())
                            .put("mode", item.mode()).put("status", "interrupted").putNull("correct")
                            .put("error", "Stopped before a model result was saved"));
                }
            }
        }
        return saved;
    }

    private static void selectTerminal(BatchCase item, Path resultPath, Path verificationPath, JsonNode config) throws Exception {
        var run = readJson(resultPath);
        var verification = readJson(verificationPath);
        if (item.id() != run.required("question_id").asInt() || !item.db().equals(run.required("db_id").asText())
                || !item.mode().equals(run.required("mode").asText()) || !run.required("run_id").equals(verification.required("run_id"))
                || !run.required("question_id").equals(verification.required("question_id"))
                || !run.required("db_id").equals(verification.required("db_id"))
                || !run.required("final_sql").equals(verification.required("final_sql"))
                || !run.required("model").equals(config.required("model"))
                || run.required("temperature").asDouble() != config.required("temperature").asDouble()
                || run.required("max_rounds").asInt() != config.required(item.mode()).required("max_rounds").asInt()
                || run.required("timeout_seconds").asInt() != config.required("answer_timeout_seconds").asInt()
                || run.required("completion_max_tokens_per_request").asInt() != config.required("completion_max_tokens_per_request").asInt()
                || !verification.required("comparator").equals(config.required("comparator"))
                || !verification.required("per_query_timeout_seconds").equals(config.required("verification_timeout_seconds_per_query"))
                || (run.hasNonNull("data_revision") && !run.required("data_revision").equals(config.required("data_revision")))) {
            throw new IllegalStateException("Evidence does not match the batch case " + item.directory());
        }
        var terminal = terminalRow(run, verification);
        terminal.put("result_path", portable(resultPath)).put("verification_path", portable(verificationPath));
        Path input = resultPath.resolveSibling("input.json");
        terminal.put("input_path", Files.isRegularFile(input) ? portable(input) : null);
        save(item.terminal(), terminal);
    }

    static ObjectNode terminalRow(JsonNode run, JsonNode verification) {
        var row = JSON.createObjectNode();
        for (String field : List.of("run_id", "question_id", "db_id", "mode", "final_sql", "duration_ms", "answer_duration_ms")) {
            row.set(field, run.required(field));
        }
        String answer = run.required("status").asText();
        String predicted = verification.path("prediction").path("status").asText(null);
        String gold = verification.path("gold").path("status").asText(null);
        var correct = verification.required("correct");
        String status = answer;
        if ("submitted".equals(answer)) {
            if (correct.isBoolean()) status = "completed";
            else if ("timeout".equals(predicted) || "timeout".equals(gold)) status = "timeout";
            else if (predicted != null && !"success".equals(predicted)) status = "failed";
            else status = "unscored";
        }
        row.put("status", status).put("answer_status", answer).put("answer_phase", run.required("phase").asText())
                .put("prediction_status", predicted).put("gold_status", gold)
                .put("verification_duration_ms", verification.required("duration_ms").asLong());
        row.set("correct", correct);
        row.set("error", "submitted".equals(answer) ? verification.required("error") : run.required("error"));
        row.put("prediction_error", verification.path("prediction").path("error").asText(null));
        row.put("gold_error", verification.path("gold").path("error").asText(null));
        return row;
    }

    private static int writeResults(Path root, List<BatchCase> cases) throws Exception {
        var lines = new ArrayList<String>(40);
        for (var item : cases) {
            if (Files.isRegularFile(item.terminal())) lines.add(JSON.writeValueAsString(readJson(item.terminal())));
        }
        writeAtomically(root.resolve("results.jsonl"), String.join("\n", lines) + (lines.isEmpty() ? "" : "\n"));
        return lines.size();
    }

    private static JsonNode readJson(Path path) throws IOException {
        return JSON.readTree(path.toFile());
    }

    private static String portable(Path path) {
        return path.toString().replace('\\', '/');
    }

    record BatchCase(String mode, JsonNode question, Path directory) {
        int id() { return question.required("question_id").asInt(); }
        String db() { return question.required("db_id").asText(); }
        Path terminal() { return directory.resolve("terminal.json"); }
    }
}
