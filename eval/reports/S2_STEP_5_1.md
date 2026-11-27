# S2 Step 5.1：评测 Schema 快照、缓存隔离与 BirdSchemaProvider

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户查看 Step 5 方案后回复「下一步」，批准执行 Step 5.1
- 边界：只做无数据库的评测 Schema 组件与单元测试；不连接 BIRD、不建立 SSH 隧道、不下载数据、不调用 LLM、不修改普通业务入口或默认 DataSource

## 本步目标

在不改动现有业务链路的前提下，先完成评测专用 Schema 接入的底层构件：

- 把一次目标 Schema 自省结果固化为不可变快照。
- 使用稳定的 SHA-256 表示模型可见 Schema，并建立包含目标、数据版本、引擎和策略的缓存键。
- 通过现有 `SchemaProvider` 接口提供一个只读取绑定快照的 `BirdSchemaProvider`。
- 用纯单测证明 Schema 规范化、缓存隔离、快照校验和 Provider 输出行为。

本步没有把 Provider 注册为 Spring Bean，也没有接入 `DodoAgent`、`AgentController` 或普通 `/agent/stream`；实际评测 Runner 仍须显式构造这些组件。

## 实际改动

新增生产代码，均位于 `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/`：

- `EvaluationSchemaHasher.java`：生成确定性 SHA-256；表、字段、外键和样例顺序不影响结果，类型大小写及首尾空白会被规范化。
- `EvaluationSchemaCacheKey.java`：缓存键包含 `targetId/dbId/catalogId/dataRevision/engineVersion/schemaHash/artifactPolicy`，并校验 hash 与策略格式。
- `EvaluationSchemaMapper.java`：按可信目标注册表把物理表名和外键引用映射为规范表名，并拒绝表集合不一致或未注册引用。
- `EvaluationSchemaSnapshot.java`：不可变快照；校验 `db_id`、表集合、外键引用和自带 hash。
- `EvaluationSchemaCache.java`：评测专用、线程安全的内存缓存；没有复用业务 Redis 固定 key，也没有写入任何业务缓存。
- `BirdSchemaProvider.java`：实现现有 `SchemaProvider` 接口，只读取一个绑定快照，通过现有 `MschemaFormatter` 输出表和字段信息；没有注册为 Spring Bean。

修改生产代码：

- `EvaluationSchemaService.java`：新增 `snapshotMetadata(context)` 与带 `artifactPolicy` 的重载；继续使用 metadata-only 自省，不采集样例值。

新增测试：

- `EvaluationSchemaTestFixtures.java`
- `EvaluationSchemaHasherTest.java`：4 个
- `EvaluationSchemaMapperTest.java`：3 个
- `EvaluationSchemaCacheKeyTest.java`：2 个
- `EvaluationSchemaSnapshotTest.java`：4 个
- `EvaluationSchemaCacheTest.java`：3 个
- `BirdSchemaProviderTest.java`：4 个
- `EvaluationSchemaSnapshotServiceTest.java`：1 个

共新增 21 个测试。

未修改：

- `SchemaProvider` 接口
- `MschemaCacheService`
- `SchemaCatalogService`
- `DodoAgent`
- `AgentController`
- `application.yml`
- 业务默认 DataSource 链路

## 设计结果

- 快照只接受已解析的 `EvaluationExecutionContext`，并在构造时重新核对 `db_id`、注册表表集合、外键引用和 Schema hash，避免跨目标串用。
- 规范化发生在生成 hash 和缓存之前；同一目标的同一元数据不会因查询顺序不同而得到新的缓存身份。
- 缓存身份明确包含目标、数据版本、引擎版本、Schema hash 和 artifact policy；不同 `db_id` 即使表名相同也不能共用快照。
- `BirdSchemaProvider` 读取的是构造时绑定的快照，不会在调用期间再次访问数据库，也不会按表名回退到业务 Schema。
- `EvaluationSchemaService` 新增的是快照能力，原有 metadata-only 自省和表集合强校验保持不变。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

聚焦测试，包含既有 `EvaluationSchemaServiceTest` 4 个：

```text
Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

全量测试：

```text
Tests run: 141, Failures: 0, Errors: 0, Skipped: 9
BUILD SUCCESS
```

9 个跳过项：

- `Formula1PipelineSmokeTest`：3 个，全量进程未注入 `BIRD_EVAL_*`
- `EvaluationTargetJdbcSmokeTest`：2 个联库门控测试
- `TraceMigrationIntegrationTest`：2 个既有环境门控测试
- `TraceWriteHealthProbeIntegrationTest`：2 个既有环境门控测试

跳过项没有计为通过。

首次聚焦运行中，一个新增 Mapper 测试把外键方向写反为 `drivers.driver_id = results.driver_id`；生产实现未变，修正测试断言为 `results.driver_id = drivers.driver_id` 后，最终 25/25 通过。

`git diff --check`：通过；仅有 Git 的 LF/CRLF 换行提示，没有空白错误。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-5.1-focused.log` | 5,461 bytes | `40CF3C39FD3DFB4D3A183A651000B80E3C07746B6B50E8518EF63FD09C1D534C` |
| 全量测试日志 | `target/step-5.1-full.log` | 55,351 bytes | `EE9F7357684153E88AEDD3F73EA1C192E29F64BE66862DADD43A2BB9B4B5F72A` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

## 未完成

- 尚未接入 BIRD 官方 Schema 描述文件；已确认镜像和数据库存在真实的物理 Schema，但不能据此宣称官方语义描述已经导入。
- 尚未采集受控样例值，也没有用真实 `formula_1` 生成和复核快照。
- 未把 `BirdSchemaProvider` 注册或注入评测 Runner，未接入 `DodoAgent`/`AgentController` 或普通聊天入口。
- 未接入第二个 `db_id`，未选题，未调用 LLM，未运行比较器或正式 20 题。

## 验收

用户于 2026-11-28 明确回复「验收通过 Step 5.1」，因此本子步记为 `ACCEPTED_2026-11-28`。验收只覆盖评测 Schema 快照、缓存隔离、`BirdSchemaProvider` 和无数据库单元测试，不代表官方 Schema 描述、受控样例值、真实目标验证、Runner 接入、正式 20 题或 S2 整体已经完成。
