# S2 Step 6.3a：独立 BIRD 提示词组装器与泄漏契约

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`EXECUTED_PENDING_HUMAN`
- 执行依据：用户明确回复「批准 Step 6.3a」
- 边界：不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL、不接入 Runner/Prompt、不修改业务入口

## 目标

新增一个只依赖评测 Schema 快照和题面输入的 BIRD 提示词组装器，避免业务 `SystemPrompt` 中的豆豆身份、Skills、`currentTime`、Sakila glossary、管理表和业务工具声明进入公开评测提示词。

本步只做提示词组装和隔离契约，不把提示词接入 `DodoAgent`、Runner 或模型。实际 `benchmark-bird` 配置与 Agent 装配属于 Step 7。

## 实际改动

### 1. 不可变提示词产物

新增：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPrompt.java`

记录字段：

- `targetId`
- `dbId`
- `schemaHash`
- `contractVersion`
- `text`

所有字段必须非空白；提示词文本保留目标、Schema 版本和契约版本，便于后续运行证据定位。

### 2. 独立提示词组装器

新增：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java`

行为：

1. 构造时接收一个 `EvaluationSchemaSnapshot`。
2. 从目标注册表取 canonical 表名并排序，保证相同快照输出稳定。
3. 通过现有 `BirdSchemaProvider.describeTables(...)` 渲染 Schema，继续复用 Step 5 的目标表裁剪边界。
4. `build(question)` 生成无 evidence 版本；`build(question, evidence)` 仅在 evidence 非空白时加入官方 evidence 段。
5. 空白问题直接拒绝。
6. 固定契约版本为 `bird-prompt-isolation-v1`。

提示词只包含：

- BIRD Mini-Dev Text-to-SQL 身份
- `target_id`、`db_id`、`schema_hash`、`prompt_contract`
- 当前目标 Schema
- 可选的官方 evidence
- 问题
- 仅使用目标 Schema、不请求标准答案/参考 SQL、不假设额外工具或业务时间等约束

### 3. 未修改内容

- 未修改 `SystemPrompt`、`DodoAgent`、`SchemaCatalogService`、`MschemaCacheService`、`application.yml` 或主 DataSource。
- 未创建 `eval/config/benchmark-bird.yaml`。
- 未注册 Spring Bean，未接 Runner，未调用模型。

## 实际提示词预览

使用 JDK 21、合成 `formula_1` 快照和临时 `target/` 预览程序生成，不连接数据库。预览中的 13 张表只有表名，没有真实字段内容，因此只用于核对结构和泄漏边界。

```text
你是 BIRD Mini-Dev 的 Text-to-SQL 助手。
只处理当前公开评测目标。

【Target】
target_id: bird-mini-dev/formula_1
db_id: formula_1
schema_hash: b8f37942a0cc697a74482aad52c72002d96affb9536b039c75aeb0b2f81c2f81
prompt_contract: bird-prompt-isolation-v1

【Schema】
【DB_ID】 formula_1
【Schema】

# circuits
[]
...
```

预览实测：

- 943 bytes
- 713 characters
- 13 个 `# table` 块
- 禁用词扫描全部为 `False`

## 实际验证

环境：

```text
BIRD_EVAL_ENV_ABSENT=True
LOCAL_13307_LISTENING=False
JDK 21.0.7
Maven 3.8.8
```

### 聚焦测试

命令：

```powershell
mvn '-Dtest=BirdPromptIsolationTest,BirdPromptIsolationContractTest' test
```

结果：

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

其中：

- `BirdPromptIsolationTest`：5 个新增测试通过。
- `BirdPromptIsolationContractTest`：4 个既有 Provider 隔离测试通过。

新增测试覆盖：

1. 提示词绑定正确 `target_id`、`db_id`、Schema hash、契约版本和 13 张 formula_1 表。
2. 相同快照与输入重复生成完全一致。
3. 不出现 Sakila 词根、管理表、`currentTime`、Skills、`tool_search`、Tavily、文件/Grep/图表工具或豆豆身份。
4. 不出现 `gold`、`reference_sql`、`answer_sql` 标记。
5. evidence 为空时省略段落；问题为 null 或空白时拒绝。
6. formula_1 与 student_club 合成快照不串用表或 Schema hash。
7. 提示词包含现有 `BirdSchemaProvider` 的目标 Schema 文本，不含 `dodo_agentx` 或测试诊断用 `p_circuits` 名称。

### 全量测试

```text
Tests run: 179, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

相比 Step 6.2 的 174 个测试，本步新增 5 个测试。11 个跳过项：

- `Formula1SchemaParityJdbcSmokeTest`：1
- `Formula1TargetSamplesJdbcSmokeTest`：1
- `Formula1PipelineSmokeTest`：3
- `EvaluationTargetJdbcSmokeTest`：2
- `TraceMigrationIntegrationTest`：2
- `TraceWriteHealthProbeIntegrationTest`：2

跳过项未计为通过。日志中的图表 MCP 连接警告是既有测试噪声，不是本步失败。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-6.3a-focused.log` | 3,955 bytes | `84C60FF2B5AD37DB46687C0D1DCD213D27DB904A1DED11D18ABEFD39860567E5` |
| 全量测试日志 | `target/step-6.3a-full.log` | 59,024 bytes | `1F7D2013FCFED84F454F9F7EA807D8EC5F673B04D5054B896D18190B46760BEC` |
| 合成提示词预览 | `target/step-6.3a-prompt-preview.txt` | 943 bytes | `DE09AA1C7C5E12C40D07E4E1D4D66287B8062A0C0C3C14A803ACF46991B6CF77` |
| 预览运行日志 | `target/step-6.3a-prompt-preview-run.log` | 103 bytes | `5E4BBF4FF46B08940B09EDBD6B249DC2A7907B54D0F7B509BEE481CB4108D232` |
| 提示词产物 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPrompt.java` | 837 bytes | `DC88ED2180B7CDC5F2B8F25E6F0C7C2ACEC3B94D8CE5032546D5036CCCA0B69B` |
| 提示词组装器 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java` | 3,450 bytes | `D0119C0DE1942CAF4FEFB5E793027CD1F44F64927E513BAB08451C27F77E6ED7` |
| 隔离测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java` | 10,037 bytes | `994B80BF2EF2E700392426E390F91F10E3D530634CA84428FE7BCC8D0C3BAE5A` |

`target/` 已 Git 忽略，上述日志和预览不进入提交。

`git diff --check`：通过（exit 0）；只有 Git 的 LF/CRLF 提示，没有行尾空白错误。

## 未完成与风险

- 未接入 `DodoAgent`、Spring AI、Runner 或模型；提示词尚未真实发送给 LLM。
- 未创建 `benchmark-bird.yaml`，未声明最终工具面、LIMIT/JOIN/EXPLAIN 差异或最终 SQL 提交格式。
- 测试只证明字符串隔离和确定性，不证明模型会遵守提示词。
- question 和 evidence 如果包含提示注入文本，本步没有额外清洗；该风险需在 Runner/Prompt 安全设计中处理。
- 真实官方 Schema 更长，本步没有提示词长度/token 预算控制。
- 未实现行级授权、gold 访问隔离或第二个 `db_id` 接入。

## 验收状态

`EXECUTED_PENDING_HUMAN`

本步已按批准范围完成代码和测试，但尚未获得用户验收。下一步等待用户明确回复「验收通过 Step 6.3a」；在此之前不把本步写入 `confirmed_steps`，不进入 Step 7。
