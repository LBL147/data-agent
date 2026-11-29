# BIRD 双目标导出预检查报告

- 来源：`eval/datasets/bird/exports/precheck.json`
- 生成日期：2026-11-29（Asia/Shanghai）
- 机器结果：`ok=true`
- 检查项：11 项，全部 `PASS`
- mismatch 记录：0；`precheck.json` 在无 mismatch 时省略该列表字段，本报告不手写或改写机器结果
- 导出步骤状态：`ACCEPTED_2026-11-29`（Step 8.6b2b）
- S2 整体状态：`ACCEPTED_2026-11-29`（用户明确回复「验收通过 S2。S2 正式结案。」）

## 1. 输入指纹

| 输入 | 大小 | SHA-256 / 结果 |
|---|---:|---|
| 冻结子集 `subset-20.jsonl` | 13,979 bytes | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |
| 子集行数 | 20 | `formula_1=10`、`student_club=10` |
| `formula_1` 快照 | 25,585 bytes | `393FC8FD06D6A1AC36CD73682E62A4A26157511DEB06C79AB31E444DF1DDBE16` |
| `student_club` 快照 | 15,614 bytes | `D53778F41221AB82EEA8B4325A1326A7EBC5F615F8C9948081E53D2866374E22` |
| 四工具 Schema | 2,397 bytes | `FC9673B97DE82AA951165C176AB7DD9D119DAA2352E81CC7174BFA1A199CD31A` |
| 20 题目标映射 | 4,150 bytes | `4FAF84E3D974D84B09DD0C8505DC8E4EB787DEE40F8C79B4A0561CD2881ACA49` |

## 2. 目标结构

| 指标 | `formula_1` | `student_club` |
|---|---:|---:|
| `target_id` | `bird-mini-dev/formula_1` | `bird-mini-dev/student_club` |
| 表数 | 13 | 8 |
| 列数 | 94 | 48 |
| 外键数 | 19 | 8 |
| 有官方描述的字段 | 93 | 48 |
| 有受控样例的字段 | 28 | 37 |
| 样例值总数 | 80 | 106 |
| Schema hash | `84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded` | `aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0` |

两个目标的 Schema hash 不同，目标表集合互不串用。

## 3. 逐项检查

| 检查项 | 结果 | 含义 |
|---|---|---|
| `exactly_two_distinct_targets` | `PASS` | 恰好两个不同目标 |
| `subset_matches_snapshots` | `PASS` | 20 题映射与两个快照的目标和题号一致 |
| `expected_structure` | `PASS` | 表、列、外键和描述计数符合导出预期 |
| `distinct_schema_hashes` | `PASS` | 两个 Schema hash 不同 |
| `schema_artifact_repeatability` | `PASS` | 同一输入重复生成 Schema 产物字节一致 |
| `tool_schema_repeatability` | `PASS` | 四工具 Schema 重复生成字节一致 |
| `target_map_repeatability` | `PASS` | 20 题目标映射重复生成字节一致 |
| `target_map_safe_fields` | `PASS` | 映射只含安全路由字段 |
| `tool_schema_four_tools` | `PASS` | 恰好包含四个白名单工具 |
| `no_connection_details` | `PASS` | 产物不含连接细节 |
| `no_question_or_gold_fields` | `PASS` | 产物不含题目正文、evidence 正文或 gold 字段 |

## 4. 官方 Schema 对齐

`precheck.json` 的 `scope` 是：

```text
artifact-structure-only; database metadata must be verified by the environment-gated export run
```

因此，上表是对 Bundle 结构的检查，不是逐列官方 Schema 对齐明细。逐列对齐已在同一真实、环境门控导出运行中先行完成：对照锁定的 `mysql.json` 检查表/字段集合、列类型、主外键、字段描述、artifact policy、MySQL `8.4.0` 和样例预算；只有该检查 `PASS` 后才允许写出五份产物。本次真实运行通过。

## 5. 样例预算

实际导出满足以下限制：

- 每列最多 3 个样例值。
- 单个样例值最多 30 code points。
- 每个目标总计最多 120 个样例值。
- 拒绝空白值、ISO 控制字符、格式字符和段落/行分隔符。

`formula_1` 实际为 28 列 / 80 个值；`student_club` 实际为 37 列 / 106 个值。

## 6. 解释边界

- 本报告只派生自 `precheck.json` 和同次真实导出结果，没有手工修改 PASS/FAIL。
- 无 mismatch 记录不等于官方 EX 已通过；本步没有运行任何 BIRD 题目或 gold SQL。
- 本报告不包含连接 URL、账号、密码、密码文件路径、本机端口或服务器登录信息。
- `EXPLAIN` 预检查在非超时异常上仍为 fail-open；跨库/越权的最终拒绝来自执行阶段数据库只读授权，不是 EXPLAIN。该行为是已知设计，S3 需补权限类错误测试。
- Step 8.6b2b 已验收；S2 已于 2026-11-29 正式验收结案，最终交付证据见 `eval/reports/S2_STEP_8_7.md`。
