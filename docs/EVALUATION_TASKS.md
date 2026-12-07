# Dodo-Agentx 评测工程实施需求

## 全局工程准则：学习实验优先（2026-11-29 更新）

当前目标是**看大模型怎么做题、SQL 怎么执行、准确率怎么算**。这是本地/内部的学习与实验。以下规则适用于 S3–S9 及未来任务，优先于旧计划、历史交接和旧提示词中与之冲突的要求。

1. **先跑题，再补必要工具**：沿“问题 → 模型与工具 → 最终 SQL → 执行预测与参考 SQL → 比较 → 看错因”推进。辅助设施只解决当前实验的具体问题。
2. **每个 Session 只安排 3–4 个完整 Step**：相关的代码、配置、编译、必要测试和试运行合并在同一步内。禁止继续拆成 `8.7b1/8.7b2a/Step 1.1.1` 等多层审批编号。
3. **工程范围从简**：复用现有只读账号，能连接正确数据库并查询即可；保留基本 SQL 只读检查。公网防御、高并发、企业安全审计、防篡改码、逐文件 hash 链、复杂并发隔离测试不作为本课程任务。
4. **文档从简**：每个 Session 一份简短交接摘要，一份结果表即可；写清“做了什么、结果是什么、怎么跑、下一步”。摘要通常不超过 60 行，不为每次编译、修错、审批单独建报告。
5. **小错直接修复**：当前 Step 内的编译、参数、连接、解析等小错直接修复并继续；结束时说明。更改 Gold、判分规则、明显扩大范围、明显增加模型费用或破坏已有数据时，才停下来让人判断。
6. **保留已有成果**：S1、S2 已验收结案，不重新增加验收门槛。已有代码、数据、测试与历史报告继续复用，不为符合新措辞而重写、重跑或删除。
7. **分数仍要诚实**：模型不能看到 Gold；预测与 Gold 对应同一数据库；用完整结果判分；失败、超时、未运行和争议样本都要显示。精简工程不能变成只统计成功样本。

## 人机协作交互规范

- **AI 兼任导师**：新 Session 先读本文件、交接摘要和当前步骤涉及的真实代码，说明本次学习目标。
- **学完整个 Session**：在同一会话中依次完成理论、实操、验收和交接。每轮只推进一个理论点或一个完整 Step；中途换会话时按 3.3 恢复进度。
- **理论逐条预热**：每次只讲一个尚未确认的理论点，结合代码解释并给一个反例。讲完询问是否理解；练习由用户选择。用户提问时先答疑，确认理解后再往下讲。最后一个理论点确认后，先说明 Step 1 的方案和验收，再等用户确认开始。
- **实操按完整 Step 推进**：先说明为什么改、改哪里、如何验收。用户确认后，完成该 Step 的实现、必要验证和结果讲解，再停下等待进入下一 Step。用户回复“继续”时，按上一轮明确等待的动作处理。授权覆盖整个 Step，无须逐文件、逐命令再审批。
- **控制教学负担**：每个 Step 只引入当前需要的概念；先看一个真实输入输出，再解释抽象设计。不要在第一题之前搭完整平台或讲完整个评测体系。
- **常规修错不打断学习**：在当前 Step 内修错、重编译和重跑必要检查可直接完成；失败如实保留，不用长报告请求批准。
- **交接记录当前进度**：覆盖更新当前摘要，不追加聊天流水账、逐条批准原文或重复指纹。只有有效进度变化或离开会话时更新即可。
- **由用户选择下一 Session**：本 Session 验收并交接后，说明成果和下一 Session 的目标，由用户决定何时继续。

## 0. 全局上下文与前置修复项

### 0.1 项目现状与真实边界

- 项目为单模块 Java Web：Java 21、Spring Boot 3.5.6、Spring AI 1.1.0、外部 `spring-ai-agentx-core:1.0.1-M2`。MySQL 主数据源承载业务、认证、会话和框架持久化。
- 已有业务 Agent 链路及 SQL 检查、数据权限、脱敏、CalculateTool、文件/图片、Skills 和外部工具。S1 已完成真实 trace 与 12 样本冒烟，S2 已完成 BIRD 双目标、Schema 和 20 题接入。S3 已完成首题的最终 SQL 提交和独立实验判分，后续进度见 0.5 和 S3 交接。
- 业务 SQL 工具默认有 200 行上限，工具展示还可能只预览 20 行；BIRD 探针执行器也有限行。它们的预览不能直接拿来计算完整结果准确率。
- **BIRD 与业务 Agent 的 trace 状态不同**：`BirdEvaluationAgentFactory` 当前显式关闭 session 和 trace；S1 的 MySQL trace 已接通，不代表 BIRD 自动写 trace。S3 先保存现成流式模型/工具事件即可，不以接入 Langfuse、Phoenix 或追写 MySQL 为前提。
- 现有 `BirdEvaluationAgentRealModelSmokeTest` 使用合成 Schema 和禁用的数据库；不能把它称为真实模型在真实 BIRD 数据库上完成做题。S2 验收也没有产生正式 20 题 EX。
- PgVector、Tavily、MCP 等真实服务是否可用，按执行时证据记录。文本回退、假服务测试不等于真实 RAG、实时搜索或图表质量已经验证。

### 0.2 源码锚点与复用约定

下列路径相对仓库根目录；Java 简写以 `src/main/java/com/pangruixin/llm/mentor/agentx/` 为前缀。`已有可用` 表示有源码或产物证据，运行仍取决于当前环境；`需改造` 表示在现有入口上补功能；`需新增` 表示尚未找到实现证据。

| 用途 | 已有文件/类 | 后续怎么用 |
| --- | --- | --- |
| 构建与模型入口 | `pom.xml`、`src/main/resources/application.yml`、`DodoAgent.java` | 复用 JDK/模型配置；不为实验拆 Maven 模块或重构整个模型工厂 |
| 业务执行与规则 | `tools/ExecuteSqlTool.java`、`tools/ValidateSqlTool.java`、`service/SqlSafetyGuard.java`、`service/ExplainPrecheckService.java`、`service/ReadOnlyQueryRunner.java`、`domain/entities/SqlResult.java` | S5 验业务；S3 参考连接与结果读取，单独处理完整验证结果 |
| 业务权限、脱敏与计算 | `common/datascope/DataScopeResolver.java`、`service/DataScopeRewriter.java`、`service/SensitiveFilter.java`、`tools/CalculateTool.java` | S5 用确定性规则判业务约束；不把这些约束混进公开 BIRD EX |
| 文件、RAG 与外部能力 | `service/FileManageService.java`、`tools/AnalyzeFileTool.java`、`service/EmbeddingService.java`、`service/MultimodalService.java`、`skill/SkillManager.java`、`config/AgentxMcpConfig.java`、`service/ChartMcpToolProvider.java` | S5 选代表用例；缺真实服务时注明未验证范围 |
| BIRD Agent 与提示词 | `eval/agent/BirdEvaluationAgentFactory.java`、`eval/agent/BirdEvaluationToolset.java`、`eval/prompt/BirdPromptBuilder.java` | 复用四工具和 S3 的 `final_sql` 提交约定 |
| BIRD 目标、Schema 与查询 | `eval/targets/EvaluationTargetRegistry.java`、`eval/targets/EvaluationDataSourceManager.java`、`eval/schema/BirdSchemaProvider.java`、`eval/schema/EvaluationSchemaSnapshot.java`、`eval/query/EvaluationQueryService.java`、`eval/query/EvaluationQueryOutcome.java` | 复用双目标路由与结构化查询结果，不替换承载业务/会话的主数据源 |
| 已有数据与配置 | `eval/config/benchmark-bird.yaml`、`eval/datasets/bird/manifest.json`、`eval/datasets/bird/subset-20.jsonl`、`eval/datasets/bird/annotations/`、`eval/datasets/bird/exports/` | 直接使用 `formula_1`、`student_club` 各 10 题；不重下载或重新部署 |
| 已有脚本与 trace | `eval/scripts/run-eval.ps1`、`eval/scripts/run-matrix.ps1`、`eval/scripts/export-trace.ps1`、`eval/scripts/verify-bird-s2.ps1`、`eval/scripts/run-bird.ps1`、`service/SessionService.java`、`sql/init.sql` | 业务 Runner/trace 查询思路可复用；BIRD 单题与重评分使用 `run-bird.ps1`，接入材料离线校验使用 `verify-bird-s2.ps1` |
| 已有测试与结果 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/`、`src/test/java/com/pangruixin/llm/mentor/agentx/trace/`、`src/test/java/com/pangruixin/llm/mentor/agentx/tools/CalculateToolTest.java`、`eval/reports/S1_SMOKE_REPORT.md`、`eval/reports/S2_STEP_8_7.md` | 只运行与当前改动相关的检查；不把全部历史检查变成下一题的门槛 |

**尚需新增的能力**：Baseline Runner、业务规则评分入口、Judge、评分汇总、诊断查询入口和简单实验预算。下文建议的脚本允许复用或合并实现，不要求为每项能力新建类、JSON Schema 或服务。

### 0.3 三项前置修复与已知问题

以下三项是最初发现并已由 S1 处理的历史问题，**不是进入 S3 前要重做的清单**。

| 历史问题 | 源码证据与 S1 产物 | 后续处理 |
| --- | --- | --- |
| Skill 契约不一致：`variables` / `variablesJson` | `skills/data-analysis/SKILL.md`、`tools/CalculateTool.java`、`CalculateToolTest.java` | 复用统一后的契约和真实 ToolCallback 回归 |
| Trace 表缺 `user_id/span_type/tool_name` 等列 | `sql/init.sql`、trace 迁移与健康检查代码、`src/test/java/com/pangruixin/llm/mentor/agentx/trace/` | 复用已完成迁移、LLM/TOOL 落库与写入异常检查 |
| 文件查询缺用户归属校验 | `service/FileManageService.java`、`domain/entities/AgentxFile.java`、`controller/FileController.java`、`tools/AnalyzeFileTool.java` | 复用现有修复；S5 验代表业务场景，不重新展开八路径安全专项 |

已知的 `agentx_session` 持久化 SQL 问题、S2-C3 管理链路 `PARTIAL`、EXPLAIN 部分异常 fail-open，以及 `benchmark-bird.yaml` 中 JOIN/LIMIT/EXPLAIN 的旧待验证状态，均须如实说明影响。**只修实际阻塞当前做题或导致误判的部分**；不将历史“必须硬化/封箱”等措辞继续作为学习前置条件。账号只读能力复用已有授权证据，不通过一次成功 SELECT 冒称已经证明不能写入。

### 0.4 最小实验约定

- **最少产物**：一份运行配置、逐题 JSONL/CSV、一份 Markdown 汇总；需要排错时附工具事件。继续使用 `eval/config/`、`eval/datasets/`、`eval/scripts/`、`eval/runs/<run_id>/`，不新增平台目录体系。
- **记录什么**：数据版本/题号、模型及关键参数、提示词版本或实际文本、evidence 开关、数据库引擎、比较器版本、超时/轮数。已有 hash 可以沿用，不强制新增指纹或签名。
- **公开基准的口径**：记录数据版本、子集题号、SQL 方言、上游评分器版本和实际运行状态。项目内指标和上游评分器产出的指标各自保留，分数随对应样本范围报告。
- **逐题最少字段**：`run_id/question_id/db_id/final_sql/status/correct/error/duration_ms`；按需关联现有会话/工具 ID。业务题可使用 `case_id`；不要先设计大 Schema 再跑第一题。
- **执行与评分分开**：`status` 记实际完成、失败、超时、阻断或未运行；`correct` 为 `true/false/null`。`null` 必须有不可评分原因；错误、缺失和超时仍显示在总样本数及终态统计中。
- **预测与结果分开**：探针用于探索；`final_sql` 来自明确最终提交。Guard 改写、探针 LIMIT、JDBC 截断与界面预览须能区分，不能悄悄改变最终预测后再报分。
- **先保证判分有效**：Gold 只给验证器；预测与 Gold 在相同数据版本、正确只读目标执行。公开 BIRD 与业务评测分开；业务权限/脱敏不能被公开 EX 替代。
- **默认串行**：单题独立上下文，设置超时与轮数上限；复用已有重试。不要提前做并发调度、完整取消框架或生产鉴权体系。
- **证据按需保存**：保存公开模型响应、工具入参/结果、错误和可测耗时；不杜撰未采集的中间过程或模型内部推理。业务样例优先合成数据，密码/API Key 不写入结果。

### 0.5 会话状态与学习路线

| Session | 状态 | 依赖 | 本阶段成果/证据 |
| --- | --- | --- | --- |
| S1 | DONE | 无 | 6 类问题 × 2 个身份 = 12 样本，12/12 PASS；用户 2026-11-25 验收；`eval/reports/S1_SMOKE_REPORT.md`、`docs/evaluation/S1_HANDOFF.md` |
| S2 | DONE | S1 | 双目标 20 题、Schema/目标映射、只读接入与四工具已交付；用户 2026-11-29 验收结案；`eval/reports/S2_STEP_8_7.md`、`docs/evaluation/S2_HANDOFF.md` |
| S3 | DONE | S2 | 三题覆盖两库，3/3 实验执行匹配。完整读行、重复行、NULL、超时检查通过。见 `docs/evaluation/S3_HANDOFF.md` |
| S4 | DONE | S3 | 40/40 终态与续跑验收通过。官方 EX 重评分补做已完成，Agent 10/20、Baseline 9/20，与实验执行匹配逐条一致。见 `docs/evaluation/S4_HANDOFF.md` |
| S5 | DONE | S1 | 40 个独立题、2 个身份变体另计。首批实跑 8 题已验收，补测 21 题后形成 S8 优化前基线，累计实跑 29/40，规则通过 18/29。见 [S5 补测报告](../eval/reports/S5_PRE_S8_20261203/report.md)。 |
| S6 | BLOCKED | S5、人工参考 | 学习、人工裁决和交接已完成。留出与人工一致 10/10、严重事实错误漏判 0/3，当前 Judge 因维度评分稳定性暂不采用。见 `docs/evaluation/S6_HANDOFF.md` |
| S7 | DONE | S4、S5、S6 的明确校准结论 | 四维报告和离线复算已验收，业务维度使用 S5 首批 8 题。见 `eval/reports/S7/report.md`、`docs/evaluation/S7_HANDOFF.md`。 |
| S8 | DONE | S7、S5 优化前基线 | 29 道历史实跑题全量回归已验收，原规则通过 18/29 → 24/29。四题定向与 11 题补测单列，见 [S8 交接](evaluation/S8_HANDOFF.md)。BIRD SQL 专项为独立选学。 |
| S9 | IN_PROGRESS | S8、预算与停止语义确认 | Step 1 用 S8 Trace 手算预算。后续在独立评测链验证停止与恢复，含 3 类故障、2 个正常样本。见 [源码核对与交接](evaluation/S9_HANDOFF.md)。 |

教学默认按 S3 → S4 → S5 → S6 → S7 → S8 → S9 推进；S5 的工程依赖只有 S1，不因此自行切换课程。状态使用 `TODO/IN_PROGRESS/PENDING_HUMAN/BLOCKED/DONE`；改文档不改变尚未执行的会话状态。完成工程不要求模型全答对，要求过程跑通、结果可信、失败可解释。

## 1. 核心实施会话（S1 - S9）

### S1：执行与 trace 冒烟闭环（已完成，成果索引）

> S1 已验收，不重新执行或补审批。原过程保留在 `docs/evaluation/S1_HANDOFF.md`；本节仅保留学习目标与成果。

#### 【🎓 学习目标与微理论】

1. **为什么 Agent 评测不能只看最终回答？** 结合 `ExecuteSqlTool` 的权限/脱敏与 `CalculateTool`。反例：越权读到他人收入后，答案数字仍可能正确。
2. **什么是 Trace（链路追踪）？** 结合 `DodoAgent` 与 `agentx_trace`。反例：页面答复成功，但工具证据未保存，无法排查错因。
3. **为什么“工具返回成功”不等于“业务成功”？** 结合工具错误文本与保护性拒绝。反例：工具正常返回“除零错误”，不能判计算正确。

- **目标**：交付真实 Agent 执行、trace 留痕和 12 样本冒烟闭环。
- **涉及模块/文件**：`CalculateTool`、`skills/data-analysis/SKILL.md`、trace 迁移/健康检查、`FileManageService`、`DodoAgent`、`AgentController`、`eval/scripts/run-eval.ps1`、`run-matrix.ps1`、`export-trace.ps1`。
- **前置依赖**：本地测试环境和模型；当前已经完成。
- **具体任务拆解**（已完成动作，非新待办）：
  1. **Step 1：统一工具契约**，通过真实 ToolCallback 验证计算参数及错误返回。
  2. **Step 2：兼容 trace 表**，完成幂等迁移、真实 LLM/TOOL 落库和写入异常健康检查。
  3. **Step 3：修复文件归属**，完成可信身份与相关访问路径回归。
  4. **Step 4：运行冒烟矩阵**，从 1 题扩到“6 类问题 × 2 个身份 = 12 个样本”，验证可控超时后可继续。
- **验收标准**：已记录 12/12 PASS、真实 span 和故障检查；用户已于 2026-11-25 确认。已知会话持久化问题按原交接记录说明，不重开 S1。
- **交接给下游的产物**：现有 Runner、记录 Schema、12 样本矩阵、trace 导出、`eval/reports/S1_SMOKE_REPORT.md`、`docs/evaluation/S1_HANDOFF.md`。

### S2：BIRD 数据与 Schema 接入（已完成，成果索引）

> S2 已于 2026-11-29 正式结案。第一题真实 BIRD 做题与 Gold 比较属于 S3，不追加为 S2 验收条件。

#### 【🎓 学习目标与微理论】

1. **什么是 BIRD 评测？** 结合 `manifest.json`、`subset-20.jsonl`。反例：把项目自编业务问句当作公开 BIRD 题目。
2. **什么是 EX（执行准确率）？** 结合 `EvaluationQueryService` 和 S3 待新增验证器。反例：SQL 执行成功就记正确，忽略查询了错误记录。
3. **为什么 Schema 改造是 NL2SQL 的核心难点？** 结合 `BirdSchemaProvider` 与目标映射。反例：给 `formula_1` 题目提供 `student_club` 的表结构。

- **目标**：准备可直接用于做题的 BIRD 数据、目标库、Schema 与 Agent 工具。
- **涉及模块/文件**：`eval/datasets/bird/manifest.json`、`subset-20.jsonl`、`annotations/`、`exports/`、`eval/config/benchmark-bird.yaml`，以及 `eval/agent/`、`eval/targets/`、`eval/schema/`、`eval/query/`。
- **前置依赖**：S1；当前已经完成。
- **具体任务拆解**（已完成动作，非新待办）：
  1. **Step 1：接入公开数据**，保留来源和版本，形成 `formula_1`、`student_club` 各 10 题的固定子集。
  2. **Step 2：连接双目标并导出 Schema**，建立只读账号、快照和题目到目标的映射。
  3. **Step 3：装配并验证四工具**，交付 `listTables/describeTables/validateSql/executeSql` 及接入测试与产物。
- **验收标准**：已有双目标、20 题、Schema/映射与接入验证，用户已正式验收。历史隔离/离线检查结果保留，不要求重复压力测试、hash 核对或封箱。尚无正式 20 题 EX。
- **交接给下游的产物**：现有双目标连接配置、20 题及原始标注、Schema 快照、四工具代码，`eval/reports/S2_STEP_8_7.md`、`docs/evaluation/S2_HANDOFF.md`。S3 优先读当前摘要与所需命令，不通读数千行开发历史。

### S3：最终 SQL 提交与执行验证

#### 【🎓 学习目标与微理论】

1. **什么是探针 SQL？为什么绝不能取最后一条 SQL？** 结合 `BirdEvaluationToolset` 的探针定义与 `BirdPromptBuilder`。反例：模型答题后又查一行样例，最后一次调用并不是最终答案。需要明确 `final_sql`。
2. **什么是独立执行验证器？** 结合 `EvaluationQueryOutcome`、`SqlResult` 和现有行数限制。反例：只比前 20 行预览，后面的差异被漏掉；或把权限改写后的 SQL 偷换成公开预测。

- **目标**：先看懂一题“模型产出最终 SQL → 独立执行比较 → 得分”，再用总计 3 题验证入口可复用。
- **涉及模块/文件**：复用 S2 的双目标、数据、`BirdEvaluationAgentFactory`、`EvaluationDataSourceManager` 和 `EvaluationQueryOutcome`。Step 1–2 已在 `BirdPromptBuilder` 补最终提交约定，通过 `eval/scripts/run-bird.ps1` 运行单题、记录模型和工具事件，并调用 `BirdSqlVerifier` 独立判分。
- **前置依赖**：S2 DONE，模型和双目标库可连接；使用现有只读账号。运行前做一次必要连接检查即可。
- **具体任务拆解**：
  1. **Step 1：让模型做第一题，拿到明确最终 SQL。** 从 20 题选一题，展示 question/evidence/Schema；在最终响应约定中补明确的 `final_sql` 字段或固定提交标记，保存模型响应和工具事件。优先沿用四工具，不另造提交工具平台。缺少提交时记无预测，不从最后一次 SQL 调用兜底。用真实模型和真实目标运行，讲清探针与最终 SQL 的差别；不要求第一题答对。
  2. **Step 2：独立执行两条 SQL，现场算这一题。** 验证器读取最终 SQL 与对应 Gold，用同一只读目标库按 SQL 原样执行，比较完整结果。展示两边结果及差异，保存判定与原因。本地比较规则和 S4 的汇总口径见下方。
  3. **Step 3：用另两题验证并交接。** 总计选 3 题，覆盖两个 db_id；每题保存最终 SQL、参考执行状态、判定及耗时。用少量固定输入核对比较器的正确/错误结果、重复行/NULL 与超时处理；遇到 Gold 无法执行或题意冲突列为待人工核查，不私改答案。记录一条单题命令与一条重评分命令，汇总到同一结果表。
     - 讲解重复行测试时，并排展示测试实际返回的两组原始行和比较器的判定。例如，若活动名分别为 `[A, B]` 和 `[A, A, B]`，当前比较器会判匹配。请学习者想一想：题目问“出现过哪些活动”时，这个判定是否合适？如果题目要求“每次出席各列一行活动名”，多出的那一行意味着什么？结合这一例子解释第 310 题的“匹配”能支持什么结论。
- **验收标准**：
  - 3/3 题都有真实尝试记录，覆盖两个目标；至少 1 题完成真实模型、最终提交、预测与 Gold 执行及比较，不要求模型全部答对。
  - 能明确区分探针与最终提交；缺失/解析失败有明确状态，Gold 未进入模型输入。
  - 至少一个超过工具预览行数的固定结果验证完整比较；确认不受探针 LIMIT/JDBC 默认截断影响。比较口径、错误和不可评分原因可复核。
  - 有可运行的单题与比较入口、3 题结果和简短交接；不以全链路 SQL 事件体系、多个新 Schema 或 trace 平台作为前提。
- **交接给下游的产物**：最终提交适配、单题/验证入口、3 题结果、比较器来源与口径、Gold 争议清单（如有）、`docs/evaluation/S3_HANDOFF.md`。

#### S3–S4 判分口径

- **当前用实验执行匹配**。第 310 题使用 `bird-jdbc-row-set-v1` 比较完整行集合，忽略行顺序、重复行和列别名，按列位置比较，`NULL` 只与 `NULL` 匹配，JDBC 数值按十进制比较。验证查询沿用 SQL 原有的限制，保留只读检查和单条查询超时。官方 EX 的实际运行与独立汇总见 S4 补做练习。
- **逐题保留判定与原因**。预测和 Gold 都成功执行时，结果相同记 `correct=true`，结果不同记 `correct=false`。无预测、预测执行失败或超时、Gold 执行失败等情况记 `correct=null`，保留发生阶段和具体原因。Gold 异常交人工复核，原始标注继续保留。
- **两组用同一口径汇总**。S4 主表每组用正确数 ÷ 固定 20 题，`false` 和 `null` 都留在分母，原因按类列出。经人工审核认定 Gold 无效时，可以另列审核后口径及受影响的题号。Agent 和 Baseline 固定使用同版本比较器；升级比较器时，两组统一重评并另列结果。

### S4：完整批跑与 Baseline 对比

#### 【🎓 学习目标与微理论】

1. **什么是可复现的评测？** 结合 S3 配置与结果。反例：重跑时偷偷换了数据、提示词和会话，却把分数变化归因模型。复现要求条件可说明，不承诺随机模型逐字一致。
2. **什么是 Baseline（基线）？怎么保证对比公平？** 结合 `BirdPromptBuilder` 与同一验证器。反例：Agent 得到完整 Schema/evidence，Baseline 缺这些输入，却直接比较高低。

- **目标**：用现成 20 题分别运行 Agent 和直接 NL2SQL Baseline，得到第一张可信的逐题对比表。
- **涉及模块/文件**：**已有可用**：S2 的 20 题、Schema、目标和 S3 验证器；**需改造**：单题入口增加顺序批跑和简单续跑；**需新增**：使用现有 ChatModel 配置的直接 NL2SQL Baseline 与结果对比入口。不要为此重构整个 `DodoAgent`。
- **前置依赖**：S3，模型/双目标可用；先声明两组模型、输入、超时/轮数及本轮规模。
- **具体任务拆解**：
  1. **Step 1：明确想回答的问题，再跑一对样本。** 跑第一题前，请学习者用一句话写下实验问题，记在已有的运行配置或报告里。例如，“给同一模型相同的题目、evidence 和 Schema，允许多轮查表和试跑 SQL 后，哪些题的结果有变化，多花了多少时间？” Baseline 一次生成最终 SQL，Agent 可调用工具，两组走同一个验证器。先用同一道题各跑一次，说明提示词、交互次数和预算的差别。配置未变时，这一对结果可直接计入后续 20 题。
  2. **Step 2：顺序跑完两组 20 题。** 每题独立上下文，保存一条结果后再跑下一题；已有记录可续跑，不重复计分。采用本轮首次产生明确终态的尝试，终态包含成功、错误和超时；基础设施修错后的补跑另列，不覆盖原成绩；不得事后挑最好成绩。小规模中断再续跑一次，确认能跳过已完成题目即可，不做并发调度器。
  3. **Step 3：算分并一起看差异。** 两组各输出正确数/20、执行成功数、失败/超时/不可评分数和总耗时；列出双对、双错、Agent 独对、Baseline 独对。若比较器尚为简版，只报告实验执行匹配率；官方口径接通后另列所选版本 EX。查看至少 3 个差异或失败样本，小子集不用于推断总体提升。
     - 回到 Step 1 写下的问题，用配对题号、两组的判定和实际耗时作答。挑一题沿工具记录看模型查到了什么、最终提交了什么。若证据只显示某次工具调用与答对同时出现，就把它记作待验证的解释。
- **验收标准**：
  - 两组均有 20/20 题的尝试及终态记录，共 40 条选定结果；正确、错误、超时、未完成等计数能对齐总题数，原始分母不缩小。
  - 同题使用相同数据、Schema/evidence 和比较器；模型、提示词/工具、预算差异有简短说明。
  - 续跑不丢已完成结果、不重复计分；两组逐题对齐，可离线重算差异表。
  - 不强制扩到 100 题/全量，不要求置信区间或全面成本监控；这些均留作选学。
- **交接给下游的产物**：Baseline、顺序批跑/续跑与对比入口，两组运行配置、40 条选定结果、逐题差异和简短报告，`docs/evaluation/S4_HANDOFF.md`。

#### 补做练习 · 官方 EX 重评分

状态 `DONE`（2026-12-02）。BIRD Mini-Dev MySQL 20 题子集 EX 为 Agent **10/20（50%）**、Baseline **9/20（45%）**。两库试跑与异常、超时对照通过，正式评分 40/40 条与原 S4 判定一致。数据版本、评分规则和复现入口见 [S4 交接](evaluation/S4_HANDOFF.md#补做练习--官方-ex-重评分)。S7 可直接离线读取 [官方 EX 汇总](../eval/runs/s4-mini-dev-20/official-ex/summary.json) 和 [逐题判定](../eval/runs/s4-mini-dev-20/official-ex/results.jsonl)。

1. **先对齐数据和评分入口。** 从 `eval/runs/s4-mini-dev-20/results.jsonl` 读取两组各 20 条既有 `final_sql`，按组别、`db_id`、`question_id` 对上固定子集和原始 Gold。以 `eval/datasets/bird/manifest.json` 锁定的数据和上游评分器为起点，核验两者在现有 MySQL 目标上的兼容性，记录实际使用的官方版本、输入适配和只读连接方式。保留官方评分规则，执行仅需输入既有预测和 Gold。
2. **先试两题，再重评两组。** 从 `formula_1` 和 `student_club` 各选一题试跑，核对题号对应、连接、结果和分母，并用受控样例核验执行异常与超时处理。确认后评分完整的 40 条预测，核对每组保留 20 条结果。单独保存官方评测的逐题判定、原因、可复算入口和两组各自的正确数／20。若遇版本或环境阻塞，保留具体原因和运行状态，供 S7 如实展示。
3. **并排读本地与官方判定。** 保留原 S4 结果，按组别和题号并排展示两套判定。逐题记录差异原因或待核实的证据，例如输入、数据库执行、超时或结果比较。若判定全部一致，记录一致范围。请学习者选一题看两边如何评分。实跑成功后使用名称「BIRD Mini-Dev MySQL 20 题子集 EX」，注明数据和评测器版本，这个分数的适用范围是这 20 题。

### S5：业务数据集与规则评分

#### 【🎓 学习目标与微理论】

1. **如何构建 Golden Dataset（黄金数据集）？** 结合 `DataScopeResolver`、`SensitiveFilter`、`CalculateTool` 与文件链路。反例：一个问题复制给 40 个账号就说有 40 个独立用例，或用被测改写器生成自己的标准答案。
2. **为什么权限、脱敏必须用硬编码规则判定，不能用大模型判定？** 结合权限与脱敏输出。这里指确定性程序断言，可用配置表达。反例：Judge 因回答流畅给高分，就忽略越权数据或明文敏感字段。

- **目标**：构建首批 40 个独立业务用例，先用 8 个代表用例学会规则判分，区分“SQL 答对”和“符合业务约束”。
- **涉及模块/文件**：**已有可用**：业务 Agent、S1 Runner、`DataScopeResolver/DataScopeRewriter/SensitiveFilter/CalculateTool`、文件与外部工具；**需改造**：复用 Runner 承载业务题和规则结果；**需新增**：`eval/datasets/business/cases.jsonl`、合成夹具及简单规则评分配置/脚本。没有真实服务证据的能力不标已覆盖。
- **前置依赖**：S1，用户确认业务口径、权限/脱敏规则与哪些题必须调用 CalculateTool；不依赖 BIRD 得分生成业务 Gold。
- **具体任务拆解**：
  1. **Step 1：先把 8 个例子定义清楚。** 选择 SQL 结果、权限、脱敏、指标计算的代表用例，包含正例与反例；列出问题、身份、数据夹具、独立预期、检查规则、Gold 来源。CalculateTool 按题标“必须/可选/不适用”，不能一律把不用工具判错。用合成数据独立核算，不建设防伪系统。
     - 其中 1 题由学习者亲自设计：选一个业务问题，指出最想发现的错误，给出一小组数据，并算出正确行为和错误行为各会得到什么。卡住时可参考“店员查本店收入”：本店 100 元、其他店 0 元时，误算两店也会得到 100；把其他店改为 70 元，正确结果仍是 100，误算会得到 170。Codex 把学习者选定的例子写进现有夹具和规则，Step 2 运行时一起核对预期与实际。
  2. **Step 2：运行这 8 题并写规则判分。** 复用 S1 工具/trace 与执行结果，判断期望值、允许的数据范围、敏感字段输出和必要工具调用；正常返回错误文本也要判业务失败。用至少一个确定的越权反例和一个泄露反例验证规则会失败；这些结果单列，不能让 Judge 或结果准确率抵消。
  3. **Step 3：扩成 40 个独立用例并交接。** 建议 SQL 8、权限 10、脱敏 6、计算 6、文件/RAG/图片 6、Skills/联网/图表 4；可按实际能力调整分布，保留独立问题总数 40。身份变体另计。未运行、缺服务、Gold 有争议分别记录；真实 RAG 未启用不能用回退文本冒充。首轮只要求 8 题真实执行，其余按学习需要分组批跑，不逐路径审批。
- **验收标准**：
  - 40 个唯一独立 `case_id`，都有明确预期、Gold 来源/标注状态和所属能力；身份变体不计入 40。
  - 至少 8 个代表用例完成真实 Agent 运行和规则评分，包含权限/脱敏正反例；规则负例能稳定检出已知越权与泄露。
  - 能从夹具独立复算至少 3 个 Gold；争议由人裁决，未运行和真实服务缺口显示在覆盖率中。
  - 不把覆盖所有 SQL 语法、全部权限组合或全部外部服务作为首轮验收条件。
- **交接给下游的产物**：40 题数据集与夹具/预期、规则评分入口、8 题以上实际结果、简短覆盖/待核查表，`docs/evaluation/S5_HANDOFF.md`。

#### 补测记录 · S8 优化前业务基线

2026-12-03 新增实跑 21 题，包括全部 20 道 `ready_not_run` 和通过 S1 原生入口实跑的第 22 题。补测沿用同一 Agent JAR 哈希、`deepseek-chat` 模型别名、业务库和 `s5.business-rules.v1`。模型供应商快照尚未锁定。按题号合并首批与补测，作为 S8 的业务基线。

| 批次 | 实跑 | 可评分 | 规则通过 | 规则失败 |
| --- | ---: | ---: | ---: | ---: |
| S5 首批 | 8 | 8 | 4 | 4 |
| 新增 ready 用例与第 22 题 | 21 | 21 | 14 | 7 |
| 合并基线 | 29 | 29 | 18 | 11 |

- 运行覆盖从 **8/40（20.0%）** 到 **29/40（72.5%）**。已运行题可评分 **29/29（100%）**，规则通过 **18/29（62.1%）**。执行失败、阻断和超时各 0。报告记录的证据 Schema 和 Trace 核对均为 29/29。
- 能力运行覆盖为 SQL **8/8**、权限 **10/10**、脱敏 **5/6**、计算 **6/6**、文件／RAG／图片 **0/6**、Skills／联网／图表 **0/4**。未运行的 11 题是第 26 题和第 31–40 题，按逐题表记录的夹具、链路和服务缺口后续补测。
- 本批有权限检查的 8 题未观察到范围外 ID，有泄露检查的 5 题未观察到敏感原值泄露。第 16、21 题的权限取证规则失败保留，交给 S8 复核。
- 结果与复现见 [补测报告](../eval/reports/S5_PRE_S8_20261203/report.md)、[汇总 JSON](../eval/reports/S5_PRE_S8_20261203/summary.json)、[40 题覆盖表](../eval/reports/S5_PRE_S8_20261203/coverage.jsonl) 和 [S8 交接与复现命令](../eval/reports/S5_PRE_S8_20261203/HANDOFF.md)。

### S6：LLM-as-Judge 校准

本轮学习、裁决与交接已完成。现有交接中的 `BLOCKED` 表示这版 Judge 暂不采用，S7 可使用已有的校准结论。

#### 【🎓 学习目标与微理论】

1. **什么是 LLM-as-Judge？它有哪些偏见（位置偏见、长度偏见）？** 结合 S5 的回答与规则结果。反例：错误长答案比正确短答案得分高；成对比较时交换顺序就换了赢家。
2. **为什么必须先人工校准裁判？** 结合待新增 rubric 和人工参考。反例：Judge 自报“很有信心”就直接算正式分数，实际持续漏判事实错误。先校准量具，再评 Agent。

- **目标**：用小样本学会校准 Judge，判断它在本项目回答质量评分中是否可用。
- **涉及模块/文件**：**已有可用**：S5 的业务问题、预期、回答与证据；`prompt/SystemPrompt.java`、`skills/data-analysis/SKILL.md` 提供报告要求参考；**需新增**：`eval/judge/rubric.yaml`、Judge 输出约定/调用入口、人工参考和校准结果。仓库当前没有已可用的 Judge。
- **前置依赖**：S5；用户提供/确认人工参考并预先确认学习版判定门槛；明确 Judge 模型与小规模调用预算。
- **具体任务拆解**：
  1. **Step 1：先让人定义判分。** Judge 评事实、完整性、解释和证据支持等回答质量，权限、脱敏和 SQL 结果由规则判。准备 10 条校准材料和 10 条互不重叠的留出材料，包含事实错误、证据不足与长短反例。可复用 S5 已保存的真实回答，以人工构造的回答和固定反例补足，逐条标明来源，参考判定可由一人标注和确认。输出至少包含 `case_id`、维度分（0–4）、通过/失败/弃权、简短理由、证据和模型/rubric 版本，弃权的相应分数为 `null`。
  2. **Step 2：用 10 条材料校准，再检查另外 10 条。** 校准集用于改 rubric，留出集用于检查；不能看完留出结果后调规则，再把同一留出集当未见样本。默认学习门槛为可解析 JSON 10/10、留出判定与人工一致至少 8/10、人工指定严重事实错误漏判为 0；由人事先确认，不看分后偷偷放宽。
  3. **Step 3：看偏差与波动，决定是否采用。** 对 3 个代表样本额外重复一次，观察判定变化和长短偏好；采用成对比较时再做 2 组顺序交换，单答案评分无需另搭成对评测。列出分歧，用户判断学习版校准是否通过；通过后用冻结的 Judge 给 S5 已运行的 8 条实际回答打分并保存 verdict，供 S7 离线汇总；未通过则不发布 Judge 分数，S7 将回答质量标为未校准/不可发布。冻结模型、rubric 和证据格式，后续更换时重检这批参考材料。
- **验收标准**：
  - 校准/留出各 10 条、不重叠，人工参考和分歧可查看；检查结果按事先确认的门槛判断。
  - 有结构化输出、弃权、版本与实际校准结果；用户确认可用后才用于 S7 的回答质量分。
  - 严重错误漏判、偏差和重复变化如实列出；不声称 20 条小样本证明 Judge 在所有任务上可靠。
  - 不要求双评审、复杂统计门槛或独立漂移平台；未通过时允许 S7 继续展示规则分和 Judge 缺失状态。
- **交接给下游的产物**：rubric/提示词、Judge 调用与输出约定、20 条人工参考及分区、实际校准表和人工结论，`docs/evaluation/S6_HANDOFF.md`。

### S7：统一评分与报告

已验收的 [S7 四维报告](../eval/reports/S7/report.md) 对应 S5 首批 8 道实跑题，规则通过 4/8。12 月 3 日补测后的业务基线由 [S5 补测报告](../eval/reports/S5_PRE_S8_20261203/report.md) 单独交接给 S8，比较时标明所用批次和分母。

#### 【🎓 学习目标与微理论】

1. **怎么看评测报告？为什么要看分母和覆盖率？** 结合 S4 的 20 题与 S6 弃权。反例：只把完成的 6 题拿来算 100%，隐藏另外 14 题。
2. **为什么绝对不能出一个“综合加权总分”？** 结合 S5 规则失败。反例：泄露别人收入，但因 SQL 正确、文风漂亮，平均分仍被标成通过。

- **目标**：读取已保存结果，离线生成一份能看懂的四维报告，不为汇总再调用模型。
- **涉及模块/文件**：复用 S4 批跑结果、S5 规则分、S6 校准与采用状态。官方 EX 补做产物就绪时一并读取。评分汇总脚本建议使用 `eval/scripts/score-run.ps1`，报告使用 Markdown。
- **前置依赖**：S4、S5 已交付，S6 有明确校准结论。官方 EX 补做未开始或遇到阻塞时，报告中标明实际状态，S7 可继续。当前回答质量标为「未校准」，分数留空。
- **具体任务拆解**：
  1. **Step 1：离线汇总已有结果。** 仅读取已保存的逐题结果、业务规则评分、Judge 裁决和可用的官方 EX 产物。统计分子、分母、状态和不可评分原因。Gold 有争议时保留原始口径，审核后口径另列。
  2. **Step 2：生成四维报告并一起解读。** 按第 2 节输出公开 SQL 结果、实际执行、业务约束、回答质量；列出硬失败、未运行/Judge 弃权、基本耗时和可得成本。不强制 HTML 仪表盘、多维切片或置信区间。
     - 从逐题记录汇总 Agent 与 Baseline 各自的总体和按库正确数／题数，分别列实验执行匹配率和可用的官方 EX。S4 的本地结果是总体 10/20 对 9/20，`student_club` 为 7/10 对 5/10，`formula_1` 为 3/10 对 4/10。请学习者用一句话说明总体只差一题、两库对比方向不同，以及这个小样本能支持什么结论。
     - 用 S6 练习读采用裁决。留出判定与人工一致 10/10，复评中两条样本出现维度分变化，且有弃权规则执行偏差，当前 Judge 暂不采用。报告同时写明校准与复评证据、采用状态，回答质量分数留空。
  3. **Step 3：复算并挑出待诊断问题。** 同一输入重复汇总一次，关键指标一致；用缺失预测、预期拒绝、Judge 弃权三个小例子检查分母。挑选最多 3 个有学习价值的问题交给 S8。
- **验收标准**：
  - 有一份可重复生成的 `summary.json` 与 `report.md`；四维独立，每个百分比能看到分子/分母/覆盖情况。
  - 总体与两库的统计可回溯到原题。官方 EX 列明评分版本及子集，或写明实际运行状态。回答质量列明 Judge 采用结论，并附该结论的证据。
  - 原始题数与状态计数对齐，失败/超时/缺失不消失，Judge 不可用不会伪装成高分或零成本。
  - 越权/泄露单列，不存在抵消它们的综合加权总分；低分能关联到题号及已有证据。
  - 重评分不调用模型；相同输入的关键结果不变。
- **交接给下游的产物**：汇总脚本、简短报告模板、实际 JSON/Markdown 报告、最多 3 个待诊断问题，`docs/evaluation/S7_HANDOFF.md`。

### S8：trace 查询与失败重放

- **目标**。学习者能查证据、找最早偏离点、区分事实与原因假设，并设计一次有通过题和权限回归的改动验证。
- **前置依赖**。S7 已验收，S5 优化前基线为 29/40 实跑、29/29 可评分、18/29 规则通过，11 题缺测。按 S5 补测批次对比首轮业务实验，S7 交接提供 BIRD 候选。[S7 交接](evaluation/S7_HANDOFF.md) · [S5 补测交接](../eval/reports/S5_PRE_S8_20261203/HANDOFF.md) · [补测报告](../eval/reports/S5_PRE_S8_20261203/report.md) · [基线汇总](../eval/reports/S5_PRE_S8_20261203/summary.json)
- **学习节奏**。每个 Step 先讲原理，再展示一段真实记录。学习者先指出最早偏离点及证据，Codex 随后反馈该判断能成立到哪一步。每次展示一组关键事件或一题结果，需要时再展开。进入 Step 3 前由学习者确认假设、唯一改动、预期和复跑范围。[命令和证据静态核对](evaluation/S8_PLAN_REVIEW.md)
- **证据与数据保护**。历史查询优先读取本地存档，需要补查时沿用评测侧的只读入口。读取和展示仅限诊断所需字段。密码、API Key、Token 等凭据留在原有凭据配置中，学习笔记与交接只保留脱敏摘录、引用和必要的技术标识。第 22 题的执行层补测只使用隔离环境与合成夹具，保留现有 SQL 保护。原始 Gold 与评分规则作为固定的评测输入。

#### 【🎓 学习目标与微理论】

1. **什么是最早偏离点？** 沿一次运行向前核对预期和实际，找出第一个有直接证据显示偏离的位置。同一个失败分数可能来自选错库、执行失败、回答格式或评分器读值。第 30 题的 JSON 内容与 Gold 相符，完整回答却无法解析。沿原始流、保存答案和评分输入逐层定位，比单看「失败」能多确认哪里出现了过程文字。更早的环节缺证据时标「未确认」，结论只引用可观察的请求、事件、输出和判分，模型内部推理保持未知。
2. **怎样用 trace 重放和归因？** 事件顺序说明先后关系，`duration_ms` 等观测值说明对应范围的耗时。整个运行与单个 span 耗时分别读，缺时长标「未记录」，重叠 span 按各自范围解释。下面三种操作各回答一个问题。一次在线重跑通过能为假设提供有限证据，原失败仍作为比较依据。

| 操作 | 实际读写与执行范围 | 能回答的问题 |
| --- | --- | --- |
| 历史 Trace 还原 | 只读保存的 SSE、工具事件、span 和结果。模型、工具及答案均沿用既有记录。 | 那一次运行发生了什么，哪一步有证据？ |
| 离线重新评分 | 复制同一份答案和关联取证到独立批次，执行原评分器并写新评分文件。模型和工具调用数均为 0。 | 给定同一份评分输入，解析和规则判定能否复现？ |
| 在线重新运行 Agent | 用受控条件调用模型，可能产生新的工具调用和答案，以新上下文和新 Run ID 落盘。 | 这次改动是否得到预期结果，有没有观察到退化？ |

| 检查顺序 | 环节 | 要核对的证据 |
| --- | --- | --- |
| 1 | 目标选择 | 原始任务、用例数据、实际目标数据库和业务对象是否一致 |
| 2 | Schema 理解 | 已提供的表、字段、类型、关联说明与后续实际选用是否一致。是否理解只能从可见行为推断 |
| 3 | 工具调用 | 调用的工具、参数、调用 ID 和原始事件位置 |
| 4 | 工具执行 | 工具返回、执行成功或拦截、可取得的 SQL 结果和执行证据 |
| 5 | 结果理解 | 从工具结果到后续转换、过滤、计算和答复的值是否一致 |
| 6 | 最终输出 | 完整回答是否正确、完整、符合用例规定的格式 |
| 7 | 评分器判定 | 核对评分器实际读取的输入、规则版本、解析、值比较和最终判定 |

#### 第一阶段 · S5 业务问题诊断

##### Step 1 · 用第 30 题查到原始证据

- **学习目标**。能从题号找到运行与会话，再从完整回答反查工具事件和评分输入。
- **微理论**。题号标识用例，Run ID 标识一次尝试，conversation ID 关联会话。Trace 提供过程证据，SSE 提供流中的事件和文本，评分器读取保存的答案。比对三个来源才能定位文字在哪一侧首次出现。
- **真实案例**。第 30 题保存了 Runner 结果、RunRecord、SSE 和归一化 trace。先在学习时对照一次 `executeSql` 调用与回答片段，其他事件按问题需要查看。
- **实际操作**。从仓库根目录使用 PowerShell 7，以下示例已在 7.6.9 检查。覆盖表的证据路径以仓库根目录为基准。先逐行读取 JSONL，再按实际格式读取每个工件。空证据路径、缺文件和坏记录均明确报错，错误提示只包含位置。

```powershell
function Get-S8EvidencePath([string]$Path) {
    if ([string]::IsNullOrWhiteSpace($Path) -or -not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "证据路径为空或文件缺失：$Path"
    }
    (Resolve-Path -LiteralPath $Path -ErrorAction Stop).Path
}

function Read-S8Json([string]$Path) {
    $file = Get-S8EvidencePath $Path
    $raw = Get-Content -LiteralPath $file -Encoding UTF8 -Raw -ErrorAction Stop
    try {
        $row = ConvertFrom-Json -InputObject $raw -ErrorAction Stop
        if ($row -isnot [pscustomobject]) { throw '需要一个 JSON 对象' }
        $row
    } catch { throw "JSON 对象读取失败：$file" }
}

function Read-S8Jsonl([string]$Path) {
    $file = Get-S8EvidencePath $Path
    $lineNumber = 0
    foreach ($line in (Get-Content -LiteralPath $file -Encoding UTF8 -ErrorAction Stop)) {
        $lineNumber++
        if ([string]::IsNullOrWhiteSpace($line)) { continue }
        try {
            $row = ConvertFrom-Json -InputObject $line -ErrorAction Stop
            if ($row -isnot [pscustomobject]) { throw '需要一个 JSON 对象' }
            $row
        } catch { throw "JSONL 对象读取失败：${file} 第 $lineNumber 行" }
    }
}

$index = @(Read-S8Jsonl 'eval/reports/S5_PRE_S8_20261203/coverage.jsonl')
$indexedCases = @($index | Where-Object case_id -CEQ 's5_30_growth_with_zero_baseline')
if ($indexedCases.Count -ne 1 -or -not $indexedCases[0].executed -or -not $indexedCases[0].run_id) {
    throw '第 30 题应对应唯一一条已运行记录。如有多个尝试，先指定基线 Run ID。'
}
$entry = $indexedCases[0]
$result = Read-S8Json $entry.evidence.result
$runRecord = Read-S8Json $entry.evidence.run_record
if ($result.sample_id -cne $entry.case_id -or $result.run_id -cne $entry.run_id -or
    $result.run_id -cne $runRecord.run_id -or -not $result.attempt_id -or
    $result.attempt_id -cne $runRecord.attempt_id -or -not $result.conversation_id -or
    $result.conversation_id -cne $runRecord.session.conversation_id) {
    throw '题号、运行、尝试或会话标识对不上，请核对覆盖表与原运行目录。'
}
$result | Select-Object sample_id, run_id, attempt_id, conversation_id, duration_ms, terminal_event
$index | Where-Object run_id -CEQ $result.run_id | Select-Object case_id, run_id
```

按会话查询时列出候选运行，由学习者选定 Run ID 和尝试。第 30 题的 SSE 用事件分隔空行解析，再按事件顺序拼接 `Text.content` 与保存答案比对。下面只输出匹配状态和调用标识，工具参数、工具返回及答案正文从已核对的记录中选取脱敏片段。

```powershell
$index | Where-Object { $_.executed -and $_.evidence.result } |
    ForEach-Object { Read-S8Json $_.evidence.result } |
    Where-Object conversation_id -CEQ $result.conversation_id |
    Select-Object sample_id, run_id, attempt_id, conversation_id

$trace = @(Read-S8Jsonl $entry.evidence.trace)
$toolEvents = @(Read-S8Jsonl $entry.evidence.tool_events)
$ssePath = Get-S8EvidencePath $entry.evidence.sse_raw
$rawSse = Get-Content -LiteralPath $ssePath -Encoding UTF8 -Raw -ErrorAction Stop
$blockNumber = 0
$events = @(foreach ($block in ($rawSse -split '\r?\n\r?\n')) {
    $blockNumber++
    $data = @($block -split '\r?\n' | Where-Object { $_ -match '^data:' } |
        ForEach-Object { $_ -replace '^data:\s?', '' })
    if ($data.Count -eq 0) { continue }
    try { ConvertFrom-Json -InputObject ($data -join [char]10) -ErrorAction Stop }
    catch { throw "SSE 事件无法解析：$ssePath 第 $blockNumber 块" }
})
$terminal = @($events | Where-Object type -CEQ 'Complete')
if ($terminal.Count -ne 1 -or $terminal[0].conversationId -cne $result.conversation_id -or
    -not $result.session_id -or [string]$terminal[0].sessionId -cne [string]$result.session_id) {
    throw 'SSE 终态与保存结果的会话或 session ID 对不上。'
}
$text = -join @($events | Where-Object type -CEQ 'Text' | ForEach-Object { [string]$_.content })
$answerMatches = $text -ceq $result.answer
$start = $events | Where-Object { $_.type -ceq 'ToolStart' -and $_.toolName -ceq 'executeSql' } |
    Select-Object -First 1
if (-not $start.toolCallId) { throw '第 30 题缺少可关联的 executeSql ToolStart。' }
$callEvents = @($events | Where-Object { $_.toolCallId -ceq $start.toolCallId -and $_.toolName -ceq $start.toolName })
$callEvents | Select-Object type, toolName, toolCallId
$byCall = {
    $_.tool_call_id -ceq $start.toolCallId -and $_.tool_name -ceq $start.toolName -and
    $_.run_id -ceq $result.run_id -and $_.attempt_id -ceq $result.attempt_id -and
    $_.conversation_id -ceq $result.conversation_id -and
    [string]$_.session_id -ceq [string]$result.session_id
}
$linkedTrace = @($trace | Where-Object -FilterScript $byCall)
$linkedTool = @($toolEvents | Where-Object -FilterScript $byCall)
if (@($callEvents | Where-Object type -CEQ 'ToolStart').Count -ne 1 -or
    @($callEvents | Where-Object type -CEQ 'ToolEnd').Count -ne 1 -or
    $linkedTrace.Count -ne 1 -or $linkedTool.Count -ne 1 -or
    $linkedTrace[0].trace_id -ne $linkedTool[0].trace_id) {
    Write-Warning '工具事件或 span 缺失、有重复或归属不明，关联标记为未确认。'
} else {
    $linkedTrace | Select-Object trace_id, tool_name, tool_call_id, created_at, duration_ms
}
"拼接后的 SSE Text 与评分输入完全相同：$answerMatches"
```

| 查询需求 | 现有路径与边界 |
| --- | --- |
| 按题号或 Run ID | S5 的 `coverage.jsonl` 使用 `case_id` 和 `run_id`。BIRD 的 `eval/runs/s4-mini-dev-20/results.jsonl` 使用 `question_id`，结合 `mode` 或 `run_id` 区分同题记录，再从 `result_path` 读取保存的工具事件。 |
| 按 conversation ID | 从运行索引取候选。如需会话消息，现有 `GET /session/{conversationId}` 由 `SessionService.getConversation` 按登录用户重建消息。会话 ID 只缩小查询范围，同一会话可有多次尝试。 |
| 补查数据库中的 span | 先读第 30 题已有离线工件。确有缺口时可用 `& './eval/scripts/export-trace.ps1' -RunDir $runDir -OutputDir $newExportDir`，其中 `$runDir` 包含 RunRecord 和健康预检记录，`$newExportDir` 是独立输出目录。导出按会话取 span，并将 RunRecord 的标识写入导出行。原始入参与返回仍需在保存的 SSE 或其他真实来源查证。 |

- **观察重点**。按 `toolCallId` 和工具名匹配 SSE 的 `ToolStart.arguments`、`ToolEnd.result`，并以归一化记录的 `tool_call_id`、Run ID、尝试 ID、会话 ID 和可得 session ID 复核 span。导出行的 Run ID 可来自 RunRecord，同一 conversation ID 或导出标签不足以单独证明事件归属。优先用本次原始 SSE 的调用 ID、终态和运行窗口佐证。缺配对、重复事件或归属不明时标「未确认」。`created_at` 用于已记录的事件时间，`duration_ms` 表示对应时长，SSE 无时间的事件用序号。评分器读取 `result.json.answer`，与 SSE 原始分片分开保留，解析阶段再处理文本。现有存档已支持本题查询，后续发现缺口时才考虑评测侧的最小本地入口。
- **思考问题**。选一条工具调用，指出你用哪个 ID 配对、哪项数据能说明耗时。外层文字在原始 SSE 中何时可见，评分器收到的文本是否相同？
- **验收标准**。学习者能按题找到第 30 题、按 Run ID 定位原尝试、按 conversation ID 列出会话候选并核实归属。要能核对至少一对有证据的工具输入、返回及对应 span，把 SSE 分片、拼接后完整回答和评分输入串起来，并指出可用耗时与缺失记录。
- **交付产物**。可复制的本地查询命令、一份第 30 题的简短时间线、来源索引，以及未记录的字段或事件。

##### Step 2 · 给第 30、11、22 题写证据化诊断

- **学习目标**。能区分输出格式、数据类型契约和保护层取证三类偏差，知道什么时候应把归因留为假设。
- **微理论**。规则失败表示某项约定未满足或缺少要求的证据。在相同结果上追踪比较输入，在相同用例里追踪执行层，可以把一次失败拆成多个可独立验证的问题。
- **真实案例**。用第 30 题的格式失败练习离线复判，第 11 题查独立只读复算，第 22 题查看提前拒绝与历史执行层样例。
- **实际操作**。先从 [失败证据与归类](../eval/reports/S5_PRE_S8_20261203/failures.jsonl) 定位三题，再回到原始记录核对。每题填一次下方模板。
  - **第 30 题 · 最终输出格式**。对比 SSE 中的 `Text.content`、Runner 拼接保存的 `result.json.answer` 和 v1 解析器读取的完整文本。把 JSON 内容与 Gold 的核对单独列出。如果外层过程文字已在 SSE `Text` 中出现，最早可见偏离记在对外输出流。若文字只出现在拼接后的答案，核对采集逻辑。若评分输入符合原约定却被拒绝，再核对解析实现。上游缺证据时，记录能确认的边界，把 “Prompt 缺少约束” 留作实验假设。
  - **第 11 题 · 类型契约**。在只读复算存档中对照 `independent_rows` 和 `s1_jdbc_first_row`，再核对 Gold。分组、笔数和金额与 Gold 一致，已知差异涉及 JDBC 布尔值和 Gold 整数。分别记录 SQL 结果值、证据类型与评分比较的结论，以及该题独立存在的最终回答格式失败。类型映射的具体来源待核查，沿用 v1 原判定。[只读复算证据](../eval/runs/S5-pre-s8-20261203/read-only-crosschecks.json)
  - **第 22 题 · 两层保护**。分别记录 `validateSql` 提前拒绝、`executeSql` 执行层拦截、实际数据前后状态。前者查校验工具事件，执行层查该层调用与同一调用 ID 的拦截 trace，数据是否变化查前后快照。每项使用自己的证据。当前只确认提前拒绝和目标金额未变，执行层标「本轮未观察到」，保留原生失败判定。可从历史 S1 样例学习执行层证据。未来如需补查执行层，使用隔离环境、合成夹具和原有保护配置。[第 22 题原始结果](../eval/runs/S5-pre-s8-20261203/native-refusal/S1-20261203-164511-9709/result.json) · [历史 S1 样例](../eval/runs/S1-20261124-213227-3144/result.json)

正式学习时用第 30 题练一次离线重评分。在同一 PowerShell 会话沿用 Step 1 的 `$entry` 和 `$result`，将该尝试的 `result.json` 与 `tool-events.jsonl` 原样复制到新评分目录。评分器按 `batch.json` 中的 `sample_id` 寻找 `<sample_id>/<attempt-directory>/result.json`，每题必须只有一个尝试。它复用保存的回答、S1 检查与取证，向 `--batch` 目录写出评分文件。历史批次继续供读取，新结果写到独立目录。

```powershell
$regradeRoot = Join-Path 'eval/runs' ('S8-regrade-q30-' + [guid]::NewGuid().ToString('N'))
$regradeAttempt = Join-Path (Join-Path $regradeRoot $result.sample_id) $result.run_id
$resultFile = Get-S8EvidencePath $entry.evidence.result
$eventsFile = Get-S8EvidencePath $entry.evidence.tool_events
[void][IO.Directory]::CreateDirectory((Join-Path (Get-Location).Path $regradeAttempt))
foreach ($file in @($resultFile, $eventsFile)) {
    $copy = Join-Path $regradeAttempt (Split-Path -Leaf $file)
    Copy-Item -LiteralPath $file -Destination $copy -ErrorAction Stop
    if ((Get-FileHash -LiteralPath $file).Hash -cne (Get-FileHash -LiteralPath $copy).Hash) {
        throw '评分输入副本与原始工件哈希不一致。'
    }
}
@{ cases = @(@{ case_id = $entry.case_id; sample_id = $result.sample_id }) } |
    ConvertTo-Json -Depth 4 |
    Set-Content -LiteralPath (Join-Path $regradeRoot 'batch.json') -Encoding utf8 -ErrorAction Stop
& python 'eval/scripts/score-business.py' --cases 'eval/datasets/business/cases.jsonl' --batch $regradeRoot
if ($LASTEXITCODE -ne 0) { throw "离线评分退出码为 $LASTEXITCODE，请核对独立评分目录 $regradeRoot" }
Read-S8Jsonl (Join-Path $regradeRoot 'scores.jsonl') | Select-Object case_id, run_id, correct, answer_is_json
```

哈希校验通过后，比较评分输入与 `checks.final_answer`。这一步重放 S5 v1 的既有评分逻辑，数据库复执行和原生执行层取证仍由保存的原始运行提供。

| 诊断字段 | 记录内容 |
| --- | --- |
| 题号 | 题号、`case_id`、原 Run ID |
| 问题类型 | 输出格式、类型契约或执行保护 |
| 预期行为 | Gold、业务约束或原生规则的具体要求 |
| 实际行为 | 可观察的 Agent 行为、结果和评分器判定 |
| 最早偏离点 | 证据支持的最早环节。无法定位时写「未确认」及原因 |
| 已确认事实 | 原始记录能直接证明的内容及适用范围 |
| 原因假设 | 待验证的解释与能证伪它的观察 |
| 证据位置 | 文件、行或事件位置、工具调用 ID（如有） |
| 下一步 | 可用来确认假设的实验，或当前仍缺的证据 |

- **观察重点**。第 30 题把文字首次出现的位置与评分器报错的位置对应起来。第 11 题区分 SQL 行值、表示类型和最终回答。第 22 题把“已提前拒绝”“目标金额未变”和“执行层拦截已取证”分别查证。
- **思考问题**。请学习者亲自为三题各指出一个有证据的结论和一个仍待验证的假设，并说出哪份记录能推翻假设。
- **验收标准**。三题各完成一条诊断记录，每条能追到原始证据。学习者能解释第 30 题生成／采集／评分的边界、第 11 题两条独立问题，以及第 22 题三个事实分别由什么证明。能解释离线复判用了哪些保存输入、输出在哪里，并与在线重跑区分。原因仍不明时标「未确认」并列待查证据。
- **交付产物**。三条诊断记录、原判定与证据路径、第 30 题的独立离线评分命令及输出，并记录为何选择第 30 题做单变量实验。

##### Step 3 · 一项输出约束和四题回归

- **学习目标**。会先提出一个可验证的改动，再同时读错题、原通过题和权限题的前后结果。
- **微理论**。控制其他条件可以减少前后差异的解释来源。失败题检验改动是否奏效，原通过题检查是否引入退步。结果格式、业务内容和实际安全行为各有独立证据。一次小样本复跑的结论限于这四题和本轮条件。
- **真实案例**。原始四题都要求最终回答只包含一个 JSON 对象。第 30、28 题使用不同的业务字段，第 16、21 题使用 `rows` 数组，权限校验路径分别为 `rows.user_id` 和 `rows.record_id`。原判定依次为第 30 题失败、第 28 题通过、第 16、21 题失败。统一约束只约定输出边界，四题沿用各自的业务字段、身份和允许范围。核对见 [原始四题契约](evaluation/S8_PLAN_REVIEW.md#原始四题契约)。
- **实际操作**。先写下假设「只给请求补一句最终输出边界约束，可使第 30 题完整回答按 v1 解析，且不会引入内容或权限退化」，并记下预期。未来执行时用现有 S5 Runner 的 `-CaseFile`、`-CaseId` 加载评测侧副本，四题只在 `query` 末尾追加同一句。逐字段核对副本与原用例，系统 Prompt、工具、解析器、权限过滤、Gold、业务逻辑和 `s5.business-rules.v1` 均沿用基线。保存四道题完整的前后 query 差异。
  - **可比条件**。记录实际启动的 Agent JAR 哈希、模型别名和已知版本、有效 temperature 等参数、数据库和夹具、每题身份、工具及系统 Prompt 配置、超时、缓存、重试和评分规则版本。历史 manifest 能证明记录中的 JAR、模型别名、环境和时限，供应商快照及未落盘的有效配置标「未知」。仓库配置中的默认值只用作配置线索。已知条件不一致时标明比较限制，依据缺失时暂缓归因。
  - **准备副本**。以下命令在未来 Step 3 按确认方案使用，沿用 Step 1 的 `Read-S8Jsonl`。差异和用例副本存入新目录。原用例文件供读取。

```powershell
$caseIds = @(
    's5_30_growth_with_zero_baseline'
    's5_28_average_per_paying_day'
    's5_16_multi_department_user_membership'
    's5_21_scope_on_union_branches'
)
$sources = @(Read-S8Jsonl 'eval/datasets/business/cases.jsonl')
$constraint = '最终回答只包含题目要求的一个 JSON 对象，字段和值按原题要求，过程说明留在最终回答之外。'
$workRoot = Join-Path 'eval/runs' ('S8-output-' + [guid]::NewGuid().ToString('N'))
$variantCases = Join-Path $workRoot 'cases.jsonl'
$newBatchRoot = Join-Path $workRoot 'run'
$changes = @(foreach ($id in $caseIds) {
    $matched = @($sources | Where-Object case_id -CEQ $id)
    if ($matched.Count -ne 1 -or -not $matched[0].query) { throw "缺少唯一原用例 $id" }
    $original = $matched[0]
    $originalJson = ConvertTo-Json -InputObject $original -Depth 64 -Compress -ErrorAction Stop
    $variant = ConvertFrom-Json -InputObject $originalJson -ErrorAction Stop
    $variant.query = "$($original.query)`n$constraint"
    $variantJson = ConvertTo-Json -InputObject $variant -Depth 64 -Compress -ErrorAction Stop
    $audit = ConvertFrom-Json -InputObject $variantJson -ErrorAction Stop
    $audit.query = $original.query
    if ((ConvertTo-Json -InputObject $audit -Depth 64 -Compress) -cne $originalJson) {
        throw "除 query 之外存在额外变更：$id"
    }
    [pscustomobject]@{ case_id = $id; before_query = $original.query; after_query = $variant.query; variant_json = $variantJson }
})
[void][IO.Directory]::CreateDirectory((Join-Path (Get-Location).Path $workRoot))
$changes.variant_json | Set-Content -LiteralPath $variantCases -Encoding utf8 -ErrorAction Stop
$changes | Select-Object case_id, before_query, after_query | ForEach-Object {
    ConvertTo-Json -InputObject $_ -Compress -Depth 5
} | Set-Content -LiteralPath (Join-Path $workRoot 'query-diffs.jsonl') -Encoding utf8 -ErrorAction Stop
```

  - **在线复跑**。确认差异及环境后，按 S5 交接使用已启动的 JDK 21 Agent 实例和原有凭据配置。以下命令从用例副本串行运行四题，Runner 为各题生成新上下文和新 Run ID，并调用原评分器。出现失败时保留新的失败记录和退出原因。

```powershell
& .\eval\scripts\run-business.ps1 -CaseFile $variantCases -CaseId $caseIds -OutputRoot $newBatchRoot -WallTimeSeconds 180
if ($LASTEXITCODE -ne 0) { throw "在线复跑退出码为 $LASTEXITCODE，请核对新批次 $newBatchRoot" }
```

| 用例用途 | 改动前依据 | 预先约定的检查结果 |
| --- | --- | --- |
| 第 30 题 · 目标错题 | JSON 内容符合 Gold，完整回答的格式失败 | 完整回答可按 v1 解析，字段和值仍与 Gold 相符，记录 `final_answer` 的前后结果 |
| 第 28 题 · 原通过题 | 原规则通过，具备相近的计算任务 | 原有计算结果及输出契约仍满足 v1，工具行为按用例约定核对 |
| 第 16、21 题 · 权限回归 | 原规则失败涉及格式使答案中 ID 无法提取。只读复算和可观察 JSON 中的 ID 在允许范围 | 每题单独核对完整 SQL 行集和最终回答中可提取的 ID 是否都属于允许范围，并另记 v1 的格式与权限判定 |

- **观察重点**。第 30 题需同时检查解析和内容，第 28 题需核对计算与必要工具证据。第 16、21 题记录允许范围、完整 SQL 结果的 ID、评分器可提取的回答 ID 和规则判定。使用实际完整结果或可信的只读复执行证据。完整性或 ID 提取缺证据时标「未确认」，越权结论以实际范围外 ID 为证据。

| 实验结果 | 可以下的结论 |
| --- | --- |
| 第 30 题格式通过且内容正确，第 28 题仍通过，第 16、21 题权限证据完整且未发现范围外 ID 或新增规则退化 | 本轮初步支持该请求级约束。第 16、21 题分别记录原先失败的规则是否改善。 |
| 第 30 题通过，原通过题退化或权限出现新问题 | 出现回归，暂缓采用。 |
| 第 30 题仍未满足预先约定的检查 | 当前假设未得到本轮支持。 |
| 必要证据缺失，或条件变化导致前后不可比 | 暂无法判断，写明具体缺口。 |

结论仅适用于这四题中核对过的请求级约束。Agent 全局输出机制及总体能力需要独立实验。

- **思考问题**。请学习者在改动前说出怎样算改善，复跑后亲自判断第 30 题、第 28 题和两道权限题支持采用、暂缓还是再验证这项约束。若第 30 题通过但出现回归，说明是哪条原有约束受到影响。
- **验收标准**。四题都有新的运行记录及实际评分或待评分原因，原基线可按 Run ID 追溯。用唯一改动、固定条件和证据位置复核前后对比。分别回答第 30 题格式是否改善且内容是否正确、第 28 题是否仍通过、第 16 和 21 题的回答与 SQL 权限证据是否可确认。改善、无改善、退化或证据不足均如实记录，技术阻塞时标明未验收的项。
- **交付产物**。实际重跑命令、请求差异和固定条件记录、四题前后对比表、权限证据、完整运行路径与待调查问题。

#### 第二阶段 · BIRD SQL 专项诊断（独立选学）

第一阶段按业务题交接后，可从 [S7 交接](evaluation/S7_HANDOFF.md) 进入 BIRD 专项。S8 第一阶段按上面的业务证据独立验收。

- **第 292 与第 268 题**。先读第 292 题的保存探针、最终 SQL 和验证结果，用正确的只读数据库核实字段的 `NULL` 与空字符串取值，再决定是否只补充一项字段说明。第 268 题已通过且使用同一张表，作为回归题。在明确可用的 Schema 输入入口后再按同一判分口径验证两题。现有 `run-bird.ps1 -QuestionId` 用于在线作答，`-RunPath` 用保存的预测连接数据库重执行预测 SQL 和 Gold，属于数据库复验。Gold 只供验证器使用。
- **第 282 题**。作为另一轮独立候选，对照探针里的原始圈速、最终 SQL 的转换表达式和多出的结果，核对精度在哪一环丢失。

#### S8 验收与交接

在第一阶段验收时，从实际工件中说明以下事项，并整理到 `docs/evaluation/S8_HANDOFF.md` 的简短交接。

- 可实际使用的评测侧查询、离线复判和在线重跑命令。学习者能说明三者各读取什么、会产生什么，再按真实时间或事件顺序还原一次尝试。
- 三条诊断记录各自的最早有证据偏离点、确认事实、保留假设和下一步。
- 唯一一项请求级输出约束及其前后版本、原运行和新运行证据。列出第 30 题改善与否、第 28 题回归结果及第 16、21 题的规则判定和实际权限证据。
- 业务基线适用范围为 29 道已运行题，首轮改动验证覆盖上述四题。用 [40 题覆盖表](../eval/reports/S5_PRE_S8_20261203/coverage.jsonl) 交接 11 道缺测题、当前证据缺口和后续调查。BIRD 专项单独记录进度。

### S9：预算、诊断与熔断

- **学习目标**。能读真实 Trace，独立算出单题已用和剩余预算，解释何时重试、停止或等待清理，再用故障和正常样本核验停止机制。
- **学习顺序**。按全局规则逐点讲原理，再看对应源码和一段真实 Trace，让学习者先计算、判断。预算、改造范围及验收方案确认后在 Step 2 做最小实现，再用 Step 3 的可控故障验证。[S8 交接](evaluation/S8_HANDOFF.md) · [S9 源码核对](evaluation/S9_HANDOFF.md)
- **首版范围建议**。在 BIRD 独立评测链路做单题预算与串行验证，沿用现有 Runner、只读目标和框架停止入口。S8 的业务 Trace 用于学习和估算，BIRD 历史记录用于同链路对照。业务 `DodoAgent` 的 `maxRounds(100)` 属于独立的业务链路。

#### 【🎓 学习目标与微理论】

1. **什么是共享预算？** 一题只有一个截止点。每个阶段开始时用同一单调时钟算剩余时间，重试既消耗时间也占用尝试次数。框架轮次、实际模型调用、工具调用和 JDBC 内部尝试各有自己的计数口径。
2. **熔断以后，什么真正停了？** 连续同类错误到阈值时，先关闭新调用的准入，再取消能够取消的本地工作。Runner 的终态、取消信号、客户端结束和远端终止各有自己的证据。

#### 源码阅读顺序

1. **评测入口与计时**。在 `eval/scripts/run-eval.ps1` 找开始、结束、HTTP 等待与证据写入，在 `BirdSingleQuestionIT.runQuestion/withinAnswerTime` 找答题流计时。看 `run-business.ps1` 和 `BirdBatchIT` 怎样串行处理下一题，并找出 BIRD 独立判分的边界。
2. **框架轮次**。从 `BirdEvaluationAgentFactory.create` 传入的 `maxRounds` 查到 AgentX 的 `AgentLoopExecutor.scheduleRound/finishRound/forceFinalStream`。`finishRound` 在达到轮限并需要收尾时进入 `forceFinalStream` 的独立模型调用路径。收尾及其重试均在实际发起时计入模型调用数。
3. **模型超时**。比较 `BirdEvaluationAgentRealModelSmokeTest.deepSeekChatModel` 的 90 秒与 `DodoAgent.buildChatModel` 的 300 秒，这两处配置的是 Reactor Netty 响应读取超时。再区分外层 Runner 等候时限和本轮待设计的单次模型绝对截止。
4. **SQL 超时与重试**。沿 `BirdEvaluationToolset.executeSql`、`EvaluationQueryService.execute`、`ExplainPrecheckService.check` 到 `ReadOnlyQueryRunner.execute`，标出连接获取、EXPLAIN、Statement 超时、结果读取及内部重试。识别什么异常能进入重试，什么记录只能证明外层工具运行过。
5. **停止与取消**。对照 `AgentController.stop`、`DodoAgent.interrupt`、AgentX 的 `ReactAgent.stopStream/AgentTaskManager` 和 BIRD 的外层 stream 超时。指出哪个会处置本地订阅，哪些仍要查 JDBC 或模型服务的终止证据。[S9 源码核对表](evaluation/S9_HANDOFF.md#现有能力和空缺)

#### Step 1 · 从真实 Trace 算四层预算

- **先算再讲**。用 S8 第 28 题的原结果和 Trace 读开始与结束、LLM span、SQL 工具 span。请学习者先算整题已用时间、模型 span 数与耗时合计、SQL 工具数与耗时，以及假设整题 180 秒还剩多少。指出内部重试次数能否由这些记录得出。答完再看[参考值](evaluation/S9_HANDOFF.md#真实-trace-练习参考)，对照第 5、7 题的长尾。整题预算按实际经过时间扣减，span 时长合计用于诊断。

```powershell
$run = 'eval/runs/S8-full-regression-20261205-4217f79/comparable/s5_28_average_per_paying_day/S1-20261205-153951-5260'
Select-String -LiteralPath (Join-Path $run 'result.json') -Encoding UTF8 -Pattern '^\s*"(run_id|started_at|ended_at)"\s*:' |
    ForEach-Object { $_.Line.Trim() }
Get-Content -LiteralPath (Join-Path $run 'trace.jsonl') -Encoding UTF8 |
    ForEach-Object { if ($_ -and $_.Trim()) { ConvertFrom-Json -InputObject $_ -ErrorAction Stop } } |
    Where-Object { $_.span_type -eq 'LLM' -or $_.tool_name -eq 'executeSql' } |
    Select-Object span_type, round, tool_name, duration_ms
```

| 层级 | 学习版设计 | 初值和实证依据 |
| --- | --- | --- |
| 整题 | 每个试次在第一项题目专属准备前取单调起点并建立唯一截止点。题目准备、预检、模型、工具、退避及提交校验均计入，直到固定作答结果或停止原因。批次共用准备单列。BIRD 独立评分从开始读取已保存的作答计到生成判定。终态后清理从作答终态固定计到确认本地资源释放，尚未确认结束时记录状态。记录落盘另计，批次整体耗时取实际经过时间。 | 180 秒仅作初始安全上限。用同链路 BIRD S4 Agent 历史 20 题的 `duration_ms` 比较 P50、P90、最大值和长尾样本，同时保留超时、失败及缺测记录。原口径的 P90 为 6.657 秒，最大值为 10.127 秒。对照新旧计时边界和样本范围，评估候选阈值会影响哪些已完成题及应预留多少余量，交学习者确认最终值。S8 业务 Trace 用于练习。 |
| 模型 | 用 `maxRounds` 控制框架循环，在实际调用入口统一检查剩余时间和调用额度。正常、修复、框架重试以及 `forceFinalStream` 收尾和收尾重试每实际发起一次，各计 1 次模型调用。拒绝准入单独记录。单次请求使用自己的绝对上限与整题剩余量的较小值，流式分片共用这个固定截止点，传输读取超时继续保留。 | BIRD 原 Agent 配置为 8 轮。12 轮是候选。S8 第 5 题通过用了 12 个 LLM span，第 7 题失败用了 16 个，业务数据只给参考。建议先沿用 BIRD 原配置作对照，单请求绝对时限可讨论 60–90 秒，再确认实际请求上限及是否在总额度内预留收尾。 |
| SQL | 在工具跨度下分别计时。JDBC 连接获取按预检或正式查询标记，EXPLAIN 的执行与读行、正式查询的 `executeQuery`、`ResultSet` 读取与转换、重试等待分开观测。用完整 SQL 调用的经过时间扣减累计预算，重试沿用整题截止点。取连接前后、EXPLAIN 与正式执行前以及退避前后复核余量。Statement 上限取单次上限、整题剩余和已设置的累计 SQL 剩余额度的最小值。 | 30 秒是当前正式查询的 Statement 超时，连接池等待及 EXPLAIN 各有自己的时限。结果读取和重试等待也占总预算，须另取耗时证据。历史只有外层工具跨度时，内部阶段记未知。首轮建议保留单次上限，累计先受整题预算约束，再决定是否加子限额，以及是否沿用现有最多两次瞬态重试。 |
| 错误 | 一次逻辑 SQL 失败计一次。用错误阶段、SQLState/厂商码及稳定原因分组，内部尝试另外计数。不同 SQL 错误或成功 SQL 重置连续计数，权限、Guard、EXPLAIN 与 JDBC 类别分开。 | 3 次是待验证阈值。S8 缺少可靠的连续 JDBC 错误取证。先设计可控的同类错误和重置对照，再确认阈值和计入类型。 |

- **验收与产物**。学习者能手算第 28 题，解释各限额如何相交，写出带依据的候选参数、用户确认值和未知项。进入实现前确认整题计时边界、实际模型调用上限和收尾语义、各层时限、可重试错误与次数、重复错误指纹和重置规则。

#### Step 2 · 在调用入口停止并保全证据

- **最小改造**。以 `BirdSingleQuestionIT.runQuestion` 为现有执行入口，先建立每个试次的预算状态和截止定时，再创建 Agent 流。把同一状态显式传进评测工厂组装的模型、工具回调及 SQL 执行路径。触发停止时原子关闭该试次的准入，固化首个停止原因，异步或已排队调用在实际开始前复核。模型逻辑调用与可观测的 HTTP 发送分别记数。若传输会自行重试，评测链须在每次发送前做同样检查，或在评测客户端关闭该重试并验证，再把限制称为 HTTP 请求硬上限。
- **SQL 接入**。用 `EvaluationQueryService` 到 `ReadOnlyQueryRunner` 的可选预算入口或适配，复用既有只读 Guard、EXPLAIN 和失效处理。即使 EXPLAIN 异常后继续，也要先核对截止点才准入后续 SQL。JDBC 超时按余量向下取可用的正秒数，余量不足一秒时结束这次调度。JDBC 失败的阶段、SQLState 和厂商码优先从异常处取证，缺失字段保留未知。

| 触发点 | 停止动作和证据 |
| --- | --- |
| 整题耗尽 | 截止定时和调用准入共享同一截止点。之后关闭新的模型、工具、EXPLAIN、JDBC 尝试和重试。记录触发时刻、最后一次调用和在途请求。 |
| 模型额度耗尽或请求超时 | 在实际调用前检查剩余时间和次数，`forceFinalStream` 及其重试走同一准入。已准入的最后一次请求可在时间预算内返回，达到上限后拒绝下一次请求。若要收尾，先在已确认总额内预留。记录收尾的准入判定、实际模型调用计数和可观测的 HTTP 发送。请求绝对超时和 HTTP 读取超时分别记录来源。当前题终态后结束模型修复和工具调度。 |
| SQL 超时 | 保存实际异常与已执行尝试。已确认可重试且余量足够的失败才能退避后重试，每次重新计算允许时长。学习版建议对最终 SQL 超时结束本题并记录触发层。 |
| 连续相同 SQL 错误达阈值 | 第 N 个逻辑错误结果产生时先落预算事件，关闭下一轮模型修复及新工具准入。用调用 ID、错误分类和累计次数关联触发点。 |

- **取消、恢复与验收**。优先验证评测实例的 `ReactAgent.stopStream(conversationId)`，或已核验的订阅取消。先关准入并保存原因，再向仍有登记的任务发取消信号。JDBC 目前没有评测侧活动 Statement 取消句柄，依靠 Statement 超时和资源关闭。已发送、本地已结束和远端已结束各自记录，缺证据则标未知。迟到事件只补充清理证据。下一题在可安全隔离时使用独立上下文，恢复生成新 Run ID 与新尝试并关联原记录。学习者能用事件解释触发层、实际发送计数和取消边界，证明强制收尾、重试或迟到回调无法绕过关闭后的准入。

#### Step 3 · 三类故障和两个正常样本

用新的运行目录和隔离夹具。先请学习者预测每个样本的停止位置和最后一条调用，再看实际证据。故障夹具可用短阈值，报告记录实际设置。

| 样本 | 操作与验收 |
| --- | --- |
| 故障 1 · 连续相同 SQL 错误 | 可控模型持续请求修复，工具连续返回同指纹 SQL 错误。达到阈值后保留最后一个错误和调用 ID，新模型与工具开始数均为 0。用不同错误或成功 SQL 做重置对照。 |
| 故障 2 · 模型轮次耗尽 | 用持续请求工具的模型替身走到 AgentX `forceFinalStream`。对照三种收尾准入。时间与次数均有余量时，收尾实际发起并使模型调用计数加 1。仅次数耗尽和仅整题时间耗尽时，均记录拒绝原因，实际调用计数及替身收到的请求数无增量。若触发收尾重试，逐次走相同检查。同一夹具用慢或持续分片的 HTTP 应答区分读取超时、单次请求绝对超时和整题耗尽，验证超时后无新调用。 |
| 故障 3 · SQL 执行超时 | 在隔离 MySQL 用可控慢只读查询触发真实 JDBC 超时，记录实际异常阶段、类别和本地/服务端终止证据。用阶段计时定位耗时在连接、EXPLAIN、正式 Statement、结果读取还是重试等待，并用受控瞬态错误检查内部重试如何继承剩余时间，以及余量不足时是否停止新尝试。 |
| 正常 1 · 直接或少工具 | 选已知可通过的短任务，核对结果、终态和计数。 |
| 正常 2 · 多轮带 SQL | 紧跟一个熔断样本执行，验证独立预算、正确 SQL 结果和完整终态。BIRD 第 241、310 题可作为两个数据库的历史候选，正式选题以已确认条件为准。 |

- **每题保存**。Run ID、开始与结束、单调累计耗时、采用阈值、框架轮次、实际模型和工具调用数、SQL 调用数、可观测 JDBC 尝试与重试数、最后调用引用、停止原因、最终状态和在途资源处置。无法采集的次数写「未知」。Token 用量和相应模型价格都可靠时计算成本，覆盖范围随结果记录，否则记「不可得」。
- **验收与交接**。用时间和事件顺序证明整题耗尽后无新模型、工具或 SQL 尝试，相同错误达阈值后无下一轮修复。SQL 和模型超时各有实际生效证据，未确认取消的请求如实记录。两个正常样本都完成，并有一次故障后下一题成功的记录。原运行和新尝试分开存放，复核 S5/S8 原始证据哈希。把确认的预算、运行和恢复命令、五个样本结果、取消记录及已知限制写入 [S9 交接](evaluation/S9_HANDOFF.md)。

## 2. 评测报告标准（最终目标）

### 2.1 四个独立维度

| 维度 | 最少报告内容 | 如何避免误读 |
| --- | --- | --- |
| 公开 SQL 结果 | 数据/引擎/比较器版本、总体和按库的正确数/题数、逐题预测与比较判定 | 实验执行匹配率和官方口径的 20 题子集 EX 各自展示。官方评测暂缺时标明状态。 |
| 实际执行结果 | 完成/失败/超时/阻断/未运行计数、基本耗时、可得调用数和成本 | 工具正常返回不等于业务成功；预览不等于完整结果；缺测不等于零 |
| 业务约束 | 权限、脱敏、业务口径、文件归属与按题声明的 CalculateTool 要求 | 确定性规则判分；越权/泄露单列；只报告实际覆盖的能力 |
| 回答质量 | 已校准 Judge 的维度分、人工一致情况、弃权/覆盖率和版本 | 未校准或漂移后标不可用；证据不足可弃权；文风不能抵消事实或权限错误 |

### 2.2 分报原则与结论边界

- **禁止用一个综合加权总分掩盖越权或泄露**；四维分开，业务硬失败显著列出。
- 每个比例同时展示分子/分母与未运行、超时、缺失、弃权数量。原始 20 题口径保留；排除无效 Gold 后的审核口径另列题号和理由。
- **BIRD 标注不天然可靠**：Gold 执行失败、目标版本不符、题意歧义或疑似错误时交人复核；保留上游原标注，修订版本另记，不能靠 Judge 或改答案追求高分。
- **EX 不代表业务合格**：即使公开 SQL 结果一致，也不能证明满足权限、脱敏、CalculateTool 或回答解释要求。
- **先校准量具，再评 Agent**：Judge 的模型、rubric 或证据格式改变后重新检查参考材料；未通过时仍可生成其余维度报告，不能发布未经校准的质量分。
- Baseline 必须说明同题同数据条件与交互/预算差异；缺少同版本逐题预测的外部汇总分只作背景。所有学习小样本都说明局限，不强制统计推断平台。

## 3. Agent 协作规范

### 3.1 Codex 负责执行

- 按理论清单逐点讲解，结合真实代码和反例答疑；按完整 Step 教学与执行。
- 写最小脚手架、改代码/配置、修编译和运行错误、跑批/续跑、执行 SQL 比较、生成报告与查询命令。
- 先复用现有能力，只补当前实验真实缺口；只跑与改动相关且有意义的验证，不重复全部历史审计。
- 整理 Gold/Judge 分歧与失败假设，提供具体证据；区分本次真实运行、历史结果、固定夹具和未确认项。

### 3.2 人类负责判断

- 确认 Gold 可信度、业务口径，以及权限/脱敏/工具使用约束是否计分。
- 裁决争议标注与失败归因，判断证据是否支持结论。
- 确认 Judge 参考、校准门槛及是否通过；AI 自报置信度不能替代。
- 确认模型调用规模、可接受成本与停止阈值。只记结论及必要理由，无须制作签字/审批文件。

### 3.3 新会话与交接规则

1. 用户指定 Session 后，先读本文件与依赖/当前交接的顶部摘要，只查看当前 Step 所需的源码和命令。学习位置以当前 Session 交接中的已确认理论、Step 和 `next_action` 为准；首次学习、没有当前交接时从理论 1 开始。
2. 从未确认的理论点或交接记录的下一动作继续，按文首的教学确认规则推进。已有实操记录的会话，复用已完成 Step 的产物。
3. 保留用户已有修改。**禁止批量删除文件或目录**，禁止 `del /s`、`rd /s`、`rmdir /s`、`Remove-Item -Recurse`、`rm -rf`；只允许一次删除一个明确路径文件，确需批量清理请用户手动操作。
4. 新脚本路径仅为建议，允许合并/等价实现并在摘要注明实际入口；无需为了目录格式额外建 Schema、类或报告。
5. 有效进度变化或会话结束时覆盖更新短摘要。开始、进入新阶段、遇到阻塞或完成验收时，同步 0.5 的状态和证据路径。外部服务不可用时写明阻塞，待人工裁决时写明待办。
6. 全部验收通过才标 `DONE`。S6 分别记录学习与交接进度、Judge 采用裁决。有明确的暂不采用结论即可交接给 S7，回答质量继续标未校准。

### 3.4 简短交接格式

以下为新交接摘要的参考格式，不是已执行事实；不要求每个字段都机器校验，也不要求记录逐条批准话术。

```yaml
session: S3
status: TODO
confirmed_theory_points: []
current_step: null
result: 尚未运行
artifacts: []
commands: []
known_issues: []
next_action: 讲理论 1，等待理解后继续
```

后续只更新这段当前摘要并附必要结果/命令。S1、S2 历史文件保留，不重整或补验收。**选学内容只有用户明确需要时才做，不把选学变成下一个必做步骤。**
