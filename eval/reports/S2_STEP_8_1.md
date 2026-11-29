# S2 Step 8.1：student_club 官方 Schema 静态审计

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 8.1」
- 验收依据：用户于 2026-11-28 回复「下一步」，按 S2 既有交互约定视为验收
- 边界：不连接数据库、不建 SSH 隧道、不读取只读密码、不操作 Docker、不下载 annotations、不调用 LLM、不运行 SQL

## 目标

在拉取 `student_club` 镜像和建立运行目标前，仅使用已锁定的本地官方 Schema 文件核实以下内容：

1. 文件大小和 SHA-256 仍与 manifest 一致。
2. `student_club` 能被现有严格解析器选中并稳定解析。
3. 表名、字段数、类型、主键和外键集合可以固定为回归基线。
4. 官方描述和示例覆盖情况明确，缺失项不被默认补写。
5. 官方 Schema 文本不含 gold、答案或 DML 标记。
6. `student_club` 与 `formula_1` 的表集合和缓存对象不串用。

本步只验证官方静态 Schema，不使用真实数据库元数据，也不能证明镜像内数据布局与官方描述一致。

## 来源与锁定信息

| 项目 | 实际值 |
|---|---|
| 数据集 | `birdsql/bird_mini_dev` |
| 选定 revision | `5b256b5a9c17478f06ed6912612e9a14d17065c8` |
| 发布分支 | `release/minidev1024-20261026` |
| 官方路径 | `baseline_inference/schemas/mysql.json` |
| 本地路径 | `eval/datasets/bird/schema/mysql.json` |
| 文件大小 | `76,862` bytes |
| SHA-256 | `5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE` |
| 顶层 `db_id` 数 | `11` |
| `student_club` Schema 文本长度 | `6,652` characters |
| 验证级别 | `OFFICIAL_STATIC_SCHEMA_ONLY` |

文件 hash 由 `BirdSchemaDescriptionCatalog.fromLockedFile` 在解析前校验，任何大小或 hash 不一致都会直接失败。

## 表与字段审计

### 表清单

`student_club` 共 `8` 张表：

```text
event
major
zip_code
attendance
budget
expense
income
member
```

### 逐表结构

| 表 | 字段数 | 主键列 | 外键数 |
|---|---:|---|---:|
| `event` | 7 | `event_id` | 0 |
| `major` | 4 | `major_id` | 0 |
| `zip_code` | 6 | `zip_code` | 0 |
| `attendance` | 2 | `link_to_event`, `link_to_member` | 2 |
| `budget` | 7 | `budget_id` | 1 |
| `expense` | 7 | `expense_id` | 2 |
| `income` | 6 | `income_id` | 1 |
| `member` | 9 | `member_id` | 2 |
| **合计** | **48** | **8 个主键约束、9 个主键列** | **8** |

### 字段类型

| 类型 | 字段数 |
|---|---:|
| `text` | 28 |
| `varchar(256)` | 13 |
| `int` | 4 |
| `double` | 3 |
| **合计** | **48** |

### 外键

```text
attendance.link_to_event  -> event.event_id
attendance.link_to_member -> member.member_id
budget.link_to_event      -> event.event_id
expense.link_to_member    -> member.member_id
expense.link_to_budget    -> budget.budget_id
income.link_to_member     -> member.member_id
member.zip                -> zip_code.zip_code
member.link_to_major      -> major.major_id
```

解析器要求每个外键引用的表存在、外键列存在且定义不重复；本文件通过全部检查。

## 描述与示例覆盖

| 项目 | 结果 |
|---|---|
| 有文字描述的字段 | `48 / 48` |
| 有非空示例列表的字段 | `47 / 48` |
| 空示例字段 | `income.notes`，值为 `[]` |

`income.notes` 的官方描述为 “A free-text value giving any needed details about the receipt of funds”，但没有可用示例。本步保留空示例，不生成伪造值，也不把空示例解释为字段无意义。

当前解析模型只表达字段级描述和示例，没有独立表级描述；不能根据本文件推断未写出的业务含义。

## 目标隔离与安全检查

- `student_club` 的 8 张表与 `formula_1` 的 13 张表集合完全不相交。
- 同一 catalog 重复选择 `student_club` 返回同一实例；切换到 `formula_1` 不改变 `student_club` 对象。
- 8 张表的物理名与候选 canonical 名均采用 identity 映射，未发现需要改名的非法或不安全标识符。
- 对 `student_club` 官方 Schema 文本扫描 `SELECT`、`INSERT`、`UPDATE`、`DELETE`、`DROP`、`ALTER`、`TRUNCATE`、`GOLD`、`ANSWER`，均为 `0` 个命中。
- 本步产物不包含 annotations 文件、gold SQL、参考 SQL、人工答案或真实样例值。

候选映射如下，仅作为后续 `EvaluationSchemaRef` 设计输入，尚未写入生产注册表：

```text
event      -> event
major      -> major
zip_code   -> zip_code
attendance -> attendance
budget     -> budget
expense    -> expense
income     -> income
member     -> member
```

## 实际改动

### 新增审计测试

文件：`src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/StudentClubOfficialSchemaAuditTest.java`

共 4 个测试：

| 测试 | 锁定的行为 |
|---|---|
| `lockedFileSelectsOnlyTheRequestedDbId` | 文件大小/hash、8 表顺序、`formula_1` 表集合不相交、重复选择缓存稳定 |
| `tableColumnsAndPrimaryKeysArePinned` | 逐表字段数、48 个字段、主键约束数、9 个主键列及逐表主键集合 |
| `foreignKeysTypesAndDescriptionsArePinned` | 8 条外键、字段类型分布、48 条描述、47 个非空示例及 `income.notes=[]` |
| `officialSchemaTextContainsNoGoldAnswerOrDmlMarkers` | 11 个 db_id、6,652 characters、Schema 文本无 gold/答案/DML 关键词 |

未修改生产代码、目标注册表、`benchmark-bird.yaml`、业务配置或主 DataSource。

## 实际验证

环境：

```text
JDK 21
BIRD_EVAL_ENV_COUNT=0
LOCAL_13307_LISTENING=False
```

环境变量只统计名称数量，未读取或输出任何凭据值。

### 聚焦测试

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -Dtest=StudentClubOfficialSchemaAuditTest test
```

结果：

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### 无数据库全量测试

结果：

```text
Tests run: 220, Failures: 0, Errors: 0, Skipped: 12
BUILD SUCCESS
```

相比 Step 7.2b2 的 216 个测试，本步新增 4 个测试。12 个跳过项均为既有环境门控测试，不计为通过：

- `BirdEvaluationAgentRealModelSmokeTest`：1
- `Formula1PipelineSmokeTest`：3
- `Formula1SchemaParityJdbcSmokeTest`：1
- `Formula1TargetSamplesJdbcSmokeTest`：1
- `EvaluationTargetJdbcSmokeTest`：2
- `TraceMigrationIntegrationTest`：2
- `TraceWriteHealthProbeIntegrationTest`：2

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 官方 Schema 文件 | `eval/datasets/bird/schema/mysql.json` | 76,862 bytes | `5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE` |
| 审计测试源码 | `src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/StudentClubOfficialSchemaAuditTest.java` | 8,838 bytes | `BF5111D19E9E2927869725B2C622A4F4ACE7E86C7D35F972FD6A2CA5B4697099` |
| 聚焦测试日志 | `target/step-8.1-focused.log` | 2,834 bytes | `C7EC9B4F7DF6265FC47BF449CC1202E15DF2C7CCE8B4AB2CABC0F864B80F71F8` |
| 全量测试日志 | `target/step-8.1-full.log` | 60,788 bytes | `4A96C9F33710E3E69F32985D19D54B7D024D5D4B000E502C7EDC76AB1C2D2950` |

`target/` 已被 Git 忽略，日志不进入提交。

静态门禁：

```text
git diff --check          PASS（exit 0；仅 LF/CRLF 规范化提示）
git diff --cached --check PASS（exit 0）
S2_HANDOFF.md YAML        PASS
敏感信息扫描              PASS
```

## 未完成与风险

- 本步只验证官方静态 Schema，未证明 `student_club` 镜像内真实数据库的表、列、类型和外键与官方文件一致。
- 尚未拉取或启动 `student_club` 镜像，未创建独立容器、卷、网络、端口或只读账号。
- 尚未下载官方 annotations，未选择 20 题，未生成 `subset-20.jsonl`。
- 尚未扩展 `EvaluationTargetRegistry`、`benchmark-bird.yaml` 或运行时双目标接线。
- 尚未执行交替/并发隔离、真实 SQL 查询、EXPLAIN、EX 比较或正式评分。
- `student_club` 的物理表名是否需要映射、镜像内数据库名及账号权限仍需后续真实目标验证。

## 验收状态

`ACCEPTED_2026-11-28`

本步不能据此宣称第二个 `db_id` 已接入、20 题子集已完成或 S2 已验收。
