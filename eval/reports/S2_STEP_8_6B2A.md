# S2 Step 8.6b2a：真实双库导出预检查与运行入口（无数据库）

- 日期：2026-11-29（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-29`
- 审批：用户明确回复「批准执行 Step 8.6b2a」
- 验收：用户明确回复「验收通过 Step 8.6b2a」
- 目标：在承诺真实双库导出前，先建立严格的目标 Schema 预检查和可重复的运行入口
- 边界：不连接 SSH/MySQL、不读取密码、不操作 Docker、不调用 LLM、不执行 gold SQL、不生成正式导出

## 结论摘要

- 新增 `BirdEvaluationArtifactBundlePrecheck`，用锁定的官方 `mysql.json` 对照两个目标快照，检查表/字段集合、规范化列类型、主键、外键、字段描述、artifact policy、MySQL 引擎版本和受控样例预算。
- 新增环境门控的 `BirdEvaluationArtifactBundleJdbcSmokeTest`。未配置 `BIRD_EVAL_*` 时跳过；配置齐全后才允许真实自省、执行预检查并调用 Bundle 导出。
- 新增 `eval/scripts/export-bird-artifacts.ps1`，负责校验运行前提和拒绝覆盖已有产物，本身不建立 SSH 隧道、不打印密码。
- 聚焦测试 `6` 个：`5` 个通过，`1` 个因环境变量未配置而跳过；跳过的不是已通过的真实联库测试。
- 清除 `BIRD_EVAL_*` 后全量测试 `249` 个、`0` failures、`0` errors、`17` skipped。
- 本步没有生成 `eval/datasets/bird/exports/`，没有真实双库产物，没有正式预检查报告，也没有 BIRD 分数。
- Step 8.6b2a 已由用户单独验收并加入 `confirmed_steps`；该验收只覆盖预检查与运行入口，不覆盖真实双库导出或正式 BIRD 评分，`formal_acceptance` 保持 `false`。

## 为什么需要本步

Step 8.6b1 已验证 Bundle 的编排、确定性、目标映射和安全字段，但它只使用合成快照，且预检查作用域是 `artifact-structure-only`。这不能回答一个关键问题：

> 从两个真实 MySQL 目标采集到的 Schema，是否真的与锁定的 BIRD 官方 Schema 一致？

如果直接做真实导出，数据库连接、元数据采集、官方 Schema 对照、样例预算和文件写出会混在一次执行里。一旦失败，很难区分是网络、连接、授权、元数据、官方对齐还是导出格式的问题。

因此本步先补齐三件事：

1. 在打开输出目录前，对真实快照和官方 Schema 做严格、可解释的差异检查。
2. 提供一个真实导出入口，并且只有预检查通过后才生成五个产物。
3. 提供一个 PowerShell 运行脚本，统一校验只读账号、两个 loopback JDBC URL、密码文件、JDK 21、Maven 和覆盖冲突。

本步只证明这些能力已实现并通过无数据库测试，不证明真实双库已经对齐。

## 实际改动

### 官方 Schema 对齐预检查

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheck.java`

- 只接受恰好两个目标：`formula_1` 和 `student_club`。
- 锁定 20 题子集为每库 10 题，并要求子集 `target_id` 与对应 Schema 快照一致。
- 要求两个目标具有不同 `db_id`、不同 `target_id` 和不同 Schema hash。
- 从锁定官方 Schema 对照：
  - 表集合与每张表的字段集合；
  - 规范化后的列类型；
  - 主键集合；
  - 外键集合；
  - 字段描述文本。
- 要求 artifact policy 为 `metadata-plus-official-descriptions-and-target-samples-v1`。
- 要求目标注册引擎版本为 `mysql-8.4.0`。
- 使用 `EvaluationSamplePolicy.DEFAULT` 检查样例预算：
  - 每列最多 `3` 个值；
  - 单值最多 `30` code points；
  - 总计最多 `120` 个值；
  - 拒绝空白值、ISO 控制字符、格式字符和段落/行分隔符。
- 返回结构计数和逐项 mismatch，不打开数据库，也不序列化连接上下文。

### 环境门控真实导出入口

`src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java`

- 需要以下环境变量：
  - `BIRD_EVAL_DB_USER=bird_ro`
  - `BIRD_EVAL_FORMULA1_JDBC_URL`
  - `BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE`
  - `BIRD_EVAL_STUDENT_CLUB_JDBC_URL`
  - `BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE`
  - `BIRD_EVAL_EXPORT_DIR`
- 任一前提缺失时跳过；一旦进入真实分支，Schema 或配置不一致必须失败，不能降级为跳过。
- 真实分支会依次：
  1. 解析两个目标上下文；
  2. 采集带官方描述和受控样例的两个 Schema 快照；
  3. 验证只读连接、数据库名、MySQL `8.4.0`、`bird_ro@` 和管理库隔离；
  4. 执行官方 Schema 预检查；
  5. 只在预检查 `PASS` 后调用 Bundle 导出器生成五个产物；
  6. 检查产物数量、文件名、预检查内容以及敏感连接信息未进入产物。
- 当前只执行了“未配置环境变量时跳过”的路径，没有执行上述真实分支。

### 运行脚本

`eval/scripts/export-bird-artifacts.ps1`

- 要求 `BIRD_EVAL_DB_USER` 必须为 `bird_ro`。
- 只接受两个 loopback JDBC URL：
  - `127.0.0.1:13307/formula_1`
  - `127.0.0.1:13308/student_club`
- 检查两个只读密码文件存在，但不读取内容、不打印密码。
- 检查 `JAVA_HOME` 指向 JDK 21、`mvn` 可用。
- 检查五个正式产物没有同名文件，拒绝覆盖。
- 只调用 `BirdEvaluationArtifactBundleJdbcSmokeTest`，不建立 SSH 隧道，不替代 8.6b2b 的批准和执行。

### 测试

`src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheckTest.java`

- 用锁定官方 Schema 构造安全合成快照，验证两目标通过并得到：
  - `formula_1=13` 表 / `94` 列 / `19` 外键 / `93` 个有描述字段；
  - `student_club=8` 表 / `48` 列 / `8` 外键 / `48` 个有描述字段。
- 验证列类型不一致会被拒绝。
- 验证主键或外键不一致会被拒绝。
- 验证描述文本和样例预算不一致会被拒绝。
- 验证目标结构预期与官方 Schema 不一致会被拒绝。
- 验证预检查结果字符串不包含 JDBC URL、`bird_ro`、本机端口或密码标记。

## 测试与验证

测试环境：

```text
JDK 21.0.7
Apache Maven 3.8.8
BIRD_EVAL_*：未设置
```

第一次 Maven 运行使用了环境默认的 JDK 17，无法按 Java 21 release 编译。这不是代码断言失败。切换到 JDK 21 后重新运行，结果如下。

聚焦测试：

```text
BirdEvaluationArtifactBundlePrecheckTest
BirdEvaluationArtifactBundleJdbcSmokeTest

Tests run: 6, Failures: 0, Errors: 0, Skipped: 1
BUILD SUCCESS
Finished at: 2026-11-29T15:18:54+08:00
```

其中 `BirdEvaluationArtifactBundlePrecheckTest` 为 `5/5` 通过；`BirdEvaluationArtifactBundleJdbcSmokeTest` 为 `1 skipped`，原因是真实导出所需环境变量未配置。跳过项不计为通过。

全量测试：

```text
mvn test
Tests run: 249, Failures: 0, Errors: 0, Skipped: 17
BUILD SUCCESS
Finished at: 2026-11-29T15:19:14+08:00
```

相较 8.6b1 的 `243` 个测试，本步新增 `6` 个；`249` 与新增数一致。`17` 个跳过项均为既有环境门控测试，加上本步新增的未配置真实导出测试。

## 静态与边界检查

- `git diff --check`：PASS；仅既有文件的 LF/CRLF 规范化提示。
- `export-bird-artifacts.ps1` PowerShell AST 语法检查：PASS。
- `BIRD_EVAL_*`：当前未设置。
- `eval/datasets/bird/exports/`：当前不存在。
- 本步没有建立 SSH 隧道、连接 MySQL、读取只读密码文件或操作 Docker。
- 本步没有调用 LLM、执行 SQL、读取或执行 gold SQL。
- 本步没有修改业务入口、`application.yml`、`DodoAgent`、主 DataSource、`SchemaCatalogService`、业务管理库或 Docker 资源。
- `formal_acceptance` 仍为 `false`。

## 证据指纹

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheck.java` | 26,362 | `C2E838B7A3D88955B677A50590F54702006C2D21303C1EFF06085752DA3E1269` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheckTest.java` | 17,563 | `2936954F6AAC930411B29123881D05892D710E90E7E58DCA5F1772F08AD8719E` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java` | 16,545 | `029901DCCB95BB57F8EFDAB1BC897C4AD587BF84F71D7CB95A273D59711930E2` |
| `eval/scripts/export-bird-artifacts.ps1` | 3,522 | `D4BFBEF394537C68D7FA6120C7796BA0B8CC306A426C065E5AA60395D9232E8B` |
| `eval/datasets/bird/schema/mysql.json` | 76,862 | `5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE` |
| `eval/datasets/bird/subset-20.jsonl` | 13,979 | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |
| `target/s2-step-8.6b2a-focused-test.log` | 4,432 | `4E23D9338EF9F663F6054A81A4D28B801047464A523226E1DAF0BCF75682CF11` |
| `target/s2-step-8.6b2a-full-test.log` | 62,375 | `4B31B3849B4E7A6F53531010F8AE6B16368F2C911FFF2820E2CB61388A2A1F75` |

## 未覆盖与限制

- 没有连接真实 `formula_1` 或 `student_club`，因此没有证明当前数据库元数据与官方 Schema 对齐。
- 预检查单元测试使用按官方 Schema 构造的合成快照，只证明对照逻辑和拒绝边界，不替代真实采集结果。
- 真实 JDBC 导出分支未运行，五个正式产物未生成。
- PowerShell 脚本只做了语法和静态检查，未在真实 SSH 隧道、密码文件和两个目标上端到端运行。
- 本步验证的是导出前的结构预检查，不是 BIRD 官方 SQL 比较器，不产生 EX、执行准确率或任何正式分数。
- `benchmark-bird.yaml` 中的 JOIN、LIMIT、EXPLAIN 策略仍是 `DRAFT_PENDING_STEP8`；本步不能证明这些策略已经验证。
- 全量测试日志含既有 Chart MCP 连接告警和 Mockito 动态 Agent 警告，但没有失败；本步未修改相关代码。

## 验收状态

`ACCEPTED_2026-11-29`

本步已完成预检查实现、环境门控运行入口、PowerShell 启动脚本、专项/全量测试、报告和交接记录。测试通过不等于真实双库导出通过，也不等于 Step 8.6b2 完成或正式 BIRD 评分完成。

用户已明确回复「验收通过 Step 8.6b2a」。该验收覆盖预检查、运行入口、专项/全量测试、报告和交接记录，不覆盖真实双库导出、正式预检查报告或 Step 8.6b2b；下一步仅展示真实双库导出方案并等待另行批准。
