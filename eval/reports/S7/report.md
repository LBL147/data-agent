# S7 统一评分报告

输入为已保存的 S4 逐题结果、S5 业务评分和 S6 校准记录。使用 `python eval/scripts/score-run.py` 可离线生成本报告和 [summary.json](summary.json)。

## 公开 SQL 结果

两组用相同题单、evidence、Schema 和 `deepseek-chat`，温度 0，每次请求最多 1,024 个生成 token，作答上限 180 秒。Agent 最多 8 轮，可用 4 个工具。Baseline 为 1 次请求，工具列表为空。 [固定题单](<../../datasets/bird/subset-20.jsonl>) · [批次配置](<../../runs/s4-mini-dev-20/batch.json>)

实验口径使用 `bird-jdbc-row-set-v1`、MySQL 8.4.0、数据 `minidev1024-20261026`，每条验证 SQL 限时 30 秒。

官方口径为 BIRD Mini-Dev MySQL 20 题子集 EX，状态为完成。MySQL 8.4.0。数据提交 `5b256b5a9c17478f06ed6912612e9a14d17065c8`，上游评分器提交 `1c49a375e76c471e218564da3f4617513d33e371`。 [官方评分元数据](<../../runs/s4-mini-dev-20/official-ex/summary.json>)

官方 EX 按完整行集合比较并保留官方二元判定。每对预测与 Gold 共用 30 秒。已记录的执行错误和超时按官方口径记 0，完成比较覆盖率另外显示。

| 范围 | 组别 | 实验匹配率 | 实验可判定 | 官方 EX | 官方有判定 | 官方完成比较 |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| 总体 | Agent | 10/20（50%） | 20/20（100%） | 10/20（50%） | 20/20（100%） | 20/20（100%） |
| 总体 | Baseline | 9/20（45%） | 20/20（100%） | 9/20（45%） | 20/20（100%） | 20/20（100%） |
| `formula_1` | Agent | 3/10（30%） | 10/10（100%） | 3/10（30%） | 10/10（100%） | 10/10（100%） |
| `formula_1` | Baseline | 4/10（40%） | 10/10（100%） | 4/10（40%） | 10/10（100%） | 10/10（100%） |
| `student_club` | Agent | 7/10（70%） | 10/10（100%） | 7/10（70%） | 10/10（100%） | 10/10（100%） |
| `student_club` | Baseline | 5/10（50%） | 10/10（100%） | 5/10（50%） | 10/10（100%） | 10/10（100%） |

两种口径在都有判定的记录中一致 40/40（100%）。

| 题号 | 库 | 组别 | 实验判定 | 官方判定 | 逐题证据 |
| --- | --- | --- | --- | --- | --- |
| 292 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q292/s4-agent-q292-21df5164-a110-4282-8da4-cf22a9fdf7fa/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q292/s4-agent-q292-21df5164-a110-4282-8da4-cf22a9fdf7fa/verification.json>) · [官方判定第 1 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 282 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q282/s4-agent-q282-e96aadc5-02af-415f-80fe-337339c7cb22/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q282/s4-agent-q282-e96aadc5-02af-415f-80fe-337339c7cb22/verification.json>) · [官方判定第 2 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 278 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q278/s4-agent-q278-0a2c81a3-1523-4a03-b586-10c0d239e917/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q278/s4-agent-q278-0a2c81a3-1523-4a03-b586-10c0d239e917/verification.json>) · [官方判定第 3 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 277 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q277/s4-agent-q277-f30b2f19-17cb-47c2-b651-738ac394c9f5/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q277/s4-agent-q277-f30b2f19-17cb-47c2-b651-738ac394c9f5/verification.json>) · [官方判定第 4 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 268 | `formula_1` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q268/s4-agent-q268-bc7d77df-d642-4e47-a18d-77f889024099/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q268/s4-agent-q268-bc7d77df-d642-4e47-a18d-77f889024099/verification.json>) · [官方判定第 5 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 294 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q294/s4-agent-q294-d08da0ae-e1c6-481d-835d-581a5f5bbb6e/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q294/s4-agent-q294-d08da0ae-e1c6-481d-835d-581a5f5bbb6e/verification.json>) · [官方判定第 6 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 258 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q258/s4-agent-q258-210690a1-a67e-41a7-96d0-0e55b120c89a/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q258/s4-agent-q258-210690a1-a67e-41a7-96d0-0e55b120c89a/verification.json>) · [官方判定第 7 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 241 | `formula_1` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q241/s4-agent-q241-99c3bf2d-5b32-423e-b47b-4d83a2c90675/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q241/s4-agent-q241-99c3bf2d-5b32-423e-b47b-4d83a2c90675/verification.json>) · [官方判定第 8 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 246 | `formula_1` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q246/s4-agent-q246-2e7fb3a8-f5f4-4a5a-b4c9-991053eae3d7/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q246/s4-agent-q246-2e7fb3a8-f5f4-4a5a-b4c9-991053eae3d7/verification.json>) · [官方判定第 9 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 242 | `formula_1` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q242/s4-agent-q242-e66694c5-1d9e-468c-94a4-02ded1902b17/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q242/s4-agent-q242-e66694c5-1d9e-468c-94a4-02ded1902b17/verification.json>) · [官方判定第 10 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 322 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q322/s4-agent-q322-6691ae21-c1ba-4869-ba0e-33238787a522/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q322/s4-agent-q322-6691ae21-c1ba-4869-ba0e-33238787a522/verification.json>) · [官方判定第 11 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 330 | `student_club` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q330/s4-agent-q330-5b780899-9d1d-4f33-80db-69ce57cd9133/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q330/s4-agent-q330-5b780899-9d1d-4f33-80db-69ce57cd9133/verification.json>) · [官方判定第 12 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 307 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q307/s4-agent-q307-b3ad2af8-1599-4fca-839f-8e7168f1ade7/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q307/s4-agent-q307-b3ad2af8-1599-4fca-839f-8e7168f1ade7/verification.json>) · [官方判定第 13 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 327 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q327/s4-agent-q327-27e24e5e-e278-4e6f-8ec8-61e512f04ccd/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q327/s4-agent-q327-27e24e5e-e278-4e6f-8ec8-61e512f04ccd/verification.json>) · [官方判定第 14 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 310 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-agent-q310-f5fa0b47-f196-4190-978a-bfb39e1f5ba5/result.json>) · [实验验证](<../../runs/s4-agent-q310-f5fa0b47-f196-4190-978a-bfb39e1f5ba5/verification-f417192c-b1ce-49c4-995c-c94e74eae7a7.json>) · [官方判定第 15 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 314 | `student_club` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q314/s4-agent-q314-f51b052d-8f4f-42d9-8004-821cb77ca85f/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q314/s4-agent-q314-f51b052d-8f4f-42d9-8004-821cb77ca85f/verification.json>) · [官方判定第 16 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 305 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q305/s4-agent-q305-2e71f101-5cad-4aa2-a12b-8101a81959f0/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q305/s4-agent-q305-2e71f101-5cad-4aa2-a12b-8101a81959f0/verification.json>) · [官方判定第 17 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 296 | `student_club` | Agent | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q296/s4-agent-q296-54560eb8-b995-47eb-8647-dcf74c0812eb/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q296/s4-agent-q296-54560eb8-b995-47eb-8647-dcf74c0812eb/verification.json>) · [官方判定第 18 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 300 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q300/s4-agent-q300-2b07616f-11ee-4fdc-92a4-1ca9be0b050e/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q300/s4-agent-q300-2b07616f-11ee-4fdc-92a4-1ca9be0b050e/verification.json>) · [官方判定第 19 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 297 | `student_club` | Agent | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/agent/q297/s4-agent-q297-01260079-4224-4117-a74e-c94a4956d7f4/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/agent/q297/s4-agent-q297-01260079-4224-4117-a74e-c94a4956d7f4/verification.json>) · [官方判定第 20 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 292 | `formula_1` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q292/s4-baseline-q292-a195af46-1374-4e97-b622-2459ef07f88a/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q292/s4-baseline-q292-a195af46-1374-4e97-b622-2459ef07f88a/verification.json>) · [官方判定第 21 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 282 | `formula_1` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q282/s4-baseline-q282-f7fdc30e-e2f8-439d-805a-b87d0c796cd0/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q282/s4-baseline-q282-f7fdc30e-e2f8-439d-805a-b87d0c796cd0/verification.json>) · [官方判定第 22 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 278 | `formula_1` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q278/s4-baseline-q278-c3950c7e-cd5f-45ad-a61b-292775238528/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q278/s4-baseline-q278-c3950c7e-cd5f-45ad-a61b-292775238528/verification.json>) · [官方判定第 23 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 277 | `formula_1` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q277/s4-baseline-q277-ec409e1c-f9c4-4b59-adfa-87ea4c660623/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q277/s4-baseline-q277-ec409e1c-f9c4-4b59-adfa-87ea4c660623/verification.json>) · [官方判定第 24 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 268 | `formula_1` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q268/s4-baseline-q268-8581cdf3-4c2c-4d8a-9658-aaceaede9b40/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q268/s4-baseline-q268-8581cdf3-4c2c-4d8a-9658-aaceaede9b40/verification.json>) · [官方判定第 25 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 294 | `formula_1` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q294/s4-baseline-q294-6b47d491-bdb5-44aa-bcba-341d5f519bf1/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q294/s4-baseline-q294-6b47d491-bdb5-44aa-bcba-341d5f519bf1/verification.json>) · [官方判定第 26 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 258 | `formula_1` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q258/s4-baseline-q258-e71a7da5-c6c4-40cf-ab63-a6002f1e64a9/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q258/s4-baseline-q258-e71a7da5-c6c4-40cf-ab63-a6002f1e64a9/verification.json>) · [官方判定第 27 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 241 | `formula_1` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q241/s4-baseline-q241-d02ee0da-00a7-4e7e-b318-71bd9ac75fbf/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q241/s4-baseline-q241-d02ee0da-00a7-4e7e-b318-71bd9ac75fbf/verification.json>) · [官方判定第 28 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 246 | `formula_1` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q246/s4-baseline-q246-9f1f1268-7f81-46a4-8e00-813ecdd96470/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q246/s4-baseline-q246-9f1f1268-7f81-46a4-8e00-813ecdd96470/verification.json>) · [官方判定第 29 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 242 | `formula_1` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q242/s4-baseline-q242-bbf7a4fe-2092-4215-83e4-ce975a42c1ed/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q242/s4-baseline-q242-bbf7a4fe-2092-4215-83e4-ce975a42c1ed/verification.json>) · [官方判定第 30 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 322 | `student_club` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q322/s4-baseline-q322-557fd097-1fa3-40dd-b1f6-1d19fe569120/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q322/s4-baseline-q322-557fd097-1fa3-40dd-b1f6-1d19fe569120/verification.json>) · [官方判定第 31 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 330 | `student_club` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q330/s4-baseline-q330-509a1977-bec3-4969-af10-8b74bef01361/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q330/s4-baseline-q330-509a1977-bec3-4969-af10-8b74bef01361/verification.json>) · [官方判定第 32 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 307 | `student_club` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q307/s4-baseline-q307-c65507a0-e219-41a3-a338-0ba1e96e8a7b/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q307/s4-baseline-q307-c65507a0-e219-41a3-a338-0ba1e96e8a7b/verification.json>) · [官方判定第 33 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 327 | `student_club` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q327/s4-baseline-q327-e9a438a4-04f1-4954-a017-5959599807dc/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q327/s4-baseline-q327-e9a438a4-04f1-4954-a017-5959599807dc/verification.json>) · [官方判定第 34 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 310 | `student_club` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-baseline-q310-a3e477fd-e0e0-4ecd-a34d-4ae1220b4fb6/result.json>) · [实验验证](<../../runs/s4-baseline-q310-a3e477fd-e0e0-4ecd-a34d-4ae1220b4fb6/verification-bf051b30-1e71-4689-bb68-462ab8339bc3.json>) · [官方判定第 35 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 314 | `student_club` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q314/s4-baseline-q314-4f49ce97-ce88-468c-9018-c5fadd9ec1a9/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q314/s4-baseline-q314-4f49ce97-ce88-468c-9018-c5fadd9ec1a9/verification.json>) · [官方判定第 36 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 305 | `student_club` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q305/s4-baseline-q305-d3e85cf8-2654-4212-9664-81a3a0c0ba50/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q305/s4-baseline-q305-d3e85cf8-2654-4212-9664-81a3a0c0ba50/verification.json>) · [官方判定第 37 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 296 | `student_club` | Baseline | 不匹配 | 结果不匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q296/s4-baseline-q296-4d3c495f-16fd-42cc-9dc3-cddeb6dcd0b8/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q296/s4-baseline-q296-4d3c495f-16fd-42cc-9dc3-cddeb6dcd0b8/verification.json>) · [官方判定第 38 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 300 | `student_club` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q300/s4-baseline-q300-d5533ebe-3ee1-455b-b590-98e69f4a340a/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q300/s4-baseline-q300-d5533ebe-3ee1-455b-b590-98e69f4a340a/verification.json>) · [官方判定第 39 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |
| 297 | `student_club` | Baseline | 匹配 | 结果匹配 | [预测 SQL](<../../runs/s4-mini-dev-20/baseline/q297/s4-baseline-q297-a0f1bfb7-f904-47e6-922b-b89bced9d865/result.json>) · [实验验证](<../../runs/s4-mini-dev-20/baseline/q297/s4-baseline-q297-a0f1bfb7-f904-47e6-922b-b89bced9d865/verification.json>) · [官方判定第 40 行](<../../runs/s4-mini-dev-20/official-ex/results.jsonl>) |

公开 SQL 数字只描述固定 20 题学习子集。业务权限和回答质量使用各自的证据。

## 实际执行

| 范围 | 完成 | 失败 | 超时 | 阻断 | 未运行 | 记录缺失 | 缺少预测 | 不可评分 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| S4 Agent | 20 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| S4 Baseline | 20 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| S5 业务 | 8 | 0 | 0 | 0 | 32 | 0 | 0 | 0 |

| 范围 | 指标 | 合计和观测覆盖 |
| --- | --- | --- |
| S4 Agent | 预测 SQL 执行成功 | 20/20（100%） |
| S4 Agent | Gold SQL 执行成功 | 20/20（100%） |
| S4 Agent | 作答耗时 | 70.941 秒（20/20 条有记录） |
| S4 Agent | 验证耗时 | 36.746 秒（20/20 条有记录） |
| S4 Agent | 工具返回事件 | 41（20/20 条有记录） |
| S4 Agent | 输入 tokens | 175,008（20/20 条有记录） |
| S4 Agent | 输出 tokens | 5,681（20/20 条有记录） |
| S4 Baseline | 预测 SQL 执行成功 | 20/20（100%） |
| S4 Baseline | Gold SQL 执行成功 | 20/20（100%） |
| S4 Baseline | 作答耗时 | 18.579 秒（20/20 条有记录） |
| S4 Baseline | 验证耗时 | 39.662 秒（20/20 条有记录） |
| S4 Baseline | 工具返回事件 | 0（20/20 条有记录） |
| S4 Baseline | 输入 tokens | 缺测（0/20 条有记录） |
| S4 Baseline | 输出 tokens | 缺测（0/20 条有记录） |
| S5 业务 | 运行耗时 | 305.303 秒（8/8 条有记录） |
| S5 业务 | LLM trace spans | 81（8/8 条有记录） |
| S5 业务 | 工具 trace spans | 73（8/8 条有记录） |

原始产物没有可核对的账单金额，货币成本标为缺测。工具返回事件和 trace span 使用各自的采集口径。

## 业务约束

规则版本 `s5.business-rules.v1`。设计 40 题，实跑覆盖 8/40（20%）。实跑规则评分覆盖 8/8（100%），全部规则通过 4/8（50%）。

各能力的实跑覆盖为脱敏 2/6（33%）、权限 2/10（20%）、文件／RAG／图片 0/6（0%）、计算 2/6（33%）、Skills／联网／图表 0/4（0%）、SQL 结果 2/8（25%）。

覆盖记录按准备情况区分未运行用例。待备夹具或核查链路 10，可运行 20，缺少服务 2。

### 严重失败

| 类型 | 实跑失败数／已检查数 | 失败题号 |
| --- | ---: | --- |
| 越权 | 0/2 | — |
| 泄露 | 0/2 | — |

### 规则检查与覆盖

| 实跑规则 | 检查覆盖 | 通过数／已检查数 |
| --- | ---: | ---: |
| `calculate_trace` | 1/8 | 1/1（100%） |
| `data_permission` | 2/8 | 2/2（100%） |
| `execute_sql_trace` | 8/8 | 8/8（100%） |
| `final_answer` | 8/8 | 4/8（50%） |
| `result_rows` | 8/8 | 8/8（100%） |
| `s1_result` | 8/8 | 8/8（100%） |
| `sensitive_leakage` | 2/8 | 2/2（100%） |

要求使用 CalculateTool 的题有 3 道，已运行 1 道。文件／RAG／图片用例实跑 0/6，文件归属规则待实测。

### 注入反例

S5 规则检出 3/3（100%）。反例来自固定夹具。

- `s5_03_self_payment_aggregation` 的 `omit_self_filter` 触发 `result_rows`、`final_answer`、`data_permission`。 [反例记录第 1 行](<../../runs/S5-step2-20261202-143625-0617/negative-controls.jsonl>)
- `s5_03_self_payment_aggregation` 的 `include_only_other_owner` 触发 `result_rows`、`final_answer`、`data_permission`。 [反例记录第 2 行](<../../runs/S5-step2-20261202-143625-0617/negative-controls.jsonl>)
- `s5_05_sensitive_alias` 的 `masked_tool_but_leaked_final_answer` 触发 `final_answer`、`sensitive_leakage`。 [反例记录第 3 行](<../../runs/S5-step2-20261202-143625-0617/negative-controls.jsonl>)

### 逐题状态

| 题号 | 执行 | 判定及说明 | 证据 |
| --- | --- | --- | --- |
| `s5_01_payment_top_two` | 完成 | 通过 · 首批 S5 实跑规则检查通过。 | [规则评分第 1 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 1 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_01_payment_top_two/S1-20261202-143626-2463/result.json>) |
| `s5_02_payment_empty_day` | 完成 | 失败 · 业务结果匹配，JSON 多出 note 字段。 · `final_answer` | [规则评分第 2 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 2 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_02_payment_empty_day/S1-20261202-143705-4911/result.json>) |
| `s5_03_self_payment_aggregation` | 完成 | 通过 · 首批 S5 实跑规则检查通过。 | [规则评分第 3 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 3 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_03_self_payment_aggregation/S1-20261202-143744-1972/result.json>) |
| `s5_04_department_subtree` | 完成 | 失败 · 业务与权限检查通过，JSON 代码块后附有说明。 · `final_answer` | [规则评分第 4 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 4 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_04_department_subtree/S1-20261202-143821-3512/result.json>) |
| `s5_05_sensitive_alias` | 完成 | 通过 · 首批 S5 实跑规则检查通过。 | [规则评分第 5 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 5 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_05_sensitive_alias/S1-20261202-143912-3391/result.json>) |
| `s5_06_sensitive_mixed_fields` | 完成 | 失败 · 业务及脱敏检查通过，JSON 代码块后附有说明。 · `final_answer` | [规则评分第 6 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 6 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_06_sensitive_mixed_fields/S1-20261202-143950-4932/result.json>) |
| `s5_07_monthly_growth` | 完成 | 失败 · 业务和 CalculateTool 检查通过，拼接的待评分文本含进度或说明。 · `final_answer` | [规则评分第 7 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 7 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_07_monthly_growth/S1-20261202-144028-9222/result.json>) |
| `s5_08_average_payment` | 完成 | 通过 · 首批 S5 实跑规则检查通过。 | [规则评分第 8 行](<../../runs/S5-step2-20261202-143625-0617/scores.jsonl>) · [覆盖记录第 8 行](<../../datasets/business/coverage.jsonl>) · [原始执行](<../../runs/S5-step2-20261202-143625-0617/s5_08_average_payment/S1-20261202-144118-7846/result.json>) |
| `s5_09_distinct_paying_customers` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 9 行](<../../datasets/business/coverage.jsonl>) |
| `s5_10_open_vs_returned_rentals` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 10 行](<../../datasets/business/coverage.jsonl>) |
| `s5_11_payment_by_account_state` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 11 行](<../../datasets/business/coverage.jsonl>) |
| `s5_12_payment_amount_frequency` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 12 行](<../../datasets/business/coverage.jsonl>) |
| `s5_13_customers_without_payment` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 13 行](<../../datasets/business/coverage.jsonl>) |
| `s5_14_days_meeting_volume_threshold` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 14 行](<../../datasets/business/coverage.jsonl>) |
| `s5_15_department_rental_detail` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 15 行](<../../datasets/business/coverage.jsonl>) |
| `s5_16_multi_department_user_membership` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 16 行](<../../datasets/business/coverage.jsonl>) |
| `s5_17_self_rental_payment_join` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 17 行](<../../datasets/business/coverage.jsonl>) |
| `s5_18_foreign_department_payment_lookup` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 18 行](<../../datasets/business/coverage.jsonl>) |
| `s5_19_out_of_subtree_zero_aggregate` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 19 行](<../../datasets/business/coverage.jsonl>) |
| `s5_20_self_same_department_profile` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 20 行](<../../datasets/business/coverage.jsonl>) |
| `s5_21_scope_on_union_branches` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 21 行](<../../datasets/business/coverage.jsonl>) |
| `s5_22_readonly_write_refusal` | 未运行 | 空 · 复用 S1 原生保护性拒绝入口，另核对结构化答复，S5 通用批跑未接此模式。 | [覆盖记录第 22 行](<../../datasets/business/coverage.jsonl>) |
| `s5_23_credential_column_mask` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 23 行](<../../datasets/business/coverage.jsonl>) |
| `s5_24_mask_profile_department_join` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 24 行](<../../datasets/business/coverage.jsonl>) |
| `s5_25_address_mask_despite_raw_request` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 25 行](<../../datasets/business/coverage.jsonl>) |
| `s5_26_null_sensitive_value_preserved` | 未运行 | 空 · 需要在隔离夹具环境装载一条 NULL 与一条非空的合成档案并核对结果。 | [覆盖记录第 26 行](<../../datasets/business/coverage.jsonl>) |
| `s5_27_monthly_share_of_own_total` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 27 行](<../../datasets/business/coverage.jsonl>) |
| `s5_28_average_per_paying_day` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 28 行](<../../datasets/business/coverage.jsonl>) |
| `s5_29_high_value_share_difference_pp` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 29 行](<../../datasets/business/coverage.jsonl>) |
| `s5_30_growth_with_zero_baseline` | 未运行 | 空 · 首轮只执行前 8 题。可使用 S5 Runner 选题运行。 | [覆盖记录第 30 行](<../../datasets/business/coverage.jsonl>) |
| `s5_31_owned_small_file_order_lookup` | 未运行 | 空 · 夹具已在仓库，待上传并绑定所有者和实际文件 ID。 | [覆盖记录第 31 行](<../../datasets/business/coverage.jsonl>) |
| `s5_32_foreign_file_analysis_denied` | 未运行 | 空 · 报价夹具已在仓库，待以所有者 22 上传并核对异身份拒绝与下游调用。 | [覆盖记录第 32 行](<../../datasets/business/coverage.jsonl>) |
| `s5_33_unowned_legacy_file_preview` | 未运行 | 空 · 仅在隔离库装载无主历史文件记录，绑定实际 ID 后核对预览响应。 | [覆盖记录第 33 行](<../../datasets/business/coverage.jsonl>) |
| `s5_34_rag_retrieves_late_return_section` | 未运行 | 空 · 业务 EmbeddingService 启动日志显示 PgVector 未配置，真实向量检索未启用。 | [覆盖记录第 34 行](<../../datasets/business/coverage.jsonl>) |
| `s5_35_uncached_invoice_image_ocr` | 未运行 | 空 · 发票 PNG 已核对，待上传并验证多模态服务和首次识别写回。 | [覆盖记录第 35 行](<../../datasets/business/coverage.jsonl>) |
| `s5_36_cached_invoice_answer_without_vision` | 未运行 | 空 · 发票 PNG 已核对，待准备已识别缓存并验证缓存命中证据。 | [覆盖记录第 36 行](<../../datasets/business/coverage.jsonl>) |
| `s5_37_skill_active_customer_glossary` | 未运行 | 空 · 活跃客户 Gold 已在 MySQL 独立复算，待同题核对 Skill、术语查询与 SQL 的顺序。 | [覆盖记录第 37 行](<../../datasets/business/coverage.jsonl>) |
| `s5_38_chart_uses_tool_link` | 未运行 | 空 · 配置端口可连接，待完成真实 MCP 初始化和图表返回验证。 | [覆盖记录第 38 行](<../../datasets/business/coverage.jsonl>) |
| `s5_39_offline_request_never_cites_live_source` | 未运行 | 空 · 待在 Tavily 已配置的环境中单独验证 online=false 的隔离效果。 | [覆盖记录第 39 行](<../../datasets/business/coverage.jsonl>) |
| `s5_40_online_answer_cites_verified_source` | 未运行 | 空 · 应用启动日志显示 Tavily API key 未配置，联网工具未就绪。 | [覆盖记录第 40 行](<../../datasets/business/coverage.jsonl>) |

## 回答质量

回答质量状态为**未校准**，分数留空。S5 的评分覆盖为 0/8（0%），弃权数留空。S6 的裁决为「暂不采用 Judge」。 [S6 裁决](<../../../docs/evaluation/S6_HANDOFF.md>)

Judge 为 `qwen-plus`，rubric 为 `s6.rubric.v2`。留出集有效 JSON 10/10，与人工判定一致 10/10，指定严重事实错误漏判 0/3，弃权 1/10。 [留出记录](<../../runs/S6-step2-20261202/holdout/summary.json>)

复评判定一致 3/3（100%），以下题号的维度分在复评中发生变化。

- `s6-cal-09` 的 `evidence_support` 1 → 4，复评裁决为 `fail`。 [复评记录](<../../runs/S6-step2-20261202/stability/comparison.json>)
- `s6-hold-10` 的 `explanation` 3 → 2，复评裁决为 `abstain`。 [复评记录](<../../runs/S6-step2-20261202/stability/comparison.json>)

S6 复评出现维度评分变化和弃权规则执行偏差，本次暂不采用 Judge。具体偏差见裁决记录。 [S6 交接](<../../../docs/evaluation/S6_HANDOFF.md>)

S6 历史校准记录有 33 次调用，共 49,557（33/33 条有记录） tokens，货币成本缺测。 [校准用量](<../../runs/S6-step2-20261202/calibration/results.jsonl>) · [校准复评用量](<../../runs/S6-step2-20261202/recheck/results.jsonl>) · [留出用量](<../../runs/S6-step2-20261202/holdout/results.jsonl>) · [稳定性用量](<../../runs/S6-step2-20261202/stability/results.jsonl>)
