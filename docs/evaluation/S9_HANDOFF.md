# S9 预算、诊断与熔断交接

状态 **已按 v2 验收并交接**。2026-12-07（Asia/Shanghai）。Step 1 完成预算确认，Step 2 完成共享预算和停止证据，Step 3 最终功能矩阵 10/10、F3 单项 3/3。原始严格验收保留 `accepted=false`。独立的 `s9-acceptance-v2` 决策为 `accepted=true`，仅在本次存档批次内接受两项有完整证明且经批准的 S5 数据库地址脱敏。 [版本化验收决策](../../eval/reports/S9_ACCEPTANCE_V2_20261207/decision.json) · [原始严格结果](../../eval/runs/s9-f3-matrix-20261207-150400/acceptance.json) · [S9 蓝图](../EVALUATION_TASKS.md) · [S8 交接](S8_HANDOFF.md)

## Step 1 源码基线

| 检查项 | 已核实的实现与边界 |
| --- | --- |
| 1. `maxRounds` 限制什么 | 评测工厂 `create` 校验 1–100 并传给 ReactAgent，S4 Agent 配置为 8 轮。AgentX 的 `AgentLoopExecutor.scheduleRound` 在正常循环增加轮计数，重试分支沿用同一轮。流式 `finishRound` 在需要继续而达到上限时可进入 `forceFinalStream`，其中另有一次 `ChatClient.stream()`，失败还可进入收尾重试。实际发起的收尾和收尾重试均须纳入统一模型准入与计数。[评测工厂](../../src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java) · [S4 配置](../../eval/config/s4-bird.json) |
| 2. SQL 超时的作用域 | `EvaluationQueryService.execute` 先走 Guard 和 EXPLAIN，再进 `ReadOnlyQueryRunner.execute(DataSource, String)`。预检与正式执行各有自己的连接获取过程，评测连接池等待上限为 5 秒。EXPLAIN Statement 设 5 秒，正式 Statement 在取到连接后设 `setQueryTimeout`，默认 30 秒。分别计时连接获取、EXPLAIN、正式 Statement 的 `executeQuery`、返回后的 `ResultSet` 读取转换及退避。驱动在 `executeQuery` 返回前已完成的等待归在该段。整次 SQL 工具调用用外层跨度计累计预算，子段用于定位耗时。[查询执行器](../../src/main/java/com/pangruixin/llm/mentor/agentx/service/ReadOnlyQueryRunner.java) · [评测 SQL 流程](../../src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryService.java) · [EXPLAIN](../../src/main/java/com/pangruixin/llm/mentor/agentx/service/ExplainPrecheckService.java) · [评测连接池](../../src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceFactory.java) |
| 3. 内部重试是否重获时间 | 执行器最多初次加两次重试。每次重新取连接、创建 Statement、设同一个 `timeoutSeconds`，退避 500、1,000 ms。`classify` 只把 `08xxx` 和 `40001` 归为可重试，异常被称为“超时”本身还不足以确定分类。返回的执行器耗时从循环前开始，含内部尝试和退避。后续须在每次尝试和退避边界重算余量。[查询执行器](../../src/main/java/com/pangruixin/llm/mentor/agentx/service/ReadOnlyQueryRunner.java) |
| 4. 模型请求超时及取消 | BIRD 使用 `deepSeekChatModel` 的 90 秒 `responseTimeout`，业务使用 `buildChatModel` 的 300 秒。同一 Reactor Netty 客户端用于 RestClient 和 WebClient，其 `HttpClientOperations` 使用 `ReadTimeoutHandler` 处理响应读取间隔。BIRD `withinAnswerTime` 另有答题流计时，位于题目准备之后。已证实有传输读取时限和本地订阅停止接口，单请求绝对截止的共享传播、供应商是否停止计算及计费均待验证。[BIRD 客户端](../../src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentRealModelSmokeTest.java) · [业务客户端](../../src/main/java/com/pangruixin/llm/mentor/agentx/DodoAgent.java) · [单题入口](../../src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdSingleQuestionIT.java) |
| 5. 现有 Runner 计时 | S1 `run-eval.ps1` 保存 `started_at/ended_at/duration_ms`，累计算入预检、登录和取证。HTTP `WallTimeSeconds` 用于 SSE 请求等待，JSON 模式的 `Receive-JsonAnswerSse` 对本地 HTTP 读流使用取消令牌。BIRD `runQuestion` 的 `duration_ms` 从准备配置和目标前的 `nanoTime` 计到写 `result.json` 前，S4 模式另存 `answer_duration_ms`。`BirdBatchIT` 在单题作答返回后执行独立评分并保存 `verification_duration_ms`。S9 口径还需补齐单调截止、墙钟起止和终态后的清理耗时。[S1 Runner](../../eval/scripts/run-eval.ps1) · [SSE 等候](../../eval/scripts/sse-answer.ps1) · [BIRD 单题](../../src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdSingleQuestionIT.java) · [BIRD 批次](../../src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdBatchIT.java) |
| 6. 工具数与内部尝试 | S8 可用 SSE 的工具调用 ID 及 `TOOL` span 计已观察的工具开始和结束，用 `LLM` span 看已观测的模型活动。BIRD 工厂关闭框架 trace，`streamAgent` 保存收到的工具开始/结束及完成事件中的 token。SQL 内部重试只有执行器中的 debug 日志，S8/BIRD 标准结果缺按调用关联的逐次 JDBC 事件。已有历史 JDBC 次数与重试记未知，新增评测侧计数。 |
| 7. 中断与恢复 | 业务 `GET /agent/stop` 调用 `DodoAgent.interrupt`，使用共享的 `AgentTaskManager.interrupt` 处置已登记的本地订阅并触发中断处理。AgentX `ReactAgent.stopStream` 也可经 `stopTask` 处置所登记的订阅。BIRD 当前以 `RunnableParams.empty()` 启动作答流，Runner 缺少自己的会话取消映射。外层 Flux 清理可移除登记，内部订阅、阻塞 JDBC 和远端模型结束需各自取证。当前 JDBC 执行器没有外部持有的活动 Statement 取消接口。[业务停止入口](../../src/main/java/com/pangruixin/llm/mentor/agentx/controller/AgentController.java) · [业务 Agent](../../src/main/java/com/pangruixin/llm/mentor/agentx/DodoAgent.java) |

框架证据来自与 S8 验收包内字节一致的 `spring-ai-agentx-core-1.0.1-M2.jar`，SHA-256 为 `c596ad97ccb41f189cee77a04b6965d2be15dd763d06fff4865a22171b38fcef`。用 JDK 21 的 `javap -p -c -classpath <实际依赖文件> <类名>` 可复核上述内部方法。审查时 Reactor Netty HTTP 为 1.2.10，MySQL Connector/J 为 8.0.33。Step 3 修复后，S9 入口通过 `-Ps9-eval` 使用 9.4.0。一处 `SimpleRetryPolicy(1)` 出现在 BIRD 客户端的 RetryTemplate 设置中，已核验模型类的同步调用使用该模板。框架和传输层尝试仍各自取证。

可直接复用串行调度与运行工件、AgentX 轮限、各层现有超时、只读目标、SQL 错误分类和本地停止入口。后续最小新增范围为每题预算状态与准入、实际调用和内部尝试计数、重复错误判定、停止及资源状态证据、独立故障夹具。学习实验先用一份评测专用配置。

## 真实 Trace 练习参考

讲解时先让学习者计算，之后用这组值核对。S8 回归第 28 题的 Run ID 为 `S1-20261205-153951-5260`。Runner 开始与结束为 15:39:53.4075652、15:40:26.3348841（UTC+08:00），记录耗时 **32.927 秒**。9 个 LLM span 合计 **5.715 秒**，8 个 SSE 工具调用中有 1 个 `executeSql`，对应 span **0.793 秒**。Trace 窗口为 **8.022 秒**。用假设的 180 秒减去 Runner 耗时，整题剩余 **147.073 秒**。JDBC 尝试与内部重试次数在这份存档中均为**未知**。工具 span 可含 Guard、预检和连接等工作的耗时。[第 28 题结果](../../eval/runs/S8-full-regression-20261205-4217f79/comparable/s5_28_average_per_paying_day/S1-20261205-153951-5260/result.json) · [Trace](../../eval/runs/S8-full-regression-20261205-4217f79/comparable/s5_28_average_per_paying_day/S1-20261205-153951-5260/trace.jsonl)

29 道 S8 回归题的 Runner 耗时 P50／P90／最大为 33.016／37.910／45.533 秒，模型轮次观测 P50／P90／最大为 8／10／16。第 5 题通过用了 12 个 LLM span，第 7 题失败用了 16 个。BIRD S4 20 道 Agent 记录的 `duration_ms` P50／P90／最大为 4.576／6.657／10.127 秒，`answer_duration_ms` P90 为 4.835 秒，独立评分另记。S4 的 180 秒配置用于答题流。推导 S9 整题阈值时用 BIRD 同链路样本，标注历史计时范围和样本量。[S8 逐题统计](../../eval/runs/S8-full-regression-20261205-4217f79/comparison.csv) · [BIRD 逐题统计](../../eval/runs/s4-mini-dev-20/results.jsonl)

## 已确认的配置

- 整题 20 秒，从题目专属准备前至结果或首个停止原因固定。独立评分从读取作答至判定，落盘和终态后清理另计。15 秒、30 秒是后续对照项，180 秒为初始安全上限参考。
- 模型 8 个框架轮次、9 次逻辑调用、单次绝对限时 15 秒并取整题余量的较小值。收尾及其重试共用全部额度。HTTP 读取间隔 90 秒，实发单独取证。先关闭准入并保存首因，再取消本地在途工作。
- 连接池和 EXPLAIN 各 5 秒，正式 Statement 30 秒，均用整题余量限制。08xxx、40001 最多重试两次，退避 0.5 秒、1 秒。退避后需有一个完整秒。逻辑 executeSql 失败按组计数，第 3 次同组失败熔断，成功归零，换组从 1 计。

## 首轮实跑留档

- 主批五题保留原验收。连续错误与重置通过。两题正常在合成库独立评分通过，第 310 题紧跟熔断，以新 Run ID 引用原试次。仅模型次数耗尽组，首个 503 后 AgentX 已报告安排重试，Runner 将事件当成终态，以 run_failed 结束。仅时间耗尽组实收 8 次并观察到收尾拒绝，有余量组第 9 次被实际发送与接收。 [主批机器结果](../../eval/runs/s9-step3-20261207-005304/acceptance.json)
- SQL 首轮连接中断后抛出 NullPointerException，缺 SQLState，未进入预期重试。新试次补证真实 40001 两次、JDBC 三次尝试、第三次 Statement 超时、本地资源释放和服务端收到 KILL QUERY 后语句不再活跃。第三次语句的服务端终态错误码未知。低余量补证仅一次正式尝试并在余量约 1.160 秒时拒绝退避。 [SQL 服务端补证](../../eval/runs/s9-step3-mysql-terminal-20261207-010323/acceptance.json) · [低余量证据](../../eval/runs/s9-step3-sql-rerun-20261207-010015/acceptance.json)
- 持续分片的请求在约 15.002 秒触发模型绝对超时。本地 HTTP 终态和替身 work_ended 分别保存。真实供应商的远端结束未知，新计时口径下的真实长尾待验证。主批与补证前后历史工件字节一致，S5 两份派生汇总已有存档指纹差异。 [资源核对](../../eval/runs/s9-step3-20261207-005304/resource-audit.json)

## 缺陷修复与复跑

- Runner 现在保留中间错误并读取后续重试。框架重试耗尽、模型逻辑额度耗尽和整题超时各有终态。模型对照首个 503 之后继续执行，实测 8 轮、9 次模型逻辑调用、9 次客户端实发和 9 次替身实收。收尾入口在仍有 7.485 秒时因次数额度耗尽拒绝。JDK 21 编译和 50 项定向测试通过。 [根因与回归](../../eval/runs/s9-diagnosis-20261207-011338/repair-report.md) · [定向测试日志](../../eval/runs/s9-diagnosis-20261207-011338/targeted-tests.log)
- Connector/J 8.0.33 在连接失效后清理语句计时器时抛出 NPE。S9 使用 9.4.0 后，两次断链均返回 `08S01` 并完成两次重试。完整复跑的第三次 Statement 超时异常在整题首因固定约 18 毫秒后返回，仍按原预期 `sql_timeout` 判该样本未通过。低余量组通过，实际仅一次正式尝试。使用相同预算补跑时，慢哈希查询无断链也先触发整题截止。两次 `40001` 后的慢 JOIN 对照在 19.293 秒触发 `sql_timeout`。 [完整矩阵](../../eval/runs/s9-step3-fixed-20261207-012324/acceptance.json) · [SQL 补证](../../eval/runs/s9-step3-fixed-sql-20261207-012811/acceptance.json)
- 五个主样本的两个正常题均有独立评分通过，第 310 题紧接熔断并关联本轮原试次。完整矩阵无停后新调用。MySQL 证据能确认被观察的慢语句已经不再活跃，第三条的精确服务端终态仍为未知。替身实际记录工作结束，HTTP 归还连接池和真实模型供应商的远端工作结束仍为未知。新计时边界下的真实长尾待验证。 [逐题与资源证据](../../eval/runs/s9-step3-fixed-20261207-012324/acceptance-report.md)
- F3 最终在隔离夹具中改用只读范围 JOIN，并对齐第二次断链的注入时刻。两次 `08S01`、原退避和第三次 JDBC 定时取消均有证据。三次单项分别以 229.428、275.940、256.525 毫秒余量固定 `sql_timeout`，完整矩阵同样通过，余量 350.578 毫秒。最终五个主样本、三组强制收尾和其余对照全部通过。原慢哈希查询的诊断和失败试次留存。 [最终完整矩阵](../../eval/runs/s9-f3-matrix-20261207-150400/acceptance-report.md) · [F3 单项核验](../../eval/runs/s9-f3-aligned-20261207-150146/f3-verification.json) · [慢哈希根因与取消证据](S9_SQL_TIMEOUT_DIAGNOSIS.md)

## 最终验收记录

| 项目 | 结论 |
| --- | --- |
| 功能验收 | 完整矩阵 10/10，F3 单项 3/3。两个正常题均通过独立评分，十个用例无停止后或截止后的新调用。 |
| 历史原始字节 | 339/341 精确匹配。两条差异仍作为原始 SHA-256 不匹配保留。 |
| 历史来源核查 | 已签收。两个发布路径各三处数据库地址替换，脱敏前原始、当前和内存还原的 SHA-256 全部留档。 |
| 原始严格验收 | `accepted=false`，保留原机器结果和失败试次。 |
| `s9-acceptance-v2` | `accepted=true`。仅批准 `eval/reports/S5_PRE_S8_20261203/report.md` 与 `eval/reports/S5_PRE_S8_20261203/summary.json` 的已核实转换，无未解释指纹差异。 |

v2 绑定原完整矩阵及原索引、两个路径各自的原始哈希和当前哈希、S8 发布提交 `fdb2d48`、各三处替换和独立哈希证明。其他索引项按原始字节精确核对。现场复核同时验证当前发布 Git 对象和内存还原字节。v2 用独立记录适用本批存档，原 Runner 仍用原始严格规则。 [来源核查报告](S9_HISTORY_FINGERPRINT_AUDIT.md) · [独立 SHA-256 证明](../../eval/runs/s9-history-fingerprint-audit-20261207-151657/s5-provenance-proof.json) · [例外的完整绑定](../../eval/reports/S9_ACCEPTANCE_V2_20261207/decision.json)

第三条 SQL 的精确 MySQL 终态、HTTP 连接是否真正归还连接池、真实模型供应商是否结束远端工作均为**未知**。MySQL 证据确认第三条语句已不再活跃。Trace 记录了本地 JDBC Statement 关闭和连接租约释放，模型替身也记录了工作结束。 [最终资源证据](../../eval/runs/s9-f3-matrix-20261207-150400/acceptance-report.md)

## 复核、复跑与恢复

从仓库根目录离线复核冻结的 v2 决策。命令只读取原始证据并输出两种结果。

~~~powershell
python -X utf8 -B eval/reports/S9_ACCEPTANCE_V2_20261207/verify.py
~~~

从仓库根目录使用 PowerShell，确保 13307、13308 为空闲回环端口。脚本创建并关闭本轮专用 MySQL，模型请求发往回环替身。日常 BIRD 入口通过 `-S9` 启用已确认预算和 S9 驱动。

~~~powershell
$tag = [guid]::NewGuid().ToString('N').Substring(0,8)
python -X utf8 -B eval/scripts/run-s9-validation.py --output "eval/runs/s9-step3-replay-$tag" --previous-batch "eval/runs/s9-f3-matrix-20261207-150400"
$tag = [guid]::NewGuid().ToString('N').Substring(0,8)
python -X utf8 -B eval/scripts/run-s9-validation.py --output "eval/runs/s9-f3-replay-$tag" --cases f3-sql-timeout --previous-batch "eval/runs/s9-f3-matrix-20261207-150400"
~~~

在已准备隔离目标与替身的同一题运行环境中，通过 `run-bird.ps1 -S9 -ResumeFrom` 指定旧 `result.json` 启动新试次。首轮、补证和修复后复跑各自留存。
