# S2 Step 5.2c：官方描述型 Schema 快照的无数据库接入

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 5.2c」
- 边界：只接入锁定官方描述文件、描述型快照、缓存键和 Provider 输出；不连接数据库、不建 SSH 隧道、不操作 Docker、不调用 LLM、不修改业务入口或 Prompt

## 目标

把 Step 5.2b 的严格解析器和描述合并器接入评测 Schema 快照链路，使官方描述按当前目标 `db_id` 合并、进入独立 artifact policy 和缓存键，并能通过现有 `BirdSchemaProvider` 渲染。

## 实际改动

新增生产代码：

- `BirdSchemaDescriptionCatalog.java`：读取一次锁定文件字节，先校验大小和 SHA-256，再用同一份字节内容解析；按 `db_id` 做实例级缓存，不使用全局缓存或跨目标回退。

修改生产代码：

- `EvaluationSchemaService.java`：先完成物理 Schema 自省和规范表名映射，再按上下文 `db_id` 选择官方描述并合并；新增 `snapshotMetadataWithOfficialDescriptions`，保留原 metadata-only 入口。
- `EvaluationSchemaSnapshot.java`：新增 `metadata-plus-official-descriptions-v1` policy。
- `EvaluationSchemaDescriptionOverlay.java`：仅澄清输入为已规范化的目标 Schema，不改变合并语义。

新增测试：

- `BirdSchemaDescriptionCatalogTest.java`：4 个。
- `EvaluationSchemaDescriptionIntegrationTest.java`：1 个。

共新增 5 个无数据库测试。

未修改：

- `SchemaProvider` 接口
- `BirdSchemaProvider`
- `EvaluationSchemaCacheKey`
- `EvaluationSchemaCache`
- `EvaluationSchemaMapper`
- `DodoAgent`
- `AgentController`
- `application.yml`
- 业务默认 DataSource
- Runner 或 Prompt

## 行为约定

- 官方文件必须显式传入 Path、期望大小和期望 SHA-256；文件过大或过小、hash 或 UTF-8 不合法时失败。
- 校验与解析使用同一份内存字节，避免校验后文件变化造成 TOCTOU。
- 描述目录只按调用方 `db_id` 选择；同一实例内同 `db_id` 复用解析结果，不同 `db_id` 不共用。
- 官方描述在规范表名映射之后合并；物理 `type/nullable/primaryKey/foreignKeys`、表注释和物理样例保持权威。
- 官方字段描述只写入 `Mschema` comment；官方类型和 `rawExamples` 不进入 `Mschema` 或 Prompt。
- 描述型快照使用独立 policy；描述改变 comment 后会进入 Schema hash，缓存键因此与 metadata-only 快照分离。
- Provider 继续只渲染绑定快照，不增加数据库、文件或全局配置入口。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

锁定官方文件：

```text
path=eval/datasets/bird/schema/mysql.json
size=76,862 bytes
sha256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce
```

聚焦测试：

```text
BirdSchemaDescriptionCatalogTest: 4/4
EvaluationSchemaDescriptionIntegrationTest: 1/1
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

聚焦测试覆盖：

- 真实官方文件按锁定大小和 hash 加载，`formula_1` 为 13 表/94 列，`circuits.name` 描述为 `full name of circuit`。
- `circuits.alt` 保持空描述，rawExamples 为 `[]`。
- `formula_1` 与 `student_club` 不串用；未知或空白 `db_id` 被拒绝。
- 错误大小和错误 hash 在解析前失败。
- 带物理前缀的 13 表合成 Schema 先规范化为官方表名，再合并 93 条文字描述。
- 官方类型和官方示例未进入快照；Provider 输出包含 `full name of circuit`，不包含 `example:`、`Sepang International Circuit` 或 `Sakila`。
- 描述型快照与 metadata-only 快照的 `schemaHash`、`artifactPolicy` 和 `cacheKey` 均不同，两个快照可同时缓存且不碰撞。
- 重复生成描述型快照的 hash 一致。

无数据库全量测试：

```text
Tests run: 158, Failures: 0, Errors: 0, Skipped: 9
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
| 聚焦测试日志（最终代码） | `target/step-5.2c-focused-final.log` | 4,010 bytes | `34C21AA14683A42365BC31C0CEBC500FC98799BE5548AF6CCF2E23F6FFF20622` |
| 全量测试日志 | `target/step-5.2c-full.log` | 56,413 bytes | `BA441A1957B098664618049D1515F53A114328CAA2B48326CD27FBA475909F0E` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对未来 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 集成测试使用从官方描述构造的合成物理 Schema，只证明装配逻辑，不证明真实数据库列名/类型/外键与官方文件逐项一致。
- 尚未连接 `formula_1`，真实列级核验仍属于 Step 5.3。
- 尚未接入 Runner、`DodoAgent`、`AgentController` 或真实 Prompt；当前只证明 Provider 可渲染该快照。
- 尚未覆盖第二个真实 `db_id` 的物理目标，也未选择或执行正式 20 题。
- 官方类型仍未与数据库实际类型对照；官方原始示例没有进入快照，但后续受控样例策略尚未实现。

## 验收结论

用户于 2026-11-28 明确回复「验收通过 Step 5.2c」，本子步记为 `ACCEPTED_2026-11-28`。

验收范围仅覆盖锁定官方描述目录、描述型快照、独立 policy、hash/cache 隔离、Provider 输出和无数据库测试；不表示真实数据库列级一致性、第二个 `db_id`、Runner 或正式 20 题已完成。
