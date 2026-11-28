# S2 Step 7.2a：BIRD 专用工具集隔离

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 7.2a」
- 边界：不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不修改业务入口

## 目标

把 BIRD 的四个探索工具从业务工具链中拆出来，先建立可独立测试的专用工具集：

1. 工具只绑定一个 `EvaluationSchemaSnapshot` 和一个 `EvaluationExecutionContext`。
2. Schema 工具只读取当前 BIRD 快照，不访问业务 YAML、MSchema 缓存或主 DataSource。
3. SQL 工具使用评测专用 Guard 和 `EvaluationQueryService`，不接受 `userId` 或目标参数。
4. 只导出 `listTables`、`describeTables`、`validateSql`、`executeSql` 四个工具。
5. 不注册 Spring Bean，不接入 Agent、LLM、Runner 或正式 20 题。

本步解决的是“工具是否被正确隔离并可构造”，不是“模型是否会用工具”，也不是“BIRD Agent 已接通”。

## 实际改动

### 1. BIRD 专用工具集

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java`

核心行为：

- `create` 显式接收 `BenchmarkBirdConfig`、Schema 快照、评测 DataSource 管理器、EXPLAIN 预检查器和只读查询器。
- 校验配置中的 `target_id`、`db_id`、`schema_policy` 与快照完全一致。
- 校验工具白名单严格为四个允许名称，禁止 deferred tool search。
- 校验只读、单语句、危险语句防护、探针行数上限和 benchmark JOIN 上限。
- 拒绝 `gold_sql_allowed=true`，拒绝 `final_sql_auto_limit=true`。
- 使用配置值创建独立 `SqlSafetyGuard(probeMaxRows, benchmarkEffectiveMaxJoins)`，不修改业务 Guard Bean。
- 使用显式目标查询链构造 `EvaluationQueryService`：

```text
SqlSafetyGuard
  → 目标 EXPLAIN 预检查
  → ReadOnlyQueryRunner.execute(targetDataSource, sql)
```

- 类不注册为 Spring Bean，启动应用不会自动执行 BIRD 查询。

### 2. 四个工具

工具名称严格为：

```text
listTables
describeTables
validateSql
executeSql
```

行为：

- `listTables` / `describeTables` 委托给绑定快照的 `BirdSchemaProvider`。
- `validateSql` 使用评测专用 Guard，拒绝 DDL、多语句和危险 SQL；探针 SELECT 会按 200 行上限注入或收紧 LIMIT。
- `executeSql(String sql)` 只暴露 `sql` 参数，没有 `userId`、`targetId` 或 `dbId` 参数；每次调用固定使用当前快照上下文。
- 工具描述明确说明这是“探针 SQL”，不是最终提交 SQL。
- 异常只返回异常类型，不把连接串、账号或异常原文暴露给模型。

### 3. 探针结果格式化

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRenderer.java`

行为：

- Guard 拒绝、EXPLAIN 拒绝、执行失败和成功分别有明确状态。
- 成功结果最多展示 20 行预览，单元格最多 200 字符。
- 表格中的竖线、换行和制表符会被转义。
- 输出包含 `target_id`、`db_id`、行数、耗时和被执行的探针 SQL。
- 明确标注“不是最终 SQL 提交；最终提交与 EX 判定由 S3 独立处理”。

### 4. 未修改内容

- 未修改 `DodoAgent`、`AgentController`、`SystemPrompt` 或 `application.yml`。
- 未修改现有四个业务工具。
- 未修改 `SchemaCatalogService`、`MschemaCacheService`、`MschemaProvider`。
- 未修改 `SqlSafetyGuard`、`ExplainPrecheckService`、`ReadOnlyQueryRunner`。
- 未修改 `EvaluationQueryService`、`EvaluationTargetRegistry` 或 Schema 快照模型。
- 未创建 Spring Bean，未接入 Agent/LLM/Runner。

## 新增测试

### `BirdEvaluationToolsetTest`：8 个

| 测试 | 锁定的行为 |
|---|---|
| `exposesExactlyFourBirdToolsAndIsNotAComponent` | 回调恰好四个且类不是 Spring 组件 |
| `executeSqlDefinitionHasNoUserOrTargetParameter` | `executeSql` Schema 和描述均不含用户/目标参数 |
| `schemaToolsStayInsideTheBoundSnapshot` | 只展示 `formula_1` 快照表，未知表不返回业务内容 |
| `createRejectsSnapshotFromAnotherTargetBeforeOpeningDatabase` | 配置与快照目标不一致时在开池前失败 |
| `validateSqlAppliesProbeLimitAndRejectsUnsafeInput` | 探针 LIMIT 注入/收紧，DDL 和多语句被拒绝 |
| `guardRejectionDoesNotOpenTargetOrCallExplain` | Guard 拒绝时不开目标池、不调用 EXPLAIN |
| `explainRejectionDoesNotCallJdbc` | EXPLAIN 拒绝时不调用 JDBC |
| `executeSqlUsesTheBoundTargetAndRendersProbePreview` | 使用固定目标 DataSource，并正确展示预览 |

### `BirdEvaluationSqlRendererTest`：2 个

| 测试 | 锁定的行为 |
|---|---|
| `previewsAtMostTwentyRowsAndLabelsProbeAsNotFinal` | 只预览前 20 行，明确不是最终提交 |
| `rendersEmptyAndFailedProbeResultsExplicitly` | 空结果和执行失败均有明确输出 |

### 测试修正记录

第一次专项运行结果为 `10 run / 1 failure`：渲染器测试错误地要求“执行失败”分支也包含“不是最终 SQL 提交”尾注。实际失败输出已明确标记为“BIRD 探针执行失败”，不需要该尾注；修正测试断言后重跑。该失败不是生产逻辑缺陷，也未通过放宽安全断言掩盖。

## 实际验证

环境：

```text
JDK 21.0.7
Maven 3.8.8
BIRD_EVAL_ENV_COUNT=0
LOCAL_13307_LISTENING=False
```

### 聚焦测试

命令：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn '-Dtest=BirdEvaluationToolsetTest,BirdEvaluationSqlRendererTest' test
```

最终结果：

```text
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 全量测试

结果：

```text
Tests run: 208, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

相比 Step 7.1 的 198 个测试，本步新增 10 个。11 个跳过项仍为环境门控集成测试，不计为通过：

- `Formula1SchemaParityJdbcSmokeTest`：1
- `Formula1TargetSamplesJdbcSmokeTest`：1
- `Formula1PipelineSmokeTest`：3
- `EvaluationTargetJdbcSmokeTest`：2
- `TraceMigrationIntegrationTest`：2
- `TraceWriteHealthProbeIntegrationTest`：2

图表 MCP 的 405/SSE 日志是既有 `ChartMcpToolProviderTest` 噪声，最终计数为 0 failures、0 errors。

## 静态核查

- 新增两个生产类均未使用 `@Component` 或 `@Service`。
- 未引用 `DataScopeRewriter`、`SensitiveFilter`、`SchemaCatalogService`、`MschemaCacheService`、`SystemPrompt`、`DodoAgent` 或业务工具类。
- 静态搜索 `userId` 只命中类注释中的说明文字，不存在 `userId` 工具参数；测试同时断言工具 Schema 和工具描述都不含 `userId`。
- 工具只依赖显式目标 DataSource 重载，不调用 `ReadOnlyQueryRunner.execute(String)` 的业务默认重载。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-7.2a-focused.log` | 4,854 bytes | `91E9FD1E35D2EAA1D01B261ADE511973BA922B72C51B72DAECF85B7C727CBC6B` |
| 全量测试日志 | `target/step-7.2a-full.log` | 60,005 bytes | `9AA4E95DB1527CA32DDD3A6604BA6B22F6AE6AE3FD22AE05D81FBF193FE6A3B6` |
| BIRD 工具集 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java` | 9,747 bytes | `55D7ED1A45AB2E973DACA7CA4FD8784601D8AF6509049538C3CCD282317824C4` |
| 探针结果渲染器 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRenderer.java` | 4,698 bytes | `94C4EED977C44BEC263F03476511332C8C0E9D8317DA396E559327DDE0E2ED0B` |
| 工具集测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolsetTest.java` | 10,269 bytes | `EFF2A41D0363DE7E83CCBEB38BF05C1C7BD1DD4A8F1F9ED831A587C6382656F4` |
| 渲染器测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRendererTest.java` | 2,987 bytes | `3435D100C0E30B32E2E70D26D25C75D8478094F7736E309C25D54066825D99AC` |

`target/` 已 Git 忽略，上述日志不进入提交。

静态检查：

```text
git diff --check          PASS（exit 0）
git diff --cached --check PASS（exit 0）
```

## 未完成与风险

- 工具集尚未被 Agent、Runner、Spring 或模型使用；不能写成 BIRD Agent 已接通。
- 没有调用 LLM，因此没有证明模型会正确选择工具、参数或停止探索。
- 没有连接真实数据库，Guard/JDBC/EXPLAIN 的真实行为未在本步重新验证；此前真实流水线验证只覆盖已有 `EvaluationQueryService`。
- `ReadOnlyQueryRunner` 的行数和超时仍由现有 Bean 配置提供；本步只用配置值构造了评测 Guard。运行时装配时必须复核两者一致性。
- 探针结果预览会展示 BIRD 公开数据的原始值；当前目标为公开评测数据，不套用业务敏感字段脱敏。若未来目标包含敏感数据，本设计需要重新评审。
- `max_joins=3` 和 EXPLAIN 拦截策略是否适合真实 BIRD 查询仍待 Step 8 实测。
- 最终 SQL 提交、最终 LIMIT 语义和 EX 判定仍未实现，留给 S3。
- 仍只覆盖 `formula_1`，没有第二个 `db_id` 或 20 题工程子集。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 7.2a」。本次验收只覆盖 BIRD 专用四工具集、探针渲染器、10 个无数据库测试、静态边界核查和记录完整性；不表示 Agent/LLM 已接通、真实数据库已执行、第二个 `db_id`、正式 20 题或 Step 7.2b 已完成。
