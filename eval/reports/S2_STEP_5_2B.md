# S2 Step 5.2b：官方 Schema 解析与严格描述合并

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 5.2b」
- 边界：只实现并测试官方 Schema 解析器和描述合并层；不连接数据库、不建立 SSH 隧道、不操作 Docker、不修改业务入口或 Prompt

## 目标

把 Step 5.2a 锁定的 `db_id → DDL 风格文本` 安全转换为结构化描述，并在不改变物理类型、可空性、主键、外键和样例策略的前提下，把字段描述合并到 `Mschema`。

本步没有把解析器或合并层接入 `EvaluationSchemaService`、评测 Runner、`DodoAgent` 或 `AgentController`；接入留给后续小步。

## 实际改动

新增生产代码：

- `BirdSchemaDescription.java`：单个 `db_id` 的不可变描述模型，包含表、字段、官方类型、字段描述、原始示例表达式、主键和外键。
- `BirdSchemaDescriptionParser.java`：严格解析锁定 JSON 和固定的 `CREATE TABLE` 子集。
- `EvaluationSchemaDescriptionOverlay.java`：校验目标、表、字段和主外键集合后，合并字段描述。

新增测试：

- `BirdSchemaDescriptionParserTest.java`：7 个
- `EvaluationSchemaDescriptionOverlayTest.java`：5 个

共新增 12 个测试。

未修改：

- `SchemaProvider` 接口
- `EvaluationSchemaService`
- `EvaluationSchemaSnapshot`
- `BirdSchemaProvider`
- `DodoAgent`
- `AgentController`
- `application.yml`
- 业务默认 DataSource

## 解析规则

- JSON 使用严格重复键检测；只选择调用方指定的 `db_id`。
- 仅支持官方文件当前使用的 `CREATE TABLE`、字段、`PRIMARY KEY` 和 `FOREIGN KEY` 子集，不接受任意 SQL。
- 拒绝未知 `db_id`、重复表、重复字段、重复主键、重复外键、缺少主键、畸形示例和未支持语句。
- 每个字段必须能分成“描述 + 可选原始示例表达式”；示例表达式只检查外框格式，不解释内部值。
- 表名、字段名和主键/外键引用必须使用安全标识符并指向同库已定义结构。

## 合并规则

- 物理 `Mschema` 的 `type`、`nullable`、`primaryKey` 和 `foreignKeys` 保持权威，官方类型只保留为后续核对信息。
- 表和字段集合、主键集合、每张表的外键集合必须完全一致；任一缺失或多余整体失败。
- 物理字段描述为空时使用官方描述；两者相同则保留；两者非空且冲突时整体失败。
- 物理表注释原样保留。官方文件没有独立表级描述，因此不生成表业务含义。
- 物理样例列表原样保留。官方 `rawExamples` 不进入 `Mschema`，也不进入 Prompt。

## 审计修正

Step 5.2a 初次统计把“有注释”误算为“有文字描述”。本步使用字段级解析复核：

- 94 个字段有注释/示例。
- 93 个字段有非空文字描述。
- 94 个字段有官方示例列表。
- `circuits.alt` 只有 `example: []`，没有文字描述。

manifest、Step 5.2a 报告和交接记录已同步修正；13 表/94 列/19 外键结论不变。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

聚焦测试：

```text
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

测试覆盖：

- 真实官方文件：`formula_1` 13 表、94 列、13 个主键约束、17 个主键列、19 个外键、93 条文字描述、94 个示例。
- `db_id` 精确选择与未知 `db_id` 拒绝。
- 重复 `db_id`、重复表、重复字段、畸形示例、未支持语句、未知外键拒绝。
- 合并后字段描述写入，物理类型、可空性、主外键、表注释和物理样例不变。
- `db_id`、表集合、字段集合、主键集合、外键集合或非空描述冲突时整体失败。

首次聚焦运行中，一个测试把“主键列数”误当“主键约束数”；`lapTimes`、`pitStops` 为复合主键，所以列数为 17、约束数为 13。生产实现未变，修正测试断言后 12/12 通过。

无数据库全量测试：

```text
Tests run: 153, Failures: 0, Errors: 0, Skipped: 9
BUILD SUCCESS
```

9 个跳过项：

- `Formula1PipelineSmokeTest`：3 个，未注入 `BIRD_EVAL_*`
- `EvaluationTargetJdbcSmokeTest`：2 个联库门控测试
- `TraceMigrationIntegrationTest`：2 个既有环境门控测试
- `TraceWriteHealthProbeIntegrationTest`：2 个既有环境门控测试

跳过项没有计为通过。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-5.2b-focused.log` | 3,986 bytes | `AEFFFE030D2F8317F0DBA30301789655B1C7B7DB67B46FEC7E49DF6177EA8FDC` |
| 全量测试日志 | `target/step-5.2b-full.log` | 55,877 bytes | `04C824F70C42D9764EC667FFE9F787A3181C61E5FD4F5615A46AE0486EA80B65` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对未来 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 尚未把解析器与合并层接入 `EvaluationSchemaService` 或 `EvaluationSchemaSnapshot`。
- 尚未增加 `official-description` 类 artifact policy，也未验证描述加入后的 Schema hash/缓存行为。
- 尚未用真实 `formula_1` 逐列核对官方类型、主外键和数据库实际元数据。
- 官方示例仍未进入受控样例流程，不能进入 Prompt。
- 未接入第二个 `db_id`、Runner、LLM 或正式 20 题。

## 验收结论

用户于 2026-11-28 明确回复「验收通过 Step 5.2b」，本子步记为 `ACCEPTED_2026-11-28`。

验收范围仅覆盖官方 Schema 严格解析器和描述合并层及其无数据库单测；不表示描述型快照装配、Provider 集成、真实库列级核验、第二个 `db_id` 或 S2 整体已完成。
