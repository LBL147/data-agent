# S2 Step 5.3b2：真实 formula_1 受控样例只读验证

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 5.3b2」
- 边界：只通过本机 SSH 环回转发读取 `formula_1`；只执行有界只读样例查询；不执行 DDL/DML、不导入数据、不读取 gold、不访问管理库 `13306`、不连接第二个 `db_id`、不修改生产代码或 Docker 资源

## 目标

在真实 `formula_1` 只读目标上验证 Step 5.3b1 的受控样例链路：

- 用默认预算生成“元数据 + 官方描述 + 目标样例”快照
- 验证样例只出现在文本类字段
- 验证每列、单值和全库预算
- 验证值已清洗、去重、排序
- 对代表性列做直接查询对照，证明样例来自真实目标
- 验证 Provider、缓存和三种快照的 hash/cacheKey 隔离

## 实际改动

新增测试：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1TargetSamplesJdbcSmokeTest.java`

新增报告：

- `eval/reports/S2_STEP_5_3B2.md`

更新交接：

- `docs/evaluation/S2_HANDOFF.md`

未修改生产代码、业务 `MschemaIntrospector`、`SchemaProvider` 接口、`BirdSchemaProvider` 业务入口、主 DataSource、`application.yml`、`DodoAgent`、`AgentController`、Runner、Prompt 或 Docker 资源。

## 锁定输入

```text
path=eval/datasets/bird/schema/mysql.json
size=76,862 bytes
sha256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce
```

真实测试文件：

```text
path=src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1TargetSamplesJdbcSmokeTest.java
size=16,291 bytes
sha256=C77781275F9DA0C7940B9744610A39C0150270CD38C28A854B984E7165CC4610
```

## 执行前只读检查

```text
server_hostname=lavm-h22qo14fh5
container=bird_formula1_eval_v2
container_status=running
restart_policy=unless-stopped
published_port=127.0.0.1:13307 -> 3306/tcp
local_13307_before=not listening
remote_password_size=49 bytes
local_password_size=49 bytes
```

SSH 隧道只绑定本机 `127.0.0.1:13307`，没有使用公网 `13307`。临时密码文件只校验大小，未打印内容。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

### 无配置门控

```text
Formula1TargetSamplesJdbcSmokeTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 1
BUILD SUCCESS
```

跳过原因为未注入 `BIRD_EVAL_*`，证明测试可编译且不会在无配置时误连库。

### 真实只读聚焦测试

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

真实观测：

```text
database=formula_1
current_user_prefix=bird_ro@
connection_read_only=true
mysql_version=8.4.0
schemaHash=ee552465c429e6653bb41c77ca882f3b6e69a6ff0585776dc8b72406ec78b16d
tables=13
columns=94
foreignKeys=19
descriptions=93
eligibleColumns=33
sampledColumns=28
totalValues=80
maxValuesPerColumn=3
maxCodePoints=23
elapsedMs=20585
```

验证结论：

- 13 表 / 94 列 / 19 外键 / 93 条官方描述与 Step 5.3a 一致，`circuits.alt` 仍为空描述。
- 33 个文本类候选列来自锁定 Schema 的真实类型分布：`text 17 + varchar(256) 16`。
- 28 个列获得样例，共 80 个值；每列最多 3 个，全库远低于 120 个预算，单值最大 23 code points。
- 所有样例均通过排序、去重、非空、长度和控制字符审计；非文本字段没有样例。
- 对 `circuits.name`、`constructors.name`、`drivers.surname`、`status.status` 四列执行同 SQL 直接查询对照，样例列表完全一致，证明样例来自真实 `formula_1` 而不是官方 `rawExamples`。
- metadata-only、描述型、描述加样例三种快照的 `schemaHash` 互不相同；描述型与描述加样例的 `cacheKey` 不同；缓存可按 key 取回同一快照。
- `BirdSchemaProvider` 输出包含 `Examples: [` 和官方字段描述 `full name of circuit`。
- 日志只输出聚合统计、列数和 hash，没有输出样例原文；报告和仓库未保存样例值。

### 首次失败与修正

首次真实运行在测试自身的计数断言上失败：

```text
expected: <34> but was: <33>
```

原因不是生产实现缺陷，而是测试把文本类列数写成了 34。Step 5.3a 已实测的真实类型分布为 `text=17`、`varchar(256)=16`，合计 33。只修正测试预期并补充来源说明后重跑，生产代码未改，最终聚焦 `1/1` 通过。

首次失败日志已被后续成功运行覆盖，未单独保留文件；失败事实以本次执行控制台输出为准。

### 清理

```text
local_13307_after=not listening
local_password_exists=false
remote_password_exists=false
container_after=running
published_port_after=127.0.0.1:13307 -> 3306/tcp
restart_policy_after=unless-stopped
```

SSH 隧道已关闭；本机与服务器临时密码文件均按明确单文件路径删除并复核不存在。没有删除或修改容器、镜像、网络或数据卷，没有执行 prune。

### 无数据库全量测试

```text
BIRD_EVAL_ENV_ABSENT
LOCAL_13307_NOT_LISTENING
Tests run: 167, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

11 个跳过项：

- `Formula1SchemaParityJdbcSmokeTest`：1 个，未注入 `BIRD_EVAL_*`
- `Formula1TargetSamplesJdbcSmokeTest`：1 个，未注入 `BIRD_EVAL_*`
- `Formula1PipelineSmokeTest`：3 个
- `EvaluationTargetJdbcSmokeTest`：2 个
- `TraceMigrationIntegrationTest`：2 个
- `TraceWriteHealthProbeIntegrationTest`：2 个

跳过项没有计为通过。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 无配置门控日志 | `target/step-5.3b2-gate.log` | 2,840 bytes | `79BB8A254BBC04EC6E7814A18A9FFF3A93945465497CED7B7ECC3FF5D89661D2` |
| 真实聚焦日志 | `target/step-5.3b2-focused-real.log` | 5,082 bytes | `180A07CFE4635DAD4A13E1A0224646F7776E723366F38C7232EBF35D52EA0357` |
| 无数据库全量日志 | `target/step-5.3b2-full.log` | 57,733 bytes | `9E29D006BB171806380194F572492F7E45541A0DAFC1993A8FC3852AC00A616C` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对未来 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 本步只覆盖 `formula_1`，不覆盖第二个 `db_id`。
- 33 个文本类候选列中有 5 个没有样例；本次只记录聚合数量，没有逐列分类原因。可能包含空值、空字符串或全部超长值，但未单独验证。
- 没有人工逐值审查 80 个样例；敏感列判断仍是名称启发式，不能替代完整数据分类。
- 样例值未持久化，未接入 Runner、Prompt、Agent/LLM，也未用于正式题目评分。
- 未选择或执行正式 20 题，未修改或替换 DodoAgent 持久化业务 DataSource。
- 测试通过和真实只读结果是验收输入，最终验收依据为用户明确确认。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 5.3b2」。

本次验收仅覆盖真实 `formula_1` 受控样例采集、四列来源对照、预算/清洗/类型边界、hash/cache/Provider 输出、临时凭据与隧道清理，以及无数据库全量测试；不表示第二个 `db_id`、Runner、Prompt 或正式 20 题已完成。进入 Step 6.1 前仍需单独批准。
