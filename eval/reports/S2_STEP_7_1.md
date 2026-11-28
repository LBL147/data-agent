# S2 Step 7.1：benchmark-bird 配置与严格加载

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 7.1」
- 验收依据：用户于 2026-11-28 明确回复「验收通过 Step 7.1」
- 边界：不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不接入 Runner/Prompt、不修改业务入口

## 目标

先为 BIRD 公开评测建立一份独立、可审查的配置声明，并用无数据库测试锁定以下边界：

1. 配置只引用评测目标 `bird-mini-dev/formula_1`，不携带连接串或凭据。
2. 公开评测的提示词身份、evidence 开关、工具白名单和 SQL 策略必须显式声明。
3. 与业务模式不同的 JOIN、LIMIT、EXPLAIN 差异必须标明待验证状态，不能悄悄继承或全局修改业务策略。
4. 未知字段、业务提示词混入、业务工具混入、gold SQL 或凭据写入必须 fail-closed。

本步只完成配置模型、严格加载器和配置测试，不把配置装配到 Agent/Runner，也不产生正式 20 题结果。

## 实际改动

### 1. 独立 benchmark 配置

文件：`eval/config/benchmark-bird.yaml`

关键声明：

```yaml
config_version: benchmark-bird-v1
profile: benchmark-bird
status: DRAFT_PENDING_STEP8
target:
  target_id: bird-mini-dev/formula_1
  db_id: formula_1
  schema_policy: metadata-plus-official-descriptions-and-target-samples-v1
  prompt_contract: bird-prompt-isolation-v2
```

提示词边界：

- 身份固定为 `bird-mini-dev-text-to-sql`。
- 允许官方 evidence；业务 glossary、当前时间、Skills 和会话文件均禁止进入 BIRD 提示词。
- 整段提示词预算为 200,000 code points，与 `BirdPromptBuilder` 的现有上限一致。

工具白名单：

```text
listTables
describeTables
validateSql
executeSql
```

以下业务或通用工具被明确禁止：

```text
SkillsTool, tool_search, Tavily, FileSystem, Grep, Bash,
AnalyzeFile, chart, TimeTool, LookupGlossary, calculate
```

同时声明 `deferred_tool_search: false`，避免运行时自动发现并接入白名单外的工具。

SQL 策略：

- 只读、单语句、危险语句防护开启。
- `max_joins` 业务默认值和 benchmark 有效值暂均为 3，标记 `PENDING_STEP8`。
- 探针查询最多 200 行；最终 SQL 不自动追加 LIMIT，标记 `PENDING_S3`。
- EXPLAIN 预检查采用 `business_block`，禁止静默改写，标记 `PENDING_STEP8`。

证据策略：

- 官方 evidence 允许。
- gold/reference SQL 禁止。

配置文件不包含 JDBC URL、账号、密码或 API Key；实际目标连接仍由既有 `EvaluationTargetRegistry` 和环境变量管理。

### 2. 不可变配置模型

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java`

新增 `BenchmarkBirdConfig` record，并拆分 target、prompt、tools、SQL policy、evidence 和待核实项。该模型：

- 不保存连接信息。
- 不注册为 Spring Bean。
- 不读取主 DataSource、业务 Schema 或 DodoAgent 配置。

### 3. 严格 fail-closed 加载器

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java`

加载器的主要行为：

1. 使用 Jackson YAML，并开启未知属性失败。
2. 拒绝顶层未知字段和嵌套未知字段，避免拼写错误被静默忽略。
3. 拒绝包含 `password`、`jdbc:`、`api-key`、`apikey`、`sk-`、`bearer `、`authorization:` 或 `secret` 的文本。
4. 严格校验版本、profile、草稿状态和 `formula_1` 的 target/db_id 组合。
5. 严格校验 Schema policy 和 `bird-prompt-isolation-v2` 提示词契约。
6. 工具白名单必须恰好是四个允许工具；必需的业务工具禁用项必须齐全且不得与白名单冲突。
7. 拒绝关闭只读、允许多语句、关闭危险语句防护、自动追加 LIMIT、gold SQL 或 deferred tool search。
8. 至少保留 3 条待核实项，并要求 JOIN、LIMIT、EXPLAIN 的待验证标记完整。

加载器不会连接数据库，也不会读取密码或环境变量。

### 4. 未修改内容

- 未修改 `SystemPrompt`、`DodoAgent`、`AgentController`。
- 未修改 `application.yml`、主 DataSource 或业务 `SqlSafetyGuard`。
- 未修改 `SchemaProvider`、`SchemaCatalogService`、`MschemaCacheService`。
- 未修改 `EvaluationTargetRegistry`、`EvaluationSchemaService`、Runner 或正式评测脚本。
- 未注册配置 Bean，未把配置接入运行时。
- 未创建第二个 `db_id` 或 20 题子集。

## 新增测试

文件：`src/test/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigTest.java`

共 13 个测试：

| 测试 | 锁定的行为 |
|---|---|
| `loadsRepositoryConfig` | 真实仓库 YAML 可加载，版本、目标、提示词、工具、SQL 和 evidence 值符合预期 |
| `rejectsUnknownTopLevelKey` | 顶层未知字段失败 |
| `rejectsUnknownNestedKey` | 嵌套未知字段失败 |
| `rejectsMismatchedTarget` | `target_id` 与 `db_id` 不一致时失败 |
| `rejectsBusinessPromptFlags` | 业务 glossary 混入时失败 |
| `rejectsWrongPromptContract` | 旧版或错误提示词契约失败 |
| `rejectsBusinessToolInAllowedSet` | 业务工具进入白名单时失败 |
| `rejectsDeferredToolSearch` | 启用延迟工具搜索时失败 |
| `rejectsUnsafeSqlPolicy` | 关闭只读或自动追加 LIMIT 时失败 |
| `rejectsGoldSqlAccess` | 允许 gold SQL 时失败 |
| `rejectsCredentials` | 写入凭据类文本时失败 |
| `rejectsMissingPendingVerification` | 待核实项被清空时失败 |
| `rejectsIncompleteJoinDeclaration` | JOIN 声明不完整时失败 |

这些测试只证明配置文本和加载逻辑，不证明配置已经驱动真实模型、工具或数据库执行。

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
mvn '-Dtest=BenchmarkBirdConfigTest' test
```

结果：

```text
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 全量测试

结果：

```text
Tests run: 198, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

相比 Step 6.3b 的 185 个测试，本步新增 13 个测试。11 个跳过项均为环境门控集成测试，不计为通过：

- `Formula1SchemaParityJdbcSmokeTest`：1
- `Formula1TargetSamplesJdbcSmokeTest`：1
- `Formula1PipelineSmokeTest`：3
- `EvaluationTargetJdbcSmokeTest`：2
- `TraceMigrationIntegrationTest`：2
- `TraceWriteHealthProbeIntegrationTest`：2

日志中的图表 MCP 405/连接警告来自既有 `ChartMcpToolProviderTest` 噪声，最终测试计数为 0 failures、0 errors。

## 证据

测试执行时 `HEAD=2ae22a5`，工作区无未提交改动。

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-7.1-focused.log` | 3,701 bytes | `BD369E5271B740B01926E8A7F6AD95B65B207775711D189C331BA93DBF84242D` |
| 全量测试日志 | `target/step-7.1-full.log` | 59,510 bytes | `56FB6CBCE9E71165CEE87F2A07CF0C0189EB85A6A89498D4FB1CB127AB6C43B1` |
| benchmark 配置 | `eval/config/benchmark-bird.yaml` | 1,591 bytes | `748878993C51C490982F40D692A51D01326DDD08A820853922B7CCA9399AFAB6` |
| 配置模型 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java` | 2,725 bytes | `2AA28E7D40FBF7CCE3F2EB7BF40874103F1AA388F3A8A69A35FA47B27CEA1DF9` |
| 严格加载器 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java` | 11,365 bytes | `E8707D6EAD0AA605A792DFF49E23DD133398511CF0E79C172D28DBA93ABC976E` |
| 配置测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigTest.java` | 8,340 bytes | `70CCCD848EDBEDC95D37F65F541ACD40236DFA7297AE0E8CD67EFF35627ACB65` |

`target/` 已 Git 忽略，上述日志不进入提交。

静态检查：

```text
git diff --check          PASS（exit 0）
git diff --cached --check PASS（exit 0）
```

## 未完成与风险

- 本步只产生配置声明和加载测试，配置尚未被 Agent、Runner、Prompt 流水线或工具工厂读取。
- 工具名只做了白名单声明，没有证明四个工具已按该配置组装，也没有证明业务工具在运行时不可达。
- 当前仅覆盖 `formula_1`；至少两个 `db_id`、20 题工程子集、Schema/工具映射和预检查报告仍属于 Step 8。
- `max_joins=3` 是待验证的工程初始值，真实 BIRD 题目可能需要更多 JOIN。
- EXPLAIN 当前声明为业务拦截策略，是否会误拦真实 BIRD 查询仍待 Step 8 实测。
- 最终 SQL 不自动追加 LIMIT 目前只是声明，必须由 S3 独立执行验证器落实。
- 字符预算不是精确 token 预算，尚未按实际模型 tokenizer 复核。
- 本步未连接真实 BIRD 数据库、未调用 LLM、未运行 SQL，也没有任何公开评测成绩。

## 验收状态

`ACCEPTED_2026-11-28`

用户已明确回复「验收通过 Step 7.1」。本验收只覆盖独立配置、严格加载器、13 个无数据库测试和记录完整性，不表示配置已接入运行时、BIRD Agent/Runner 已接通、真实数据库已评测、第二个 `db_id` 或 20 题已完成，也不表示 Step 7 或 Step 8 全部完成。
