# BIRD S2 离线安装校验说明

本目录保存 S2 交付包的离线安装校验结果和复验说明。S2 已于 2026-11-29 由用户明确验收并正式结案。它回答的问题是：

> 当前仓库里的锁定输入、五份机器产物、三份人类文档和 20 题目标映射，是否仍然是已经验收过的那一套字节与结构，并且校验器在文件被篡改时会不会 fail-closed？

它不是数据库运行测试，也不是 BIRD 题目执行测试。

## 1. 适用范围

校验只覆盖：

- 3 个锁定输入的大小和 SHA-256；
- 5 份机器产物的大小和 SHA-256；
- 3 份人类文档的大小和 SHA-256；
- 预检查结果、20 题配额、题号唯一性和 evidence 计数；
- 两个 Schema 快照的结构、hash、表集合和目标一致性；
- 四工具契约和 20 题安全路由映射；
- 题面/evidence 泄漏扫描和连接敏感模式扫描；
- 临时副本篡改测试；
- 两次运行的字节级确定性。

校验明确不覆盖：

- 真实 MySQL 是否正在运行、是否只读、是否仍为目标库；
- SSH 隧道、双目标交替/并发隔离；
- 模型调用、BIRD 题目执行、gold SQL、EX 或官方分数；
- 官方比较器的安装和运行。

因此，`PASS` 只能证明“交付包完整、结构一致、映射完整、篡改会失败”，不能证明“BIRD 评测已经跑通”。

## 2. 文件

- `eval/scripts/verify-bird-s2.ps1`：校验器。
- `eval/datasets/bird/verification/s2-install-check.json`：最近一次正式校验的机器记录。
- `eval/datasets/bird/verification/README.md`：本说明。
- `eval/reports/S2_STEP_8_7A.md`：Step 8.7a 的执行报告、首次失败与修复记录。
- `eval/reports/S2_STEP_8_7.md`：S2 最终交付、验收矩阵和已知风险说明。
- `eval/datasets/bird/verification/s2-final-acceptance.json`：S2 最终验收的机器可读摘要。

校验器不会修改被校验的输入、产物或人类文档。篡改测试只在 `target/` 下的随机临时目录中操作副本。

## 3. 运行方式

在仓库根目录执行：

```powershell
$pwsh = (Get-Command pwsh).Source
& $pwsh -NoProfile -ExecutionPolicy Bypass -File 'eval/scripts/verify-bird-s2.ps1'
```

默认输出路径为：

```text
eval/datasets/bird/verification/s2-install-check.json
```

可选参数：

```powershell
# 只写入另一个输出文件，不覆盖正式记录
-OutputPath 'target/my-check.json'

# 跳过篡改测试，仅用于定位问题；不能作为最终 PASS 证据
-SkipTamperTest
```

## 4. 如何判定

正常通过时：

```text
S2 install check: PASS (14/14 checks passed)
```

进程退出码为 `0`，机器记录满足：

- `status = PASS`
- `ok = true`
- `summary.checks_total = 14`
- `summary.checks_passed = 14`
- `summary.checks_failed = 0`

任一检查失败时，进程退出码为 `1`，`status = FAIL`，失败原因写入对应 `checks[].detail`。不要只看终端最后一行；应同时检查退出码和 JSON 中的 `checks`。

## 5. 14 项检查

| 检查 ID | 验证内容 |
| --- | --- |
| `inputs.locked` | 3 个锁定输入的大小和 SHA-256 与登记值一致 |
| `machine_artifacts.integrity` | 5 份机器产物未被替换或改写 |
| `human_documents.integrity` | 3 份人类文档未被替换或改写 |
| `precheck.result` | 预检查为 `ok=true`、11/11 通过、20 题、10+10、无 mismatch |
| `subset.rows` | 20 行、两库各 10 题、题号唯一、evidence 计数正确、无 SQL/gold 字段 |
| `schemas.parse` | 两个 Schema 快照均可解析 |
| `schemas.formula_1` | `formula_1` 的计数、hash、表集合和目标字段匹配 |
| `schemas.student_club` | `student_club` 的计数、hash、表集合和目标字段匹配 |
| `schemas.cross_target` | 两个目标 hash 不同、表集合不相交，排除串库 |
| `tool_schema.contract` | 恰好四个工具，参数集合正确且禁止额外参数 |
| `target_map.mapping` | 20 题安全路由完整、字段最小化、无题目/evidence/gold 正文 |
| `no_question_or_evidence_leak` | 20 道题面和 14 条非空 evidence 未出现在五份机器产物中 |
| `sensitive_scan` | 产物和文档不含连接串、账号、口令、端口或评测环境变量值 |
| `tamper_detection` | 临时副本被改动一个字节后，子校验必须失败 |

## 6. 篡改测试

篡改测试的流程：

1. 在 `target/` 下创建一个随机临时目录，只复制被校验的文件。
2. 对副本 `eval/datasets/bird/exports/precheck.json` 追加一个空格字节。
3. 用 `-SkipTamperTest` 启动子校验进程，避免递归。
4. 期望子进程退出码非 0、`status=FAIL`，且失败检查为 `machine_artifacts.integrity`。
5. 逐个删除复制的文件和新建目录，再删除临时根目录；不使用递归删除。

篡改测试通过表示校验器不是“无论内容如何都返回 PASS”。正式产物在整个过程中不被修改。

## 7. 确定性

同一份交付包连续运行两次，正式 JSON 的字节和 SHA-256 必须完全一致。Step 8.7a 首次收口时实测：

- 两次退出码均为 `0`；
- 两次输出均为 8,051 bytes；
- 两次 SHA-256 均为 `D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875`；
- 与正式 `s2-install-check.json` 的 hash 相同。

Step 8.7c 在更新三份人类文档后重新实测：

- 两次退出码均为 `0`；
- S2 结案后的最终两次输出均为 8,218 bytes；
- 两次 SHA-256 均为 `562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF`；
- 与正式 `s2-install-check.json` 的 hash 相同。

## 8. 失败时怎么排查

- 先看 `checks[]` 中哪个 `status=FAIL`，不要直接修改期待值。
- `inputs.*` 或 `*.integrity` 失败：先确认文件是否被替换、换行是否被工具改写。
- `schemas.*` 失败：确认 `db_id`、`target_id`、Schema hash 和表集合是否对应正确目标。
- `target_map.mapping` 失败：确认 20 题子集和映射是否仍然 10+10，是否出现串库。
- `sensitive_scan` 失败：定位命中的文件，删除凭据或连接信息；不要把敏感值抄进报告。
- `tamper_detection` 失败：说明校验器可能没有 fail-closed，不能放行。

修复后必须重新运行完整 14 项校验，并重新记录实际 hash。不能只改报告文字，也不能把跳过的检查写成通过。

## 9. 限制

- 本校验不建立 SSH 隧道、不连接数据库、不操作 Docker、不调用模型。
- 本校验不运行 BIRD 题目、不执行 gold SQL、不生成 EX 或正式分数。
- Step 8.7b2 的真实双目标最终隔离已验收；Step 8.7c 已完成工程收口，S2 已于 2026-11-29 正式验收结案。
- `manifest.json` 与三份人类文档已在 Step 8.7c 收口；本校验只验证其字节完整性和结构，不替代人工验收。
- `EXPLAIN` 预检查在非超时异常上 fail-open；本目录的离线校验不验证该运行时行为，跨库/越权兜底来自执行阶段数据库只读授权，S3 需硬化。
