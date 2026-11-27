# S2 Step 4.2b：formula_1 真实只读链路验证

- 日期：2026-11-27（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-27`
- 执行依据：用户回复「下一步」，批准执行 Step 4.2b 真实只读验证
- 边界：只访问 `formula_1` 公开评测目标，不访问管理库 `13306`，不重跑初始化脚本，不执行 DDL/DML，不接入 Agent/LLM，不跑正式 20 题

## 目标环境预检

通过交互式 SSH 只读检查服务器，未在命令参数、仓库或日志中写入密码：

```text
hostname=lavm-h22qo14fh5
container=/bird_formula1_eval_v2
status=running
started=2026-11-27T13:32:52.667748409Z
restart=unless-stopped
image_id=sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf
ports={"3306/tcp":[{"HostIp":"127.0.0.1","HostPort":"13307"}],"33060/tcp":null}
```

本机建立并验证了仅绑定 `127.0.0.1:13307` 的 SSH 转发。测试完成后已关闭，端口复查为不再监听。

## 实施内容

- 新增真实环境门控测试 `Formula1PipelineSmokeTest`；未配置 `BIRD_EVAL_*` 时按 assumption 跳过，不尝试连接。
- 修正该测试缺少 `EvaluationSchemaService` 包导入的编译错误，随后 `mvn test-compile` 通过。
- 聚焦测试通过真实的 `EvaluationTargetRegistry`、`EvaluationTargetResolver`、`EvaluationDataSourceManager`、`EvaluationSchemaService` 和 `EvaluationQueryService` 访问目标。
- 主 DataSource 使用显式抛出连接异常的替身，验证 Schema、EXPLAIN 和 JDBC 不会借用业务库。
- Step 4.2b 未修改生产代码，未修改 `AgentController`、`DodoAgent`、普通 `/agent/stream` 或 `application.yml`。

## 实际验证

环境：JDK `21.0.7`、Maven `3.8.8`。

真实聚焦测试：

```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

实测结果：

- 目标数据库：`formula_1`
- 实际账号：`bird_ro@%`
- 数据库版本：`8.4.0`
- Schema：13 张表、94 列、19 个外键，样例值为空
- Schema 表集合与注册表 13 张物理表完全一致
- EXPLAIN 与 JDBC 均通过真实评测查询服务执行
- `SELECT COUNT(*) FROM circuits` 返回 `72`
- 目标连接为只读；`SHOW DATABASES` 无 `dodo_agentx` 和 `student_club`
- 查询 `mysql.user` 被服务端以错误码 `1142` 拒绝

无 BIRD 环境变量、无隧道的全量测试：

```text
Tests run: 120, Failures: 0, Errors: 0, Skipped: 9
BUILD SUCCESS
```

9 个跳过项：

- `Formula1PipelineSmokeTest`：3 个环境门控测试，本次全量进程未注入 `BIRD_EVAL_*`
- `EvaluationTargetJdbcSmokeTest`：2 个既有联库门控测试
- `TraceMigrationIntegrationTest`：2 个既有环境门控测试
- `TraceWriteHealthProbeIntegrationTest`：2 个既有环境门控测试

跳过项没有计为通过。全量日志中的 Chart MCP SSE 405 和 Mockito dynamic-agent 警告是既有非致命噪声。

`git diff --check`：通过。

## 证据与哈希

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-4.2b-pipeline.log` | 4,823 bytes | `D6DD00AD6FC356996E10254D23991F3AC422D1FCEE4880FEF78BA1480341096A` |
| 全量测试日志 | `target/step-4.2b-full.log` | 53,612 bytes | `A71FEA19BCDCAD714DA465AFC62928832C0CF3CAD14C3B665ADBFB952394AC01` |
| 全量后 Formula1 Surefire XML | `target/surefire-reports/TEST-com.pangruixin.llm.mentor.agentx.eval.query.Formula1PipelineSmokeTest.xml` | 63,755 bytes | `D1FBF042731BCFED4A41434DDAFEA6F52B064C174D3AEF55F03B9A6D90249150` |

说明：Surefire XML 在全量测试阶段被重写，当前对应 3 个 skipped；真实聚焦 `3/3` 通过的证据以 `target/step-4.2b-pipeline.log` 为准，不把 skipped 记作通过。

## 凭据与清理

- 密码只在 SSH 交互提示处输入，未写入仓库、命令参数或日志。
- 服务器临时文件 `/tmp/bird_ro_password.step4.2b` 权限为 `600`，长度检查为 49 字符，未输出内容。
- 本机临时文件位于仓库外 `%USERPROFILE%\.dodo-eval\bird_ro_password.step4.2b`。
- 本机临时文件已按明确单文件路径删除并确认不存在。
- 服务器临时文件已用 `unlink` 按明确单文件路径删除，二次 SSH 检查确认不存在。
- SSH 隧道已停止，本机 `127.0.0.1:13307` 已确认不再监听。
- 未删除容器、镜像或数据卷，未执行 Docker prune，未修改数据库。

## 未完成

- 未接入 `AgentController`、`DodoAgent` 或普通聊天入口。
- 未实现最终 `BirdSchemaProvider`，未完成缓存隔离和样例值接入。
- 未调用 LLM，未生成预测 SQL，未运行 BIRD 官方比较器，未产生正式分数。
- 未选择 20 题工程子集，未接入第二个 `db_id`，未拉取 `student_club`。

## 验收

工程检查已通过，用户于 2026-11-27 明确回复「验收通过 Step 4.2b」，因此本子步记为 `ACCEPTED_2026-11-27`。本次结果只证明 `formula_1` 目标上的真实只读查询/Schema 链路成立，不代表完整 BIRD 评测、Step 5 或 20 题交付完成。
