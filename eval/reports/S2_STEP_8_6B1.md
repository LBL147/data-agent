# S2 Step 8.6b1：双目标评测产物导出编排（无数据库）

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 审批：用户明确回复「批准执行 Step 8.6b1」
- 验收：用户回复「下一步」，按本项目既有交互惯例解释为验收 Step 8.6b1
- 目标：把已锁定的 20 题子集、两个已校验 Schema 快照和真实四工具定义编排成完整、确定性的导出 bundle
- 边界：不连接 SSH/MySQL、不读取密码、不操作 Docker、不调用 LLM、不执行 gold SQL、不生成正式导出目录

## 结论摘要

- 新增 `BirdEvaluationSubsetReader`，先校验锁定子集的大小和 SHA-256，再只向导出层暴露题号、`db_id`、`target_id`、难度和 evidence 是否存在。
- 新增 `BirdEvaluationArtifactBundleExporter`，复用已验收的 8.6a 导出器，一次生成五个结构产物：
  - `formula_1.snapshot.json`
  - `student_club.snapshot.json`
  - `bird-four-tools.schema.json`
  - `subset-20.target-map.json`
  - `precheck.json`
- 导出前校验两个目标、两个不同 Schema hash、正式子集映射、目标结构预期和 artifact policy；任何不一致都在创建输出目录前失败。
- 五个产物在相同输入下重复导出字节一致；导出器不会覆盖输出目录中的同名文件。
- 专项测试 `8/8` 通过；清除 `BIRD_EVAL_*` 后全量测试 `243` 个、`0` failures、`0` errors、`16` skipped。
- 本步只用 `@TempDir` 和合成 Schema 验证编排，不证明真实 `formula_1`、`student_club` 的当前元数据已经导出或验收。
- 没有生成 `eval/datasets/bird/exports/`、真实双库快照、工具 Schema 或正式预检查报告；这些属于尚未批准的 Step 8.6b2。
- `formal_acceptance` 仍为 `false`。Step 8.6b1 已由用户单独验收，但这只覆盖无数据库编排，不是 S2 完成或正式 BIRD 评分。

## 为什么需要本步

Step 8.6a 已提供单库 Schema 快照、四工具 Schema 和 20 题目标映射的构造能力，但还没有一个边界清晰的编排层把两个目标、真实工具定义和正式子集组合起来。

如果把读取子集、选择目标、校验 Schema、生成预检查和写出文件混进真实连接流程，一旦失败就难以判断问题来自数据库、目标映射、结构预期还是导出格式。本步先把无数据库部分收口：

1. 锁定正式子集输入，拒绝换题、重复题号、第三个库和参考 SQL 字段。
2. 以两个已验证快照为唯一 Schema 输入，确认 `db_id`、`target_id`、artifact policy、Schema hash 和目标结构预期一致。
3. 只通过现有四工具定义生成工具 Schema，不打开数据源。
4. 在内存中完成五个产物的确定性生成和安全检查，最后才创建输出目录。
5. 用无数据库测试证明不会打开连接、不会覆盖已有文件、不会把题目、evidence 或 gold 字段写入目标映射。

真实连接、真实快照采集和正式预检查留在 Step 8.6b2，避免把“编排器测试通过”误称为“双库接入验收通过”。

## 实际改动

### 锁定子集读取

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReader.java`

- 读取前校验调用方提供的字节数和 SHA-256，必须与锁定文件一致。
- 严格要求 UTF-8、恰好 20 行、20 个唯一 `question_id`、恰好两个 `db_id`。
- 校验 `target_id` 以 `/db_id` 结尾。
- 拒绝顶层 `SQL`、`gold`、`gold_sql`、`answer`、`reference_sql`、`solution` 字段。
- 返回的 `LockedSubset` 只包含安全路由字段，不保留题目正文、evidence 正文或参考 SQL。
- 暴露总行数、按 `db_id` 计数和按题号查找，便于导出前做精确映射校验。

### Bundle 导出编排

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporter.java`

- 输入两个 `EvaluationSchemaSnapshot`、真实四工具 `ToolCallback`、锁定子集、两个 `TargetExpectation` 和输出目录。
- 要求恰好两个不同目标、不同 `db_id`、不同 `target_id` 和不同 Schema hash。
- 要求子集 `db_id` 集合、每行 `target_id` 与 Schema 快照完全一致。
- 要求每个目标的表数、列数、外键数和有描述字段数与显式预期一致。
- 复用 8.6a 的 `BirdEvaluationArtifactExporter`：
  - 两次导出每个 Schema 快照，要求字节和 SHA-256 一致。
  - 两次导出四工具 Schema，要求一致。
  - 两次导出 20 题目标映射，要求一致。
- 生成 `precheck.json`，记录子集指纹、两个目标的 Schema hash、结构计数、产物指纹和结构检查 `PASS`。
- 预检查的作用域明确写为 `artifact-structure-only`，数据库元数据必须由环境门控的真实导出运行验证。
- 写出前检查文件名安全性和同名文件冲突；使用 `CREATE_NEW`，拒绝覆盖。
- 写出的五个文件按角色返回大小和 SHA-256，并单独返回 `precheck.json` 指纹。

### 无数据库测试

`src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReaderTest.java`

- 加载正式 20 题子集，验证 `formula_1=10`、`student_club=10` 和固定题号映射。
- 验证 `SubsetTargetRow` 只包含五个安全字段。
- 拒绝错误大小、错误 hash、重复题号、目标错配、含 SQL 字段和第三个 `db_id`。
- 测试临时文件可以包含题目和 evidence 供人工审核，但读取结果不会把二者暴露给导出层。

`src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporterTest.java`

- 使用真实四工具定义和两个合成 Schema 快照，完整导出五个文件。
- 验证预检查内容、产物文件名、行数、两库计数和全部结构检查为 `PASS`。
- 验证数据源 opener 调用次数为 `0`。
- 在两个不同临时目录重复导出，要求产物记录、预检查大小和 SHA-256 完全一致。
- 验证目标结构预期不一致时，在创建输出目录前失败。
- 验证子集与 Schema 目标不一致时失败。
- 验证已有同名产物时拒绝覆盖，且原文件保持不变。

## 测试与验证

测试环境：

```text
JDK 21.0.7
Apache Maven 3.8.8
BIRD_EVAL_*：未设置
```

专项测试：

```text
mvn "-Dtest=BirdEvaluationSubsetReaderTest,BirdEvaluationArtifactBundleExporterTest" test
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Finished at: 2026-11-28T23:13:58+08:00
```

全量测试：

```text
mvn test
Tests run: 243, Failures: 0, Errors: 0, Skipped: 16
BUILD SUCCESS
Finished at: 2026-11-28T23:14:15+08:00
```

8.6a 的历史全量基线为 `235` 个测试；本步新增 8 个，结果与 `243` 一致。16 个跳过项仍是既有环境门控测试，跳过项不计为通过。

全量日志中仍有既有 Chart MCP 连接告警和 Mockito 动态 Agent 警告，但构建和测试均成功；本步没有修改相关代码。

## 静态与边界检查

- `git diff --check`：PASS；只有既有文件的 LF/CRLF 规范化提示。
- 新增源码与测试无尾随空白和 Tab。
- `BIRD_EVAL_*` 环境变量在测试进程中为空。
- 新增源码和测试未发现真实凭据、私钥或服务器连接信息。
- `127.0.0.1`、`jdbc:mysql`、`bird_ro`、`13307`、`13308` 只出现在禁止标记集合或测试的否定断言中，用于证明导出物不包含连接细节。
- 本步没有创建或修改任何数据库容器、卷、网络、端口或账号，也没有读取只读密码文件。

## 证据指纹

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReader.java` | 12,100 | `A005373D80B87000B97169981801536C699D686DD9C547B701423E12AB9DD23C` |
| `src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporter.java` | 28,664 | `9C44D74A73A40B5B1D64F0BE6434E32C2F0528C90222F52D6C7A77A7518E54B3` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReaderTest.java` | 7,042 | `0C2DC56EC012A8F9E3377F320E42549300D26F333351671BC675FE3062A2E076` |
| `src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporterTest.java` | 14,512 | `9570694CB8D79053A407039D37937DC43718CD3274C55720AF3EC1392106E260` |
| `eval/datasets/bird/subset-20.jsonl` | 13,979 | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |
| `target/s2-step-8.6b1-focused-test.log` | 5,425 | `7AE5510F977A37D146C991FFCA455801D7DC0B0A25972679281297B405E1C954` |
| `target/s2-step-8.6b1-full-test.log` | 61,823 | `A2F7058AA301B325296B7F3BDD659BA288890C3C6AB4AA5F1E68F622669CBF0E` |

## 未覆盖与限制

- 没有连接 SSH 或 MySQL，没有通过真实数据库重新生成 `formula_1` 和 `student_club` 快照。
- 没有生成真实双库 Schema 文件、工具 Schema、目标映射或正式预检查报告。
- 没有创建 `eval/datasets/bird/exports/`。
- Schema 单测使用合成表、字段、注释、样例和外键，只验证编排与拒绝边界，不代表官方 Schema 当前仍与数据库一致。
- 目标结构预期来自既有已验收基线，但本步没有再次读取真实库验证这些计数。
- 没有运行 BIRD 题目、没有执行 gold SQL、没有调用 LLM、没有形成官方 EX 或任何正式分数。
- Step 8.6b2 尚未批准，真实双库导出与正式预检查仍需单独方案、批准和执行。

## 验收状态

`ACCEPTED_2026-11-28`

本步已完成无数据库导出编排、8 个专项测试、全量回归、报告和交接记录。用户随后回复「下一步」，按既有惯例视为验收 Step 8.6b1；该验收只覆盖无数据库编排，不覆盖 Step 8.6b2、真实双库导出、20 题预检查或正式 BIRD 评分。
