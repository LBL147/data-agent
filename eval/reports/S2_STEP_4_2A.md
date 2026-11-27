# S2 Step 4.2a：评测目标 DataSource 与查询链路

- 日期：2026-11-27（Asia/Shanghai）
- 状态：`PENDING_HUMAN`
- 边界：未连接 BIRD、未建立 SSH 隧道、未读取密码、未执行 SQL、未调用 LLM

## 实现

- 新增 `EvaluationDataSourceManager`：按已解析目标懒加载独立只读 Hikari 池，按 `target_id` 复用；不同目标使用不同池，支持单目标关闭和统一关闭。
- Manager 在建立连接前重新通过 `EvaluationTargetRegistry` 核对不可变目标，伪造或未知目标被拒绝。
- 新增 `EvaluationQueryService`：执行 `SqlSafetyGuard → 目标 EXPLAIN → 目标 JDBC`；Guard 或 EXPLAIN 拒绝时不会进入后续执行。
- 新增 `EvaluationQueryOutcome`：记录目标身份、原始 SQL、Guard 后 SQL、EXPLAIN 结论和 `SqlResult`。
- 新增 `EvaluationSchemaService`：只读取目标元数据，强制数据库名和目标注册表中的物理表集合完全一致。
- `MschemaIntrospector` 增加 metadata-only 开关；评测自省关闭样例值采集，原业务默认采集行为不变。
- 新组件没有注册为 Spring Bean，未修改 `AgentController`、`DodoAgent`、`application.yml` 或普通 `/agent/stream`。
- 评测查询链路不执行业务 `DataScopeRewriter`。当前 Guard 仍使用业务 LIMIT 配置，因此本次结果不代表 BIRD 官方执行语义或正式分数。

## 验证

环境：JDK `21.0.7`、Maven `3.8.8`。

聚焦测试：

```text
EvaluationQueryServiceTest:          4
EvaluationSchemaServiceTest:         4
EvaluationDataSourceManagerTest:     7
MschemaIntrospectorDataSourceTest:   3
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

覆盖内容：

- 同目标复用连接池，不同目标隔离连接池，不同目标并发获取不串用。
- 伪造目标和未注册目标在打开连接池前拒绝。
- 关闭一个目标的池不影响另一个目标，并可重新懒加载。
- Guard 拒绝时不打开池、不调用 EXPLAIN、不执行 JDBC。
- 空 SQL 作为 Guard 拒绝返回，不触发空指针。
- EXPLAIN 拒绝时不执行 JDBC。
- 成功路径将同一个目标 DataSource 传给 EXPLAIN 和 JDBC。
- Schema 缺表、多表或数据库名不一致均整体失败。
- metadata-only 模式不发起样例值查询。

全量测试：

```text
Tests run: 117, Failures: 0, Errors: 0, Skipped: 6
BUILD SUCCESS
```

6 个跳过项：

- 2 个 `EvaluationTargetJdbcSmokeTest` 联库测试。
- 4 个既有 trace 环境门控测试。

上述跳过项没有计为通过。测试日志中的 Chart MCP SSE 405 和 Mockito dynamic-agent 警告是既有非致命噪声。

`git diff --check`：通过。

## 新增与修改

新增生产代码：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceManager.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryOutcome.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryService.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java`

新增测试：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceManagerTest.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTestFixtures.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryServiceTest.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaServiceTest.java`

修改：

- `src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospectorDataSourceTest.java`

## 未完成

- 未连接 `formula_1`，未验证真实 13 表/94 列/19 外键、EXPLAIN 或只读查询。
- 未接入 `AgentController`、`DodoAgent` 或 `application.yml`。
- 未实现最终 `BirdSchemaProvider`，未选题，未拉取 `student_club`。
- Step 4.2b 尚未执行，需要单独批准。

## 验收

尚待用户人工验收 Step 4.2a。本次测试通过只证明无数据库接线、隔离契约和元数据约束成立，不代表 BIRD 真实目标接入验收通过。
