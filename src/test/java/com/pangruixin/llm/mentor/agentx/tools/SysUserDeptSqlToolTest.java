package com.pangruixin.llm.mentor.agentx.tools;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.agentx.ai.core.model.RunnableParams;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.common.datascope.DataScopeContext;
import com.pangruixin.llm.mentor.agentx.common.datascope.DataScopeResolver;
import com.pangruixin.llm.mentor.agentx.common.enums.DataScope;
import com.pangruixin.llm.mentor.agentx.service.DataScopeRewriter;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SensitiveFilter;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;
import com.pangruixin.llm.mentor.agentx.service.permission.PermissionRuleRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;

import javax.sql.DataSource;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SysUserDeptSqlToolTest {

    private static final long USER = 9001L;
    private static final String DIRECT = """
            SELECT ud.user_id, ud.dept_id FROM sys_user_dept ud
            ORDER BY ud.user_id, ud.dept_id
            """;
    private static final List<String> DEPT_ROWS = List.of("9001:10", "9001:20", "9101:10", "9102:20");
    private static final Pattern RELATION_ROW = Pattern.compile("(?m)^\\|\\s*(\\d+)\\s*\\|\\s*(\\d+|NULL|null)\\s*\\|\\s*$");
    private static final ObjectMapper JSON = new ObjectMapper();

    private static DriverManagerDataSource database;
    private static AnnotationConfigApplicationContext rules;

    @BeforeAll
    static void createFixture() throws Exception {
        String port = System.getenv("S8_DEPT_TEST_MYSQL_PORT");
        assumeTrue(port != null && port.matches("[0-9]+"), "Set S8_DEPT_TEST_MYSQL_PORT to a disposable loopback MySQL instance");
        database = new DriverManagerDataSource(
                "jdbc:mysql://127.0.0.1:" + port + "/s8_dept_scope_fixture", "root", "");
        try (var connection = database.getConnection(); var statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS sys_user (id BIGINT PRIMARY KEY)
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS sys_user_dept (
                        user_id BIGINT NOT NULL, dept_id BIGINT NOT NULL, PRIMARY KEY (user_id, dept_id)
                    )
                    """);
            statement.execute("INSERT IGNORE INTO sys_user VALUES (9001),(9101),(9102),(9103),(9104)");
            statement.execute("""
                    INSERT IGNORE INTO sys_user_dept VALUES
                        (9001,10),(9001,20),(9101,10),(9101,30),(9102,20),(9103,21),(9104,30)
                    """);
        }
        rules = new AnnotationConfigApplicationContext(PermissionRuleRegistry.class.getPackageName());
    }

    @AfterAll
    static void closeRuleRegistry() {
        if (rules != null) {
            rules.close();
        }
    }

    @Test
    void filtersActualToolRowsAndTheNextModelMessage() throws Exception {
        ExecuteSqlTool tool = tool(new DataScopeContext(USER, DataScope.DEPT, List.of(10L, 20L)), true);
        assertToolAndModelRows(DEPT_ROWS, tool, DIRECT);
    }

    private static void assertToolAndModelRows(List<String> expected, ExecuteSqlTool tool, String sql) throws Exception {
        assertRows(expected, tool.executeSql(sql, Long.toString(USER)));

        ChatModel model = mock(ChatModel.class);
        String callId = "membership-check";
        var call = new AssistantMessage.ToolCall(callId, "function", "executeSql",
                JSON.writeValueAsString(Map.of("sql", sql, "userId", "9104")));
        var first = AssistantMessage.builder().content("").toolCalls(List.of(call)).build();
        when(model.stream(any(Prompt.class))).thenReturn(
                Flux.just(new ChatResponse(List.of(new Generation(first)))),
                Flux.just(new ChatResponse(List.of(new Generation(new AssistantMessage("completed"))))));
        ReactAgent agent = ReactAgent.builder()
                .chatModel(model)
                .tools(ToolCallbacks.from(tool))
                .maxRounds(4)
                .build();
        String authenticatedId = Long.toString(USER);
        var params = RunnableParams.builder()
                .conversationId(UUID.randomUUID().toString())
                .userId(authenticatedId)
                .addToolParam("userId", authenticatedId)
                .build();

        var events = agent.streamForResult("List permitted memberships", params)
                .collectList().block(Duration.ofSeconds(20));
        assertNotNull(events);
        var returned = events.stream().filter(AgentStreamEvent.ToolEnd.class::isInstance)
                .map(AgentStreamEvent.ToolEnd.class::cast)
                .filter(event -> callId.equals(event.toolCallId()))
                .toList();
        assertEquals(1, returned.size());
        assertRows(expected, returned.getFirst().result());

        var prompts = ArgumentCaptor.forClass(Prompt.class);
        verify(model, times(2)).stream(prompts.capture());
        var responses = prompts.getAllValues().get(1).getInstructions().stream()
                .filter(ToolResponseMessage.class::isInstance)
                .map(ToolResponseMessage.class::cast)
                .flatMap(message -> message.getResponses().stream()).toList();
        assertEquals(1, responses.size());
        assertEquals(callId, responses.getFirst().id());
        assertRows(expected, responses.getFirst().responseData());
    }


    @Test
    void retainsTheOriginalJoinAndRestrictsEachMembership() throws Exception {
        var tool = tool(new DataScopeContext(USER, DataScope.DEPT, List.of(10L, 20L)), true);
        String joined = """
                SELECT ud.user_id, ud.dept_id FROM sys_user_dept ud
                JOIN sys_user u ON u.id = ud.user_id WHERE ud.user_id IN (%s)
                ORDER BY ud.user_id, ud.dept_id
                """;
        assertRows(List.of("9102:20"), tool.executeSql(joined.formatted("9102, 9104"), "9001"));
        assertToolAndModelRows(List.of("9101:10", "9102:20"), tool, joined.formatted("9101, 9102, 9104"));
    }

    @Test
    void appliesTheOtherScopesAndAnEmptyDepartmentRange() throws Exception {
        assertToolAndModelRows(List.of("9001:10", "9001:20", "9101:10", "9102:20", "9103:21"),
                tool(new DataScopeContext(USER, DataScope.DEPT_AND_SUB, List.of(10L, 20L, 21L)), true), DIRECT);
        assertToolAndModelRows(List.of("9001:10", "9001:20"),
                tool(new DataScopeContext(USER, DataScope.SELF, List.of()), true), DIRECT);
        assertToolAndModelRows(List.of("9001:10", "9001:20", "9101:10", "9101:30", "9102:20", "9103:21", "9104:30"),
                tool(new DataScopeContext(USER, DataScope.ALL, List.of()), true), DIRECT);
        assertToolAndModelRows(List.of(), tool(new DataScopeContext(USER, DataScope.DEPT, List.of()), true), DIRECT);
    }

    @Test
    void scopesSubqueriesAndKeepsTheLeftRowWhenNoVisibleMembershipMatches() throws Exception {
        var tool = tool(new DataScopeContext(USER, DataScope.DEPT, List.of(10L, 20L)), true);
        assertRows(List.of("9101:10", "9102:20"), tool.executeSql("""
                SELECT m.user_id, m.dept_id FROM
                    (SELECT ud.user_id, ud.dept_id FROM sys_user_dept ud WHERE ud.user_id <> 9001) m
                ORDER BY m.user_id, m.dept_id
                """, "9001"));
        assertRows(List.of("9101:null"), tool.executeSql("""
                SELECT u.id AS user_id, ud.dept_id FROM sys_user u
                LEFT JOIN sys_user_dept ud ON u.id = ud.user_id AND ud.dept_id IN (30)
                WHERE u.id = 9101
                """, "9001"));
        assertRows(List.of("9101:10", "9102:20"), tool.executeSql("""
                SELECT ud.user_id, ud.dept_id FROM sys_user_dept ud
                WHERE ud.user_id = 9101 OR ud.user_id = 9102
                ORDER BY ud.user_id, ud.dept_id
                """, "9001"));
        assertRows(List.of("9101:10"), tool.executeSql("""
                SELECT u.id AS user_id,
                    (SELECT MAX(m.dept_id) FROM sys_user_dept m WHERE m.user_id = u.id) AS dept_id
                FROM sys_user u WHERE u.id = 9101
                """, "9001"));
    }

    @Test
    void rejectsUnscopedRelationAccessBeforeBorrowingADatabaseConnection() {
        var dept = new DataScopeContext(USER, DataScope.DEPT, List.of(10L, 20L));
        var untouched = mock(DataSource.class);
        var tool = tool(dept, true, untouched);
        assertTrue(tool.executeSql("""
                SELECT ud.user_id, ud.dept_id
                FROM (sys_user_dept ud JOIN sys_user u ON u.id = ud.user_id)
                """, "9001").contains("已拦截"));
        assertTrue(tool.executeSql("""
                SELECT u.id AS user_id, ud.dept_id
                FROM sys_user u LEFT JOIN sys_user_dept ud USING (user_id)
                """, "9001").contains("已拦截"));
        assertTrue(tool(dept, false, untouched).executeSql(DIRECT, "9001").contains("已拦截"));
        assertTrue(tool(null, true, untouched).executeSql(DIRECT, "9001").contains("已拦截"));
        assertTrue(tool(new DataScopeContext(9104L, DataScope.ALL, List.of()), true, untouched)
                .executeSql(DIRECT, "9001").contains("已拦截"));
        assertTrue(tool(new DataScopeContext(USER, DataScope.DEPT, null), true, untouched)
                .executeSql(DIRECT, "9001").contains("已拦截"));
        verifyNoInteractions(untouched);
    }
    private static ExecuteSqlTool tool(DataScopeContext context, boolean permissionEnabled) {
        return tool(context, permissionEnabled, database);
    }

    private static ExecuteSqlTool tool(DataScopeContext context, boolean permissionEnabled, DataSource dataSource) {
        var resolver = mock(DataScopeResolver.class);
        when(resolver.resolve(USER)).thenReturn(context);
        var rewriter = new DataScopeRewriter(rules.getBean(PermissionRuleRegistry.class));
        var precheck = new ExplainPrecheckService(dataSource);
        ReflectionTestUtils.setField(precheck, "timeoutSeconds", 5);
        ReflectionTestUtils.setField(precheck, "maxEstimatedRows", 100_000L);
        var runner = new ReadOnlyQueryRunner(dataSource);
        ReflectionTestUtils.setField(runner, "maxRows", 200);
        ReflectionTestUtils.setField(runner, "timeoutSeconds", 5);
        var tool = new ExecuteSqlTool(new SqlSafetyGuard(200, 3), resolver, rewriter, precheck, runner,
                new SensitiveFilter(false, List.of()));
        ReflectionTestUtils.setField(tool, "dataPermissionEnabled", permissionEnabled);
        return tool;
    }

    private static void assertRows(List<String> expected, String payload) throws Exception {
        String text = payload.startsWith("\"") ? JSON.readValue(payload, String.class) : payload;
        assertTrue(text.contains("执行成功"), text);
        assertTrue(text.contains("返回 " + expected.size() + " 行"), text);
        var actual = RELATION_ROW.matcher(text).results()
                .map(row -> row.group(1) + ":" + row.group(2).toLowerCase(java.util.Locale.ROOT)).toList();
        assertEquals(expected, actual, text);
    }
}
