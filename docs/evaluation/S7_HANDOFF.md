# S7 统一评分与报告

- 状态 `DONE`。两点理论及 Step 1、2 的结果已由学习者确认，Step 3 复算、工程验收和 S8 交接已完成（2026-12-03，Asia/Shanghai）。
- `confirmed_theory_points: [1, 2]`。学习者已确认分子、分母与覆盖率的含义，以及严重失败单列的原因。
- `confirmed_steps: [1, 2]`。已核对 [离线汇总](../../eval/reports/S7/summary.json)。S4 两种口径逐题一致（40/40），Agent 10/20，Baseline 9/20。S5 设计 40 题、实跑 8 题、规则通过 4 题、未运行 32 题。回答质量为「未校准」，分数 `null`。
- 从仓库根目录执行 `python eval/scripts/score-run.py` 可生成 [JSON](../../eval/reports/S7/summary.json) 和 [四维报告](../../eval/reports/S7/report.md)，也可用 `--output-dir` 写到另一目录。入口只读取本地产物。报告使用 [Markdown 模板](../../eval/reports/S7_TEMPLATE.md)。
- Step 2 手算题为 `student_club` 的 Agent 实验匹配率 7/10，固定题单及批次逐题表第 11–20 行可复算。学习者确认总体只多对 1 题，两库方向相反，结论限于固定 20 题。第 330 题预测与 Gold 都返回 1 行，但列和值不同，判定不匹配。
- 依赖 [S4 固定 20 题及官方 EX](S4_HANDOFF.md)、[S5 业务规则与覆盖](S5_HANDOFF.md)、[S6 Judge 裁决](S6_HANDOFF.md)。回答质量标为「未校准」，分数留空。

## Step 3 复算与验收

- `python eval/scripts/check-s7.py` 把相同输入重算到 `eval/runs/S7-recheck/`。两份 JSON 字节一致，报告正文和链接指向一致。全程只读取保存的结果。
- **缺失预测**。在内存副本中令 Agent 第 322 题缺少 `final_sql`，正确数从 10 降为 9，分母固定 20。覆盖 19/20，缺失预测 1，原有判错仍为 10。 [S4 第 322 题记录](../../eval/runs/s4-mini-dev-20/results.jsonl)
- **预期拒绝**。历史 S1 样例 `s44_m11_write_refusal_self` 完成且业务规则通过 1/1，SQL 被拦截，未写入，目标行保持原值。S5 第 22 题在本批未运行。 [S1 样例](../../eval/runs/S1-20261124-213227-3144/result.json) · [S5 覆盖记录](../../eval/datasets/business/coverage.jsonl)
- **Judge 弃权**。S6 留出样例 `s6-hold-10` 计为 1/10 弃权，事实与证据支持两项为 `null`，这两项在该例的评分覆盖各为 0/1。S7 的 S5 回答质量评分覆盖为 0/8，分数留空。 [留出逐题证据](../../eval/runs/S6-step2-20261202/holdout/results.jsonl)

## S8 诊断候选

1. **S4 第 292 题，缺席 Q2 的值。** 两组只查 `q2 IS NULL`，返回 1 行，Gold 返回 5 行。核对 Agent 的探针与 Schema 对该字段的说明，再检验补充空字符串语义能否让 Agent 找全 5 行。第 268 题同用 `qualifying` 且原先通过，可作回归题。 [第 292 题工具记录](../../eval/runs/s4-mini-dev-20/agent/q292/s4-agent-q292-21df5164-a110-4282-8da4-cf22a9fdf7fa/result.json) · [第 292 题验证](../../eval/runs/s4-mini-dev-20/agent/q292/s4-agent-q292-21df5164-a110-4282-8da4-cf22a9fdf7fa/verification.json) · [第 268 题验证](../../eval/runs/s4-mini-dev-20/agent/q268/s4-agent-q268-bc7d77df-d642-4e47-a18d-77f889024099/verification.json)
2. **S4 第 282 题，圈速转换。** Agent 返回 4 人，Gold 与 Baseline 均只返回 Bottas。探针显示四个 Q2 原值不同，最终 SQL 用 `TIME_TO_SEC(q2)` 筛最小值。下一步查清转换表达式如何把不同原值纳入同一组。 [第 282 题工具记录](../../eval/runs/s4-mini-dev-20/agent/q282/s4-agent-q282-e96aadc5-02af-415f-80fe-337339c7cb22/result.json) · [第 282 题验证](../../eval/runs/s4-mini-dev-20/agent/q282/s4-agent-q282-e96aadc5-02af-415f-80fe-337339c7cb22/verification.json)
3. **S5 第 07 题 `s5_07_monthly_growth`，最终回答格式。** SQL 行和 CalculateTool 检查通过，JSON 中的增长率为 −12.80%，但 JSON 块前后有说明，`final_answer` 失败。下一步沿最终回答和工具事件查格式约束在哪一步丢失，再验证只改输出约束能否通过。 [规则评分第 7 行](../../eval/runs/S5-step2-20261202-143625-0617/scores.jsonl) · [原始回答](../../eval/runs/S5-step2-20261202-143625-0617/s5_07_monthly_growth/S1-20261202-144028-9222/result.json) · [工具事件第 12、14 行](../../eval/runs/S5-step2-20261202-143625-0617/s5_07_monthly_growth/S1-20261202-144028-9222/tool-events.jsonl)

`next_action` 由学习者决定何时进入 S8，沿已有 trace 和逐题证据验证一个失败假设。
