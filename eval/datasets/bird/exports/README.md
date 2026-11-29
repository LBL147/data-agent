# BIRD Mini-Dev 双目标评测产物说明

- 生成日期：2026-11-29（Asia/Shanghai）
- 导出步骤状态：`ACCEPTED_2026-11-29`（Step 8.6b2b）
- S2 整体状态：`ACCEPTED_2026-11-29`（用户明确回复「验收通过 S2。S2 正式结案。」）
- 作用域：`formula_1` 与 `student_club` 两个真实 MySQL 目标
- 正式评测状态：`formal_acceptance=true`；S2 工程接入已正式验收，但尚未执行 BIRD 20 题、gold SQL 或官方 EX
- 下游提示：这些产物可供 S3 设计最终 SQL 提交与独立验证器时使用；S2 验收不表示 BIRD 执行准确率或官方 EX 已通过

## 1. 目录内容

| 文件 | 用途 | 字节 | SHA-256 |
|---|---|---:|---|
| `formula_1.snapshot.json` | `formula_1` 的 Schema 快照，包含表、字段、类型、主外键、官方描述和受控样例 | 25,585 | `393FC8FD06D6A1AC36CD73682E62A4A26157511DEB06C79AB31E444DF1DDBE16` |
| `student_club.snapshot.json` | `student_club` 的 Schema 快照，字段口径同上 | 15,614 | `D53778F41221AB82EEA8B4325A1326A7EBC5F615F8C9948081E53D2866374E22` |
| `bird-four-tools.schema.json` | BIRD Agent 四个只读工具的 JSON Schema | 2,397 | `FC9673B97DE82AA951165C176AB7DD9D119DAA2352E81CC7174BFA1A199CD31A` |
| `subset-20.target-map.json` | 20 道冻结题目的安全路由映射，只保留题号、`db_id`、`target_id`、难度和 evidence 是否存在 | 4,150 | `4FAF84E3D974D84B09DD0C8505DC8E4EB787DEE40F8C79B4A0561CD2881ACA49` |
| `precheck.json` | Bundle 结构、映射、确定性、四个工具和安全字段的机器预检查 | 3,285 | `CA666696FFC3C85E43802D9DBD0445A4DBF3AC45D9CF398954B2CC01EB756477` |

同目录的人类可读报告：

- `README.md`：本文件，说明来源、布局、复验命令和使用边界。
- `precheck-report.md`：由 `precheck.json` 派生的逐项结果说明。

## 2. 锁定来源

- 数据集：`birdsql/bird_mini_dev`。
- 选定的数据 revision：`5b256b5a9c17478f06ed6912612e9a14d17065c8`。
- 官方 Schema 输入：`eval/datasets/bird/schema/mysql.json`，76,862 bytes，SHA-256=`5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE`。
- 冻结子集：`eval/datasets/bird/subset-20.jsonl`，13,979 bytes，SHA-256=`D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12`。
- 运行引擎：MySQL `8.4.0`。
- 采集策略：`metadata-plus-official-descriptions-and-target-samples-v1`。
- 官方 EX 比较器：候选已锁定，但按蓝图仍属 S3 硬化范围，当前不能宣称比较器已验证。

本次导出没有读取或写入参考 SQL。20 题目标映射不含题目正文、evidence 正文、gold SQL、连接 URL、账号、密码或密码文件路径。

## 3. 目标布局

| `db_id` | `target_id` | 表 | 列 | 外键 | 有描述字段 | 有样例字段 / 样例值 | Schema hash |
|---|---|---:|---:|---:|---:|---:|---|
| `formula_1` | `bird-mini-dev/formula_1` | 13 | 94 | 19 | 93 | 28 / 80 | `84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded` |
| `student_club` | `bird-mini-dev/student_club` | 8 | 48 | 8 | 48 | 37 / 106 | `aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0` |

两个目标的表集合互不相同，Schema hash 也不同。20 题映射为 `formula_1=10`、`student_club=10`，题号唯一且顺序完整。

## 4. 预检查的分层含义

本步有两层检查，不能混写：

1. **真实导出前的官方 Schema 对齐检查**
   - 对照锁定的官方 `mysql.json`，逐项检查目标表/字段集合、规范化列类型、主外键、字段描述、artifact policy、引擎版本和样例预算。
   - 该检查在创建或写出五份产物之前运行；任一项不一致都会停止导出。
   - 本次真实运行结果为 `PASS`。

2. **`precheck.json` 中的 Bundle 结构检查**
   - `scope` 明确为 `artifact-structure-only`。
   - 覆盖 20 题映射与快照一致性、两个目标、两个不同 Schema hash、重复生成确定性、四个工具、无连接细节和无题目/gold 字段等 11 项结构检查。
   - 11 项全部为 `PASS`；没有 mismatch 记录。
   - 该文件本身不保存“官方 Schema 的逐列对齐明细”，不能把它解释为官方 Schema 对齐明细或 BIRD EX 预检查。

## 5. 无数据库复验

在仓库根目录运行以下只读命令，可复算产物指纹和核心结构：

```powershell
$dir = 'eval/datasets/bird/exports'
Get-ChildItem -LiteralPath $dir -File |
  Sort-Object Name |
  ForEach-Object {
    "{0}|{1}|{2}" -f $_.Name, $_.Length,
      (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash
  }

$precheck = Get-Content -LiteralPath "$dir/precheck.json" -Raw |
  ConvertFrom-Json
$precheck.ok
$precheck.checks
$precheck.subset_row_count
$precheck.subset_counts_by_db

$map = Get-Content -LiteralPath "$dir/subset-20.target-map.json" -Raw |
  ConvertFrom-Json
$map.row_count
$map.rows | Group-Object db_id | Select-Object Name, Count
```

预期结果：

- 五个文件的字节数和 SHA-256 与本文件第 1 节一致。
- `precheck.ok=True`，11 项 check 全为 `PASS`。
- `subset_row_count=20`，两个 `db_id` 各 10 题。

如需重新生成产物，只能在单独批准的隔离环境中运行：

```powershell
eval/scripts/export-bird-artifacts.ps1 -ExportDirectory eval/datasets/bird/exports
```

该脚本要求 JDK 21、Maven、只读账号、两个 loopback JDBC URL、两个仓库外密码文件和全新的输出路径；任一已有五产物时拒绝覆盖。实际 URL、密码文件路径和服务器登录信息不写入本目录。该命令不是 S3 的评分命令，也不会运行题目或 gold SQL。

## 6. 使用边界

- 这些产物只属于公开 BIRD Mini-Dev 评测链路，不得用于替换 DodoAgent 的认证、会话、Skills、trace 或业务持久化 DataSource。
- 目标必须由可信注册表选择；不得把 `target_id`、`db_id` 或另一库的 Schema 混用。
- Schema 快照中的官方描述和受控样例只供当前目标使用，不得跨 `db_id` 复用。
- 不得把题目正文、evidence、gold SQL 或参考材料注入模型可访问的 Schema、提示词或文件工具。
- `precheck=PASS` 只表示本 Bundle 的结构、映射与安全检查通过；不表示 BIRD 执行准确率或官方 EX。
- `EXPLAIN` 预检查在非超时 `SQLException`/`Exception` 上仍为 fail-open；跨库/越权的最终拒绝来自执行阶段的数据库只读授权，不是 EXPLAIN。该行为是已知设计，S3 需将权限类错误改为 fail-closed 并补测试。
- `benchmark-bird.yaml` 中的 JOIN、LIMIT、EXPLAIN 策略仍为 `DRAFT_PENDING_STEP8`，不得在 S3/S4 中当成已验证能力。

## 7. 当前状态与未完成

- Step 8.6b2b 已于 2026-11-29 验收通过并加入 `confirmed_steps`。
- Step 8.7a 离线安装校验和 Step 8.7b2 真实双库最终隔离已完成并验收；S2 总交付报告已生成，用户已于 2026-11-29 明确验收并正式结案。
- `EXPLAIN` fail-open 与数据库只读授权兜底是已知设计，已列入 S3 待优化项；不得表述为“EXPLAIN 已验证通过”。
- 未调用 LLM、未运行 20 题、未执行 gold SQL、未产生 EX 或任何正式 BIRD 分数。
- 官方比较器的条数、异常、超时和连接契约仍属于后续 S3 工作。
- `benchmark-bird.yaml` 的 JOIN、LIMIT、EXPLAIN 仍为 `DRAFT_PENDING_STEP8`，S3 必须继续硬化。
- 最终收口证据见 `eval/reports/S2_STEP_8_7.md` 和 `eval/datasets/bird/verification/s2-final-acceptance.json`。
