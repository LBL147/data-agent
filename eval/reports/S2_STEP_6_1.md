# S2 Step 6.1：BIRD 提示词与业务 Schema 泄漏静态审计

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 6.1」
- 边界：不修改生产代码、不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不接入 Runner/Prompt

## 目标

在接入 BIRD Runner/Prompt 之前，先回答两个问题：

1. 当前 DodoAgent 的业务提示词、Schema 字典、术语表、时间工具和管理表，是否可能在复用后进入 BIRD 提示词？
2. 当前评测 `BirdSchemaProvider` 是否只暴露绑定目标的 13 张表，遇到管理表或未知表时是否拒绝，而不是回退到业务 Schema？

本步只做静态审计和无数据库契约测试，不实施生产隔离改造。

## 实际改动

新增测试：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdPromptIsolationContractTest.java`

新增报告：

- `eval/reports/S2_STEP_6_1.md`

更新交接：

- `docs/evaluation/S2_HANDOFF.md`

未修改 `SystemPrompt`、`DodoAgent`、`SchemaCatalogService`、`SchemaProvider` 业务实现、`application.yml`、主 DataSource、业务入口、Runner、Prompt 或 Docker 资源。

## 静态审计矩阵

| 泄漏面 | 当前证据 | 结论与风险 |
|---|---|---|
| 系统提示词 | `SystemPrompt` 包含业务 Agent 身份、Skills 规则和 `currentTime` 相对时间规则；没有发现 Sakila 表名 | 不是 BIRD 专用提示词；直接复用会把业务时间口径和无关工具规则带入 BIRD |
| YAML Schema 字典 | `SchemaCatalogService` 固定加载 `schema/dodo_agentx.yml`；`application.yml` 当前为 `data-agent.schema.provider: yml` | 业务入口会加载 Sakila 表、业务字段和术语；BIRD 路径不得使用该 Provider |
| 业务术语 | `dodo_agentx.yml` 的 `glossary` 含 `rental`、`film`、`customer`、Sakila 时间锚点等；`LookupGlossaryTool` 从该列表构建 | 直接复用 DodoAgent 会把 Sakila 术语和 SQL 片段暴露给 BIRD 模型 |
| 业务 MSchema | `MschemaProvider` 绑定业务缓存；`MschemaCacheService` 使用固定 key `data-agent:mschema:schema` | `MschemaCacheService` 是无条件 `@Service`，带 `@PostConstruct` 刷新；`provider=yml` 只影响 `MschemaProvider` 的条件注册，不能阻止缓存服务在启动时自省和采集样例 |
| 业务样例采集 | `MschemaIntrospector.collectExamplesAsync` 使用 `SELECT DISTINCT ... FROM ... WHERE col IS NOT NULL LIMIT ...`，没有行级数据范围条件 | 这是未修复的越权样例风险；即使当前 `provider=yml`，缓存刷新仍可能执行样例 SQL，不能宣称业务样例安全 |
| 工具面 | `DodoAgent` 常驻 `currentTime`、文件、搜索等工具；延迟工具含 `lookupGlossary`、`listTables`、`describeTables` 及业务入口工具 | BIRD 必须单独装配工具集，不能直接复用业务 Agent 的完整工具面 |
| 管理表 | `sql/init.sql` 含 `agentx_conversation`、`agentx_file`、`agentx_trace`、`agentx_session`、`agentx_skill`、`agentx_memory`、`agentx_pause_state`、`sys_user`、`sys_role`、`sys_dept`、`user_profile` 等 | 这些表不属于 `formula_1` 目标；目标 Provider 必须拒绝未知/管理表，不能回退到业务库 |

### 审计更正

首次整理审计矩阵时，把 `MschemaCacheService` 误写成“`provider=yml` 时未启用”。复核类注解后确认：它是无条件 `@Service`，`@PostConstruct` 会调用 `refresh()`，而 `@ConditionalOnProperty` 只加在 `MschemaProvider` 上。因此 `provider=yml` 不会关闭缓存服务的启动自省，样例风险路径仍然活跃。该更正不改变 Step 6.1 的测试结果，但提高了后续样例治理的优先级。

### 代码锚点

- `src/main/resources/application.yml`：业务 Schema Provider 仍为 `yml`
- `src/main/resources/schema/dodo_agentx.yml`：Sakila 表、术语和相对时间口径
- `src/main/java/com/pangruixin/llm/mentor/agentx/prompt/SystemPrompt.java`：`currentTime` 规则和业务 Agent 规则
- `src/main/java/com/pangruixin/llm/mentor/agentx/tools/LookupGlossaryTool.java`：从 YAML glossary 构建工具描述
- `src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java`：无数据范围条件的样例 SQL
- `src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaCacheService.java`：固定 Redis key
- `sql/init.sql`：认证、会话、Skills、trace、系统用户和 `user_profile` 等管理表

## 隔离契约测试

测试使用 `EvaluationSchemaTestFixtures.formula1Context()` 构造内存中的合成 13 表快照，不读取真实数据库，也不使用真实业务 YAML。

验证内容：

1. `listTables()` 只出现 `formula_1` 的 13 张注册表：`circuits`、`constructorResults`、`constructorStandings`、`constructors`、`driverStandings`、`drivers`、`lapTimes`、`pitStops`、`qualifying`、`races`、`results`、`seasons`、`status`。
2. 输出不出现 `agentx_`、`sys_`、`user_profile` 等管理表。
3. 输出不出现 `sakila`、`film`、`rental`、`payment`、`staff`、`store` 等业务词根。
4. `describeTables()` 对目标表输出合成字段、描述和样例；不输出物理表名。
5. 单独查询 `agentx_session`、`agentx_trace`、`sys_user`、`user_profile` 和未知表时，只返回未找到提示，不返回目标字段、样例或管理表字段块。
6. 目标表与管理表混合请求时，只渲染目标表内容，并把管理表列入缺失提示。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

执行前只读检查：

```text
BIRD_EVAL_ENV_ABSENT
LOCAL_13307_LISTENING=False
```

### 首次聚焦测试

首次运行 `BirdPromptIsolationContractTest` 为：

```text
Tests run: 4, Failures: 2, Errors: 0, Skipped: 0
BUILD FAILURE
```

失败均是测试自身断言过严，不是生产行为变化：

- `listTables` 的表清单会附带合成表注释，测试却按无注释的整行精确匹配。
- 混合请求的缺失表提示会在表名后追加「（已跳过…）」，测试误把该提示当成管理表字段块。

生产代码未修改。首次失败日志已单独保留，之后只修正测试断言并重跑。

### 修正后聚焦测试

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 无数据库全量测试

```text
Tests run: 171, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

11 个跳过项：

- `Formula1SchemaParityJdbcSmokeTest`：1 个
- `Formula1TargetSamplesJdbcSmokeTest`：1 个
- `Formula1PipelineSmokeTest`：3 个
- `EvaluationTargetJdbcSmokeTest`：2 个
- `TraceMigrationIntegrationTest`：2 个
- `TraceWriteHealthProbeIntegrationTest`：2 个

跳过项没有计为通过。全量测试进程未注入 `BIRD_EVAL_*`，本机 13307 未监听。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 首次失败日志 | `target/step-6.1-focused-first-failure.log` | 6,048 bytes | `CE78ADD90E0B8327383EBEF8FF615DAC33BCF9BE696EC91D9ECE1DFD1DF3B4C6` |
| 修正后聚焦日志 | `target/step-6.1-focused.log` | 2,827 bytes | `05192ABFB2C409CE8F302FCBAD79A02C6F9D4D367A6C63FD758F4DC04C458F9C` |
| 无数据库全量日志 | `target/step-6.1-full.log` | 57,989 bytes | `A190FA608F058C1C4725CEC1DCFEF5A37B05C10A083140C0C60443AB8A2EF496` |
| 隔离契约测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdPromptIsolationContractTest.java` | 8,093 bytes | `F70AECD2ACD3D096FC5D73906FB00F5C60C8D0E5944F9311A6C3DBA4E7DF569D` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对未来 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 本步测试只证明评测 `BirdSchemaProvider` 对合成快照的隔离契约，不证明 DodoAgent 已接入 BIRD。
- `SystemPrompt` 的业务规则、`currentTime`、工具面和 YAML Sakila glossary 尚未改造。
- 业务 `MschemaIntrospector` 的样例 SQL 没有数据范围条件，且固定缓存 key 全用户共享；`MschemaCacheService` 是无条件 Spring 服务，`provider=yml` 不能阻止其 `@PostConstruct` 刷新，因此风险路径在启动时仍可能执行。
- 未连接真实数据库、未建 SSH 隧道、未操作 Docker、未调用 LLM、未读取 gold/参考 SQL。
- 未连接第二个 `db_id`、未接入 Runner/Prompt、未选择或执行正式 20 题。
- 测试通过和静态审计结果是验收输入，最终验收依据为用户明确确认。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 6.1」。

本次验收仅覆盖 Step 6.1 的静态审计、合成 Schema 隔离契约、测试结果和风险记录；不表示 DodoAgent 已接入 BIRD，也不表示业务 MSchema 样例风险已修复。下一步为展示 Step 6.2 方案并等待批准。
