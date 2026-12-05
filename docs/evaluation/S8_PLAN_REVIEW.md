# S8 学习计划静态审查

审查日期为 2026-12-03。以当前 [S8 蓝图](../EVALUATION_TASKS.md) 为准，使用 PowerShell 7.6.9 和 Python 3.12.10 核对本地工件及脚本。实际验证范围是历史文件的只读查询、证据关联、命令语法、参数及四个请求变体的内存校验。离线评分正式执行、数据库导出、API 和在线实验属于 S8 后续实操。

## 审查问题清单

| 级别 | 问题与实际证据 | 蓝图中的处理 |
| --- | --- | --- |
| 严重 | **按会话关联可能混入别的尝试。** `export-trace.ps1` 和 S1 Runner 都按 `conversation_id` 查库，归一化时把当前 RunRecord 的运行标识写入行。会话和导出标签相同，无法独立证明 span 属于该次尝试。现有 29 条基线里的会话 ID 各异，这个风险在本样本中没有表现为混入其他尝试。 | 先核对覆盖行、`result.json`、RunRecord 及 SSE 终态。再用同一调用 ID、工具名、运行／尝试标识和可得 session 信息关联 span。碰到缺失/重复时记录未确认。[导出器](../../eval/scripts/export-trace.ps1) · [S1 Runner](../../eval/scripts/run-eval.ps1) |
| 严重 | **直接对原批次执行评分会覆盖保存的分数。** `score-business.py` 要求 `batch.json` 和每题唯一的 `*/result.json`，并向 `--batch` 写 `scores.jsonl`、`negative-controls.jsonl` 和 `score-summary.json`。第 30 题已有它所需的原结果和工具事件。 | 增加独立评分目录命令，复制并校验结果与工具事件的哈希，用单题清单复判。原运行与新评分各自保有证据。[评分器](../../eval/scripts/score-business.py) |
| 严重 | **回归判据不能把第 16、21 题当作原通过题。** 两题原来都有 `final_answer`、`data_permission` 失败，保存证据显示可观察 ID 都在允许范围内。原评分失败与实际权限行为是两项观测。 | 保留第 28 题作原通过对照。第 16、21 题按各自的允许范围查完整 SQL 和可提取的回答 ID，分别报告实际范围和规则的前后变化。[失败索引](../../eval/reports/S5_PRE_S8_20261203/failures.jsonl) |
| 重要 | **读取方式依赖隐含行为，定位坏记录困难。** 原 JSONL 管道在本机 PowerShell 7.6.9 能读出 40 条，但没有显式逐行失败位置，也没有检查路径、对象类型或唯一匹配。SSE 实际是分块事件流，每块有 `data:`。 | 显式逐行解析 JSONL，单文档 JSON 用 `-Raw`，SSE 按事件块读。空路径、坏行、缺文件或关键标识不符都会报出对应位置。 |
| 重要 | **复跑条件与改动文件缺少可复核记录。** 原计划给出 Runner 参数，但 `$variantCases` 和 `$newBatchRoot` 由上下文预设。历史 manifest 仅能确认记录中的 JAR、模型别名、环境、时限等字段，有效 temperature、缓存、重试及供应商模型快照没有在该 manifest 中单独落盘。 | 补上独立副本及四条 query 差异的生成命令，检查其他字段相同。正式实操保留实际配置证据，历史缺项标为未知。加入有限改善、回归、未支持和无法判断四种结论。 |
| 重要 | **BIRD 的 `-RunPath` 与 S5 离线评分需要明确区分。** 源码显示 `-RunPath` 启动 `BirdVerifySqlIT`，后者连接数据库执行预测 SQL 和 Gold。 | BIRD 放在第二阶段，分别标注历史查阅、在线作答和数据库复验。S5 第一阶段使用保存工件离线复判。[BIRD Runner](../../eval/scripts/run-bird.ps1) · [BIRD 验证入口](../../src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdVerifySqlIT.java) |
| 建议优化 | **原示例直接输出整份 SSE。** 第 30 题原始流约 30 KB，其中含工具输入及返回。当前课堂只需一组事件与回答片段。 | 命令输出 ID、匹配结果、时间等必要字段，讲解时从已关联记录取脱敏片段。每步先讲原理和一段真实证据，再由学习者判断，最后才对答案。 |

## 命令和文件核对表

下表的路径以仓库根目录为基准。第 30 题的运行目录为 `eval/runs/S5-pre-s8-20261203/ready/s5_30_growth_with_zero_baseline/S1-20261203-164427-5100/`。

| 文件或入口 | 存在 / 实际格式 | 对应字段或参数 | 验证与边界 |
| --- | --- | --- | --- |
| `eval/reports/S5_PRE_S8_20261203/coverage.jsonl` | 有，40 行 JSON 对象 | `case_id`、`executed`、`run_id`、`evidence.result`、`evidence.run_record`、`evidence.tool_events`、`evidence.trace`、`evidence.sse_raw` | 已逐行解析并按题号、Run ID 执行查询。相对证据路径从仓库根目录解析。 |
| 第 30 题的 `result.json`、`run-record.json`、`run-manifest.json` | 有，各为一个 JSON 对象 | 结果的 `sample_id/run_id/attempt_id/conversation_id/session_id/answer`，RunRecord 的 `session.*`，manifest 的 `source.jar_sha256/environment.model/limits.wall_time_seconds` | 已运行保存记录的只读核对，验证会话候选与原尝试。manifest 中缺少的运行参数仍标未知。 |
| 第 30 题的 `tool-events.jsonl`、`trace.jsonl` | 有，各行为 JSON 对象 | `run_id/attempt_id/conversation_id/session_id/trace_id/tool_call_id/tool_name` 及可得 `created_at/duration_ms` | 已逐行解析并关联 SSE。原始入参和返回从 SSE 取，归一化行主要提供引用和 span 元数据。 |
| 第 30 题的 `sse.raw.txt` | 有，空行分隔的 SSE 事件块，`data:` 是 JSON | `type`、`toolCallId`、`toolName`、`arguments`、`result`、`Text.content`、终态的 `conversationId/sessionId` | 已核对 13 组工具开始、返回和归一化工具事件。按顺序拼接的文本与保存的评分输入相同。SSE 事件顺序直接可读，跨度耗时来自有时长字段的证据。 |
| `eval/reports/S5_PRE_S8_20261203/failures.jsonl`、`summary.json` | 有，前者逐行 JSON，后者单个 JSON | `case_id/categories/facts/hypotheses/evidence`，以及 `rules_version/all/failure_categories` | 已读取，数值口径为 29/40 实跑、18/29 通过。失败分类可以重叠。 |
| `eval/reports/S5_PRE_S8_20261203/report.md` 与 `HANDOFF.md`、`docs/evaluation/S7_HANDOFF.md` | 有，Markdown | 补测和复现范围、历史 S1 拒绝样例、BIRD 候选与原验证文件 | 已核对来源和相对路径，供学习查阅。 |
| `eval/runs/S5-pre-s8-20261203/read-only-crosschecks.json` | 有，单个 JSON 对象 | `case_id`、`independent_rows`、`s1_jdbc_first_row` | 已读保存的第 11 题复算证据。本轮验证是文件读取。 |
| `eval/runs/S5-pre-s8-20261203/native-refusal/S1-20261203-164511-9709/result.json` | 有，单个 JSON 对象 | `result`、`checks`、`answer`、`trace` | 已读第 22 题原生 `FAIL` 记录，并对照报告的提前拒绝与状态快照。执行层验证为独立受控实操。 |
| `eval/datasets/business/cases.jsonl` 与 `run-business.ps1`、`run-eval.ps1` | 有，40 行 JSON 对象和 PowerShell 脚本 | `case_id/sample_id/query/gold/permission`，业务 Runner 的 `-CaseFile/-CaseId/-OutputRoot/-WallTimeSeconds` | 已读四题契约，内存验证只追加同一条 query 约束。线上命令核对语法、参数和入口，实际启动待 Step 3。 |
| `eval/scripts/score-business.py` 与补测的 `ready/batch.json` | 有，Python CLI 和单个 JSON 对象 | `--cases --batch`，`batch.cases[].sample_id`，单次尝试下的结果和工具事件 | 已运行 `--help` 并核对现存输入目录及写入位置。复制与正式评分命令按语法、路径和输入契约核对，待 Step 2 实际执行。 |
| `eval/scripts/export-trace.ps1` 与 `SessionService.java` | 有，PowerShell 和 Java 源码 | `-RunDir/-OutputDir`、RunRecord 与健康预检、登录用户的 `conversationId` | 已核对参数和源码。实时导出及会话接口待实际环境验证。 |
| `eval/runs/s4-mini-dev-20/results.jsonl` 与 `eval/scripts/run-bird.ps1` | 有，JSONL 与 PowerShell 脚本 | `question_id/mode/run_id/result_path`、`-QuestionId/-RunPath` | 已核对历史结果索引和源代码。在线作答和数据库重执行属于选学实操。 |

## 原始四题契约

核对了四条原 query 与历史 `request.json.query` 一致。共同契约是一个 JSON 对象，字段和权限路径按各题保留。[用例数据](../../eval/datasets/business/cases.jsonl) · [逐题覆盖与原判定](../../eval/reports/S5_PRE_S8_20261203/coverage.jsonl)

| 题号与用途 | 原输出结构 | 权限或规则及原判定 |
| --- | --- | --- |
| 30 目标错题 | `base_amount`、`current_amount`、`growth_rate_pct`、`reason_code` | `ALL` 场景。零分母按原题约定处理，原失败为 `final_answer`。 |
| 28 原通过题 | `total_amount`、`paying_days`、`daily_avg` | `SELF` 场景。原题允许 SQL 或计算工具，原规则通过。 |
| 16 权限回归 | `rows`，元素按原题有 `user_id`、`dept_id` | `DEPT` 场景，核对 `rows.user_id`。原来格式与权限取证规则均失败。 |
| 21 权限回归 | `rows`，元素按原题有 `kind`、`record_id`、`user_id` | `SELF` 场景，核对 `rows.record_id`，覆盖原题两分支。原来格式与权限取证规则均失败。 |

## 学习与交接验收

沿用第 30、11、22 题的三条业务诊断，第 30、28、16、21 题的在线对照，以及第 292、268、282 题的独立 BIRD 专项。新版补齐了可用的历史查询、离线评分副本和在线用例变体，方便学习者亲自判断每一步的证据。

- 学习者可独立定位一次原运行，说明 ToolStart、ToolEnd、span 与评分输入如何对应，指出最早有证据的偏离点。
- 学习者可说清历史还原、离线评分、在线复跑各读取与产生什么，并为三道代表题交付原始证据、确认事实和待验证假设。
- 学习者可设计并核对一个请求级改动，用失败题、原通过题和权限题解释优化结果与回归，说明结论的适用范围。
- 原有 29 道实跑基线和 11 道缺测随交接记录。Step 2 的评分实操、Step 3 的新结果和实时接口可用性均以各自的实际证据为准。供应商内部配置、历史未落盘设置与模型内部推理维持未知。
