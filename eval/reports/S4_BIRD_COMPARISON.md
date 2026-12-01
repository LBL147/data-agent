# S4 BIRD Mini-Dev 批跑对比

批次 `s4-mini-dev-20`，2026-12-02。实验问题是「给同一个模型相同的题目、evidence 和 Schema，允许查表和试跑 SQL 后，哪些题的判定会变，作答耗时会差多少？」

## 结果

| 组别 | 实验执行匹配 | 两条 SQL 均执行成功 | 判定错误 | 失败／超时／不可评分 | 作答合计 | 验证合计 | 单题入口与验证合计 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Agent | 10/20（50%） | 20 | 10 | 0／0／0 | 70.941 秒 | 36.746 秒 | 136.940 秒 |
| Baseline | 9/20（45%） | 20 | 11 | 0／0／0 | 18.579 秒 | 39.662 秒 | 87.459 秒 |

作答耗时从发起模型交互起计，包含工具调用。入口与验证合计还包含单题预检、准备等环节。两组使用相同的 `deepseek-chat`、temperature 0、固定题集、同题 Schema 和 evidence，起始 system 提示逐字一致。Agent 可用四工具、最多 8 轮，Baseline 一次模型请求。两组作答上限均为 180 秒，每次模型请求最多 1,024 tokens，验证每条 SQL 限时 30 秒。[批次配置](../runs/s4-mini-dev-20/batch.json)

按第 310 题试跑和随后 Agent 在前的顺序执行。`bird-jdbc-row-set-v1` 比较完整行集合，忽略行顺序、重复行和列别名，按列位置比值。每组分母固定为 20，`null` 计入分母。本批判定如下。[20 行配对表](../runs/s4-mini-dev-20/pairs.csv) · [40 条正式记录](../runs/s4-mini-dev-20/results.jsonl)

| 配对 | 题数 | 题号 |
| --- | ---: | --- |
| 双对 | 8 | 268、241、242、322、310、305、300、297 |
| 双错 | 9 | 292、278、277、294、258、246、330、314、296 |
| Agent 独对 | 2 | 307、327 |
| Baseline 独对 | 1 | 282 |

本批共三题判定不同。相对 Baseline，Agent 在第 307、327 题从错变对，作答分别多用 2.677、3.956 秒。第 282 题从对变错，作答多用 4.042 秒。Agent 共多匹配 1 题，20 题作答合计多用 **52.362 秒**。这是固定 20 题各跑一次的观察，工具开放与多轮作答在本实验中一起变化。

## 三道错题与差异

### 第 307 题 · Agent 独对 · 足球活动参与者的会费总额

1. Agent 第一条探针按 `%Football%` 查活动，返回两条同名 `Football game`，两条记录的 `event_id` 不同。第二条探针查收入来源，看到全表有 33 条 `Dues` 收入。
2. Agent 最终先用 `IN` 判断缴费者是否参加过匹配活动，再对会费求和，返回 **1,100**，与参考结果一致。Baseline 直接把收入与出席行连接后求和，返回 **1,400**。
3. 同一笔会费在直接连接时可能对应多条出席记录，因此可能被重复求和。待验证的是哪些交易贡献了 300 的差额，以及 Agent 是否因为探针看到同名活动才选择 `IN`。第二条探针缺开始事件，实际执行的 SQL 与返回行仍保存在工具返回中。[Agent 工具与提交](../runs/s4-mini-dev-20/agent/q307/s4-agent-q307-b3ad2af8-1599-4fca-839f-8e7168f1ade7/result.json) · [Agent 验证](../runs/s4-mini-dev-20/agent/q307/s4-agent-q307-b3ad2af8-1599-4fca-839f-8e7168f1ade7/verification.json) · [Baseline 验证](../runs/s4-mini-dev-20/baseline/q307/s4-baseline-q307-c65507a0-e219-41a3-a338-0ba1e96e8a7b/verification.json)

### 第 282 题 · Baseline 独对 · 2017 赛季最快 Q2

参考结果与 Baseline 都只返回奥地利站的 **Bottas**。Agent 用 `TIME_TO_SEC(q2)` 求最小值并据此筛并列，最终还返回 Vettel、Hamilton 和 Verstappen。Agent 的探针已经显示这四个原始成绩分别为 `1:04.316`、`1:04.772`、`1:04.800`、`1:04.948`。最终 SQL 把不同的原始成绩筛进同一组最小值，导致多出三行。[Agent 探针](../runs/s4-mini-dev-20/agent/q282/s4-agent-q282-e96aadc5-02af-415f-80fe-337339c7cb22/result.json) · [Agent 验证](../runs/s4-mini-dev-20/agent/q282/s4-agent-q282-e96aadc5-02af-415f-80fe-337339c7cb22/verification.json) · [Baseline 验证](../runs/s4-mini-dev-20/baseline/q282/s4-baseline-q282-f7fdc30e-e2f8-439d-805a-b87d0c796cd0/verification.json)

### 第 292 题 · 双错 · 2017 意大利站 Q1 淘汰者

两个最终 SQL 都只用 `q2 IS NULL` 找未参加 Q2 的车手，均只返回 `grosjean`。参考 SQL 还接收 `q2 = ''`，共返回五人。Agent 的探针预览显示了一个 `NULL` 和四个空白 Q2 单元格，对照原始取值可以发现过滤条件漏了一类记录。这次判错来自缺少四行，题目要求的排序由当前比较器忽略。[Agent 探针](../runs/s4-mini-dev-20/agent/q292/s4-agent-q292-21df5164-a110-4282-8da4-cf22a9fdf7fa/result.json) · [Agent 验证](../runs/s4-mini-dev-20/agent/q292/s4-agent-q292-21df5164-a110-4282-8da4-cf22a9fdf7fa/verification.json) · [Baseline 验证](../runs/s4-mini-dev-20/baseline/q292/s4-baseline-q292-a195af46-1374-4e97-b622-2459ef07f88a/verification.json)

## 验收与重算

- 固定 20 题 × 两组，40 个唯一运行 ID，逐题输入、最终提交和验证报告已对齐。各组 20 次均完成，四类配对加总为 20。原始记录保留，补跑为 0。
- 第 292 题落盘后批次停于 3/40，恢复跳过这题并保留原终态，最终产出 40/40。离线核对逐题表与两个模式的原始验证一致。Agent 有 5 个已记录的工具返回缺少对应的开始事件，工具返回可用于复核实际 SQL 和结果。[续跑证据](../runs/s4-mini-dev-20/resume-check.json)
- 在仓库根目录执行 `./eval/scripts/compare-bird-batch.ps1 -RunId s4-mini-dev-20` 重算汇总并生成 `pairs.csv`。运行入口和前序结果见 [S4 交接](../../docs/evaluation/S4_HANDOFF.md)。
