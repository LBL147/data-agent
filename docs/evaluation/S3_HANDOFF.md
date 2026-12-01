# S3 最终 SQL 提交与执行验证

- 状态 `DONE`。理论 1、2 已确认，实操 Step 1–3 已完成，工程验收通过（2026-12-01，Asia/Shanghai）。
- 实验配置为 `eval/config/benchmark-bird.yaml` 与 S2 固定 20 题子集。三题均使用 `deepseek-chat`、temperature 0、最多 8 轮、单题 180 秒。使用对应的 S2 Schema 快照与题面 evidence（存在时）。实际系统提示词、用户提交约定和四工具定义保存在各题 `input.json`。
- 两库均为 MySQL 8.4.0、数据版本 `minidev1024-20261026`，以 `bird_ro` 连接。验证器用同一个只读连接执行每题的预测和 Gold，每条查询 30 秒。Gold 由验证入口读取，模型运行入口仅加载题面和 Schema。

## 逐题结果

| 题号 | 目标库 | 双方完整结果摘要 | 终态／判定 | 作答／验证总耗时（ms） | 记录 |
| --- | --- | --- | --- | ---: | --- |
| 310 | `student_club` | 各 2 行，Fall Budget Review 5 人、Spring Budget Review 0 人，地点均为 Conference Room BA 452 | 已提交，预测／Gold 成功，`true` | 5,627／2,040 | [输入](../../eval/runs/s3-q310-8a521030-167f-43ee-95f5-31049c05be46/input.json) · [提交及工具](../../eval/runs/s3-q310-8a521030-167f-43ee-95f5-31049c05be46/result.json) · [验证](../../eval/runs/s3-q310-8a521030-167f-43ee-95f5-31049c05be46/verification-02970501-1d9e-4e9c-9eda-6eb0c352700e.json) |
| 241 | `formula_1` | 各 1 行，汉密尔顿非冠军场次占 66.20% | 已提交，预测／Gold 成功，`true` | 13,644／4,847 | [输入](../../eval/runs/s3-q241-99f2e51d-e5bb-42ba-ae26-5caca6a3f540/input.json) · [提交及工具](../../eval/runs/s3-q241-99f2e51d-e5bb-42ba-ae26-5caca6a3f540/result.json) · [验证](../../eval/runs/s3-q241-99f2e51d-e5bb-42ba-ae26-5caca6a3f540/verification-c08a21bf-afe7-48cc-a346-2d53b1200025.json) |
| 297 | `student_club` | 各 1 行，`Secured donations to help pay for speaker gifts.` | 已提交，预测／Gold 成功，`true` | 4,823／2,132 | [输入](../../eval/runs/s3-q297-f92a8876-be76-44c2-889f-0efd3293b419/input.json) · [提交及工具](../../eval/runs/s3-q297-f92a8876-be76-44c2-889f-0efd3293b419/result.json) · [验证及固定用例](../../eval/runs/s3-q297-f92a8876-be76-44c2-889f-0efd3293b419/verification-fa18020f-c765-4997-9c4e-fa353b939e11.json) |

本次 3/3 实验执行匹配，错误、不可评分和未运行各 0。总耗时含各自预检，验证记录另列每条 SQL 耗时。第 310 和 297 题的验证总耗时还包含固定用例。此次学习样本为 3 题。

## 验收与判分边界

- 三个真实尝试均通过数据库和账号预检，均保留明确的 `final_sql`、工具记录及独立验证结果。已核对保存的最终 SQL 与模型原回复及判分输入一致。离线回归 11/11 通过，覆盖提交解析与四工具。
- 完整读行测试两边各返回 205 行，前 204 行相同，最后一行分别为 `205` 和 `999`。验证器读到全部行并检出差异。
- 比较器固定测试 4/4 通过。`[A, B]` 与 `[A, A, B]` 判匹配，`NULL` 与 `NULL` 匹配，`NULL` 与字符串 `'NULL'` 判不匹配。MySQL 固定用例用 10 ms 服务端上限触发错误 3024，Gold 仍成功，整对记 `correct=null` 并保留超时原因。
- `bird-jdbc-row-set-v1` 的指标为实验执行匹配。行顺序、重复次数和列别名忽略，列值按位置比较，JDBC 数值按十进制比较。重复次数对逐条出席明细有意义，当前规则无法检出仅重复次数不同的两份结果。第 310 题的出席人数本身是结果列，5 或 0 的数值变化会改变结果集合。
- 官方来源为 manifest 锁定的 `bird-bench/mini_dev` commit `1c49a375e76c471e218564da3f4617513d33e371`。Step 2 已核对三份上游文件 SHA-256，确认其核心比较完整行集合。此处使用本地 JDBC 执行器。

## 复现和交接

在仓库根目录用 JDK 21、Maven 和 PowerShell 运行，按 S2 配置所选目标的本地 SSH 转发和 `bird_ro` 密码文件。`$BirdRoPasswordFile` 指向当前目标的只读密码文件。模型作答需要 `BIRD_EVAL_LLM_API_KEY` 或 `DEEPSEEK_API_KEY`。重评分读取保存的提交，并写入同目录的新验证 JSON。

```powershell
.\eval\scripts\run-bird.ps1 -QuestionId 297 -PasswordFile $BirdRoPasswordFile
.\eval\scripts\run-bird.ps1 -RunPath 'eval/runs/s3-q297-f92a8876-be76-44c2-889f-0efd3293b419/result.json' -PasswordFile $BirdRoPasswordFile
```

重评分可加 `-CheckComparator` 执行四个固定用例，或加 `-CheckCompleteRead` 执行 205 行测试。运行记录保存在本地 `eval/runs/`（Git 忽略）。两个本地转发均已关闭。

已知问题为第 310 题流记录缺一次工具开始事件。该次实际 SQL 可从工具返回查看，原始入参缺失。三题暂无需要人工核查的 Gold 争议。

下一步由用户选择是否进入 S4。S4 将在固定 20 题上用相同数据和验证器比较 Agent 与直接 NL2SQL Baseline。
