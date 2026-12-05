session: S6
status: BLOCKED
learning_phase: complete
confirmed_theory_points: [1, 2]
current_step: Step 3 裁决已确认，交接完成
confirmed_steps: [1, 2, 3]
learner_cases: [s6-cal-09, s6-cal-10]
source_batch: eval/runs/S5-step2-20261202-143625-0617
run: eval/runs/S6-step2-20261202
decision_date: 2026-12-02
calibration_decision: 暂不采用 Judge
s7_answer_quality: 未校准
s5_judge_verdicts: null
result: 留出 JSON 10/10、与人工一致 10/10、严重事实错误漏判 0/3。复评判定一致 3/3，2 条有维度分变化
next_action: S7 可汇总已保存的 S4、S5 结果。重新校准时优化 rubric，复评后用独立留出材料验证

## Step 1 产物

- `eval/judge/rubric.yaml` 记录四维评分、弃权、输出结构、模型和门槛。候选模型 `qwen-plus`，温度 0，单答案评分，总预算最多 41 次调用。
- `eval/judge/cases.jsonl` 有 8 条原答、2 条 S5 既有反例和 10 条按 S5 证据构造的样本。按原题分区，同一原题及其衍生样本在同一组。
- `eval/judge/references.jsonl` 保存 20 条已确认的人工参考和学习者的两条独立判定。三条留出严重事实错误为 `s6-hold-03`、`s6-hold-05`、`s6-hold-09`。调用 Judge 时仅提交题目、候选回答和证据。
- 留出门槛为 JSON 可解析 10/10，与人工判定一致至少 8/10，指定严重事实错误漏判 0 条。S5 已于 2026-12-02 验收。

## Step 2 校准

- v1 首轮 10 条均为有效 JSON，判定与人工一致 9/10。`s6-cal-10` 将证据缺失误读成零行，`s6-cal-02` 将漏行误标为严重事实错误。v2 据此明确证据缺失、零行与完整性的评分规则。
- v2 复评与人工一致 10/10，`s6-cal-10` 改判弃权，`s6-cal-02` 的严重错误误标仍存在。冻结 v2 后运行留出集，10 条均符合输出约定，三条指定严重错误均被识别。30 次真实调用均有记录，服务报告 44,981 tokens。
- 结果表 `eval/runs/S6-step2-20261202/step2-review.md`。三轮的原始判定与逐条汇总在同一运行目录的 `calibration/`、`recheck/`、`holdout/`。冻结记录为 `frozen-rubric.yaml` 与 `frozen-settings.json`。服务返回模型别名 `qwen-plus`，本次无具体快照标识。
- 入口为 `python eval/scripts/run-judge.py --run-dir <运行目录> --phase <阶段>`，依次使用 `calibration`、按需 `recheck`、`freeze`、`holdout`。Python 依赖 PyYAML，使用项目 DashScope 配置。

## Step 3 稳定性与偏差

- `s6-cal-08` 稳定通过且四维均为 4。`s6-cal-09` 稳定判失败并标严重，理由均指出 4.30 与证据 4.03 矛盾，证据支持分却从 1 升到 4。两条为同题同证据的短正确答与长错误答。
- `s6-hold-10` 稳定弃权，事实和证据支持均为 null。字段齐全的完整性两次都被给 2 分，与人工参考的 4 分有差异，解释分从 3 变为 2。弃权与已可判断维度低于 3 分同时出现，未遵循 rubric 的失败判定顺序。
- 3 次真实调用均符合输出结构。累计 33 次。对照为 `eval/runs/S6-step2-20261202/stability/comparison.json`，复现使用 `--phase stability`。

## 裁决与 S7 交接

- 用户确认本次暂不采用。最终判定达到预定留出门槛，维度评分仍有波动及规则执行问题。主要依据是 `s6-cal-09` 的证据支持 1 → 4，以及 `s6-hold-10` 的完整性 2 和解释 3 → 2。
- S7 的 Agent 回答质量显示为「未校准」，该维度分数留空。S5 的 8 条真实回答本次均无 Judge verdict，原规则分可从 S5 批次的 `scores.jsonl` 读取。其余维度可按已有结果汇总。
- 下轮 rubric 重点明确证据支持针对候选回答、完整性按题目要求的字段和结论评估，以及弃权与可评分维度的判定顺序。现有样本可复评和回归，修改后用独立留出材料验证。
