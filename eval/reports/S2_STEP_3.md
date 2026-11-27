# S2 Step 3.1/3.2 注册表、表映射与真实 JDBC 报告

- 日期：2026-11-27（Asia/Shanghai）
- Step 3.1 状态：`ACCEPTED_2026-11-27`
- Step 3.2 状态：`ACCEPTED_2026-11-27`
- Step 3.1 验收：2026-11-27 用户回复「下一步」
- 范围：`target_id/db_id` 双向索引、catalog/schema 标识、显式表映射和拒绝规则
- Step 3.1 未连接数据库；Step 3.2 通过 SSH 本机转发做了真实 JDBC 验证

## 设计

- 新增 `EvaluationSchemaRef`：保存 `catalogId`、`schemaName`、`dataRevision`、`engineVersion` 和物理表到模型表名的映射，并生成确定性的 `cacheKey`。
- `EvaluationTarget` 增加 `connectionProfileId` 和 `schema`；保留 JDBC URL、数据库名、host、port 一致性校验，并拒绝非 loopback host。
- `EvaluationTargetRegistry` 同时按 `target_id` 和 `db_id` 查找；拒绝重复 `targetId`、重复 `dbId`、重复 `schemaKey`、非 `bird_ro` 账号、`13306`、`dodo_agentx` 和公网 host。
- 允许同一 host/port 下不同 database 的逻辑目标，证明不是每个 `db_id` 都必须新建数据源；连接仍按目标独立只读创建。
- `formula_1` 使用 13 张表的逐表 identity 映射，不使用 `dodo_agentx` 业务 Schema，也不做模糊表名匹配。

## 文件

新增：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationSchemaRef.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistryTest.java`

修改：

- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTarget.java`
- `src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java`
- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetJdbcSmokeTest.java`

## 验证结果

环境：JDK `21.0.7`、Maven `3.8.8`。

编译：

```text
mvn -DskipTests test-compile
BUILD SUCCESS
```

注册表纯单测：

```text
mvn -Dtest=EvaluationTargetRegistryTest test
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

未配置 `BIRD_EVAL_*` 的 JDBC 测试：

```text
mvn -Dtest=EvaluationTargetJdbcSmokeTest test
Tests run: 3, Failures: 0, Errors: 0, Skipped: 2
BUILD SUCCESS
```

两个跳过项是需要真实数据库的联库测试；本步没有连接数据库，不能把跳过计为联库通过。

全量测试：

```text
mvn test
Tests run: 90, Failures: 0, Errors: 0, Skipped: 6
BUILD SUCCESS
```

6 个跳过项为 2 个 JDBC 联库测试和 4 个既有 Trace 环境门控测试，不是失败。

## 关键断言

- `target_id` 与 `db_id` 都能查到同一个目标；未知、空白 ID 被拒绝。
- 重复 `targetId`、重复 `dbId`、重复 `schemaKey` 被拒绝。
- 管理库端口 `13306`、`dodo_agentx`、非 `bird_ro` 账号和公网 host 被拒绝。
- 同一 `127.0.0.1:13307` 下不同 database 的两个逻辑目标可以共存，且 `cacheKey` 不同。
- `formula_1` 的 13 张表映射全部为 identity 映射，且不包含 `student_club`。
- 空表映射、空白表名、重复 canonical 表名和不安全 SQL 标识符被拒绝。

## Step 3.2 真实 JDBC 验证

连接方式：SSH 本机转发 `127.0.0.1:13307 -> 服务器 127.0.0.1:13307`，不公开 13307。

真实验证结果：

```text
mvn -Dtest=EvaluationTargetJdbcSmokeTest test
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

```text
mvn test
Tests run: 90, Failures: 0, Errors: 0, Skipped: 4
BUILD SUCCESS
```

4 个跳过项仅为既有 Trace 环境门控测试。真实 JDBC 测试确认：

- `requireByDbId("formula_1")` 与 `requireByTargetId(...)` 返回同一目标。
- 实际 13 张表与 `EvaluationSchemaRef.tableMappings` 完全一致。
- 94 列、19 外键、`DATABASE()=formula_1`、`VERSION()=8.4.0`、`CURRENT_USER()` 以 `bird_ro@` 开头。
- `SHOW GRANTS` 仅 `USAGE ON *.*` 和 `SELECT ON formula_1.*`。
- 客户端写拒绝 `S1009`、服务端写拒绝 `1142`、`mysql.user` 跨库拒绝 `1142`。
- `SHOW DATABASES` 无 `dodo_agentx`、无 `student_club`。

服务器最终 smoke：

- 证据：`/opt/dii-eval/evidence/step-3.2-final-smoke.json`
- 大小：2,452 字节
- SHA-256：`2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903`
- 退出码 `0`、`failures=[]`、容器仍为 `running` 且仅监听 `127.0.0.1:13307`

清理结果：

- SSH 隧道已停止，本机 13307 不再监听。
- 本机 `$env:USERPROFILE\.dodo-eval\bird_ro_password` 已删除且不存在。
- 服务器 `/tmp/bird_ro_password.step3.2` 已删除且不存在。
- 测试日志中未发现密码字符串。

## 验收

- 2026-11-27 用户回复「下一步」，据此验收 Step 3.2。
- 验收仅覆盖目标注册表、真实只读 JDBC 连接、服务器 smoke、权限/隔离检查和临时凭据清理。

## 未完成

- Step 3.2 已通过真实 JDBC/服务器 smoke，并已获用户验收。
- 未实现 `BirdSchemaProvider`，未接入 `DodoAgent`、`SchemaProvider` 或 `ReadOnlyQueryRunner`。
- 未拉取 `student_club`，未选题，未调用 LLM，未执行正式评测。
