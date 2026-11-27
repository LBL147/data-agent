# S2 Step 5.2a：BIRD 官方 MySQL Schema 来源与结构核实

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准 Step 5.2a」
- 边界：只下载、校验和解析一个官方 Schema 文件；不连接数据库、不建立 SSH 隧道、不操作 Docker、不修改 Java、不采集或导入 Prompt 样例值、不接触 gold SQL

## 目标

核实锁定 revision 的 BIRD Mini-Dev MySQL Schema 描述文件是否真实可用，并确认：

- 来源、大小和 SHA-256 与既有 manifest 一致。
- 文件能被稳定解析。
- `formula_1` 是否包含完整表、字段、描述、示例和外键信息。
- 是否混入 gold SQL 或参考答案。

本步只取得审计后的原始文件，不实现 Java 解析器，也不把描述或示例接入 `BirdSchemaProvider`。

## 来源与完整性

下载地址固定到 revision，不使用 `main`：

```text
https://huggingface.co/datasets/birdsql/bird_mini_dev/resolve/5b256b5a9c17478f06ed6912612e9a14d17065c8/baseline_inference/schemas/mysql.json?download=true
```

文件先保存到 `target/bird-schema-mysql.step5.2a.json`，校验通过后再复制到正式路径：

```text
eval/datasets/bird/schema/mysql.json
```

实测结果：

```text
size_bytes=76862
sha256=5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE
expected_size_match=true
expected_sha256_match=true
```

正式路径文件与临时下载文件的 SHA-256 完全一致。

## 文件结构

顶层是 JSON 对象，不是数组，也不是嵌套的表对象：

```text
db_id -> 单个 Schema 描述字符串
```

顶层共 11 个 `db_id`：

```text
debit_card_specializing
student_club
thrombosis_prediction
european_football_2
formula_1
superhero
codebase_community
card_games
toxicology
california_schools
financial
```

`formula_1` 值为 9,647 字符的 DDL 风格文本，由 `CREATE TABLE`、字段注释和示例列表组成。它不是可直接反序列化为 `Mschema` 的结构化 JSON，因此 Step 5.2b 必须新增严格解析与校验，不能把整段文本直接塞进 Prompt。

## formula_1 覆盖审计

| 指标 | 实测 |
|---|---:|
| `formula_1` 出现次数 | 1 |
| `CREATE TABLE` | 13 |
| 字段 | 94 |
| 主键约束 | 13 |
| 外键约束 | 19 |
| 有文字描述的字段 | 93 / 94 |
| 有官方示例列表的字段 | 94 / 94 |
| 独立表级描述 | 0 |
| 与已验收物理表集合一致 | 是 |

逐表字段数：

| 表 | 字段数 | 外键数 |
|---|---:|---:|
| `circuits` | 9 | 0 |
| `constructors` | 5 | 0 |
| `drivers` | 9 | 0 |
| `seasons` | 2 | 0 |
| `races` | 8 | 2 |
| `constructorResults` | 5 | 2 |
| `constructorStandings` | 7 | 2 |
| `driverStandings` | 7 | 2 |
| `lapTimes` | 6 | 2 |
| `pitStops` | 7 | 2 |
| `qualifying` | 9 | 3 |
| `status` | 2 | 0 |
| `results` | 18 | 4 |

表集合与 Step 4.2b 已验收的 `formula_1` 13 张物理表完全一致，字段数合计 94，外键合计 19。

## 安全检查

对 `formula_1` Schema 文本执行不区分大小写的关键词扫描：

- `SELECT / INSERT / UPDATE / DELETE / DROP / ALTER / TRUNCATE`：0 个匹配。
- `gold / answer / reference SQL`：0 个匹配。

因此本次文件只包含 `CREATE TABLE` 结构、字段注释和示例，没有发现 gold SQL 或参考答案。

需要注意：94 个字段都带有官方示例列表，但 `circuits.alt` 只有 `example: []`，没有独立文字描述。示例尚未按 S2/Step 6 的受控样例策略审查，也没有进入 Prompt；不能把“文件里有示例”写成“受控样例已接入”。

2026-11-28 复核修正：初次审计把注释行统一计为“有描述”，未区分 `example:` 与文字描述；实际为 93/94 个字段有文字描述、94/94 个字段有示例。其余 13 表/94 列/19 外键结论不变。

## manifest 更新

`eval/datasets/bird/manifest.json` 已补充：

- 本地路径、本地大小和复算 SHA-256。
- 文件值类型、顶层 `db_count=11`。
- `formula_1` 表/字段/主键/外键、描述和示例覆盖。
- `independent_table_descriptions=0`。
- `gold_sql_detected=false`。
- 本地 Schema 快照 hash 复算状态。

原标注文件仍为 `local_dataset_present=false`；本步只把一份 76,862 字节的 Schema 快照保存到仓库，不代表 500 题标注或数据库 dump 已本地化。

## 未完成与风险

- 官方文件没有独立表级描述字段；不能根据表名自行编造业务含义。
- 94 个字段描述有官方示例，但尚未确定哪些能安全进入模型 Prompt。
- 列名尚未与真实 MySQL 逐列交叉核对；本步只证明计数和表集合一致，真实列级核验留给 Step 5.3。
- 尚未实现 JSON/DDL 风格文本到 `Mschema` 的解析、映射和错误处理。
- 尚未接入 `BirdSchemaProvider`、评测 Runner、`DodoAgent` 或 `AgentController`。

## 验证

- JSON 文件可由 PowerShell `ConvertFrom-Json` 解析。
- manifest 可解析，新增字段与本地文件实测一致。
- 本地文件 SHA-256 与锁定值一致。
- 未连接数据库、未建立 SSH 隧道、未操作 Docker、未修改 Java 或业务入口。
- `git diff --check`：通过；仅有 Git 的 LF/CRLF 换行提示，没有空白错误。
- 修改的 Markdown/JSON 文件未发现行尾空白。

## 验收

用户于 2026-11-28 明确回复「验收通过 Step 5.2a」，因此本子步记为 `ACCEPTED_2026-11-28`。验收只覆盖官方 Schema 文件来源、大小/hash、JSON 结构、`formula_1` 覆盖和安全扫描；不代表解析器、描述合并、官方示例接入、真实列级核验、Runner 接入或正式 20 题已经完成。
