# S4 完整批跑与 Baseline 对比

- 状态 `DONE`。`confirmed_theory_points: [1, 2]`。学习者已确认 Step 1、Step 2 的运行结果，Step 3 汇总、错题复核与工程验收已完成（2026-12-02，Asia/Shanghai）。
- 官方 EX 补做 `DONE`。Agent 10/20、Baseline 9/20，40 条判定与原本地结果逐条一致。[S7 离线汇总](../../eval/runs/s4-mini-dev-20/official-ex/summary.json)。
- 实验问题「给同一个模型相同的题目、evidence 和 Schema，允许查表和试跑 SQL 后，哪些题的判定会变，作答耗时会差多少？」已写入 [S4 运行配置](../../eval/config/s4-bird.json)。
- 复用 S2 的固定 20 题与 Schema，以及 [S3 的单题入口和验证器](S3_HANDOFF.md)。两组均使用 `deepseek-chat`、temperature 0、每次请求 1,024 tokens、作答上限 180 秒。Agent 最多 8 轮、四工具，Baseline 一次请求、工具列表为空。两组保存的 system 提示逐字一致，user 提示仅差 Agent 的工具探索说明。验证器为 `bird-jdbc-row-set-v1`，每条查询限时 30 秒。

## Step 1 第 310 题

| 模式 | 工具 | 统计表达式 | 判定 | 作答／入口总耗时／验证总耗时（ms） | 记录 |
| --- | --- | --- | --- | ---: | --- |
| Agent | 2 次 `executeSql` | `COUNT(DISTINCT a.link_to_member)` | `true` | 4,171／6,657／3,104 | [输入](../../eval/runs/s4-agent-q310-f5fa0b47-f196-4190-978a-bfb39e1f5ba5/input.json) · [提交及工具](../../eval/runs/s4-agent-q310-f5fa0b47-f196-4190-978a-bfb39e1f5ba5/result.json) · [验证](../../eval/runs/s4-agent-q310-f5fa0b47-f196-4190-978a-bfb39e1f5ba5/verification-f417192c-b1ce-49c4-995c-c94e74eae7a7.json) |
| Baseline | 0 次 | `COUNT(a.link_to_member)` | `true` | 2,031／4,484／1,879 | [输入](../../eval/runs/s4-baseline-q310-a3e477fd-e0e0-4ecd-a34d-4ae1220b4fb6/input.json) · [提交](../../eval/runs/s4-baseline-q310-a3e477fd-e0e0-4ecd-a34d-4ae1220b4fb6/result.json) · [验证](../../eval/runs/s4-baseline-q310-a3e477fd-e0e0-4ecd-a34d-4ae1220b4fb6/verification-bf051b30-1e71-4689-bb68-462ab8339bc3.json) |

两组均查出秋季 5 人、春季 0 人，作答耗时差为 Agent 多 2,140 ms。作答计时从模型交互开始，包含工具调用。Agent 流缺一次工具开始事件，该次的实际探针 SQL 和返回行仍可从工具返回复核。31 项定向离线测试通过。连接预检通过，临时转发已关闭。

运行入口 `eval/scripts/run-bird.ps1 -QuestionId 310 -Mode agent` 或 `-Mode baseline`。验证用 `-RunPath <result.json>`。作答和验证均使用已配置的本地转发与只读密码文件。保留这对原始记录，Step 2 在实验配置一致时计入固定 20 题。

## Step 2 顺序批跑与续跑

- 正式批次 `s4-mini-dev-20`。复用第 310 题两次原始运行，新跑每组 19 题，Agent 在前、Baseline 在后。40 条入选记录均有明确终态，覆盖 20 个相同题号。两组预测与 Gold 均执行成功，超时、不可评分和补跑均为 0。已复核 20 对起始系统提示逐字一致，正式分母每组固定为 20。
- 停跑演练在 Agent 第 292 题写入后停于 3/40。恢复后直接跳过该题，运行 ID、终态文件和单次尝试目录均保持一致，最终写入 40/40。离线测试另覆盖找回已保存答案、保留未产出答案的中断记录与区分判定类型。定向测试 33 项通过。
- [批次配置](../../eval/runs/s4-mini-dev-20/batch.json) · [40 条正式记录](../../eval/runs/s4-mini-dev-20/results.jsonl) · [续跑核对](../../eval/runs/s4-mini-dev-20/resume-check.json)。每条正式记录关联输入、模型与工具记录和验证详情。
- 入口 `eval/scripts/run-bird-batch.ps1 -RunId s4-mini-dev-20`。连接沿用 S2 的本地端口 `13307`、`13308` 与两套 `bird_ro` 密码文件环境变量。首次复用试跑时用 `-PilotAgentVerification`、`-PilotBaselineVerification` 传入上表的验证路径。已有批次沿用其配置和第 310 题引用，`-StopAfterNew 1` 用于在新增一条终态后停下。临时连接资源已清理。

## Step 3 对比与验收

- `bird-jdbc-row-set-v1` 实验执行匹配为 Agent **10/20**、Baseline **9/20**。两组各有 20 题的预测与 Gold 均成功执行。双对 8、双错 9、Agent 独对 2（307、327）、Baseline 独对 1（282）。作答合计分别为 70.941、18.579 秒，相差 52.362 秒。验证合计分别为 36.746、39.662 秒。
- 已核对 20 对同题的初始输入、40 条真实终态与原始验证、受控停跑和续跑。离线重算生成相同的逐题表。报告讨论第 307、282、292 题，区分第 307 题的真实工具结果和待验证归因。全批有 5 个工具返回缺对应开始事件，可从返回复核执行的 SQL 和结果。
- `./eval/scripts/compare-bird-batch.ps1 -RunId s4-mini-dev-20` 可离线重算。[配对表](../../eval/runs/s4-mini-dev-20/pairs.csv) · [比较报告](../../eval/reports/S4_BIRD_COMPARISON.md)。

## 补做练习 · 官方 EX 重评分

**BIRD Mini-Dev MySQL 20 题子集 EX**（2026-12-02）

| 范围 | Agent | Baseline | 与原 S4 逐条一致 |
| --- | ---: | ---: | ---: |
| 固定 20 题 | 10/20（50%） | 9/20（45%） | 40/40 |
| `formula_1` | 3/10 | 4/10 | 20/20 |
| `student_club` | 7/10 | 5/10 | 20/20 |

- 40 条预测和 40 次 Gold 查询均执行成功。21 条失分都由结果集合不匹配造成。第 292 题可用来读两套判分证据，Agent 只查到 1 行，Gold 有 5 行，两边都判错。原 SQL 仅查 `q2 IS NULL`，漏掉 4 条 `q2 = ''` 的记录。总体相差一题，两库优势方向相反，结论限于固定 20 题。
- 按 `(mode, db_id, question_id)` 对齐保存的 `final_sql`、原始 Gold 及本地验证。MySQL 标注锁定 `5b256b5a9c17478f06ed6912612e9a14d17065c8`，与发布提交 `20d681f71f4293d720746d788783ba6e5c66a553` 的标注字节一致。上游 `bird-bench/mini_dev` 的 `evaluation/evaluation_ex.py` 锁定 `1c49a375e76c471e218564da3f4617513d33e371`，三个评测文件哈希均与 [manifest](../../eval/datasets/bird/manifest.json) 一致。
- 适配器传入原样 SQL，按 `db_id` 将官方 MySQL 连接路由到 SSH 本机转发的 `127.0.0.1:13307`／`13308`，核验 MySQL 8.4.0 及对应库的 `bird_ro` SELECT 授权。直接调用上游 `execute_model`、`execute_sql` 和 `calculate_ex`，完整行集合相等记 1，行序与重复行忽略，按列位置比较。每对预测和 Gold 共用 30 秒，执行异常或超时记 0。
- [试跑证据](../../eval/runs/s4-mini-dev-20/official-ex/pilot.json)记录 Agent 第 292 题与第 310 题共 1/2 正确。预测与 Gold 的受控异常均得到 MySQL 1054，4 秒对照在执行 Gold 时触发官方超时，随后重复行样例仍正常判对。最初的 250 毫秒预算在连接阶段就耗尽，调长前置对照预算后重做了完整试跑。
- S7 离线读取 [summary.json](../../eval/runs/s4-mini-dev-20/official-ex/summary.json) 的 `groups` 和 `comparison`，可用同目录的 [results.jsonl](../../eval/runs/s4-mini-dev-20/official-ex/results.jsonl) 按题号复算。已离线核对 40 条键、判定、分母和按库汇总。

在独立终端开启 S2 的双端口 SSH 转发，将 `SSH_USER@SSH_HOST` 替换为现有连接信息。

```powershell
ssh -N -o StrictHostKeyChecking=yes -o ExitOnForwardFailure=yes -L 127.0.0.1:13307:127.0.0.1:13307 -L 127.0.0.1:13308:127.0.0.1:13308 'SSH_USER@SSH_HOST'
```

在项目根目录的评分终端，将 `BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE` 和 `BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE` 分别指向现有只读密码文件。首次下载评测源码后按 manifest 核验。

```powershell
python -m pip install PyMySQL==1.1.1 func-timeout==4.3.5 psycopg2-binary==2.9.9
python eval/scripts/run-bird-official-ex.py --check-inputs
python eval/scripts/run-bird-official-ex.py
```

`next_action` 由学习者决定何时进入 S7「统一评分与报告」。
