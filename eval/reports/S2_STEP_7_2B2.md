# S2 Step 7.2b2：真实模型单题冒烟（不连数据库）

## 状态

`ACCEPTED_2026-11-28`

执行日期：2026-11-28（Asia/Shanghai）

本步只验证：

- 真实 DeepSeek 模型端点可用；
- 真实请求携带隔离 BIRD 提示词和四个 BIRD 工具；
- 模型能调用当前快照允许的工具并返回最终回答；
- 运行时能收口完成事件、token 统计和回答；
- 整个冒烟过程不连接 MySQL、不建立 SSH 隧道、不操作 Docker。

本步不证明：

- 官方真实 Schema 上的 NL2SQL 语义质量；
- 执行准确率 EX；
- 20 题工程子集或第二个 `db_id` 已完成；
- Runner、SSE、trace、预算、并发和正式评分链路已接通。

## 范围与边界

新增测试：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentRealModelSmokeTest.java`

未修改生产代码：

- `DodoAgent`
- `AgentController`
- 主 DataSource
- `application.yml`
- Runner
- 业务工具、SchemaCatalogService、EvaluationTargetRegistry

未执行：

- JDBC/MySQL 查询
- SSH 隧道
- Docker 启动、停止或拉取
- 管理库 `13306` 访问
- BIRD 目标库 `13307` 访问
- gold SQL、参考 SQL 或人工审核材料读取
- 正式 EX 评分

## 测试输入

- 模型提供方：DeepSeek
- 模型 ID：`deepseek-chat`
- 模型端点 host：`api.deepseek.com`
- 温度：`0.0`
- 单次最大输出：`1024` tokens
- Agent 最大轮次：`4`
- HTTP 响应超时：`90s`
- 流式收集超时：`120s`
- 问题：`List the circuit identifiers in the current BIRD target.`
- evidence：无

Schema 输入为 13 表 `formula_1` 形状的合成快照，复用 Step 7.2b1 的测试夹具。它不是官方真实 Schema 快照，只用于验证“提示词 → 模型 → 工具 → 收口”的链路。

实测：

- `schema_hash=92d894e9bacfe7831c17e438ed974fe3f7ed05be04f962e404d3bdaae96b7ae1`
- `prompt_sha256=5B9552A831355D8DA1FB91A69F818145B71B3C2254213D38F323475D74511C4F`
- `prompt_code_points=1599`

## 凭据处理

- 执行进程只在内存中从现有本地安全模型配置读取 Key，并通过子进程环境变量注入测试。
- 测试代码只读取 `BIRD_EVAL_LLM_API_KEY`、`BIRD_EVAL_LLM_BASE_URL`、`BIRD_EVAL_LLM_MODEL`。
- Key 未写入源码、报告、日志或交接记录。
- 执行后对三个日志做了 `sk-*`、`Bearer *`、`api-key:*`、`authorization:*` 模式扫描，未发现命中。

## 无数据库保证

测试使用真实的 `EvaluationDataSourceManager`，但连接池 opener 固定 fail-fast：

```text
DB_DISABLED
```

opener 只递增诊断计数并立即抛错，不创建 `HikariDataSource`，不调用 JDBC。`ExplainPrecheckService` 和 `ReadOnlyQueryRunner` 使用 Mockito 测试替身，测试结束后断言无交互。

实测：

- `databaseOpenAttempts=0`
- `databaseConnectionsCreated=0`
- `explainCalls=0`
- `runnerCalls=0`

## 实际模型调用

Agent 工具面：

```text
describeTables
validateSql
executeSql
listTables
```

模型实际工具调用：

```text
describeTables({"tableNames": ["circuits"]})
```

事件收口：

- 完成事件数量：1
- 错误事件数量：0
- 耗时：3051 ms
- Prompt tokens：2510
- Completion tokens：55
- 回答字符数：52
- 回答 SHA-256：`6FDCF4B684208A997F679DF6626B04929807022C1AA59D71085E9B718C18CD78`

模型最终回答：

```sql
SELECT circuitId FROM circuits;
```

该回答只说明模型在当前合成快照下给出了合理 SQL，不能作为官方 BIRD 正确答案或 EX 通过证据。

## 测试结果

聚焦真实模型冒烟：

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

不带模型凭据的全量测试：

```text
Tests run: 216, Failures: 0, Errors: 0, Skipped: 12
BUILD SUCCESS
```

真实模型测试在无凭据全量测试中按环境门控跳过。12 个 skipped 不计为通过，其中：

- 新增真实模型测试 1
- 既有 JDBC/环境门控测试 11

首次执行曾因工具集合顺序不同而触发测试断言失败；工具内容本身正确。已将断言从列表顺序比较改为集合比较，然后重新执行。没有放宽“恰好四个工具”、提示词隔离、无 DataSource/session/deferred tools 或无数据库边界。

## 证据文件

| 文件 | 大小 | SHA-256 |
|---|---:|---|
| `target/step-7.2b2-precheck.log` | 2,844 | `F9BDAC2C5CA38DF0D68F7A86C7043DF1B29526D91E9D6E25353D0BFD83378435` |
| `target/step-7.2b2-real-model.log` | 4,805 | `E9882A6DE77979C973C560EBDF8BB1BEEB677E961D4D97712DDB40792FC4A003` |
| `target/step-7.2b2-full.log` | 60,525 | `25842770028FB091BA04C403037DAEF272948EB9BD285DD7CA721E3F91C4BC7E` |
| 新增测试源码 | 13,313 | `1DF68F014DEF17D71B98A65528D56500FC13223BC9A6E7873C3CAB4821D6D8CD` |

## 未证明与风险

- 合成 Schema 只有每表一个字段，不是官方 13 表/94 列快照；不能据此评价真实 Schema 的 NL2SQL 能力。
- 只跑了一个题面，不是 20 题工程子集。
- 仍只有 `formula_1`，第二个 `db_id` 尚未接入。
- 模型输出具有随机性；温度 0 也不能保证未来完全相同。
- 本次没有真实数据库执行、EX、执行计划、比较器或审核流程证据。
- 没有接入正式 Runner、trace 管理库、预算、并发、断点续跑和评分。
- 模型调用产生了一次真实网络请求和费用；没有扩成批跑。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确确认验收，并要求总结 Step 7 准备提交 Git。本次验收只覆盖真实模型单题冒烟、四工具调用、完成事件收口、凭据不落盘、数据库 opener `0` 次打开和无凭据全量测试；不表示官方真实 Schema 的语义质量、EX、Runner、第二个 `db_id` 或 20 题已完成。

## 下一步

Step 7 各子步已验收。下一步进入 Step 8 前，仍需单独展示至少两个 `db_id`、20 题工程子集、真实 Schema 导出和预检查方案并等待批准。
