# S2 Step 2.2e Java 接入测试报告

- 日期：2026-11-27（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-27`
- 验收：2026-11-27 用户回复「下一步」，据此记为验收通过
- 目标：`bird-mini-dev/formula_1`
- 数据库：MySQL `8.4.0`，容器 `bird_formula1_eval_v2`
- 连接身份：`bird_ro`（只读账号）

## 范围

本步只验证 Java 侧独立只读连接与隔离契约，不修改主 `DataSource`、`DodoAgent`、`ReadOnlyQueryRunner`、`SchemaProvider` 或 `application.yml`。

新增：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTarget.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceFactory.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetJdbcSmokeTest.java`

包名说明：原计划使用 `eval.target`，但仓库 `.gitignore` 中的 `target/` 规则会误忽略该目录；因此改用 `eval.targets`。旧空目录已按明确路径删除，未使用批量删除。

## 连接方式

- 服务器 MySQL 仍只监听 `127.0.0.1:13307`，没有修改 Docker 端口绑定。
- 本地测试使用 SSH 本机转发：`127.0.0.1:13307 -> 服务器 127.0.0.1:13307`。
- Java 使用 `jdbc:mysql://127.0.0.1:13307/formula_1?...`，不直连 `<服务器公网IP>:13307`。
- 只读密码从仓库外的本地临时文件读取；报告不记录密码内容。

## 验证结果

环境：

- JDK `21.0.7`
- Maven `3.8.8`
- MySQL Connector/J `8.0.33`

以下运行均要求 `BIRD_EVAL_*` 已配置、SSH 隧道已开启且仓库外密码文件可读：

聚焦测试：

```text
mvn -Dtest=EvaluationTargetJdbcSmokeTest test
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

全量 Java 测试：

```text
mvn test
Tests run: 80, Failures: 0, Errors: 0, Skipped: 4
BUILD SUCCESS
```

4 个跳过项是既有的 `TraceMigrationIntegrationTest` 和 `TraceWriteHealthProbeIntegrationTest` 环境变量未配置，不是本步失败。

未配置 `BIRD_EVAL_*` 时，本步测试的独立运行结果为：

```text
mvn -Dtest=EvaluationTargetJdbcSmokeTest test
Tests run: 3, Failures: 0, Errors: 0, Skipped: 2
```

其中 2 个需要真实数据库的测试按设计跳过，1 个纯目标定义拒绝测试仍会执行；不能把跳过计为联库通过。

服务器复核：

```text
docker exec bird_formula1_eval_v2 /opt/dii-venv/bin/python /opt/dii-eval/bird-target-smoke.py
SMOKE_EXIT=0
failures=[]
SHA-256=2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903
```

最终复核证据：

- 路径：`/opt/dii-eval/evidence/step-2.2e-final-smoke.json`
- 大小：2,452 字节
- SHA-256：`2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903`
- 容器：`bird_formula1_eval_v2` 仍为 `running`，`restart=unless-stopped`，仅绑定 `127.0.0.1:13307->3306/tcp`
- 临时边界：最终复核后停止 SSH 隧道，实测本地 13307 不再监听；仓库外密码文件按明确路径删除并实测不存在

## 关键断言

- `Connection.isReadOnly()=true`；数据库为 `formula_1`；MySQL 版本为 `8.4.0`；当前用户以 `bird_ro@` 开头。
- 13 张表、94 列、19 个外键；表名集合与公式库已知集合一致。
- `SHOW GRANTS` 只有 `USAGE ON *.*` 和 `SELECT ON formula_1.*`。
- 连接池以客户端只读保护拒绝 `CREATE TABLE`，SQLState 为 `S1009`、错误码为 0。
- 绕过连接池只读标志后，MySQL 账号仍以错误码 `1142` 拒绝 `CREATE TABLE`。
- `mysql.user` 跨库查询以错误码 `1142` 被拒绝。
- `SHOW DATABASES` 不含 `dodo_agentx` 和 `student_club`。
- 目标注册表拒绝未知目标、`13306`、`dodo_agentx` 和公网 host；拒绝发生在建立连接前。
- 测试结束后目标仍为 13 张表，未留下 `__java_eval_write_probe` 表。

## 发现与修正

第一次聚焦测试有 1 个失败：测试预期 MySQL 错误码 `1142`，实际连接池先在客户端以 `S1009`、错误码 0 拒绝写操作。两者都是有效拒绝，但拒绝层级不同。测试已改为同时验证：

1. 连接池只读保护在客户端拒绝写操作；
2. 绕过只读标志后，数据库账号仍在服务端返回 `1142`。

该修正只改测试断言，没有修改生产 Java 代码或数据库。

包名修正：由于 `.gitignore` 的 `target/` 规则会误忽略 `eval.target`，实现包改为 `eval.targets`。surefire 报告中 22:01 的旧包报告是改包前残留，不计入最终计数；22:04 的最新全量运行结果为 `80 run / 0 failures / 0 errors / 4 skipped`，其中 `eval.targets` 的 3 个测试全部执行、0 skipped。

## 边界与未完成项

- 本步没有把 `EvaluationTarget` 接入 `DodoAgent`，没有替换主 `DataSource`，没有接入 `SchemaProvider`。
- 本步没有选择 20 题，没有拉取 `student_club`，没有调用 LLM，也没有正式评分。
- 不配置 `BIRD_EVAL_*` 环境变量时，两个联库测试会自动跳过；验收运行必须显式配置环境变量。
- 后续 Step 3/4 才处理目标注册表扩展、SchemaProvider 接入、查询上下文和只读连接生命周期。
