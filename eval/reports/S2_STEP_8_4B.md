# S2 Step 8.4b：真实双目标 Java/JDBC 接入与隔离

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 目标：通过只绑定本机的 SSH 转发，同时连接 `formula_1` 和 `student_club`，验证真实 Java/JDBC、Schema、自省、只读和并发隔离
- 边界：不修改生产代码、不调用 LLM、不下载 annotations、不选题、不执行正式 BIRD 评分、不操作 Docker 容器/卷

## 结论摘要

- 新增环境门控测试 `DualTargetJdbcSmokeTest`，4 个测试全部通过：`4 run / 0 failures / 0 errors / 0 skipped`。
- `formula_1` 真实读取为 13 表 / 94 列 / 19 外键；`student_club` 为 8 表 / 48 列 / 8 外键。
- 两个目标各自使用独立连接池；Schema hash 不同，表集合不相交。
- 两个目标的 `bird_ro` 连接均为只读：客户端写探针 `S1009`、服务端写/跨目标/管理库探针均为 `1142`。
- 3 轮交替查询和 2 线程并发查询均返回正确目标数据库，没有串库。
- 清除 `BIRD_EVAL_*` 后全量测试为 `232 run / 0 failures / 0 errors / 16 skipped`；跳过项不计为通过。
- 两个目标容器状态、端口绑定和启动时间未因本步改变。

## 为什么需要本步

Step 8.4a 只证明了双目标注册表、配置和 Agent/工具集绑定在没有数据库时可以正确选择目标。它不能证明：

- 两个目标真的能同时通过 Java/JDBC 连接；
- 两套只读凭据真的分别对应 `formula_1` 与 `student_club`；
- 两个 Hikari 连接池不会复用同一目标；
- 公开目标看不到另一个目标或管理库 `dodo_agentx`；
- 并发查询不会把 `DATABASE()` 或 Schema 串到另一个库。

因此本步用真实只读连接闭环验证上述边界。

## 环境与资源

```text
服务器 hostname=lavm-h22qo14fh5
Docker Server=25.0.5
MySQL=8.4.0
本机 OpenSSH=9.5p1
JDK=21.0.7
Maven=3.8.8
```

运行目标：

| 项目 | formula_1 | student_club |
|---|---|---|
| 容器 | `bird_formula1_eval_v2` | `bird_studentclub_eval_v2` |
| 容器状态 | running | running |
| RestartCount | 0 | 0 |
| StartedAt | `2026-11-27T13:32:52.667748409Z` | `2026-11-28T08:23:20.137197699Z` |
| 端口 | `127.0.0.1:13307->3306` | `127.0.0.1:13308->3306` |
| 数据库 | `formula_1` | `student_club` |
| 只读账号 | `bird_ro` | `bird_ro` |

本步未创建、停止或删除任何容器、数据卷、网络或端口，也未执行 `docker prune`。

## 连接与凭据处理

- 公钥认证不可用，因此使用交互式 SSH 密码登录；密码未写入文件、命令行参数、报告或日志。
- `formula_1` 凭据从容器 `/run/secrets/bird_ro_password` 读取；`student_club` 凭据从 `/opt/dii-eval/student-club-v2/secrets/bird_ro_password` 读取。
- 两个临时密码文件只放在仓库外，权限由本机用户目录保护；只校验大小和两端 SHA-256 一致，未打印内容。
- 临时文件大小为 49/64 bytes；服务器临时文件与本地文件 hash 一一对应。
- 测试只注入以下环境变量：

```text
BIRD_EVAL_DB_USER=bird_ro
BIRD_EVAL_FORMULA1_JDBC_URL
BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE
BIRD_EVAL_STUDENT_CLUB_JDBC_URL
BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE
```

- SSH 转发仅在 `127.0.0.1` 上建立 `13307` 和 `13308`，没有监听公网地址。

## 实际改动

新增：

- `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/DualTargetJdbcSmokeTest.java`
- `eval/reports/S2_STEP_8_4B.md`

更新：

- `docs/evaluation/S2_HANDOFF.md`

未修改生产 Java、`application.yml`、`DodoAgent`、主 DataSource、`SqlSafetyGuard` 或 `benchmark-bird.yaml`。

## 测试内容

### 1. 双目标注册和 Schema key

- 两个 target 的端口分别为 `13307/13308`。
- 表集合分别为 13 张 formula_1 表和 8 张 student_club 表。
- 两库表集合完全不相交，Schema cache key 不同。

### 2. 真实元数据自省

通过真实 `EvaluationSchemaService` 和两个独立 Hikari 连接池读取：

```text
formula_1_schema_hash=a13b8e95b1c433906a3d31989a55311c6d903f05ecd96e2767909f0a5900d74a
student_club_schema_hash=82e1556fab35f54a1b5208de6cb32f4acfba3b0c94d445d3537cf381e71798b8
```

| 目标 | 表 | 列 | 外键 |
|---|---:|---:|---:|
| formula_1 | 13 | 94 | 19 |
| student_club | 8 | 48 | 8 |

两个 snapshot 的 Schema hash 和 cache key 均不相等，连接池数为 2。

### 3. 只读和数据库隔离

对每个目标分别执行：

- `SELECT DATABASE()`、`SELECT VERSION()`、`SELECT CURRENT_USER()`；
- `SHOW DATABASES`；
- Hikari 只读连接上的 `CREATE TABLE __java_eval_write_probe` 探针；
- 原始 `bird_ro` JDBC 连接上的同一 DDL 探针；
- 跨目标表查询和 `mysql.user` 查询；
- 探针表不存在检查。

实际结果：

- 两个目标的 `DATABASE()` 与账号前缀均为预期值，MySQL 为 `8.4.0`。
- `SHOW DATABASES` 只包含 `information_schema`、`performance_schema` 和当前目标，不包含另一个目标或 `dodo_agentx`。
- Hikari 客户端拒绝写操作，SQLState=`S1009`，消息包含 `read-only`。
- 原始 `bird_ro` 连接的 DDL、跨目标查询和 `mysql.user` 查询均被服务端拒绝，错误码=`1142`。
- 两个目标都不存在 `__java_eval_write_probe`。

### 4. 交替与并发查询

使用真实 `EvaluationQueryService`、目标 EXPLAIN 和 JDBC Runner：

- `formula_1` 查询 `SELECT DATABASE() AS db_name, COUNT(*) AS row_count FROM circuits`，结果 `formula_1 / 72`。
- `student_club` 查询 `SELECT DATABASE() AS db_name, COUNT(*) AS row_count FROM event`，结果 `student_club / 42`。
- 顺序交替执行 3 轮，全部命中正确目标。
- 两个目标各一个并发任务同时执行，两个任务均在 30 秒内返回正确 `db_name` 和行数。

## 测试结果

聚焦测试：

```text
mvn -Dtest=DualTargetJdbcSmokeTest test
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

测试耗时约 70.53 秒。首次聚焦运行也为 4/4 通过；随后只增加 Schema hash 的非敏感输出并重跑，最终结果以第二次运行日志为准。

无 BIRD 配置全量测试：

```text
mvn test
Tests run: 232, Failures: 0, Errors: 0, Skipped: 16
BUILD SUCCESS
```

16 个跳过项均为环境门控测试，包括本步新增的 4 个测试；跳过项没有计为通过。

## 证据指纹

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/DualTargetJdbcSmokeTest.java` | 18,179 | `13A66C7929ECADD49C0A9A688EE6F1680408DE65A54AB7F4408146A4A188DB00` |
| `target/s2-step-8.4b-focused-test.log` | 7,118 | `CB65EF834EEA31F71934E2B32D9E3676F4DCDFBC5C796D09654A4997079579D5` |
| `target/s2-step-8.4b-full-test.log` | 61,031 | `74B308060E9FEC55ECE0D20A9F903D8400402E36C7CA4382EAF0FF1048402B38` |

## 清收与验证

- SSH 双端口转发已停止；本机 `13307/13308` 监听数为 0。
- 本地两个临时密码文件已按明确单文件路径逐个删除，复查不存在。
- 服务器两个临时密码文件已按明确单文件路径逐个删除，复查 `formula_temp=absent`、`student_temp=absent`。
- 测试进程结束后 `BIRD_EVAL_*` 环境变量数复查为 0。
- 两个目标容器仍为 running、RestartCount=0、StartedAt 不变，且仍只监听各自的 loopback 端口。
- `git diff --check` 通过，仅有 LF/CRLF 规范化提示。
- 本次新增/修改文件未包含密码值或临时凭据文件名；历史 S1 运行包中存在服务器地址记录，属于既有产物，本步未修改。

## 未完成与限制

- 本步使用 metadata-only Schema 快照，没有在新的双目标连接上重新执行官方描述/受控样例合并。
- 没有接入真实 LLM、没有运行 BIRD Agent 正式题目、没有选择 20 题、没有产生 EX 或正式分数。
- 并发验证只有 2 个线程和少量查询，不等于高并发压测。
- 没有验证备份恢复、整机重启或跨主机容灾。
- `formal_acceptance` 仍为 `false`；本步等待人工验收。

## 验收状态

`ACCEPTED_2026-11-28`

用户已明确回复「验收通过 Step 8.4b」。本步证明真实双目标 Java/JDBC 只读接入、Schema 元数据、连接池、交替/双线程隔离和清理通过，不证明 BIRD 20 题工程子集或正式评测成绩完成。
