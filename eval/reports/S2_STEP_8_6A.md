# S2 Step 8.6a：BIRD 评测产物导出器（无数据库）

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 审批：用户明确回复「批准执行 Step 8.6a」
- 验收：用户明确回复「验收通过 Step 8.6a」
- 目标：新增可复用的评测产物导出器，确定性生成单库 Schema 快照、四工具 Schema 和 20 题目标映射
- 边界：不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不修改业务入口或主 DataSource
- 记录说明：上一段执行中断后，交接文件未在批准时落盘方案正文；本报告按用户的「批准执行 Step 8.6a」消息和实际实现边界记录，未扩展至 Step 8.6b

## 结论摘要

- 新增 `BirdEvaluationArtifactExporter`，提供三类产物的构造和安全写出能力：
  - `<db_id>.snapshot.json`：Schema 快照。
  - `bird-four-tools.schema.json`：四个 BIRD 工具的输入 Schema。
  - `subset-20.target-map.json`：正式 20 题的目标映射。
- 三个产物均使用稳定排序和 LF 换行，返回产物字节的 SHA-256；同一输入重复导出应得到相同字节。
- Schema 产物不直接序列化 `EvaluationSchemaSnapshot.context()`，避免 JDBC URL、账号、密码文件路径和端口进入导出物。
- 工具 Schema 直接读取真实 `BirdEvaluationToolset` 的四个 `ToolDefinition`，并拒绝顶层身份类参数名（`userId`、`targetId`、`dbId`、密码、JDBC URL）。
- 20 题映射只包含题号、`db_id`、`target_id`、难度和 evidence 是否存在；不写入题目正文、evidence 正文或参考 SQL。
- 专项测试 `3/3` 通过；清除 `BIRD_EVAL_*` 后全量测试 `235` 个、`0` failures、`0` errors、`16` skipped。
- 本步没有生成真实双库 Schema 文件，也没有完成 20 题预检查；这两项属于后续 Step 8.6b。
- `formal_acceptance` 仍为 `false`。Step 8.6a 已由用户单独验收，但这只覆盖无数据库导出器与单测，不是 S2 完成或正式 BIRD 评分。

## 为什么需要本步

Step 8.6 需要同时交付双库 Schema、工具 Schema、20 题映射和预检查报告。如果直接把这些逻辑混进真实连接流程，失败时很难区分是导出格式、数据映射还是数据库连接问题。

因此本步先完成不连库的导出器：

1. 锁定三类产物的字段和确定性序列化规则。
2. 用真实四工具定义验证工具 Schema 形状。
3. 用正式 20 题的数量和两个 `db_id` 约束验证目标映射。
4. 用无数据库测试证明不会把连接细节、题目正文、evidence 正文或参考 SQL 写进导出物。

真实目标快照采集、官方 Schema 对齐和逐题预检查留给 Step 8.6b，避免把“导出器测试通过”误称为“双库接入验收通过”。

## 实际改动

### Schema 快照导出

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporter.java`

- 接收一个已校验的 `EvaluationSchemaSnapshot` 和引擎版本文本。
- 再次核对 `snapshot.schemaHash()` 与当前 Schema 内容一致，避免缓存对象与内容脱节。
- 只复制以下稳定字段：
  - `artifact_schema_version`
  - `target_id`、`db_id`、`catalog_id`、`data_revision`
  - `engine_version`
  - `artifact_policy`
  - `schema_hash`
  - 表数、列数、外键数、带样例字段数和样例值数
  - 排序后的表、列、类型、主键、可空性、注释、样例和外键
- 不复制注册表连接配置、JdbcUrl、账号、密码文件路径或本机端口。

### 工具 Schema 导出

- 从 `List<? extends ToolCallback>` 读取 `ToolDefinition`。
- 严格要求恰好四个工具，且工具名集合等于 `BirdEvaluationToolset.TOOL_NAMES`。
- 按工具名排序，输出名称、描述和解析后的输入 JSON Schema。
- 拒绝顶层输入属性中出现身份、密码或 JDBC URL 类参数名。
- 测试使用真实四工具集构造导出，未打开数据库连接。

### 20 题目标映射导出

- 输入正式子集的路径、字节数、SHA-256 和 20 行目标映射。
- 严格要求 20 行、题号唯一、恰好覆盖两个 `db_id`，且 `target_id` 以 `/db_id` 结尾。
- 输出按输入顺序保留的 `ordinal`、`question_id`、`db_id`、`target_id`、`difficulty`、`evidence_present`。
- 不输出 `question`、`evidence`、`SQL` 或其它参考材料。

### 确定性写出

- JSON 使用稳定字段顺序、两空格缩进和 LF 换行。
- `ExportedArtifact` 对字节做防御性复制，并在构造时验证 SHA-256。
- `write` 只写入明确目标路径，测试验证写出的字节与导出字节完全一致。

## 测试与验证

测试环境：

```text
JDK 21.0.7
Apache Maven 3.8.8
```

专项测试：

```text
mvn "-Dtest=BirdEvaluationArtifactExporterTest" test
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
```

专项测试覆盖：

- Schema 产物在表输入顺序反转时仍字节一致，且不包含连接细节、账号、端口或另一库的表。
- 工具 Schema 在工具回调顺序反转时仍字节一致，使用真实四工具定义，不打开数据源，不暴露身份参数。
- 20 题映射为 20 行、两个 `db_id` 各 10 行，字段白名单正确，不包含题目、evidence 或 SQL；写出字节与导出字节一致。
- 19 行映射被拒绝。

全量测试在无 `BIRD_EVAL_*` 环境变量下执行：

```text
mvn test
BUILD SUCCESS
```

实际 Surefire 汇总为：

```text
Tests run: 235, Failures: 0, Errors: 0, Skipped: 16
```

16 个跳过项均为环境门控的真实模型、MySQL/JDBC、Schema 对齐或 trace 集成测试；跳过项不计为通过。全量日志中仍有既有 Chart MCP 连接告警和 Mockito 动态 Agent 警告，但没有构建失败或测试失败，本步未修改相关代码。

## 静态与边界检查

- `git diff --check`：PASS；只有既有文件的 LF/CRLF 规范化警告。
- 新源码和新测试无尾随空白、无 Tab、无超过 100 字符的行。
- 新增源码/测试未发现真实凭据、私钥、`BIRD_EVAL_*` 配置值或服务器地址。
- 扫描命中的 `jdbc:mysql`、`bird_ro`、`13307` 仅出现在测试的否定断言中，用于证明导出物不含这些值。
- 本步没有创建或修改任何真实数据库容器、卷、网络、端口或账号，也没有读取只读密码文件。

## 证据指纹

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporter.java` | 17,499 | `31F3A583F5098917FF626D726E294A8548E6E864178CEDA6014657C4AFF06B30` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporterTest.java` | 12,958 | `475863D2CFE5572D0C464543F872BE366F3FC56B2E4248D6F62B20AD222A8908` |
| `eval/datasets/bird/subset-20.jsonl` | 13,979 | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |
| `eval/datasets/bird/manifest.json` | 17,192 | `0C4075EF7484E3BF7E8DB1AA5A937699A3F24F9FA9C43630F1D38A0570DB9E8F` |
| `eval/config/benchmark-bird.yaml` | 1,789 | `F42A851B9E58A4F3FE6B72451CC0FA4F1071433CD78CA7015E6161325E300E1F` |
| `target/s2-step-8.6a-focused-test.log` | 3,174 | `95E7C4CF44CD0786B8252516AA3FEB3A76A6807B75ACD4E9B929BD29F0BF28EF` |
| `target/s2-step-8.6a-full-test.log` | 61,295 | `E3AB77705C66B9A3A306E6BA110B36A26568BD7701907FEDAE1490CB4EA3A93F` |

## 未覆盖与限制

- 没有连接 formula_1 或 student_club，没有生成真实 `<db_id>.snapshot.json`。
- 没有核对真实 MySQL 引擎版本、information_schema 表列、外键、官方描述或受控样例。
- 单测中的 Schema 是合成形状，只验证导出机制、安全边界和确定性，不代表官方 Schema 正确性。
- 20 题单测使用固定题号构造映射，只验证 20 行、两个库和字段白名单；正式子集逐题映射与预检查尚未执行。
- 没有生成 `eval/datasets/bird/exports/` 或正式预检查报告；这些属于 Step 8.6b。
- 没有执行参考 SQL，没有运行 BIRD 评分，没有形成 EX 结果。

## 验收状态

`ACCEPTED_2026-11-28`

用户已明确回复「验收通过 Step 8.6a」。该验收覆盖导出器实现、无数据库专项测试、全量回归、报告和交接记录；不覆盖真实双库导出、官方 Schema 对齐、20 题预检查或正式 BIRD 评分，也不表示 Step 8.6b 已获批准。不得自动进入 Step 8.6b。
