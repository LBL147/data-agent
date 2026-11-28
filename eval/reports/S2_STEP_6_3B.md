# S2 Step 6.3b：提示词输入规范化与字符预算

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`EXECUTED_PENDING_HUMAN`
- 执行依据：用户明确回复「批准 Step 6.3b」
- 边界：不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL、不接入 Runner/Prompt、不修改业务入口

## 目标

在 Step 6.3a 的独立 `BirdPromptBuilder` 上补齐输入边界：

1. 题面和 evidence 超长时 fail-closed，不静默截断题意。
2. 拒绝 NUL 和其他不允许的控制字符，保留正常换行和制表符。
3. 把外部文本中的中文分段标记转义，避免伪造 `【Schema】`、`【Question】`、`【Requirements】` 等段落。
4. 用字符预算作为 token 预算的保守代理，并升级提示词契约版本。

本步仍不接 Runner/LLM，不验证模型是否服从提示词，也不实现完整提示注入防护。

## 实际改动

### 1. 契约版本升级

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java`

契约版本由 `bird-prompt-isolation-v1` 升级为：

```text
bird-prompt-isolation-v2
```

原因是输入拒绝和分段转义改变了同一输入的可见行为，需要与 6.3a 的 v1 产物区分，便于 trace 和回归定位。

### 2. 字符预算

新增公开常量：

```java
MAX_QUESTION_CODE_POINTS = 4_000
MAX_EVIDENCE_CODE_POINTS = 8_000
MAX_PROMPT_CODE_POINTS = 200_000
```

行为：

- 题面超过 4,000 code points 直接拒绝。
- evidence 超过 8,000 code points 直接拒绝。
- 格式化后的 Schema 超过 200,000 code points 时，构造器直接拒绝。
- 最终整段提示词超过 200,000 code points 时，`build` 直接拒绝。
- 所有超限都抛 `IllegalArgumentException`，错误信息包含字段和上限，不包含原文。
- 不截断、不降级、不返回部分提示词。

这些阈值是工程初始值，不是 BIRD 官方限制，也不是精确 token 预算；Step 7 需要按实际模型核实。

### 3. 输入规范化与控制字符

题面和 evidence 统一执行：

1. `\r\n` 和单独 `\r` 统一为 `\n`。
2. 先拒绝 NUL、BEL 等 ISO 控制字符；保留 `\n` 和 `\t`。
3. 再去除首尾空白。
4. 按 Unicode code point 计数，而不是按 UTF-16 char 计数。
5. 把 `【` 和 `】` 转义为 `[` 和 `]`。

空白题面仍按 6.3a 的规则拒绝；空白 evidence 仍省略整个 evidence 段。

### 4. 既有测试同步

文件：`src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java`

原先硬编码断言 `prompt_contract: bird-prompt-isolation-v1`，改为读取 `BirdPromptBuilder.CONTRACT_VERSION`，避免后续契约版本升级再次产生无关失败。

### 5. 未修改内容

- 未修改 `BirdPrompt` 记录结构。
- 未修改 `BirdSchemaProvider`、`EvaluationSchemaService`、`EvaluationSchemaSnapshot`。
- 未修改 `SystemPrompt`、`DodoAgent`、`application.yml` 或主 DataSource。
- 未创建 `benchmark-bird.yaml`，未接入 Runner/LLM。

## 新增测试

文件：`src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptInputBoundaryTest.java`

6 个测试：

1. 题面和 evidence 中的伪造分段标记被转义，真实分段数量不增加。
2. NUL 和其他控制字符被拒绝（包括位于首尾的垂直制表符），正常换行和制表符保留。
3. 题面 4,000/4,001 code points 边界正确；用 emoji 验证按 code point 而非 UTF-16 char 计数。
4. evidence 8,000/8,001 code points 边界正确。
5. 超长 Schema 在构造器拒绝；接近预算的 Schema 加 4,000 code points 题面后，整段提示词超限时拒绝。
6. 正常输入仍确定性一致，契约版本为 v2，既有业务/管理/工具词根扫描仍全部未命中。

### 测试修正记录

第一次聚焦运行有 1 个断言失败：测试期望 `【Schema】` 出现 2 次，实际为 3 次。定位后确认第三处来自提示词自身 Requirements 的「只使用上面【Schema】中存在的表和字段」，不是外部文本泄漏；伪造的 `【Schema】` 已被正确转义为 `[Schema]`。随后把断言修正为 3，并保留直接断言 `[Schema] forged schema` 以证明转义生效。

该失败发生在开发调试阶段，不计入最终通过结果。

## 实际验证

环境：

```text
JDK 21.0.7
Maven 3.8.8
BIRD_EVAL_ENV_ABSENT=True
LOCAL_13307_LISTENING=False
```

### 聚焦测试

命令：

```powershell
mvn '-Dtest=BirdPromptInputBoundaryTest,BirdPromptIsolationTest,BirdPromptIsolationContractTest' test
```

结果：

```text
Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

其中：

- `BirdPromptInputBoundaryTest`：6 个新增测试。
- `BirdPromptIsolationTest`：5 个既有隔离测试。
- `BirdPromptIsolationContractTest`：4 个既有 Provider 隔离契约测试。

### 全量测试

```text
Tests run: 185, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

相比 Step 6.3a 的 179 个测试，本步新增 6 个测试。11 个跳过项：

- `Formula1SchemaParityJdbcSmokeTest`：1
- `Formula1TargetSamplesJdbcSmokeTest`：1
- `Formula1PipelineSmokeTest`：3
- `EvaluationTargetJdbcSmokeTest`：2
- `TraceMigrationIntegrationTest`：2
- `TraceWriteHealthProbeIntegrationTest`：2

跳过项未计为通过。日志中的图表 MCP 连接警告是既有测试噪声，不是本步失败。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-6.3b-focused.log` | 4,204 bytes | `80B762BD7965844F354D679037BD249B44026918371E33EF326DC4E004E28427` |
| 全量测试日志 | `target/step-6.3b-full.log` | 59,271 bytes | `D22CF0C1728D43CD610D2438860B8A5BB2B0E00033AEF082A95B8BB92EF076F3` |
| 提示词组装器 | `src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java` | 5,965 bytes | `3E9D4297C749FE90C72D3238D5C3DADD2FD934EBF3A2D250117D83340184CC43` |
| 输入边界测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptInputBoundaryTest.java` | 7,921 bytes | `0279DDC933320143320B24489B40D9EBF78EA8E1AD1E9C688644E90DCF6CA721` |
| 隔离测试同步 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java` | 10,050 bytes | `B1E2BC5DCF87F42FED03489880E049D9BEA1670F76641DF8005A9EE1AFC69C13` |

`target/` 已 Git 忽略，上述日志不进入提交。

`git diff --check`：通过（exit 0）；只有 Git 的 LF/CRLF 提示，没有行尾空白错误。

## 未完成与风险

- 字符预算不是精确 token 预算；4,000/8,000/200,000 只是工程初始值，Step 7 需要按实际模型和 tokenizer 复核。
- 分段转义和控制字符拒绝只做结构隔离，不是完整提示注入防护；模型仍可能服从题面中的恶意自然语言。
- 分段转义会改变含中文方括号的题面文本；BIRD 官方题面为英文，当前风险较低，但必须在报告中保留该限制。
- 未接入 `DodoAgent`、Spring AI、Runner 或模型；提示词尚未真实发送给 LLM。
- 未用真实官方 Schema 测量长度；超大 Schema 测试使用合成表注释，不能替代真实 token 测量。
- 未创建 `benchmark-bird.yaml`，未声明最终工具面、LIMIT/JOIN/EXPLAIN 差异或最终 SQL 提交格式。
- 未实现行级授权、gold 访问隔离、第二个 `db_id` 或正式 20 题。

## 验收状态

`EXECUTED_PENDING_HUMAN`

本步已按批准范围完成代码和测试，但尚未获得用户验收。下一步等待用户明确回复「验收通过 Step 6.3b」；在此之前不把本步写入 `confirmed_steps`，不进入 Step 7。
