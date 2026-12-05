session: S5
status: DONE
learning_phase: complete
confirmed_theory_points: [1, 2]
current_step: Step 3 已验收
confirmed_steps: [1, 2, 3]
learner_case: s5_03_self_payment_aggregation
cases: eval/datasets/business/cases.jsonl
coverage: eval/datasets/business/coverage.jsonl
identity_variants: eval/datasets/business/identity-variants.jsonl
batch: eval/runs/S5-step2-20261202-143625-0617
result: 40 个独立题，2 个身份变体另计；已实跑 8 题，独立复算 4 条 Gold，3 个规则反例均检出
accepted_by_user: 2026-12-02
next_action: 已进入 S6，复用本批次的回答、规则分和执行证据

## 验收与覆盖

- 40 个 `case_id` 均唯一，有问题、身份、夹具、独立 Gold、来源和规则。SQL 8、权限 10、脱敏 6、计算 6、文件／RAG／图片 6、Skills／联网／图表 4。
- `CalculateTool` 必需 3 题、可选 2 题、不适用 35 题。身份变体单独收录，首批 8 题的题面与原运行请求一致。
- 已实际运行前 8 题，HTTP 200 / Complete 和证据 Schema 均通过。完整 SQL 结果 8/8 匹配，综合评分 4 通过、4 仅回答格式失败。原批次重评分一致。
- 另 32 题均未运行。其中 20 题可用批跑入口选题，10 题有待装载夹具或核对专用链路，2 题缺服务。
- 34 的业务 RAG 启动日志显示 PgVector 未配置，40 的 Tavily API key 未配置。图表端口可连接，真实 MCP 调用待核查；文件上传、图片首次识别和缓存场景也待核查。每题阻塞和下步查什么见覆盖表。
- 三个规则反例都失败于对应检查。包含漏掉 SELF、同金额错归属、工具已打码但回答仍泄露合成原值。反例记录独立于实跑 8 题。
- `agentx_session` 的 S1 已知终态持久化问题仍见于应用日志。8 个独立会话的回答、trace 和工具事件均已保留。

## 独立复算

使用 `eval/datasets/business/recalculate-gold.sql` 在项目业务 MySQL 的只读会话核对了 4 题。

| 题号 | 复算结果 |
| --- | --- |
| 09 | 2005-07-08 共 512 笔，按客户去重后 343 人。 |
| 15 | 211 部门在租赁 1 到 8 中只可见租赁 3，归属用户 20。 |
| 27 | 6935.45 ÷ 16625.07 × 100 = 41.72%。 |
| 37 | 最大租赁日期为 2006-02-14，从该时点向前 30 天有 158 名去重客户。 |

## 复现与交接

- 文件夹具位于 `eval/datasets/business/fixtures/`。专用场景在用例的 `runner` 和 `rule_checks` 标明所需入口及检查。
- 启动本地应用并设置 `DODO_SMOKE_ADMIN_PASSWORD`、`DODO_SMOKE_PASSWORD`。执行 `pwsh -File eval/scripts/run-business.ps1 -JavaHome <JDK 21 路径>` 默认运行前 8 题，或用 `-CaseId` 选单题。
- 执行 `python eval/scripts/score-business.py --cases eval/datasets/business/cases.jsonl --batch <批次目录>` 可重评分。批次的 `scores.jsonl` 含原始回答、实际 SQL、失败规则和 trace ID，`negative-controls.jsonl` 单列反例。
- 学习者第 3 题真实通过。模型提交付款 86、33，实际执行前加 `payment.user_id = 20`，只计入 86，1 笔、4.99。取证目录 `s5_03_self_payment_aggregation/S1-20261202-143744-1972`，`executeSql` span `2128015832490569729`。
