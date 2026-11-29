# S2 Step 8.5b2：正式 20 题子集冻结

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 审批：用户明确回复「批准执行 Step 8.5b2」
- 目标：把已验收的 20 题候选原样冻结为正式工程子集，并记录稳定映射与指纹
- 边界：本步不导出 Schema、不连接数据库、不操作 Docker、不调用 LLM、不执行参考 SQL

## 结论摘要

- 正式子集已创建：20 行，`formula_1` 10 题、`student_club` 10 题。
- 正式子集与已验收候选文件逐字节一致，未重新选题、未重排、未改写题目或 evidence。
- 正式子集不包含 `SQL` 字段；参考 SQL 不进入子集、manifest、报告或模型输入。
- manifest 已记录 `SELECTED`/`FROZEN`、来源候选、题号映射、目标映射、配额和子集指纹。
- `formal_acceptance` 仍为 `false`；本步不等于 S2 完成、Schema 已导出或已有正式 BIRD 分数。

## 输入

已验收候选：

```text
path=target/s2-step-8.5b1/subset-20.candidate.jsonl
size_bytes=13979
sha256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12
acceptance=ACCEPTED_2026-11-28
```

候选审核报告：

```text
path=eval/reports/S2_STEP_8_5B1.md
size_bytes=13461
sha256=4C22707FF2F5184E77442332DB663B27464B3E9152AE2F2C1405DB9F0B40A8AD
```

锁定 annotations：

```text
path=eval/datasets/bird/annotations/mini_dev_mysql.jsonl
size_bytes=474422
sha256=4012F6AFBCBE12733E64AC563192FF80D87A2664D55F41FE55A3BC71E15CFDC6
```

本步未解析或使用 annotations 中的参考 SQL；该文件仅用于确认锁定输入的指纹未变化。

## 正式子集

```text
path=eval/datasets/bird/subset-20.jsonl
size_bytes=13979
sha256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12
rows=20
unique_question_ids=20
contains_sql_field=false
```

题号映射：

```text
formula_1:
  292, 282, 278, 277, 268, 294, 258, 241, 246, 242
student_club:
  322, 330, 307, 327, 310, 314, 305, 296, 300, 297
```

目标映射：

```text
formula_1 -> bird-mini-dev/formula_1
student_club -> bird-mini-dev/student_club
```

配额：

```text
difficulty: challenging=16, moderate=3, simple=1
evidence: present=14, empty=6
```

字段集合：

```text
question_id, db_id, target_id, difficulty, evidence_present,
question, evidence, selection_stratum, selection_rank, selection_hash
```

## Manifest 更新

```text
path=eval/datasets/bird/manifest.json
size_bytes=17192
sha256=0C4075EF7484E3BF7E8DB1AA5A937699A3F24F9FA9C43630F1D38A0570DB9E8F
selection_status=SELECTED
freeze_status=FROZEN
frozen_at=2026-11-28
formal_acceptance=false
```

manifest 已记录：

- Step 8.5b1 候选来源、验收状态、候选大小和 hash。
- 正式子集路径、大小、hash、行数和无 `SQL` 字段声明。
- `question_ids_by_db`、`target_ids_by_db`、难度/evidence 配额。
- 子集冻结时间、候选一致性、hash 复算和冻结范围。

## 验证结果

- `candidate_to_formal_byte_identity`：PASS；文件内容逐字节一致。
- `formal_subset_size_hash`：PASS；13,979 bytes，SHA-256 与候选一致。
- `formal_subset_jsonl_rows`：PASS；20 行且题号唯一。
- `formal_subset_db_quota`：PASS；两个 `db_id` 各 10 题。
- `formal_subset_target_mapping`：PASS；两个目标映射稳定。
- `formal_subset_no_sql_field`：PASS；字段集合不含 `SQL`。
- `manifest_json_parse`：PASS。
- `manifest_subset_match`：PASS；路径、大小、hash、行数和题号映射一致。
- `annotations_hash_unchanged`：PASS；锁定 annotations 指纹未变化。
- `formal_acceptance_false`：PASS；未声称为正式 BIRD 验收。
- `git_diff_check`：PASS（仅有 LF/CRLF 规范化提示）。

## 限制

- 未导出双库 Schema 或工具 Schema；属于 Step 8.6。
- 未验证参考 SQL 可执行性，也未运行正式 BIRD 评分。
- 未验证交替/并发访问和最终交付包；属于 Step 8.7。
- 本步结果已通过用户验收，但不代表 S2 整体完成。

## 验收状态

`ACCEPTED_2026-11-28`

用户已明确回复「验收通过 Step 8.5b2」。本结论覆盖正式 20 题子集冻结、manifest 选题映射和冻结审计，不表示 S2 整体完成，也不表示已有公开 BIRD 成绩；不得自动进入 Step 8.6。
