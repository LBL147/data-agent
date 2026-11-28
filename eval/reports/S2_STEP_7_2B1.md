# S2 Step 7.2b1：BIRD 专用 ReactAgent 装配契约

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 7.2b1」
- 边界：不调用模型推理、不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不修改业务入口或 Runner

## 目标

在无 LLM 调用、无数据库连接的前提下，把独立 BIRD 配置、提示词、目标 Schema 快照和四工具集装配成 `ReactAgent`，证明它没有继承 `DodoAgent` 的会话、业务工具、业务提示词和主 DataSource。

本步解决的是“Agent 能否按隔离契约构造”，不是“模型会正确调用工具”，也不是“BIRD Agent/Runner 已接通”。

## 为什么单独做这一步

现有 `DodoAgent` 在同一个构建方法中装配：

- 业务 `SystemPrompt`；
- 会话持久化和暂停状态；
- 主 DataSource；
- Skills、文件、Tavily、图表、TodoWrite、Grep 等业务工具；
- 业务 Schema、术语表、时间和计算工具；
- deferred tool search；
- 100 轮循环。

直接复用会把业务上下文带入公开评测。Step 7.1 只声明配置，Step 7.2a 只隔离工具，因此先验证独立 Agent 装配，再接真实模型。

## 实际改动

### 1. 独立 Agent 工厂

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java`

行为：

- 显式接收 `BenchmarkBirdConfig`、`EvaluationSchemaSnapshot`、`ChatModel`、评测 DataSource 管理器、EXPLAIN 预检查器、只读查询器、题面、evidence 和 `maxRounds`。
- Agent 名称固定为 `bird-mini-dev-evaluation`。
- 校验提示词契约必须为 `bird-prompt-isolation-v2`。
- 只有配置允许时才接受官方 evidence；gold SQL 仍由 `BirdEvaluationToolset` 拒绝。
- `maxRounds` 只接受 1 到 100；本步测试使用 12，但 12 不是最终预算。
- 提示词只由 `BirdPromptBuilder` 生成。
- 工具只来自 `BirdEvaluationToolset` 的四个回调。
- `ReactAgent` 显式设置：
  - `enableSession(false)`；
  - `enableTrace(false)`；
  - `askUser(false)`；
  - 不设置 `dataSource`；
  - 不设置 `deferredTools`；
  - 不设置业务 prompt、Skills、文件、Tavily、图表、时间、术语表或计算工具。
- 不注册 Spring Bean，不暴露 HTTP/Runner 入口。

### 2. 未修改内容

- 未修改 `DodoAgent`、`AgentController`、`SystemPrompt`、`application.yml`。
- 未修改主 DataSource、`SchemaCatalogService`、`ReadOnlyQueryRunner`、`ExplainPrecheckService`、`SqlSafetyGuard`、`EvaluationTargetRegistry` 或业务工具。
- 未修改 `BirdEvaluationToolset`、`BirdEvaluationSqlRenderer`、`BenchmarkBirdConfig` 或 `BirdPromptBuilder`。
- 未新增 Runner、SSE 入口、正式题目或第二个 `db_id`。

## 新增测试

文件：`src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactoryTest.java`

| 测试 | 锁定的行为 |
|---|---|
| `buildsExactlyFourBirdToolsWithoutTouchingModelOrDatabase` | 恰好四个工具，不触发模型 `call/stream`，不开目标池 |
| `usesOnlyTheBirdPromptAndQuestionInput` | instructions 与 `BirdPromptBuilder` 输出一致，不含业务/管理词根 |
| `doesNotAttachSessionTraceDataSourceOrDeferredTools` | 无 session、trace、DataSource、deferred tools；暂停状态仅内存 |
| `rejectsMismatchedTargetBeforeAnyInteraction` | 配置与快照目标不一致时在开池前失败 |
| `rejectsInvalidQuestionAndRoundBounds` | 空题面、0 轮、101 轮 fail-closed |
| `rejectsDisallowedEvidenceAndPromptContractMismatch` | evidence 策略和提示词契约不匹配时拒绝 |
| `rejectsMissingChatModelBeforeAnyInteraction` | 空 `ChatModel` 在任何模型/数据库交互前拒绝 |

测试中的 `ChatModel`、EXPLAIN 和查询器均为 Mock；目标池 opener 使用计数器，任何开池都会失败断言。

## 实际测试结果

### 最终聚焦测试

```text
7 run / 0 failures / 0 errors / 0 skipped
BUILD SUCCESS
```

### 最终全量测试

```text
215 run / 0 failures / 0 errors / 11 skipped
BUILD SUCCESS
```

11 个 skipped 仍为环境门控集成测试，未计为通过：

```text
Formula1SchemaParityJdbcSmokeTest 1
Formula1TargetSamplesJdbcSmokeTest 1
Formula1PipelineSmokeTest 3
EvaluationTargetJdbcSmokeTest 2
TraceMigrationIntegrationTest 2
TraceWriteHealthProbeIntegrationTest 2
```

图表 MCP 405/SSE 日志为既有测试噪声，未导致测试失败。

### 首次运行排除过程

- 环境首跑：默认 `JAVA_HOME` 为 JDK 17，Maven `release 21` 编译失败；显式切换到 JDK 21.0.7 后重新执行，该次不计为测试结果。
- JDK 21 首跑：`7 run / 2 failures`。失败原因是测试误要求 `ChatModel` 零交互，而 Spring AI 构建 `ChatClient` 会读取一次 `getDefaultOptions()`；框架还会默认创建 `InMemoryPauseStateStore`。
- 修正为“不调用模型推理 `call/stream`”和“暂停状态必须是内存实现”，未放宽工具数量、提示词隔离、DataSource/session/deferred tools 或数据库开池断言。

## 环境

```text
JDK 21.0.7
Maven 3.8.8
BIRD_EVAL_ENV_COUNT=0
LOCAL_13307_LISTENING=False
```

## 证据

日志位于 Git 忽略的 `target/`：

| 证据 | 大小 | SHA-256 |
|---|---:|---|
| `target/step-7.2b1-focused.log` | 3,726 | `3CC24665945692CE0BD107FCFCB62AB2AB7DE450014C8C805A65821F2A1CA4EA` |
| `target/step-7.2b1-full.log` | 60,255 | `9CD93AC5AF7F709E0E83F1E1F0C961636E07AC27326AF5430883BF19FF59D7E3` |
| `BirdEvaluationAgentFactory.java` | 4,544 | `AF650F864D6F1E61B01E513CAFAF2A66564358EC72DEF6E5E221B03CB6691841` |
| `BirdEvaluationAgentFactoryTest.java` | 14,019 | `588AB942DE69EA5AB01A4F99119AC118B209B2B434C54DD15E45D829E11D4DA4` |

静态检查：

```text
git diff --check          PASS（exit 0）
git diff --cached --check PASS（exit 0）
```

## 静态边界审计

- 工厂无 `@Component`、`@Service`、`@Configuration`。
- 工厂不引用 `DodoAgent`、`AgentController`、`SystemPrompt`、`SchemaCatalogService`、业务工具或主 DataSource。
- 工厂只把 `dataSources` 传给 `BirdEvaluationToolset.create`，构建 Agent 时不设置 `dataSource`。
- `enableSession(false)`、`enableTrace(false)`、`askUser(false)` 均显式设置。
- 测试确认四个工具名严格为 `listTables/describeTables/validateSql/executeSql`。
- 测试确认无 `sessionMessageStore`、`conversationStore`、`traceStore`、`dataSource` 和 `deferredToolRegistry`。
- 测试确认暂停状态为 `InMemoryPauseStateStore`，没有 JDBC 持久化状态。

## 未证明与风险

- 没有调用真实模型，因此没有证明模型会选择四个工具、正确传参、遵守提示词或停止探索。
- Spring AI 在构造 `ChatClient` 时读取了 Mock 的默认 options；这不是模型推理或网络调用，但“构建过程完全不接触 ChatModel 对象”的表述不成立。
- 没有连接真实数据库，因此本步没有新增 EXPLAIN/JDBC/Schema 实测证据。
- `maxRounds=12` 只是测试入参；真实评测预算仍需在后续 Runner/S9 统一确认。
- Agent 没有 session/trace/state 持久化；后续 Runner 若要记录 LLM/TOOL span，需要单独设计管理库 trace 接入。
- 未接入 Runner、SSE、终止控制、预算、超时或并发限制。
- 仍只覆盖 `formula_1`，没有第二个 `db_id`、20 题工程子集或公开成绩。
- 最终 SQL 提交、LIMIT 语义和 EX 判定仍属于 S3。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 7.2b1」。本次验收只覆盖 BIRD 专用 ReactAgent 工厂、7 个无 LLM/无数据库测试、静态边界核查和记录完整性；不表示真实模型已调用、Runner 已接通、真实数据库已执行、第二个 `db_id` 或正式 20 题已完成。

后续 `Step 7.2b2` 才考虑真实模型调用；本次没有执行，也没有创建对应代码。
