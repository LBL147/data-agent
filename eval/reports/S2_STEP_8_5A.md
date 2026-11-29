# S2 Step 8.5a：BIRD annotations 下载与完整性审计

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 目标：按锁定 revision 下载 MySQL annotations，验证文件指纹、JSONL 结构、题号连续性和题库分布
- 边界：不选择 20 题、不连接数据库、不操作 Docker、不调用 LLM、不执行参考 SQL、不修改 Java

## 结论摘要

- 下载 HTTP 状态为 200，文件为 474,422 bytes，SHA-256 与 manifest 锁定值完全一致。
- 文件恰好 500 行；每行均可解析为 JSON，字段集合严格一致，无空问题、空 SQL 或空行。
- `question_id` 共 500 个、全部唯一，按文件顺序严格为 0-499。
- 覆盖 11 个 `db_id`，非空 evidence 共 365 行，与 manifest 一致。
- 目标候选题池为 `formula_1=55`、`student_club=37`；本步没有从中选题。
- 原始 annotations 含参考 SQL，仅作为评测侧锁定数据保存；本报告、交接记录和日志均不输出题目或 SQL 正文。

## 来源与文件

锁定来源：

```text
dataset=birdsql/bird_mini_dev
revision=5b256b5a9c17478f06ed6912612e9a14d17065c8
path=data/mini_dev_mysql.jsonl
```

下载 URL：

```text
https://huggingface.co/datasets/birdsql/bird_mini_dev/resolve/5b256b5a9c17478f06ed6912612e9a14d17065c8/data/mini_dev_mysql.jsonl
```

实际落盘：

```text
path=eval/datasets/bird/annotations/mini_dev_mysql.jsonl
size_bytes=474422
sha256=4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6
rows=500
```

下载先写入 `target/s2-step-8.5a/mini_dev_mysql.jsonl.download`，大小和 SHA-256 均通过后才移动到正式路径；临时文件当前不存在。

## 审计方法

使用 Python 3.12.10 标准库逐行解析，不输出题目和 SQL 文本：

- 每行必须是 JSON object，且字段恰好为 `question_id/db_id/question/evidence/SQL/difficulty`。
- `question_id` 必须是整数；所有 ID 唯一，且按文件顺序严格等于 0-499。
- `db_id/question/evidence/SQL/difficulty` 必须是字符串；问题和 SQL 不得为空。
- 统计 `db_id`、非空 evidence、难度、重复问题文本，并计算题号序列、问题文本和 gold SQL 的无正文哈希。

审计 JSON：

```text
path=target/s2-step-8.5a/annotation-audit.json
size_bytes=3779
sha256=202E79D481902B394152E436E1F3EF086AE44543DFC6C8E9B8D23B44E0B260AE
```

## 题库分布

| db_id | 题数 | 非空 evidence | challenging | moderate | simple |
|---|---:|---:|---:|---:|---:|
| california_schools | 49 | 40 | 43 | 5 | 1 |
| card_games | 69 | 54 | 60 | 5 | 4 |
| codebase_community | 31 | 18 | 25 | 5 | 1 |
| debit_card_specializing | 14 | 8 | 14 | 0 | 0 |
| european_football_2 | 31 | 17 | 28 | 3 | 0 |
| financial | 46 | 34 | 44 | 1 | 1 |
| formula_1 | 55 | 41 | 54 | 1 | 0 |
| student_club | 37 | 24 | 33 | 3 | 1 |
| superhero | 50 | 30 | 47 | 3 | 0 |
| thrombosis_prediction | 86 | 73 | 83 | 3 | 0 |
| toxicology | 32 | 26 | 29 | 3 | 0 |
| **合计** | **500** | **365** | **460** | **32** | **8** |

目标候选题池：

```text
formula_1: questions=55, evidence_nonempty=41, difficulty={challenging:54, moderate:1}
student_club: questions=37, evidence_nonempty=24, difficulty={challenging:33, moderate:3, simple:1}
```

难度分布与仓库 README 的 30/50/20 说法不一致；本会话继续以实际数据字段为准，不套用 README 定额。

## 无正文内容指纹

```text
question_id_sequence_sha256=ffe542ecdadbbd6f7d990ff8c6712ca83b1babf9ca572bcfca927a84abbf9060
question_text_sha256=d4cb7d84e5735a26ab7b21c0b0fe50575979bd407f14c43a7dc5dd5f0e8c56c2
gold_sql_sha256=939b29d542d9ca9dc6a4e21a2ba2d3182cdf608e3480710887b193f4977a142a
```

这些 hash 只用于追踪锁定内容，不包含可读的题目或参考 SQL。

## 实际验证

- 下载 HTTP 200，`size_download=474422`。
- 本地大小复核为 474,422 bytes。
- 本地 SHA-256 复核为 `4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6`。
- JSONL 审计通过：500 行、500 个唯一题号、0-499 连续、11 个 db_id、365 条非空 evidence。
- `formula_1=55`、`student_club=37` 与 manifest 已记录题量一致。
- 未读取或执行参考 SQL；仅计算 gold SQL 文本集合的不可逆 SHA-256。

## 未完成与限制

- 本步只完成 annotations 下载与审计，没有选择 20 题。
- 按 `formula_1 10 题 + student_club 10 题` 选择候选、说明选题依据并等待人工确认属于 Step 8.5b。
- 没有验证 gold SQL 是否可执行；这属于后续独立验证器与 gold 健康检查。
- 500 条原始 SQL 未进入 Prompt、Schema 缓存或模型输入；后续加载器必须只暴露题目、evidence 和目标 Schema。
- 没有产生正式 BIRD 分数，`formal_acceptance` 仍为 `false`。

## 验收状态

`ACCEPTED_2026-11-28`

用户已明确回复「验收通过 Step 8.5a」。本步证明锁定 annotations 已按来源 revision 下载且内容结构、题量、指纹和分布通过静态审计，不证明 20 题子集已选择或正式评测完成。
