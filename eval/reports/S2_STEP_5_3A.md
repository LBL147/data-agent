# S2 Step 5.3a：真实 formula_1 列级只读一致性核验

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 5.3a」
- 边界：只通过本机 SSH 环回转发读取 `formula_1` 元数据；不执行 DDL/DML、不采集业务行或样例值、不访问管理库 `13306`、不修改生产代码、Docker、主 DataSource、Runner 或 Prompt

## 目标

使用真实只读连接核验已锁定的 BIRD `formula_1` Schema：

- 13 张表、94 个字段、19 个外键
- 94 个字段的 `information_schema.COLUMNS.COLUMN_TYPE` 与官方 Schema 严格逐列一致
- 主键列集合与每个外键元组一致
- 93/94 个字段获得官方文字描述，`circuits.alt` 保持空描述
- 官方示例不进入 `Mschema`
- 记录真实描述型 Schema hash、可空性和列键分布

## 实际改动

新增测试：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1SchemaParityJdbcSmokeTest.java`

新增报告：

- `eval/reports/S2_STEP_5_3A.md`

更新交接：

- `docs/evaluation/S2_HANDOFF.md`

未修改生产代码、SchemaProvider 接口、主 DataSource、`application.yml`、`DodoAgent`、`AgentController`、Docker 容器、镜像、网络或数据卷。

## 锁定输入

```text
path=eval/datasets/bird/schema/mysql.json
size=76,862 bytes
sha256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce
```

真实测试文件：

```text
path=src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1SchemaParityJdbcSmokeTest.java
sha256=5e04c3deddd1125ece39160b8f1f44fa6f9847ee6f0ffa63ca5ba2db9ad49599
```

## 执行前只读检查

```text
server_hostname=lavm-h22qo14fh5
container=bird_formula1_eval_v2
container_status=running
container_image=sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf
published_port=127.0.0.1:13307 -> 3306/tcp
remote_listener=127.0.0.1:13307
local_13307_before=not listening
container_password_file=readable
```

本地隧道只绑定 `127.0.0.1:13307`，没有使用公网 `13307`。临时密码文件在服务器和本机均为单独明确路径，测试和清理期间未输出密码内容。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

### 无配置门控

```text
Formula1SchemaParityJdbcSmokeTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 1
BUILD SUCCESS
```

跳过原因为未注入 `BIRD_EVAL_*`，证明测试可编译且不会在无配置时误连库。

### 真实只读聚焦测试

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

真实连接观测：

```text
database=formula_1
current_user_prefix=bird_ro@
connection_read_only=true
mysql_version=8.4.0
tables=13
columns=94
foreignKeys=19
descriptions=93
schemaHash=a8ccbeb2e361b2e74cede80785ea0010506c2247dc4cff1f8f8f62345ea19b88
types={date=2, double=6, int=53, text=17, varchar(256)=16}
nullable={NO=59, YES=35}
columnKeys={=57, MUL=15, PRI=17, UNI=5}
```

逐列结果：

- 94/94 个字段的 `COLUMN_TYPE` 与锁定官方 Schema 一致，没有类型差异清单。
- 13/13 个表的主键列集合一致。
- 19/19 个外键元组一致。
- 93/94 个字段获得官方文字描述；`circuits.alt` 描述为空。
- 官方示例未进入 `Mschema`。

`IS_NULLABLE` 和 `COLUMN_KEY` 仅作为真实库观测记录，不代表已完成官方可空性或列键一致性验收。

### 清理

```text
local_13307_after=not listening
local_password_exists=false
remote_password_exists=false
```

SSH 隧道已关闭；本机与服务器临时密码文件均按明确单文件路径删除并复核不存在。没有删除或修改容器、镜像、网络或数据卷。

### 无数据库全量测试

```text
Tests run: 159, Failures: 0, Errors: 0, Skipped: 10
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
| 无配置门控日志 | `target/step-5.3a-gate.log` | 2,838 bytes | `144E01098242E7D036B488D1D23D7D5B33F4EDE0E9C5012A36C7AEBD96A9F23C` |
| 真实聚焦日志 | `target/step-5.3a-focused-real.log` | 4,204 bytes | `1F0D5D1C53EA8702E53A308C6B18DBD324F257E017854D664EC687D93EE55AD3` |
| 无数据库全量日志 | `target/step-5.3a-full.log` | 56,673 bytes | `297592AC976AEEF7ACAC8CF6A1FC730FEC6D37E01ADEC91565F38C0454A02202` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对未来 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 本步只覆盖 `formula_1`，不覆盖第二个 `db_id`。
- 未选择、执行或评分正式 20 题。
- 未实现受控样例、Runner、Prompt 接入或 Agent/LLM 调用。
- 未修改或替换 DodoAgent 持久化业务 DataSource。
- 官方 Schema 未提供完整的可空性声明，本步没有把观测到的 `IS_NULLABLE` 当作官方一致性验收。
- 真实连接成功和测试通过是验收输入，最终验收依据为用户明确确认。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 5.3a」。本次验收仅覆盖真实只读列级核验、主外键与官方类型一致性、描述型快照 hash、临时凭据/隧道清理和无数据库全量测试；不表示 Step 5.3b、受控样例、第二个 `db_id`、Runner 或正式 20 题已完成。
