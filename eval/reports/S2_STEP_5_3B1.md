# S2 Step 5.3b1：受控目标样例采集的无数据库实现

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 5.3b1」
- 边界：只用 Mock JDBC 验证采集逻辑；不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不采集真实 `formula_1` 样例值

## 目标

在已有“元数据 + 官方描述”Schema 快照之上，增加一条受控的列级样例采集路径：

- 样例数量、单值长度、全库总量和查询超时都有显式上限
- 只采集适合展示的文本类字段
- 跳过疑似敏感列
- 采集顺序、去重和排序确定
- 任一应采集列失败时整体失败，不返回部分样例
- 新快照使用独立 artifact policy，Schema hash、缓存键与 metadata-only、描述型快照隔离
- 官方 `rawExamples` 仍不进入 `Mschema` 或 Provider 输出

本步只证明“采集器和装配逻辑正确”，不证明真实 `formula_1` 的样例内容、敏感列覆盖充分性或数据质量。

## 实际改动

新增生产代码：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSamplePolicy.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSampleCollector.java`

修改生产代码：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSnapshot.java`
  - 新增 policy：`metadata-plus-official-descriptions-and-target-samples-v1`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java`
  - 新增 `snapshotMetadataWithOfficialDescriptionsAndTargetSamples(...)`
  - 修正类注释中“样例值在本步禁用”的过期表述

新增测试：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSamplePolicyTest.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSampleCollectorTest.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaTargetSamplesIntegrationTest.java`

未修改业务 `MschemaIntrospector`、`SchemaProvider` 接口、`BirdSchemaProvider` 业务入口、主 DataSource、`application.yml`、`DodoAgent`、`AgentController` 或 Docker 资源。

## 设计要点

### 预算策略

`EvaluationSamplePolicy.DEFAULT`：

```text
maxValuesPerColumn=3
maxValueCodePoints=30
maxTotalValues=120
queryTimeoutSeconds=2
```

四项预算都必须大于 0，否则构造失败。

### 采集范围

只采集以下 MySQL 字段类型：

```text
VARCHAR, CHAR, ENUM, SET, TINYTEXT, TEXT, MEDIUMTEXT
```

疑似敏感列按表名 + 列名的规范化 token 跳过，覆盖密码、密钥、token、邮箱、电话、地址、证件号、银行卡等词根。

### SQL 与连接约束

每个候选列执行一条有界查询：

```sql
SELECT DISTINCT `<column>`
FROM `<db_id>`.`<table>`
WHERE `<column>` IS NOT NULL
ORDER BY `<column>`
LIMIT <maxValuesPerColumn>
```

标识符使用反引号转义；连接显式设置只读，Statement 设置 query timeout 和 max rows。

采集顺序按表名、列名排序；值会 trim、去空、拒绝超长和换行/控制/格式字符，再去重排序。全库预算耗尽后停止。任一个应采集列抛出 SQL 异常时，整体失败并保留列定位信息。

### 服务装配

`snapshotMetadataWithOfficialDescriptionsAndTargetSamples(...)` 的顺序：

```text
物理元数据自省并校验目标 db_id/表集合
→ 在物理表名下采集受控样例
→ 规范表名映射
→ 按目标 db_id 合并官方描述
→ 生成独立 policy 的快照/hash/cacheKey
```

集成测试证明：

- metadata-only、官方描述型、描述加目标样例三种快照的 `schemaHash` 和 `cacheKey` 均不同
- 三种快照可同时缓存且不碰撞
- Provider 能看到目标样例和官方描述
- Provider 看不到官方 `rawExamples`（测试中以 `Sepang` 作为不应出现的标记）
- 物理表前缀不会泄漏到 Provider 输出

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

### 聚焦测试

```text
EvaluationSamplePolicyTest: 2
EvaluationSchemaSampleCollectorTest: 4
EvaluationSchemaTargetSamplesIntegrationTest: 1

Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

仅有 Mockito dynamic-agent 警告，无测试失败。

### 无数据库全量测试

运行前确认进程内不存在 `BIRD_EVAL_*` 环境变量：

```text
BIRD_EVAL_ENV_ABSENT
Tests run: 166, Failures: 0, Errors: 0, Skipped: 10
BUILD SUCCESS
```

10 个跳过项：

- `Formula1SchemaParityJdbcSmokeTest`：1 个，未注入 `BIRD_EVAL_*`
- `Formula1PipelineSmokeTest`：3 个
- `EvaluationTargetJdbcSmokeTest`：2 个
- `TraceMigrationIntegrationTest`：2 个
- `TraceWriteHealthProbeIntegrationTest`：2 个

跳过项没有计为通过。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-5.3b1-focused-final.log` | 5,153 bytes | `BD635D47F9E7B4B2778A5CF3312C555DC2A2C90F02C6F37C41DA633144CADB23` |
| 无数据库全量日志 | `target/step-5.3b1-full.log` | 57,468 bytes | `2622386EB0AD78FD5272DB0D3408A6E922812FB856A5AEEBEA5FE419AE38C8E9` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对未来 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 本步只用 Mockito 模拟 JDBC，没有连接真实 `formula_1`。
- 没有采集、查看或保存任何真实样例值。
- 敏感列判断是名称启发式，不能替代真实数据分类或人工复核。
- 未验证真实目标上的查询耗时、权限、字符集和样例代表性。
- 未覆盖第二个 `db_id`、Runner、Prompt 接入、Agent/LLM 调用或正式 20 题。
- 测试通过是验收输入，不等于接入验收通过。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 5.3b1」。

本次验收仅覆盖 Mock JDBC 下的预算、类型与敏感列过滤、确定性查询、值清洗、fail-closed、schema hash/cache 隔离和 Provider 输出，以及无数据库全量测试；不表示真实 `formula_1` 样例采集、第二个 `db_id`、Runner 或正式 20 题已完成。进入 Step 5.3b2 前仍需单独批准。
