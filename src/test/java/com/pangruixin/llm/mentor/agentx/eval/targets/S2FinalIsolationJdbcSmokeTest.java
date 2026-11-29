package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.agentx.ai.core.agent.ReactAgent;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.agent.BirdEvaluationAgentFactory;
import com.pangruixin.llm.mentor.agentx.eval.agent.BirdEvaluationToolset;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryOutcome;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryService;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescriptionCatalog;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaProvider;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSamplePolicy;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaCache;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSampleCollector;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaService;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SensitiveFilter;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.jdbc.datasource.AbstractDataSource;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;

/**
 * Step 8.7b final dual-target isolation smoke test.
 *
 * <p>This test is environment-gated. With no BIRD_EVAL_* variables it is
 * skipped and must not open a database connection. With a complete dual-target
 * configuration it re-reads both locked targets, exercises the full schema /
 * provider / cache / toolset / agent assembly, runs deterministic concurrent
 * probes, and asserts that the business DataSource is never borrowed.</p>
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class S2FinalIsolationJdbcSmokeTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");
    private static final Path SCHEMA_PATH =
            Path.of("eval", "datasets", "bird", "schema", "mysql.json");
    private static final long SCHEMA_SIZE = 76_862L;
    private static final String SCHEMA_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";

    private static final String FORMULA_POLICY =
            EvaluationSchemaSnapshot
                    .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1;
    private static final String FORMULA_HASH =
            "84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded";
    private static final String STUDENT_HASH =
            "aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0";

    private static final String FORMULA_SQL =
            "SELECT DATABASE() AS db_name, COUNT(*) AS row_count FROM circuits";
    private static final String STUDENT_SQL =
            "SELECT DATABASE() AS db_name, COUNT(*) AS row_count FROM event";

    private static final String ENV_USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String ENV_FORMULA_URL =
            System.getenv("BIRD_EVAL_FORMULA1_JDBC_URL");
    private static final String ENV_FORMULA_PASSWORD_FILE =
            System.getenv("BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE");
    private static final String ENV_STUDENT_URL =
            System.getenv("BIRD_EVAL_STUDENT_CLUB_JDBC_URL");
    private static final String ENV_STUDENT_PASSWORD_FILE =
            System.getenv("BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE");

    private static final Set<String> FORMULA_1_TABLES = Set.of(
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

    private static final Set<String> STUDENT_CLUB_TABLES = Set.of(
            "event",
            "major",
            "zip_code",
            "attendance",
            "budget",
            "expense",
            "income",
            "member");

    private boolean configured;
    private EvaluationTargetRegistry registry;
    private EvaluationExecutionContext formulaContext;
    private EvaluationExecutionContext studentContext;
    private EvaluationSchemaSnapshot formulaSnapshot;
    private EvaluationSchemaSnapshot studentSnapshot;
    private BirdSchemaProvider formulaProvider;
    private BirdSchemaProvider studentProvider;
    private EvaluationDataSourceManager manager;
    private BirdEvaluationToolset formulaToolset;
    private BirdEvaluationToolset studentToolset;
    private RefusingBusinessDataSource businessDataSource;
    private ExplainPrecheckService explainPrecheck;
    private ReadOnlyQueryRunner queryRunner;
    private EvaluationQueryService queryService;
    private ChatModel chatModel;
    private ReactAgent formulaAgent;
    private ReactAgent studentAgent;

    @BeforeAll
    void setUp() {
        boolean any = hasAnyConfig();
        boolean all = hasAllConfig();
        if (any && !all) {
            throw new IllegalStateException(
                    "BIRD_EVAL_* 配置不完整：拒绝把部分配置当成跳过");
        }
        configured = all;
        if (!configured) {
            return;
        }

        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        registry = EvaluationTargetRegistry.fromDualEnvironment();
        EvaluationTargetResolver resolver = new EvaluationTargetResolver(registry);
        formulaContext = resolver.resolveFromTrustedTargetId(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID);
        studentContext = resolver.resolveFromTrustedTargetId(
                EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID);

        businessDataSource = new RefusingBusinessDataSource();
        explainPrecheck = new ExplainPrecheckService(businessDataSource);
        ReflectionTestUtils.setField(explainPrecheck, "timeoutSeconds", 5);
        ReflectionTestUtils.setField(explainPrecheck, "maxEstimatedRows", 100_000L);
        queryRunner = new ReadOnlyQueryRunner(businessDataSource);
        ReflectionTestUtils.setField(queryRunner, "maxRows", 200);
        ReflectionTestUtils.setField(queryRunner, "timeoutSeconds", 30);
        manager = new EvaluationDataSourceManager(registry);

        EvaluationSchemaService schemaService = new EvaluationSchemaService(
                manager,
                new MschemaIntrospector(
                        businessDataSource,
                        new SensitiveFilter(false, List.of())));
        BirdSchemaDescriptionCatalog catalog =
                BirdSchemaDescriptionCatalog.fromLockedFile(
                        SCHEMA_PATH, SCHEMA_SIZE, SCHEMA_SHA256);

        formulaSnapshot = schemaService.snapshotForArtifactExport(
                formulaContext,
                catalog,
                EvaluationSamplePolicy.DEFAULT,
                new EvaluationSchemaSampleCollector());
        studentSnapshot = schemaService.snapshotForArtifactExport(
                studentContext,
                catalog,
                EvaluationSamplePolicy.DEFAULT,
                new EvaluationSchemaSampleCollector());

        formulaProvider = new BirdSchemaProvider(formulaSnapshot);
        studentProvider = new BirdSchemaProvider(studentSnapshot);
        formulaToolset = BirdEvaluationToolset.create(
                config, formulaSnapshot, manager, explainPrecheck, queryRunner);
        studentToolset = BirdEvaluationToolset.create(
                config, studentSnapshot, manager, explainPrecheck, queryRunner);
        queryService = new EvaluationQueryService(
                manager,
                new SqlSafetyGuard(200, 3),
                explainPrecheck,
                queryRunner);

        chatModel = mock(ChatModel.class);
        formulaAgent = BirdEvaluationAgentFactory.create(
                config,
                formulaSnapshot,
                chatModel,
                manager,
                explainPrecheck,
                queryRunner,
                "List the circuit identifiers.",
                null,
                8);
        studentAgent = BirdEvaluationAgentFactory.create(
                config,
                studentSnapshot,
                chatModel,
                manager,
                explainPrecheck,
                queryRunner,
                "List the member identifiers.",
                null,
                8);
    }

    @AfterAll
    void tearDown() {
        try {
            if (businessDataSource != null) {
                assertEquals(
                        0,
                        businessDataSource.attempts(),
                        "评测链路不得借用业务主 DataSource");
            }
        } finally {
            if (manager != null) {
                manager.close();
            }
        }
    }

    @Test
    void fullChainMatchesLockedSchemasAndBuildsIsolatedAgents() {
        requireConfigured();

        assertEquals(2, manager.openPoolCount());
        assertEquals(2, registry.knownTargetIds().size());
        assertEquals(2, registry.knownDbIds().size());
        assertEquals(FORMULA_POLICY, formulaSnapshot.artifactPolicy());
        assertEquals(FORMULA_POLICY, studentSnapshot.artifactPolicy());
        assertSnapshot(
                formulaSnapshot,
                "formula_1",
                13,
                94,
                19,
                93,
                28,
                80,
                FORMULA_HASH);
        assertSnapshot(
                studentSnapshot,
                "student_club",
                8,
                48,
                8,
                48,
                37,
                106,
                STUDENT_HASH);
        assertEquals(FORMULA_1_TABLES, formulaSnapshot.schema().tables().keySet());
        assertEquals(STUDENT_CLUB_TABLES, studentSnapshot.schema().tables().keySet());
        assertTrue(Collections.disjoint(
                formulaSnapshot.schema().tables().keySet(),
                studentSnapshot.schema().tables().keySet()));
        assertFalse(formulaSnapshot.cacheKey().equals(studentSnapshot.cacheKey()));

        assertProvider(formulaProvider, "circuits", "member", "circuitId");
        assertProvider(studentProvider, "member", "circuits", "member_id");

        assertToolset(formulaToolset, "bird-mini-dev/formula_1", "formula_1");
        assertToolset(studentToolset, "bird-mini-dev/student_club", "student_club");

        assertEquals(4, formulaAgent.getTools().size());
        assertEquals(4, studentAgent.getTools().size());
        assertEquals(BirdEvaluationToolset.TOOL_NAMES, toolNames(formulaAgent));
        assertEquals(BirdEvaluationToolset.TOOL_NAMES, toolNames(studentAgent));
        assertEquals(8, formulaAgent.getMaxRounds());
        assertEquals(8, studentAgent.getMaxRounds());
        assertTrue(formulaAgent.getInstructions().contains(
                "target_id: bird-mini-dev/formula_1"));
        assertTrue(formulaAgent.getInstructions().contains("db_id: formula_1"));
        assertTrue(formulaAgent.getInstructions().contains("circuits"));
        assertFalse(formulaAgent.getInstructions().contains("member"));
        assertTrue(studentAgent.getInstructions().contains(
                "target_id: bird-mini-dev/student_club"));
        assertTrue(studentAgent.getInstructions().contains("db_id: student_club"));
        assertTrue(studentAgent.getInstructions().contains("member"));
        assertFalse(studentAgent.getInstructions().contains("circuits"));
        assertFalse((Boolean) readField(formulaAgent, "enableSession"));
        assertFalse((Boolean) readField(formulaAgent, "enableTrace"));
        assertNull(readField(formulaAgent, "dataSource"));
        assertEquals(0, businessDataSource.attempts());
    }

    @Test
    void cacheAndProvidersStayIsolatedUnderConcurrency() throws Exception {
        requireConfigured();

        EvaluationSchemaCache cache = new EvaluationSchemaCache();
        cache.put(formulaSnapshot);
        cache.put(studentSnapshot);
        assertEquals(2, cache.size());

        ExecutorService pool = Executors.newFixedThreadPool(4);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        try {
            for (int worker = 0; worker < 4; worker++) {
                final int workerIndex = worker;
                futures.add(pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < 50; i++) {
                        boolean formula = ((workerIndex + i) & 1) == 0;
                        EvaluationSchemaSnapshot expected =
                                formula ? formulaSnapshot : studentSnapshot;
                        EvaluationSchemaSnapshot found = cache
                                .find(expected.cacheKey())
                                .orElse(null);
                        if (found == null
                                || !expected.schemaHash().equals(found.schemaHash())
                                || !expected.context().dbId().equals(
                                        found.context().dbId())) {
                            return "缓存串用：worker=" + workerIndex
                                    + ", iteration=" + i;
                        }
                        BirdSchemaProvider provider =
                                formula ? formulaProvider : studentProvider;
                        String ownTable = formula ? "circuits" : "member";
                        String otherTable = formula ? "member" : "circuits";
                        String listed = provider.listTables();
                        if (!listed.contains(ownTable)
                                || listed.contains(otherTable)) {
                            return "Provider 串用：worker=" + workerIndex
                                    + ", iteration=" + i;
                        }
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<String> future : futures) {
                assertNull(future.get(60, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
        assertEquals(2, cache.size());
        assertEquals(0, businessDataSource.attempts());
    }

    @Test
    void toolsetsExecuteOnlyInsideTheirBoundTargets() {
        requireConfigured();

        String formulaOutput = formulaToolset.executeSql(FORMULA_SQL);
        assertTrue(formulaOutput.contains("✅ BIRD 探针查询执行成功"));
        assertTrue(formulaOutput.contains("target_id: bird-mini-dev/formula_1"));
        assertTrue(formulaOutput.contains("db_id: formula_1"));
        assertTrue(formulaOutput.contains("| formula_1 | 72 |"));

        String studentOutput = studentToolset.executeSql(STUDENT_SQL);
        assertTrue(studentOutput.contains("✅ BIRD 探针查询执行成功"));
        assertTrue(studentOutput.contains("target_id: bird-mini-dev/student_club"));
        assertTrue(studentOutput.contains("db_id: student_club"));
        assertTrue(studentOutput.contains("| student_club | 42 |"));

        String formulaCross = formulaToolset.executeSql(
                "SELECT COUNT(*) AS row_count FROM student_club.event");
        assertFalse(formulaCross.contains("✅ BIRD 探针查询执行成功"));
        assertFalse(formulaCross.contains("| 42 |"));

        String studentCross = studentToolset.executeSql(
                "SELECT COUNT(*) AS row_count FROM formula_1.circuits");
        assertFalse(studentCross.contains("✅ BIRD 探针查询执行成功"));
        assertFalse(studentCross.contains("| 72 |"));

        assertTrue(formulaToolset.describeTables(List.of("member"))
                .contains("未找到匹配的表"));
        assertTrue(studentToolset.describeTables(List.of("circuits"))
                .contains("未找到匹配的表"));
        assertTrue(formulaToolset.validateSql("DELETE FROM circuits")
                .contains("校验未通过"));
        assertTrue(formulaToolset.validateSql("SELECT * FROM circuits")
                .contains("LIMIT 200"));
        assertEquals(0, businessDataSource.attempts());
    }

    @Test
    void fortyMixedTasksAcrossFourThreadsStayOnTarget() throws Exception {
        requireConfigured();

        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            tasks.add(new Task(i, formulaContext, FORMULA_SQL, "formula_1", 72));
            tasks.add(new Task(
                    20 + i, studentContext, STUDENT_SQL, "student_club", 42));
        }
        Collections.shuffle(tasks, new Random(20261129L));

        ConcurrentLinkedQueue<Task> queue = new ConcurrentLinkedQueue<>(tasks);
        ConcurrentHashMap<Integer, EvaluationQueryOutcome> outcomes =
                new ConcurrentHashMap<>();
        AtomicInteger active = new AtomicInteger();
        AtomicInteger maxActive = new AtomicInteger();
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<?>> workers = new ArrayList<>();
        try {
            for (int i = 0; i < 4; i++) {
                workers.add(pool.submit(() -> {
                    int current = active.incrementAndGet();
                    maxActive.accumulateAndGet(current, Math::max);
                    ready.countDown();
                    start.await();
                    try {
                        Task task;
                        while ((task = queue.poll()) != null) {
                            outcomes.put(
                                    task.id(),
                                    queryService.execute(task.context(), task.sql()));
                        }
                    } finally {
                        active.decrementAndGet();
                    }
                    return null;
                }));
            }
            assertTrue(ready.await(30, TimeUnit.SECONDS));
            start.countDown();
            for (Future<?> worker : workers) {
                worker.get(180, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertTrue(queue.isEmpty());
        assertEquals(40, outcomes.size());
        assertEquals(4, maxActive.get());
        assertEquals(20, tasks.stream()
                .filter(task -> "formula_1".equals(task.expectedDb()))
                .count());
        assertEquals(20, tasks.stream()
                .filter(task -> "student_club".equals(task.expectedDb()))
                .count());

        for (Task task : tasks) {
            EvaluationQueryOutcome outcome = outcomes.get(task.id());
            assertNotNull(outcome, "任务没有结果：" + task.id());
            assertTrue(outcome.guardPassed(), "Guard 拒绝：" + task.id());
            assertTrue(outcome.explainAllowed(), "EXPLAIN 拒绝：" + task.id());
            assertTrue(outcome.executed(), "未执行：" + task.id());
            SqlResult result = outcome.result();
            assertNotNull(result, "结果为空：" + task.id());
            assertTrue(result.success(), "执行失败：" + task.id());
            assertEquals(1, result.rows().size());
            Map<String, Object> row = result.rows().get(0);
            assertEquals(task.expectedDb(), String.valueOf(row.get("db_name")));
            Number count = (Number) row.get("row_count");
            assertEquals(task.expectedCount(), count.intValue());
        }
        assertEquals(0, businessDataSource.attempts());
    }

    @Test
    void bothTargetsRemainReadOnlyAndCannotCrossDatabases() throws Exception {
        requireConfigured();

        assertReadOnlyTarget(
                registry.requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID),
                "formula_1",
                "student_club",
                "event",
                FORMULA_1_TABLES,
                "circuits",
                72);
        assertReadOnlyTarget(
                registry.requireByDbId(EvaluationTargetRegistry.STUDENT_CLUB_DB_ID),
                "student_club",
                "formula_1",
                "circuits",
                STUDENT_CLUB_TABLES,
                "event",
                42);
        assertEquals(0, businessDataSource.attempts());
    }

    @Test
    void evaluationPathDoesNotBorrowBusinessDataSource() {
        requireConfigured();

        EvaluationQueryOutcome outcome = queryService.execute(
                formulaContext, FORMULA_SQL);
        assertTrue(outcome.executed());
        assertEquals(0, businessDataSource.attempts());
    }

    private static void assertSnapshot(
            EvaluationSchemaSnapshot snapshot,
            String expectedDb,
            int expectedTables,
            int expectedColumns,
            int expectedForeignKeys,
            int expectedDescribedFields,
            int expectedExampleColumns,
            int expectedExampleValues,
            String expectedHash) {
        assertEquals(expectedDb, snapshot.context().dbId());
        assertEquals(expectedDb, snapshot.schema().dbId());
        assertEquals(expectedHash, snapshot.schemaHash());
        assertEquals(64, snapshot.schemaHash().length());
        assertEquals(expectedTables, snapshot.schema().tables().size());
        assertEquals(
                expectedColumns,
                snapshot.schema().tables().values().stream()
                        .mapToInt(table -> table.fields().size())
                        .sum());
        assertEquals(expectedForeignKeys, snapshot.schema().foreignKeys().size());

        int described = 0;
        int exampleColumns = 0;
        int exampleValues = 0;
        for (Mschema.TableDef table : snapshot.schema().tables().values()) {
            for (Mschema.FieldDef field : table.fields().values()) {
                if (field.comment() != null && !field.comment().isBlank()) {
                    described++;
                }
                if (!field.examples().isEmpty()) {
                    exampleColumns++;
                    exampleValues += field.examples().size();
                }
            }
        }
        assertEquals(expectedDescribedFields, described);
        assertEquals(expectedExampleColumns, exampleColumns);
        assertEquals(expectedExampleValues, exampleValues);
    }

    private static void assertProvider(
            BirdSchemaProvider provider,
            String ownTable,
            String foreignTable,
            String ownColumn) {
        String listed = provider.listTables();
        assertTrue(listed.contains(ownTable));
        assertFalse(listed.contains(foreignTable));
        assertTrue(provider.describeTables(List.of(ownTable)).contains(ownColumn));
        assertTrue(provider.describeTables(List.of(foreignTable))
                .contains("未找到匹配的表"));
        assertTrue(provider.describeTables(List.of("agentx_session"))
                .contains("未找到匹配的表"));
        assertTrue(provider.describeTables(List.of("sys_user"))
                .contains("未找到匹配的表"));
    }

    private static void assertToolset(
            BirdEvaluationToolset toolset,
            String expectedTargetId,
            String expectedDbId) {
        assertEquals(4, toolset.toolCallbacks().length);
        assertEquals(BirdEvaluationToolset.TOOL_NAMES, toolset.toolNames());
        assertEquals(expectedTargetId, toolset.snapshot().context().targetId());
        assertEquals(expectedDbId, toolset.snapshot().context().dbId());
    }

    private void assertReadOnlyTarget(
            EvaluationTarget target,
            String expectedDb,
            String otherDb,
            String otherTable,
            Set<String> expectedTables,
            String countTable,
            int expectedCount) throws Exception {
        DataSource targetDataSource = manager.acquire(EvaluationExecutionContext.of(target));
        try (Connection connection = targetDataSource.getConnection()) {
            assertTrue(connection.isReadOnly());
            assertEquals(expectedDb, scalarString(connection, "SELECT DATABASE()"));
            assertEquals("8.4.0", scalarString(connection, "SELECT VERSION()"));
            assertTrue(scalarString(connection, "SELECT CURRENT_USER()")
                    .startsWith("bird_ro@"));

            Set<String> actualTables = new HashSet<>(strings(
                    connection,
                    "SELECT TABLE_NAME FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE'"));
            assertEquals(expectedTables, actualTables);
            assertEquals(expectedCount, scalarInt(
                    connection,
                    "SELECT COUNT(*) FROM `" + countTable + "`"));

            List<String> databases = strings(connection, "SHOW DATABASES");
            assertTrue(databases.contains(expectedDb));
            assertFalse(databases.contains(otherDb));
            assertFalse(databases.contains("dodo_agentx"));

            SQLException clientDenied = assertThrows(
                    SQLException.class,
                    () -> execute(
                            connection,
                            "CREATE TABLE `__s2_final_write_probe` (`id` INT)"));
            assertEquals("S1009", clientDenied.getSQLState());
            assertTrue(clientDenied.getMessage().toLowerCase().contains("read-only"));

            try (Connection rawConnection = DriverManager.getConnection(
                    target.jdbcUrl(),
                    target.username(),
                    readPassword(target))) {
                SQLException serverDenied = assertThrows(
                        SQLException.class,
                        () -> execute(
                                rawConnection,
                                "CREATE TABLE `__s2_final_write_probe` (`id` INT)"));
                assertEquals(1142, serverDenied.getErrorCode());

                SQLException crossTargetDenied = assertThrows(
                        SQLException.class,
                        () -> scalarInt(
                                rawConnection,
                                "SELECT COUNT(*) FROM `" + otherDb
                                        + "`.`" + otherTable + "`"));
                assertEquals(1142, crossTargetDenied.getErrorCode());

                SQLException managementDenied = assertThrows(
                        SQLException.class,
                        () -> scalarInt(
                                rawConnection,
                                "SELECT COUNT(*) FROM `mysql`.`user`"));
                assertEquals(1142, managementDenied.getErrorCode());
            }

            assertEquals(0, scalarInt(
                    connection,
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() "
                            + "AND TABLE_NAME='__s2_final_write_probe'"));
        }
    }

    private static String readPassword(EvaluationTarget target) {
        try {
            return Files.readString(
                    Path.of(target.passwordFile()),
                    StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            throw new IllegalStateException(
                    "无法读取只读密码文件：" + target.targetId(), e);
        }
    }

    private static String scalarString(Connection connection, String sql)
            throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new SQLException("查询没有返回结果");
            }
            return resultSet.getString(1);
        }
    }

    private static int scalarInt(Connection connection, String sql)
            throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new SQLException("查询没有返回结果");
            }
            return resultSet.getInt(1);
        }
    }

    private static List<String> strings(Connection connection, String sql)
            throws SQLException {
        List<String> values = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                values.add(resultSet.getString(1));
            }
        }
        return values;
    }

    private static void execute(Connection connection, String sql)
            throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static Set<String> toolNames(ReactAgent agent) {
        return agent.getTools().stream()
                .map(ToolCallback::getToolDefinition)
                .map(definition -> definition.name())
                .collect(Collectors.toSet());
    }

    private static Object readField(ReactAgent agent, String name) {
        try {
            Field field = ReactAgent.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(agent);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("无法读取 ReactAgent." + name, e);
        }
    }

    private void requireConfigured() {
        assumeTrue(configured, "缺少完整 BIRD_EVAL_* 双目标配置");
    }

    private static boolean hasAnyConfig() {
        return hasText(ENV_USER)
                || hasText(ENV_FORMULA_URL)
                || hasText(ENV_FORMULA_PASSWORD_FILE)
                || hasText(ENV_STUDENT_URL)
                || hasText(ENV_STUDENT_PASSWORD_FILE);
    }

    private static boolean hasAllConfig() {
        return hasText(ENV_USER)
                && "bird_ro".equals(ENV_USER.trim())
                && hasText(ENV_FORMULA_URL)
                && hasText(ENV_FORMULA_PASSWORD_FILE)
                && hasText(ENV_STUDENT_URL)
                && hasText(ENV_STUDENT_PASSWORD_FILE);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record Task(
            int id,
            EvaluationExecutionContext context,
            String sql,
            String expectedDb,
            int expectedCount) {
    }

    private static final class RefusingBusinessDataSource extends AbstractDataSource {

        private final AtomicInteger attempts = new AtomicInteger();

        @Override
        public Connection getConnection() throws SQLException {
            attempts.incrementAndGet();
            throw new SQLException("业务主 DataSource 不应被评测链路访问");
        }

        @Override
        public Connection getConnection(String username, String password)
                throws SQLException {
            attempts.incrementAndGet();
            throw new SQLException("业务主 DataSource 不应被评测链路访问");
        }

        int attempts() {
            return attempts.get();
        }
    }
}
