# S2 Step 8.6b2b：真实双目标只读导出与预检查

- 日期：2026-11-29（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-29`
- 审批：用户明确回复「批准执行 Step 8.6b2b」
- 验收：用户明确回复「验收通过 Step 8.6b2b。真实双库导出非常成功，拦截并修复 JDBC 类型差异的操作极其专业。」；已加入 `confirmed_steps`
- 后续：本文保留 8.6b2b 历史记录；S2 最终收口见 `eval/reports/S2_STEP_8_7.md`
- 目标：通过只绑定本机的双端口 SSH 转发，对 `formula_1` 与 `student_club` 执行真实只读 Schema 采集、官方 Schema 对齐预检查和五产物导出
- 边界：不修改 Docker 资源、业务入口、主 DataSource 或配置；不调用 LLM、不运行 BIRD 题目、不执行 gold SQL

## 1. 结论摘要

- 两个真实目标均使用只读评测账号，运行引擎为 MySQL `8.4.0`。
- 官方 Schema 对齐预检查通过后，成功写出五份正式产物。
- 两库结构为 `formula_1=13 表/94 列/19 外键/93 描述字段`，`student_club=8 表/48 列/8 外键/48 描述字段`。
- `precheck.json` 的 11 项结构检查全部 `PASS`，无 mismatch 记录。
- 20 题映射完整：`formula_1=10`、`student_club=10`，题号唯一，无题目、evidence 或 gold 字段。
- 真实导出测试 `1/1` 通过；类型补全与预检查专项测试 `9/9` 通过。
- 清理隧道和临时密码后，无凭据全量测试为 `253 run / 0 failures / 0 errors / 17 skipped`，`BUILD SUCCESS`。
- 五份机器产物的 SHA-256 已独立复算，全部与导出记录一致。
- 本步已于 2026-11-29 验收通过并加入 `confirmed_steps`；本文保留历史记录。S2 整体随后于 2026-11-29 由用户正式验收结案，但仍未得到正式 BIRD 分数。

## 2. 为什么本步需要处理一次真实失败

### 2.1 首次导出被预检查拒绝

第一次真实运行在创建/写出五份产物之前失败。原因不是物理库不一致，而是 JDBC 元数据与官方 Schema 的类型文本粒度不同：

- 官方 Schema 记录 `varchar(256)`。
- 常规 JDBC `DatabaseMetaData` 只返回基础类型 `VARCHAR`。
- 真实预检查因此报告 29 个字段类型不一致：
  - `formula_1`：16 个；
  - `student_club`：13 个。

预检查正确地 fail-closed，未放行部分产物，也没有通过手改结果或降低比较强度来“修复”。

### 2.2 根因诊断

独立运行 `Formula1SchemaParityJdbcSmokeTest`，直接读取真实 MySQL `information_schema.COLUMNS.COLUMN_TYPE`，得到：

```text
types={date=2, double=6, int=53, text=17, varchar(256)=16}
```

这证明物理库的精确类型与官方 Schema 一致，缺口只存在于常规元数据自省的基础类型表示。

### 2.3 评测专用修复

新增：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricher.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricherTest.java`

修改：

- `EvaluationSchemaService` 新增 `snapshotForArtifactExport(...)`，只在该评测导出入口读取 `information_schema.COLUMNS.COLUMN_TYPE`，并保留原有描述、样例、可空性、主外键和表注释。
- `BirdEvaluationArtifactBundleJdbcSmokeTest` 改用该导出入口，正式导出快照记录精确类型。

该辅助组件要求只读连接，要求自省列集合与 `information_schema` 列集合完全一致，并在缺失、额外、重复或空白类型时 fail-closed。没有修改业务 `MschemaIntrospector`，没有放宽预检查，没有忽略 29 个 mismatch，也没有手改 `precheck.json`。

修复专项测试为 `9/9`：

```text
BirdEvaluationArtifactBundlePrecheckTest: 5/5
EvaluationColumnTypeEnricherTest: 4/4
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Finished at: 2026-11-29T15:30:58+08:00
```

## 3. 真实导出结果

### 3.1 运行结果

```text
[step-8.6b2] precheck=PASS tables=13+8 columns=94+48
foreignKeys=19+8 described=93+48
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Finished at: 2026-11-29T15:31:26+08:00
```

两个目标均在导出运行中验证：

- 连接只读；
- 数据库名正确；
- MySQL 版本为 `8.4.0`；
- 当前账号为只读评测账号；
- 未包含管理库；
- 目标之间没有 Schema 或表串用。

### 3.2 目标结构

| 指标 | `formula_1` | `student_club` |
|---|---:|---:|
| 表 | 13 | 8 |
| 列 | 94 | 48 |
| 外键 | 19 | 8 |
| 有描述字段 | 93 | 48 |
| 有样例字段 / 样例值 | 28 / 80 | 37 / 106 |
| 精确类型分布 | `date=2, double=6, int=53, text=17, varchar(256)=16` | `double=3, int=4, text=28, varchar(256)=13` |
| Schema hash | `84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded` | `aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0` |

### 3.3 五份正式产物

目录：`eval/datasets/bird/exports/`

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `formula_1.snapshot.json` | 25,585 | `393FC8FD06D6A1AC36CD73682E62A4A26157511DEB06C79AB31E444DF1DDBE16` |
| `student_club.snapshot.json` | 15,614 | `D53778F41221AB82EEA8B4325A1326A7EBC5F615F8C9948081E53D2866374E22` |
| `bird-four-tools.schema.json` | 2,397 | `FC9673B97DE82AA951165C176AB7DD9D119DAA2352E81CC7174BFA1A199CD31A` |
| `subset-20.target-map.json` | 4,150 | `4FAF84E3D974D84B09DD0C8505DC8E4EB787DEE40F8C79B4A0561CD2881ACA49` |
| `precheck.json` | 3,285 | `CA666696FFC3C85E43802D9DBD0445A4DBF3AC45D9CF398954B2CC01EB756477` |

### 3.4 四工具与 20 题映射

四个工具名称唯一且数量为四：

```text
describeTables, executeSql, listTables, validateSql
```

20 题目标映射：

- 总行数：20；
- `formula_1=10`；
- `student_club=10`；
- `ordinal=1..20`；
- 20 个唯一 `question_id`；
- 目标映射无错配；
- 只包含 `ordinal/question_id/db_id/target_id/difficulty/evidence_present` 六个安全字段。

### 3.5 预检查边界

`precheck.json` 的 `scope` 是：

```text
artifact-structure-only; database metadata must be verified by the environment-gated export run
```

11 项结构检查全部为 `PASS`：

```text
exactly_two_distinct_targets
subset_matches_snapshots
expected_structure
distinct_schema_hashes
schema_artifact_repeatability
tool_schema_repeatability
target_map_repeatability
target_map_safe_fields
tool_schema_four_tools
no_connection_details
no_question_or_gold_fields
```

无 mismatch 记录。机器 JSON 在列表为空时省略 `mismatches` 字段；没有手工补写或改变检查结果。

官方 Schema 的逐列对齐是导出前的独立检查，已在同一次真实运行中 `PASS`。不能把 `precheck.json` 的 `artifact-structure-only` 解释为官方 Schema 对齐明细，也不能把它解释为 BIRD EX 预检查。

## 4. 独立复核

真实导出完成后重新执行只读复核：

- 五份产物字节数和 SHA-256 全部匹配锁定记录；
- 两库 Schema 结构、类型分布、样例计数和 hash 与导出日志一致；
- 四工具数量与名称正确；
- 20 题映射为 10+10，题号唯一、目标正确；
- 11 项结构检查全为 `PASS`；
- 20 道题面与 14 条非空 evidence 未以完整文本出现在五份产物中；
- 五份产物未命中连接、账号、密码或环境变量等敏感模式。

复核结果：`ARTIFACT_RECHECK=PASS`。

## 5. 清理与隔离边界

- 只读复核两个评测容器均为 `running`，`RestartCount=0`；容器 ID、镜像、命名卷、网络和 loopback 端口映射保持预期。
- 管理 MySQL 容器仍 `running`，`RestartCount=0`，启动时间与先前一致；本步没有通过数据库访问管理库。
- 本步没有创建、停止、删除或重建任何 Docker 容器、卷、网络或镜像。
- SSH 双端口隧道已关闭，本机评测端口监听数复验为 0。
- 两份仓库外临时只读密码文件已逐个删除并复查不存在；空临时目录随后按精确路径删除。
- 删除操作没有使用批处理、递归删除、`prune` 或通配符。
- 清理后评测专用环境变量为 0 项。
- 无凭据全量测试中，真实双库导出测试按环境门控跳过；跳过项没有记为通过。

## 6. 全量测试

```text
JDK 21
评测专用环境变量：未设置

Tests run: 253, Failures: 0, Errors: 0, Skipped: 17
BUILD SUCCESS
Finished at: 2026-11-29T15:35:39+08:00
```

其中 `BirdEvaluationArtifactBundleJdbcSmokeTest` 为 `1 skipped`，原因是真实导出所需环境变量已按清理要求移除。17 个 skipped 均为环境门控测试，不计为通过。

本步相较 8.6b2a 的 249 个测试新增 4 个类型补全单测，实际全量为 253 个，和实际结果一致。

## 7. 证据指纹

### 7.1 代码与输入

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricher.java` | 6,306 | `B5B04D4DFAFE8DE89EE01E2E1D9C95015A3F217E80C48BC9EE3A6E008316F342` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricherTest.java` | 6,833 | `A806393E9DBBB199E32111EC6567117F957560C9E442C172B742A75000E29FAE` |
| `src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java` | 8,181 | `CD8BBF55FE36F5653F4FD66D89C3791F63144104DC00E2DF3E3DF123F0EA7E30` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java` | 16,361 | `B8BD579C0B4C40B6E687F3C88F96295B74FAFF5770C99701281E3AC6FF1D22DD` |
| `eval/datasets/bird/schema/mysql.json` | 76,862 | `5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE` |
| `eval/datasets/bird/subset-20.jsonl` | 13,979 | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |

### 7.2 日志

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `target/s2-step-8.6b2b-export.log` | 13,372 | `59766AE28C05D31B0F6B76EDF50B0A7040567F601C0BAC841F5BAA56BC5B3D0F` |
| `target/s2-step-8.6b2b-parity-diagnostic.log` | 4,204 | `6405221CF0505F18D30F6961ED620334FE3CF51B80622EB5CCFFDDBC11008DBB` |
| `target/s2-step-8.6b2b-unit-fix.log` | 5,310 | `458343CD246E9F50DCDFB5BFB9D63DF020F8F7AD511ACFB74EB6E527257C2AF0` |
| `target/s2-step-8.6b2b-export-r2.log` | 4,966 | `691489CD943D56588B293F7298A6B939C1758FD37950E295C4489B97866BEB73` |
| `target/s2-step-8.6b2b-artifact-recheck.log` | 10,065 | `847DE01DF34F1012B39E41D815EAC09B9799EA1E00E0DA3D86E2CC5D08CDDC77` |
| `target/s2-step-8.6b2b-full-test.log` | 62,634 | `C6A9E9E2CE303495205CF981C3CA97AD76F011987419EC0395D6386F3F78A501` |

## 8. 静态检查与边界

- `git diff --check`：PASS；仅有既有文件的 LF/CRLF 规范化提示。
- `eval/scripts/export-bird-artifacts.ps1` PowerShell AST 语法检查：PASS。
- 五份机器产物与三份人类文档不含 JDBC URL、账号、密码、密码文件路径、本机端口或服务器登录信息。
- 未修改业务入口、`application.yml`、`DodoAgent`、主 DataSource、`SchemaCatalogService`、`benchmark-bird.yaml` 或 Docker 资源。
- 本步完成时 S2 整体尚未结案；S2 已于 2026-11-29 由用户明确验收，当前 `formal_acceptance=true`。

## 9. 未覆盖与限制

- 已于 2026-11-29 验收通过并加入 `confirmed_steps`；本文保留历史记录。
- 没有运行 BIRD 20 题、没有执行 gold SQL、没有调用 LLM、没有计算 EX 或任何正式分数。
- `precheck.json` 是 Bundle 结构检查，不是官方 Schema 逐列对齐明细，也不是 BIRD 比较器结果。
- 官方 EX 候选脚本仍需在 S3 完成条数、异常、超时和连接契约硬化。
- `benchmark-bird.yaml` 的 JOIN、LIMIT、EXPLAIN 仍为 `DRAFT_PENDING_STEP8`。
- 2026-11-29 后续 8.7b2 真实双库测试发现：`EXPLAIN` 预检查在非超时异常上 fail-open；跨库探针的最终拒绝来自执行阶段数据库只读授权，不是 EXPLAIN。该行为作为已知设计和 S3 待优化项记录，不写成 EXPLAIN 已验证通过。
- 本步不是 S2 最终交付；S2 最终隔离与收口见 `eval/reports/S2_STEP_8_7.md`。
- 第三方镜像源只作为传输通道；锁定 digest 命中证明本次内容一致，不证明第三方源长期可用或再分发许可。

## 10. 下一步

本文已验收；S2 已于 2026-11-29 正式验收结案，最终封箱状态见 `eval/reports/S2_STEP_8_7.md`。
