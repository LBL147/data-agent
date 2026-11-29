# S2 Step 8.7a：离线安装包与 20 题映射最终校验

- 日期：2026-11-29（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-29`
- 审批：用户明确回复「批准执行 Step 8.7a」
- 验收：用户明确回复「验收通过 Step 8.7a」；已加入 `confirmed_steps`
- 目标：在不连接数据库、不操作 Docker、不调用模型的前提下，验证 S2 交付包完整、可重复校验、篡改会 fail-closed
- 边界：不建立 SSH 隧道、不连接 MySQL、不运行 BIRD 题目、不执行 gold SQL、不生成 EX 或正式分数

## 1. 结论摘要

- 新增 `eval/scripts/verify-bird-s2.ps1`，执行 14 项离线检查。
- 修复两个校验器自身问题后，正式运行结果为 `PASS (14/14 checks passed)`，退出码 `0`。
- 连续两次完整运行均退出 `0`，输出均为 8,051 bytes，SHA-256 均为 `D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875`，字节完全一致。
- 篡改测试通过：向临时副本的 `precheck.json` 追加一个空格后，子校验退出 `1`、状态 `FAIL`，失败检查为 `machine_artifacts.integrity`。
- 正式输入、五份机器产物和三份人类文档未被修改；校验器只读取它们。
- 临时篡改目录已按明确路径逐层清理，未使用递归删除或批量删除。
- 本步已获用户验收；未执行 Step 8.7b 或 8.7c，不宣称 S2 完成。

## 2. 为什么做这一步

前面的 8.6b2b 已经完成真实双库只读导出，并验收通过。但交付包是否仍然完整、20 题是否仍然映射到正确目标、文件被替换后校验器会不会误报通过，需要一个独立于数据库和网络的最终离线检查。

本步要防止三类问题：

- 交付包漏文件、被替换、被换行工具改写；
- `formula_1` 与 `student_club` 的 Schema、表集合或 20 题映射串用；
- 校验器无论输入如何都返回 `PASS`，无法发现篡改。

## 3. 输入与边界

### 3.1 锁定输入

| 文件 | 字节数 | SHA-256 |
| --- | ---: | --- |
| `eval/datasets/bird/schema/mysql.json` | 76,862 | `5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE` |
| `eval/datasets/bird/subset-20.jsonl` | 13,979 | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |
| `eval/datasets/bird/annotations/mini_dev_mysql.jsonl` | 474,422 | `4012F6AFBCBE12733E64AC563192FF80D87A2664D55F41FE55A3BC71E15CFDC6` |

### 3.2 受校验产物

五份机器产物：

- `eval/datasets/bird/exports/formula_1.snapshot.json`
- `eval/datasets/bird/exports/student_club.snapshot.json`
- `eval/datasets/bird/exports/bird-four-tools.schema.json`
- `eval/datasets/bird/exports/subset-20.target-map.json`
- `eval/datasets/bird/exports/precheck.json`

三份人类文档：

- `eval/datasets/bird/exports/README.md`
- `eval/datasets/bird/exports/precheck-report.md`
- `eval/reports/S2_STEP_8_6B2B.md`

本步没有修改这些文件，也没有修改 `manifest.json`、`benchmark-bird.yaml`、生产代码或 Docker 资源。

## 4. 实际执行

正式运行命令：

```powershell
$pwsh = (Get-Command pwsh).Source
& $pwsh -NoProfile -ExecutionPolicy Bypass -File 'eval/scripts/verify-bird-s2.ps1'
```

实际输出：

```text
S2 install check: PASS (14/14 checks passed)
Output: C:\Users\l'b'l\Desktop\dodoAgent\eval\datasets\bird\verification\s2-install-check.json
```

退出码为 `0`。正式机器记录为 `eval/datasets/bird/verification/s2-install-check.json`（8,051 bytes，SHA-256=`D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875`）。

## 5. 首次失败与修复

第一次运行不是一次通过，而是 `FAIL 12/14`。两个失败都来自校验器自身，不是交付包被篡改，也不是数据库问题。

### 5.1 `tool_schema.contract` 误判空参数

根因：

- `listTables` 的 JSON Schema 中 `properties` 为空；
- PowerShell 参数绑定把空集合变成 `$null`；
- 旧版 `Get-StringArray` 把 `$null` 包成含一个空元素的值，导致“零个参数”被误判为“一个空参数”。

修复：

- `Get-StringArray` 显式过滤 `$null` 和空字符串，再返回字符串数组。

该修复没有放宽工具契约，仍然要求恰好四个工具、参数集合精确匹配、`additionalProperties=false`。

### 5.2 `tamper_detection` 清理不完整

根因：

- 临时目录清理只记录了最深层目录；
- 父级空目录未被记录，删除后仍留下空目录；
- `cleanup_ok` 因此为 `False`，篡改测试被正确判为失败。

修复：

- 复制文件时从目标目录逐层向上记录所有新建父目录；
- 清理时按路径长度从深到浅逐个删除；
- 首次遗留的空目录按明确路径逐层删除，没有使用递归删除或批量删除。

修复后重新执行完整校验，结果为 `14/14 PASS`。

## 6. 14 项检查实际结果

| 检查 ID | 结果 | 实际含义 |
| --- | --- | --- |
| `inputs.locked` | PASS | 3 个锁定输入的大小和 SHA-256 全部匹配 |
| `machine_artifacts.integrity` | PASS | 5 份机器产物的大小和 SHA-256 全部匹配 |
| `human_documents.integrity` | PASS | 3 份人类文档的大小和 SHA-256 全部匹配 |
| `precheck.result` | PASS | `ok=true`、11/11、20 题、10+10、无 mismatch |
| `subset.rows` | PASS | 20 行、题号唯一、14 条非空 evidence、无 SQL/gold 字段 |
| `schemas.parse` | PASS | 两个 Schema 快照均可解析 |
| `schemas.formula_1` | PASS | 13 表/94 列/19 外键/93 描述字段，hash 和表集合匹配 |
| `schemas.student_club` | PASS | 8 表/48 列/8 外键/48 描述字段，hash 和表集合匹配 |
| `schemas.cross_target` | PASS | 两个目标 hash 不同、表集合不相交 |
| `tool_schema.contract` | PASS | 四工具名称、参数集合、额外参数禁止规则全部匹配 |
| `target_map.mapping` | PASS | 20 题安全路由完整、字段最小化、两库各 10 题 |
| `no_question_or_evidence_leak` | PASS | 20 道题面命中 0，14 条 evidence 命中 0 |
| `sensitive_scan` | PASS | 8 个文件，连接/账号/口令/端口/环境变量模式命中 0 |
| `tamper_detection` | PASS | 单字节篡改被拒绝，子进程退出 1 |

## 7. 实际锁定值

### 7.1 20 题子集

- 行数：20
- `formula_1`：10 题
- `student_club`：10 题
- 唯一题号：20
- 非空 evidence：14 条
- 空 evidence：6 条
- 难度：challenging=16、moderate=3、simple=1

### 7.2 两个 Schema

| 目标 | 表 | 列 | 外键 | 有描述字段 | 样例列/值 | Schema hash |
| --- | ---: | ---: | ---: | ---: | ---: | --- |
| `formula_1` | 13 | 94 | 19 | 93 | 28 / 80 | `84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded` |
| `student_club` | 8 | 48 | 8 | 48 | 37 / 106 | `aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0` |

两个 Schema hash 不同，表集合完全不相交：

- `formula_1`：circuits、constructorResults、constructorStandings、constructors、drivers、driverStandings、lapTimes、pitStops、qualifying、races、results、seasons、status。
- `student_club`：attendance、budget、event、expense、income、major、member、zip_code。

### 7.3 四工具

恰好四个工具：

- `describeTables`
- `executeSql`
- `listTables`
- `validateSql`

参数集合与 `additionalProperties=false` 契约全部匹配。

## 8. 篡改测试实际结果

```text
status=PASS
tampered_file=eval/datasets/bird/exports/precheck.json
method=append-one-space-byte
child_exit_code=1
child_status=FAIL
failing_check=machine_artifacts.integrity
cleanup_ok=True
```

含义：

- 校验器不是无条件返回 `PASS`；
- 一个空格字节的改动足以触发 hash 完整性失败；
- 子校验明确把 `machine_artifacts.integrity` 标为失败；
- 临时副本和临时目录已清理，正式产物未被触碰。

## 9. 确定性双跑

连续运行两次完整校验：

```text
exit1=0 exit2=0
run1: 8,051 bytes, D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875
run2: 8,051 bytes, D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875
byte_equal=True
```

正式 `s2-install-check.json` 与双跑输出 hash 相同。两个临时 JSON 已在记录后逐个删除；运行日志保留在 `target/` 作为本机证据，不作为仓库交付物。

## 10. 静态检查与清理

- PowerShell AST 解析：0 个语法错误。
- `s2-install-check.json` JSON 解析：`status=PASS`、`ok=true`、14/14。
- `S2_HANDOFF.md` YAML 解析：174 个顶层键，`session=S2`、`engineering_status=IN_PROGRESS`。
- `git diff --check`：退出码 0；仅有既有文件的 LF/CRLF 规范化提示。
- 新增说明文档敏感模式扫描：命中 0。
- 无 `target/s2-step-8.7a-tamper-*` 临时目录残留。
- 未建立 SSH 隧道、未连接数据库、未操作 Docker、未调用模型。

## 11. 交付物指纹

| 文件 | 字节数 | SHA-256 |
| --- | ---: | --- |
| `eval/scripts/verify-bird-s2.ps1` | 39,766 | `AA3CBF52923347785745A8DAB6E551167EB92CB1D305452A751E654284C1207C` |
| `eval/datasets/bird/verification/s2-install-check.json` | 8,051 | `D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875` |
| `eval/datasets/bird/verification/README.md` | 6,256 | `905D2FCC339BF0EC84461F73D57EB342AECE7A3B25D0A5C1DFDA70A91901A291` |
| `target/s2-step-8.7a-verify.log` | 142 | `0053A409D32DCE68CD87670BAD9C23C581959EF04906C72386A190C896FA9D35` |
| `target/s2-step-8.7a-determinism-run1.log` | 130 | `069E6DF53AC88F77D2D0CD30A1747085CB4623E671CABAD70A707CC79B673046` |
| `target/s2-step-8.7a-determinism-run2.log` | 130 | `F0322E7177C4B4A065C83C0C2F86647AFF973580A68F14CDC530B98EC53C75DE` |
| `target/s2-step-8.7a-tamper.json` | 347 | `402A38FDE47A77C470EF73A3AF8D15DD033D88CFF8A8BD5CB9CF487306DAEC6E` |

本报告自身的 hash 由 `docs/evaluation/S2_HANDOFF.md` 记录。

`target/s2-step-8.7a-tamper-child.log` 是子校验的诊断日志，内含随机临时目录路径；每次运行后其字节和 hash 都会变化，因此不列为稳定交付物，也不作为完整性依据。稳定的篡改结论以 `s2-install-check.json` 的 `tamper_test` 字段和 `target/s2-step-8.7a-tamper.json` 为准。

## 12. 边界与未完成

- 本步只验证离线交付包，不证明真实数据库仍在运行、仍为只读或仍对应两个目标。
- 未建立 SSH 隧道，未连接 MySQL，未操作 Docker。
- 未调用模型，未运行 BIRD 20 题，未执行 gold SQL，未生成 EX 或正式分数。
- 未运行官方比较器。
- Step 8.7b（真实双目标最终隔离验证）和 Step 8.7c（S2 总交付验收）均未执行。
- `manifest.json` 与三份人类文档的 pending 文案未在本步收口；留到 8.7c。

## 13. 验收状态

本步状态为 `ACCEPTED_2026-11-29`。用户已明确回复「验收通过 Step 8.7a」，本步已加入 `confirmed_steps`。该验收只覆盖离线安装校验、20 题映射、篡改测试、确定性双跑、说明文档和交接记录，不覆盖 Step 8.7b、Step 8.7c 或 S2 总验收。
