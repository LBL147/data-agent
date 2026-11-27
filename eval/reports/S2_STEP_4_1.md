# S2 Step 4.1：不可变目标上下文与显式 DataSource

- 日期：2026-11-27（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-27`
- 边界：只做无数据库单元测试；未修改业务入口、未连接 BIRD、未调用 LLM、未执行 SQL

## 实现

- 新增 `EvaluationExecutionContext`：只持有不可变 `EvaluationTarget`，派生 `targetId`、`dbId` 和 `schemaKey`，不持有 DataSource 或密码。
- 新增 `EvaluationTargetResolver`：通过 `EvaluationTargetRegistry` 解析 trusted `targetId`；未知、空白或缺失目标在连接前拒绝。
- `ExplainPrecheckService.check(String)` 保留原业务行为，新增 `check(DataSource, String)` 显式目标重载。
- `ReadOnlyQueryRunner.execute(String)` 保留原业务行为，新增 `execute(DataSource, String)` 显式目标重载。
- `MschemaIntrospector.readSchema(String, String, List)` 保留原业务行为，新增显式 DataSource 重载；异步样例采集使用传入的 `JdbcTemplate`，不借用主库字段。

## 验证

环境：JDK `21.0.7`、Maven `3.8.8`。

聚焦单测：

```text
EvaluationExecutionContextTest: 3
ExplainPrecheckServiceDataSourceTest: 3
ReadOnlyQueryRunnerDataSourceTest: 3
MschemaIntrospectorDataSourceTest: 2
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

全量测试：

```text
Tests run: 101, Failures: 0, Errors: 0, Skipped: 6
BUILD SUCCESS
```

6 个跳过项为 2 个 JDBC 联库测试和 4 个既有 trace 环境门控测试；没有把跳过计为通过。

## 未完成

- 未新增评测 HTTP 入口，未接入 `AgentController` 或 `DodoAgent`。
- 未连接 `formula_1`，未建 SSH 隧道，未读取只读密码。
- 未实现最终 `BirdSchemaProvider`，未进入 Step 4.2、选题或正式评测。

## 验收

- 2026-11-27 用户明确回复「验收通过 Step 4.1」。
- 验收覆盖不可变上下文、可信目标解析、三个显式 DataSource 重载和无数据库单测；不覆盖真实 BIRD 连接或 Agent 接入。
