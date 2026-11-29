# S2 Step 8.4a：BIRD 双目标注册与配置（无数据库）

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 目标：让 Java 侧同时认识 `formula_1` 与 `student_club`，并在进入真实 JDBC 接入前完成无数据库的注册、配置和绑定验证
- 边界：不连接 SSH/MySQL、不操作 Docker、不调用 LLM、不下载 annotations、不选题、不执行正式 BIRD 评分

## 结论摘要

- `EvaluationTargetRegistry` 已加入 `student_club` 的 `target_id/db_id/连接配置/13308 端口/8 表 identity 映射`。
- 现有单目标 `fromEnvironment()` 保持兼容，并可按 `BIRD_EVAL_TARGET_ID` 构造 formula_1 或 student_club；新增 `fromDualEnvironment()` 双目标入口。
- `benchmark-bird.yaml` 已从单个 `target` 升级为两个 `targets`；连接信息仍未写入配置。
- 配置加载器严格要求恰好两个目标，拒绝缺失、重复、未知 `target_id/db_id`、错误 Schema policy 和错误提示词契约。
- Agent/工具集按 Schema 快照的 `db_id` 选择配置，并校验 `target_id` 一致；不会回退到另一个库。
- 聚焦测试 `46/46` 通过；无 `BIRD_EVAL_*` 环境的全量测试 `228 run / 0 failures / 0 errors / 12 skipped`。

## 为什么需要本步

Step 8.3 已证明 `student_club` 在服务器上可作为独立 MySQL 目标运行，但 Java 侧此前仍只认识 `formula_1`：

- `EvaluationTargetRegistry.fromEnvironment()` 会拒绝非 formula_1 目标。
- `benchmark-bird.yaml` 只有单个 `target`。
- 配置加载器把目标写死为 formula_1，Agent 工具集也按单数 `config.target()` 绑定。

因此，仅创建数据库不能证明 Java 能安全选择 student_club。本步先建立显式双目标白名单和配置，再用测试证明表集合、Schema key 与目标选择不会串用。

## 实际改动

### 目标注册表

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java`

- 新增 student_club 常量：
  - `target_id=bird-mini-dev/student_club`
  - `db_id=student_club`
  - `connection_profile_id=bird-mini-dev/local-mysql-13308`
  - `catalog_id=bird-mini-dev`
  - 数据版本 `minidev1024-20261026`
  - 引擎 `mysql-8.4.0`
  - 端口 `13308`
- 新增 8 表 identity 映射：`event`、`major`、`zip_code`、`attendance`、`budget`、`expense`、`income`、`member`。
- 保留并复用现有校验：只读账号必须为 `bird_ro`、拒绝管理库 `dodo_agentx`、拒绝管理端口 `13306`、拒绝公网 host、拒绝重复 target/db/schema key。
- `fromEnvironment()` 仍使用原有单目标环境变量，同时支持两个已登记 target_id。
- 新增 `fromDualEnvironment()`，双目标变量为：
  - `BIRD_EVAL_DB_USER`
  - `BIRD_EVAL_FORMULA1_JDBC_URL`
  - `BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE`
  - `BIRD_EVAL_STUDENT_CLUB_JDBC_URL`
  - `BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE`
- 双目标入口只保存密码文件路径，不保存密码值。

### 配置模型与加载

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java`

- `target` 单值改为不可变 `targets` 列表。
- 新增 `requireTarget(dbId)`，按 db_id 精确选择，未配置时 fail-closed。

`src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java`

- 严格要求恰好两个目标。
- 要求 db_id 集合严格等于 `{formula_1, student_club}`。
- 拒绝重复 target_id、重复 db_id、空 target_id/db_id、未知 db_id 和不匹配的 target_id。
- 两个目标继续共用已锁定的 Schema policy、提示词契约、四工具白名单、只读策略和 evidence 策略。

`eval/config/benchmark-bird.yaml`

- 配置从 `target` 改为 `targets` 列表，同时声明 formula_1 与 student_club。
- 不含 JDBC URL、用户名、密码或模型 Key。
- 状态仍为 `DRAFT_PENDING_STEP8`；`max_joins` 和 `EXPLAIN` 的待核实项没有被擅自标记为完成。

### Agent 绑定

`BirdEvaluationAgentFactory` 与 `BirdEvaluationToolset` 均改为：

1. 用 Schema 快照的 `db_id` 选择配置目标。
2. 校验配置 `target_id` 与快照 `target_id` 完全一致。
3. 再校验 Schema policy、工具白名单、只读策略和 evidence 策略。

## 测试

测试环境：

```text
JDK 21.0.7
Apache Maven 3.8.8
```

聚焦测试：

```text
mvn "-Dtest=BenchmarkBirdConfigTest,EvaluationTargetRegistryTest,BirdEvaluationToolsetTest,BirdEvaluationAgentFactoryTest" test
Tests run: 46, Failures: 0, Errors: 0, Skipped: 0
```

全量测试在清除 `BIRD_EVAL_*` 环境的独立进程执行：

```text
mvn test
Tests run: 228, Failures: 0, Errors: 0, Skipped: 12
```

12 个跳过项均是环境门控的真实模型、真实 MySQL、Schema 对齐或 trace 集成测试；跳过项不计为通过。

测试覆盖：

- 两个目标均可按 target_id/db_id 查找，端口分别为 `13307/13308`。
- student_club 使用 8 表 identity 映射，schema cache key 与 formula_1 不同，表集合完全不相交。
- 配置严格包含两个目标；缺失、重复和未知目标均被拒绝。
- formula_1 与 student_club 分别装配四工具集和 Agent，提示词、Schema 与目标标识对应正确。
- 未配置或错配目标在打开数据库前失败。
- 未打开任何真实数据库连接，未调用模型。

## 证据指纹

| 文件 | 字节 | SHA-256 |
|---|---:|---|
| `src/main/java/.../targets/EvaluationTargetRegistry.java` | 10,102 | `478C8C1E636D603B834D225B631A60C3F15A5A93CD71B2EDFCC0F5F5B7430D26` |
| `src/main/java/.../config/BenchmarkBirdConfig.java` | 3,392 | `3EE038D12B67E038C60C4FC1AE815CC9FDB64E2C1C862C0E9CC4A7A0A075542D` |
| `src/main/java/.../config/BenchmarkBirdConfigLoader.java` | 13,324 | `01D4FE5CD5DFB8A01B9B87CB5A1CD962EA5D850E50C0AC3FEBC9D609C50114AF` |
| `src/main/java/.../agent/BirdEvaluationAgentFactory.java` | 4,934 | `5448D2C1C58745E8B94E704735E711059B846613D88C8496A34EDBE0C7FB0180` |
| `src/main/java/.../agent/BirdEvaluationToolset.java` | 9,777 | `C32B3982B470F24C43324FDEDE3F1E9D34426EFD24E5FCEA245D95287D2619F5` |
| `eval/config/benchmark-bird.yaml` | 1,789 | `F42A851B9E58A4F3FE6B72451CC0FA4F1071433CD78CA7015E6161325E300E1F` |
| `target/s2-step-8.4a-focused-test.log` | 5,350 | `0FD1629FBAFD79043ABA5EFEC1F1A436B76BD2CDC3949EDD9941DBBAE2D2CD4E` |
| `target/s2-step-8.4a-full-test.log` | 60,788 | `3031EE20EEBB5F389723410911825B6358E7F4BC3C3F4499DDE08CFFCFE9C425` |

`git diff --check` 通过。

## 测试过程中的修正

- 当前 shell 默认使用 JDK 17，首次 Maven 编译因项目要求 Java 21 而失败；切换到已安装的 JDK 21.0.7 后重新执行。
- 首次聚焦测试为 `45 run / 1 failure / 2 errors`，原因是测试在构造“未配置目标”的快照时提前触发配置查找，以及对 ChatModel 做了过严的无交互断言。修正测试夹具和断言后，聚焦测试达到 `46/46`。
- 以上均为测试设置问题，不是双目标生产逻辑失败；失败尝试未计为通过。

## 未完成与风险

- 尚未通过真实 Java/JDBC 同时连接 `127.0.0.1:13307` 和 `127.0.0.1:13308`；这是 Step 8.4b。
- `fromDualEnvironment()` 的双凭据环境路径尚未用真实密码文件执行；本步只验证了目标定义和构造逻辑。
- student_club 的 Java 侧真实元数据/官方 Schema 对齐尚未执行。
- 配置仍为 `DRAFT_PENDING_STEP8`；JOIN 上限、最终 SQL LIMIT 和 EXPLAIN 策略仍待后续真实验证。
- 尚未下载 annotations、选择 20 题、导出 subset 或运行正式 BIRD 评分。
- 整体 `formal_acceptance` 仍为 `false`。

## 验收状态

`ACCEPTED_2026-11-28`

本步只证明无数据库的双目标注册、配置和 Agent 绑定通过，不证明双目标真实 JDBC 接入完成，也不证明任何 BIRD 成绩。

用户于 2026-11-28 明确回复「验收通过 Step 8.4a」。验收只覆盖本报告记录的无数据库注册、配置、Agent/工具集绑定和测试结果，不覆盖 Step 8.4b、annotations、20 题或正式 BIRD 评分。
