# S9 慢 SQL 超时专项根因分析

2026-12-07（Asia/Shanghai）。**原慢 SQL 样本依然未通过。** JDBC 设置 15 秒后，驱动需要通过独立连接发送取消命令，并等原执行路径能够返回异常。完整矩阵第二轮中，整题先固定 `question_timeout`，约 18 毫秒后才观察到第三次 Statement 的 `MySQLTimeoutException`。专项复跑用同一慢查询证明，MySQL 在整题停止前已收到 `KILL QUERY`，本地异常仍在停止后返回。建议只调整 F3 隔离夹具的查询和必要的故障注入时机。当前阶段完成诊断和复跑取证，方案待确认。 [完整矩阵](../../eval/runs/s9-step3-fixed-20261207-012324/acceptance.json) · [专项复跑](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/acceptance.json)

## 第二轮原失败试次

本节只使用 Run ID `s9-q241-f3-sql-timeout-f8a1a73b9796`。表中 `Run ID` 列值指这个完整 ID，`s9-tool-1` 是唯一的 `executeSql` 调用。三次正式 JDBC 尝试由相同的 Call ID 和各自的 `attempt`、`start_sequence` 关联。时间计算使用 Trace 的 `elapsed_ns` 和结果的 `duration_ns`。墙钟统一展示为 2026-12-07 UTC+08:00，仅用于对照服务端记录。结果的 `started_at` 是类字段初始化时的独立墙钟采样，单调起点随后建立。 [Trace 原件](../../eval/runs/s9-step3-fixed-20261207-012324/f3-sql-timeout/s9-q241-f3-sql-timeout-f8a1a73b9796/trace.jsonl) · [result.json](../../eval/runs/s9-step3-fixed-20261207-012324/f3-sql-timeout/s9-q241-f3-sql-timeout-f8a1a73b9796/result.json)

| 序号或来源 | Call ID | 单调经过时间（毫秒） | 墙钟 UTC+08:00 | 事件 |
| --- | --- | ---: | --- | --- |
| 结果／1 | Run ID | 0 / 0.065 | 01:24:32.1702763 / 01:24:32.1714823 | 创建预算与记录 `run_start` |
| 截止定义 | Run ID | 20,000.000 | 约 01:24:52.170 | 题目单调起点加 20 秒 |
| 17 | `5057faed-1` | 2,088.868 | 01:24:34.2600914 | 此题唯一 HTTP 本地交换结束，先于工具调用与整题停止 |
| 21 | `s9-tool-1` | 2,273.561 | 01:24:34.4447996 | `executeSql` 发起 |
| 31／33 | `s9-tool-1` | 2,379.334 / 2,380.282 | 01:24:34.5506358 / 01:24:34.5516445 | 第一次正式尝试取连接／Statement 开始，设 17 秒 |
| 34／37 | `s9-tool-1` | 2,422.541 / 2,423.328 | 01:24:34.5935415 / 01:24:34.5945517 | 第一次 `CommunicationsException`，SQLState `08S01`，标记可重试 |
| 38–39 | `s9-tool-1` | 2,423.407 → 2,936.930 | 01:24:34.5945517 → 01:24:35.1080506 | 退避目标 500 毫秒，记录跨度 513.515 毫秒 |
| 40／42 | `s9-tool-1` | 2,937.147 / 2,942.545 | 01:24:35.1080506 / 01:24:35.1132204 | 第二次正式尝试取连接／Statement 开始，设 17 秒 |
| 43／46 | `s9-tool-1` | 3,019.016 / 3,019.115 | 01:24:35.1898404 | 第二次 `CommunicationsException`，SQLState `08S01`，标记可重试 |
| 47–48 | `s9-tool-1` | 3,019.139 → 4,020.284 | 01:24:35.1898404 → 01:24:36.1914595 | 退避目标 1,000 毫秒，记录跨度 1,001.136 毫秒 |
| 49–50 | `s9-tool-1` | 4,020.522 → 4,025.438 | 01:24:36.1914595 → 01:24:36.1962310 | 第三次正式尝试取连接并成功取得 |
| 51 | `s9-tool-1` | 4,025.795 | 01:24:36.1962310 | 第三次 `executeQuery` 入口，实际设置 15 秒 |
| 结果／52 | Run ID | 20,003.398 / 20,003.968 | 01:24:52.1744675 / 01:24:52.1749758 | 关闭准入并固定 `question_timeout`，随后写 `stop` 事件。最后一次开始是序号 51 |
| 53／54／56 | Run ID | 20,004.235 / 20,004.747 / 20,005.445 | 01:24:52.1755080 / 01:24:52.1760506 / 01:24:52.1765790 | 请求取消 Agent 流／Runner 本地订阅结束／确认信号已发出 |
| 58 | Run ID | 20,020.719 | 01:24:52.1915276 | 本题 JDBC 池关闭完成 |
| 59 | `s9-tool-1` | 20,021.689 | 01:24:52.1925361 | 本地捕获第三次 Statement 的 `MySQLTimeoutException`，关联序号 51 |
| 60／61 | `s9-tool-1` | 20,022.310 / 20,022.697 | 01:24:52.1935444 | 第三次 Statement 关闭和连接租约释放 |
| 62／65／66 | `s9-tool-1` | 20,023.166 / 20,031.854 / 20,032.617 | 01:24:52.1935444 / 01:24:52.2024435 / 01:24:52.2039528 | 记最终 JDBC 失败且不重试，工具沿用 `question_timeout` 并结束 |

前两次 Statement 和连接租约各有释放记录，对应序号 35–36、44–45。原 MySQL 观察以查询标记 `s9_timeout_f3`、服务端连接 ID 和顺序对齐。夹具在 01:24:34.578610、01:24:35.187143 分别记录对连接 16／17 执行了 `KILL CONNECTION`。第三次为连接 18、线程 54，01:24:36.271841 被观察到，01:24:56.814792 首次观察到不再活跃。原库此轮未开启命令日志，缺第三次 `KILL QUERY` 的原试次到达时刻。原 Trace 的 `signal_sent` 指 Agent 流取消。第三次精确的服务端终态、错误码和本地池关闭与异常返回之间的因果关系均为未知。 [原 MySQL 观察](../../eval/runs/s9-step3-fixed-20261207-012324/f3-sql-timeout/mysql-observer.jsonl) · [原夹具设置](../../eval/runs/s9-step3-fixed-20261207-012324/fixture/environment.json)

## 两套计时与根因

- **整题。** `BirdRunBudget` 用 `System.nanoTime` 建立一次绝对截止点，Reactor 调度任务用剩余纳秒数设时，准入也直接查这个截止。第二轮实际关闭准入晚于名义截止 3.398 毫秒。这个值包含唤醒、调度和进入停止逻辑的开销，现有事件无法进一步分摊。 [预算与定时入口](../../src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdRunBudget.java)
- **Statement。** `BirdJdbcExecution.query` 用同一整题截止计算余量，取默认上限 30 秒与余量整秒的较小值，执行前再复核。按序号 51 的时间，余量是 `20,000 − 4,025.7948 = 15,974.2052` 毫秒，所以 JDBC 设置 **15 秒**。从入口算，名义取消时刻约为 19,025.795 毫秒，距整题截止约 **974.205 毫秒**。Connector/J 将秒存成毫秒，并在 `executeQuery` 内部启动自己的相对计时器。计时器到期后，驱动另开连接发送 `KILL QUERY`。MySQL 接收取消命令、执行线程响应、原 JDBC 调用返回和工具固定停止是不同事件。 [Statement 准入](../../src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdJdbcExecution.java) · [JDBC API](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/Statement.html#setQueryTimeout(int)) · [Connector/J 执行代码](https://github.com/mysql/mysql-connector-j/blob/9.4.0/src/main/user-impl/java/com/mysql/cj/jdbc/StatementImpl.java#L1143-L1169) · [Connector/J 计时器](https://github.com/mysql/mysql-connector-j/blob/9.4.0/src/main/core-impl/java/com/mysql/cj/AbstractQuery.java#L202-L228) · [Connector/J 取消任务](https://github.com/mysql/mysql-connector-j/blob/9.4.0/src/main/core-impl/java/com/mysql/cj/CancelQueryTaskImpl.java#L56-L135) · [MySQL KILL 语义](https://dev.mysql.com/doc/refman/8.0/en/kill.html)
+- **实测差值。** 第三次 Statement 本地跨度 `duration_ns` 为 **15,995.890 毫秒**。序号 59 比名义取消晚约 **995.894 毫秒**，比首因固定晚 **18.291 毫秒**，比 `stop` 事件晚 **17.721 毫秒**。整秒向下取整给取消留出了约 974 毫秒，当前记录与正确换算一致。原试次缺独立的驱动计时器启动、唤醒和取消到达事件，无法把 995.894 毫秒精确分摊。它是名义取消到本地观察的差值。MySQL 实际计算时长不能用 JDBC 本地跨度替代。 [原始 Trace](../../eval/runs/s9-step3-fixed-20261207-012324/f3-sql-timeout/s9-q241-f3-sql-timeout-f8a1a73b9796/trace.jsonl)
+- **首因。** `stop` 在同步区固定首因、关闭准入，再请求取消。SQL 超时要经执行器清理、异常分类和工具报告才能进入 `countSqlResult`。序号 52 时第三次 Statement 仍在途。晚到的序号 59、62 补充异常和清理证据，序号 65 与结果继续保留 `question_timeout`。首因固定符合当前规则。 [工具端终态](../../src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java) · [执行与重试](../../src/main/java/com/pangruixin/llm/mentor/agentx/service/ReadOnlyQueryRunner.java)

## 专项复跑与可重复性

沿用两个现有夹具，利用 SQL 补证模式在隔离库启用 MySQL 命令日志。该批次使用新 Run ID。原 F3 的查询、两次断链注入、预算和验收条件照旧。诊断批次仅跑 SQL 两项。 [本次计划](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/test-plan.json) · [MySQL 命令日志](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/fixture/mysql-general.log)

- **原慢哈希复现。** Run ID `s9-q241-f3-sql-timeout-585845336868`，Call ID `s9-tool-1`。第三次 Statement 用 15 秒，MySQL 在 01:47:02.906093 记录连接 13 的 SELECT，01:47:17.910418 收到 `KILL QUERY 13`。MySQL 两条命令日志相隔 **15.004325 秒**。取消到达比同机墙钟记录的 `stop` 早约 **835 毫秒**，本地异常仍在停止后约 **15.267 毫秒**出现。观察器在收到取消约 **3.797 秒**后首次看到线程 49 的语句不再活跃。命令日志已确认取消到达及时，原 JDBC 调用结束和服务端观察结束仍各有自己的时刻。 [复现 Trace](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/f3-sql-timeout/s9-q241-f3-sql-timeout-585845336868/trace.jsonl) · [复现 MySQL 观察](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/f3-sql-timeout/mysql-observer.jsonl)
+- **查询形状对照。** Run ID `s9-q241-sql-signal-retries-7a59f1edab82`，Call ID `s9-tool-1`。现有补证夹具两次服务端 `40001` 后执行慢 JOIN，第三次同样设置 15 秒。MySQL 收到 `KILL QUERY 17` 后约 **5 毫秒**观察到本地异常、约 **44 毫秒**首次观察到语句不再活跃。Run 在 **19.234 秒**固定 `sql_timeout`，剩余约 **766 毫秒**。上轮无断链的同类慢哈希查询也先触发整题停止。对照支持选择可及时响应取消的查询。JOIN 对照用 `40001`，其结果不代替主样本的 `08S01` 证据。 [JOIN Trace](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/sql-signal-retries/s9-q241-sql-signal-retries-7a59f1edab82/trace.jsonl) · [JOIN 服务端观察](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/sql-signal-retries/mysql-observer.jsonl) · [上轮无断链对照](../../eval/runs/s9-step3-fixed-sql-20261207-012811/acceptance.json)

现有哈希场景**无法稳定验证 `sql_timeout` 优先**。在 20 秒整题限制下，正式 Statement 上限取剩余整秒后，名义取消与整题截止之间最多只差不到 1 秒。查询需要持续到名义取消，同时驱动、服务端和工具还需及时报告异常。这组条件在旧夹具里没有稳定余量，单凭两个截止点无法判定整题必然先到。已观测的慢 JOIN 说明相同预算下，真实 JDBC 超时可以先固定首因。

## 最小修复方案

1. 只在 `eval/scripts/run-s9-validation.py` 拆出 F3 的查询分支。复用隔离库中的合成表与已有对照验证过的只读 `SUM` 和范围 JOIN 形状。F3 保留同一个查询标记、前两次真实 `KILL CONNECTION`、`08S01` 断链断言、0.5 秒与 1 秒退避。第三次交给 JDBC 定时器触发真实超时。原哈希查询继续供低余量和诊断对照使用。 [模型替身与故障注入](../../eval/scripts/run-s9-validation.py)
2. 在 F3 的隔离 MySQL 保留命令日志。先验证 JOIN 通过原 Guard 和 EXPLAIN、足够慢且能快速响应取消。若实际第三次入口贴近整秒边界，才用现有故障观察器对第二次断链时刻做小幅夹具侧对齐。目标是在整题单调起点之后某个整秒刚过时开始第三次 Statement，给 JDBC 的取消、回传和工具分类留出可观测余量。以真实 Trace 测量余量。只控制故障注入，不修改时钟、设置额外 SQL 超时或生成假的异常。
3. 生产代码当前无需修改。保持 `BirdRunBudget`、`BirdJdbcExecution`、`ReadOnlyQueryRunner`、`BirdEvaluationToolset` 和 `BirdS9ValidationIT` 既有判断及预算。预计直接影响 F3。重点复查与旧哈希查询共用代码的 `jdbc-retry-low-slack` 仍只发起一次正式尝试。确认后先在新 Run ID 下重复跑 F3，再跑完整原矩阵。全部试次按原判定留证。

预期顺序为两次 `08S01` 及各自退避 → 第三次正式 Statement 开始 → MySQL 收到驱动的 `KILL QUERY` → JDBC 在 20 秒内捕获 `MySQLTimeoutException` → 本地 Statement 和连接租约释放、记录最终 JDBC 失败 → 工具固定 `sql_timeout` → 关闭后的 Agent 流取消和终态清理。替身仍实收 1 次。每题仍为 1 次工具、3 次正式 JDBC 尝试和 2 次重试。服务端命令到达与精确终态分别取证，仍按原标准检查没有后续调用。

## 其他验收事项

- 第二轮原第三条 SQL 的精确服务端终态仍为**未知**。
- HTTP 连接是否真正归还连接池和真实模型服务是否结束远端工作仍为**未知**。
- S5 两份派生汇总的历史指纹差异继续计入严格验收。专项复跑比对历史工件变更为 0，隔离 MySQL 退出码为 0。原失败试次继续留存。 [历史指纹证明](../../eval/runs/s9-diagnosis-20261207-011338/history-digest-diagnosis.json) · [诊断批次结果](../../eval/runs/s9-sql-timeout-diagnosis-20261207-014643/acceptance.json)
