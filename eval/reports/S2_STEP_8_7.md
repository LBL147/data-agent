# S2 Step 8.7：S2 最终交付与封箱报告

- 日期：2026-11-29（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-29`
- 审批：用户明确回复「批准执行 Step 8.7c」
- 验收：用户明确回复「验收通过 S2。S2 正式结案。」；`formal_acceptance=true`
- 目标：把 S2 的锁定输入、双目标 Schema、20 题工程子集、真实双库隔离和离线安装校验逐项映射到蓝图验收标准，形成可审计的最终交付记录
- 边界：本步不建立 SSH 隧道、不连接 MySQL、不操作 Docker、不调用 LLM、不运行 BIRD 20 题、不执行 gold SQL、不生成 EX 或正式分数

## 1. 结论摘要

- S2 的工程交付已完成收口：20 题双目标工程子集、两库 Schema 快照、四工具 Schema、目标映射、结构预检查、真实双库只读隔离和离线安装校验均有实际证据。
- 离线安装校验在 8.7c 收口后连续运行两次，均为 `PASS (14/14 checks passed)`，输出均为 8,218 bytes，SHA-256 均为 `562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF`。
- 8.7b2 真实双目标最终隔离为 `6/6` 测试通过；40 个混合任务、4 线程并发、`maxActive=4`，业务主 DataSource 连接尝试为 0。
- 两个目标的结构分别为 `formula_1=13 表/94 列/19 外键/93 描述字段` 和 `student_club=8 表/48 列/8 外键/48 描述字段`；Schema hash 不同，表集合不相交。
- 公开目标不出现管理表，未知/越权目标被拒绝；写入、跨库访问和管理库访问均被拒绝。
- 认证、会话、trace 仍写入管理库这一部分未在 S2 复验；S1 的 `agentx_session` 已知问题仍未修复。因此 S2-C3 只能标为 `PARTIAL`，不能写成“管理链路已验收”。
- `EXPLAIN` 预检查在非超时异常上仍是 fail-open；8.7b2 中跨库探针的最终拒绝来自执行阶段数据库只读授权，不是 EXPLAIN。这是已知设计，也是 S3 待优化项。
- 本步没有运行 BIRD 20 题、没有调用 LLM、没有执行 gold SQL、没有运行官方 comparator、没有生成 EX 或正式分数。
- 用户已于 2026-11-29 明确回复「验收通过 S2。S2 正式结案。」；S2 的 `engineering_status=DONE`、`formal_acceptance=true`，Step 8.7c 与 Step 8.7 已加入 `confirmed_steps`。

## 2. 为什么做这一步

8.7a 证明了交付包本身完整、可重复校验、篡改会 fail-closed；8.7b2 证明了真实双目标在交替和并发访问下不会串库，且没有借用业务 DataSource。8.7c 的任务不是再跑一遍数据库，而是把这两类证据与蓝图五项验收标准逐项对齐，并把未运行、未复验、已知设计和 S3 待办写清楚。

如果只写“测试通过”而不写边界，下游容易把“离线包完整”误读成“BIRD 评测已跑通”，把“公开目标隔离”误读成“认证、会话、trace 已重新验收”，或把“数据库权限兜底”误读成“EXPLAIN 已拦截越权”。本报告显式拆开这些口径。

## 3. 锁定输入

### 3.1 数据集

| 项 | 值 |
|---|---|
| 数据集 | `birdsql/bird_mini_dev` |
| 选定 revision | `5b256b5a9c17478f06ed6912612e9a14d17065c8` |
| 发布分支 | `release/minidev1024-20261026` |
| 发布分支 commit | `20d681f71f4293d720746d788783ba6e5c66a553` |
| 发布 manifest SHA-256 | `66ddb0e39e4ee6a443abff8e8f915674ec1602a36e9f1c763f4750414bcf4611` |
| 许可证 | `CC-BY-SA-4.0` |
| 方言 | MySQL |

### 3.2 两个目标镜像与引擎

| 项 | `formula_1` | `student_club` |
|---|---|---|
| `target_id` | `bird-mini-dev/formula_1` | `bird-mini-dev/student_club` |
| linux/amd64 digest | `sha256:64065f11b9a422d868a71b816da8e594ca475f4dae3ad8b0ffcb33f1a324a3a8` | `sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd` |
| MySQL | `8.4.0-1.el9` | `8.4.0-1.el9` |
| seed/dump SHA-256 | `2eac45f5eda92f867e544053d04e0d476a633e5635b3501ea3fd95f85ec31022` | `e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b` |
| Schema hash | `84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded` | `aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0` |

镜像源只作为传输通道；内容身份以锁定 digest 为准，不把第三方加速器当作来源可信证明。

### 3.3 20 题子集与 Schema 输入

| 项 | 值 |
|---|---|
| 冻结子集 | `eval/datasets/bird/subset-20.jsonl`，13,979 bytes |
| 子集 SHA-256 | `D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12` |
| 子集配额 | 20 行；`formula_1=10`、`student_club=10` |
| 官方 Schema 输入 | `eval/datasets/bird/schema/mysql.json`，76,862 bytes |
| 官方 Schema SHA-256 | `5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE` |
| 官方 Schema 覆盖 | 11 个 `db_id`；`formula_1` 文本含 13 表/94 列/19 外键/93 条字段描述 |

### 3.4 官方 comparator

- 协议：`EX`
- 仓库：`https://github.com/bird-bench/mini_dev`
- commit：`1c49a375e76c471e218564da3f4617513d33e371`
- `evaluation_ex.py`：`DA1BBCD4530BE83692D7C650C814EA9704BB710D0C953EB75D02CCB38233CF89`
- `evaluation_utils.py`：`F6943D249CAAC5AEAEF9BCE21D43DBF29DCEF85A0C965A76DF032A9542F308BF`
- `run_evaluation.sh`：`22E9F3E0254CF92895C40B08E08F52C846BE76A8B22479F413F9FF3714C1EE87`
- 状态：`CANDIDATE_PENDING_S3_HARDENING`
- 结论：revision 和文件 hash 已锁定，但尚未运行；条数、异常、超时和连接契约仍需 S3 硬化。不能把“已锁定”写成“已验收比较器”。

## 4. 交付物

| 产物 | 说明 |
|---|---|
| `eval/datasets/bird/manifest.json` | 数据来源、镜像、目标、20 题子集、导出、隔离和验收状态的机器可读清单 |
| `eval/datasets/bird/subset-20.jsonl` | 20 题冻结工程子集，只含题号、`db_id`、难度和 evidence 标记，不含 SQL |
| `eval/datasets/bird/exports/formula_1.snapshot.json` | `formula_1` Schema 快照 |
| `eval/datasets/bird/exports/student_club.snapshot.json` | `student_club` Schema 快照 |
| `eval/datasets/bird/exports/bird-four-tools.schema.json` | 四个只读工具的 JSON Schema |
| `eval/datasets/bird/exports/subset-20.target-map.json` | 20 题安全路由映射 |
| `eval/datasets/bird/exports/precheck.json` | 11 项 Bundle 结构预检查 |
| `eval/datasets/bird/exports/README.md` | 双目标产物说明 |
| `eval/datasets/bird/exports/precheck-report.md` | 预检查人类可读报告 |
| `eval/reports/S2_STEP_8_6B2B.md` | 真实双库导出与首次失败修复记录 |
| `eval/scripts/verify-bird-s2.ps1` | 14 项离线安装校验器 |
| `eval/datasets/bird/verification/s2-install-check.json` | 8.7c 最新离线校验机器记录 |
| `eval/reports/S2_STEP_8_7A.md` | 8.7a 离线校验报告 |
| `eval/datasets/bird/verification/README.md` | 离线校验复验说明 |
| `eval/datasets/bird/verification/s2-final-acceptance.json` | S2 最终验收的机器可读摘要 |
| `eval/reports/S2_STEP_8_7.md` | 本报告 |

Step 8.7b3 的报告职责并入本报告，不单独生成 `S2_STEP_8_7B.md`。8.7b2 的测试类、日志和结果在本报告第 6 节引用。

## 5. 蓝图验收矩阵

| 蓝图验收项 | 8.7c 结论 | 证据与边界 |
|---|---|---|
| 20/20 题都有稳定 `question_id/db_id/target_id` 映射；相同输入重复导出 Schema 的 hash 一致 | `PASS` | 20 行、10+10、题号唯一；子集与目标映射 hash 锁定；8.7a 的 14 项校验通过。 |
| 至少两个 `db_id` 的表/字段/外键与数据库元数据或正式数据包描述逐项核对；交替及并发访问不混用 Schema/连接 | `PASS` | `formula_1=13/94/19/93`、`student_club=8/48/8/48`；8.7b2 的 6/6、40 任务/4 线程、`maxActive=4`。 |
| 业务库与公开目标隔离：公开查询不出现管理表；认证/会话/trace 仍写入管理库；未知或越权目标 ID 被拒绝 | `PARTIAL` | 公开目标隔离 `PASS`：无管理表、越权目标被拒、写/跨库/管理表访问被拒。认证/会话/trace 写入未在 S2 复验，S1 `agentx_session` 问题仍在。 |
| 缓存 key、Schema 快照与模型输入不包含参考 SQL、标准答案或人工审核材料 | `PASS` | 五份机器产物和三份人类文档无题面/evidence/gold 字段；20 题题面和 14 条 evidence 泄漏扫描 0 命中。本步未调用真实模型。 |
| 公开目标写入尝试被拒绝；默认业务权限和脱敏配置未因 benchmark 配置而全局失效 | `PASS` | 公开目标写入被拒；未修改 `application.yml`、主 DataSource 或业务入口。业务回归和认证/会话/trace 未在 S2 重跑，PASS 仅限已测试范围。 |

附加结论：

| 项 | 结论 | 说明 |
|---|---|---|
| 8.7a 离线安装校验 | `PASS` | 14/14；两次运行字节一致；篡改测试 fail-closed。 |
| 8.7b2 真实双库最终隔离 | `PASS` | 6/6；40 任务/4 线程；业务 DataSource 连接尝试 0。 |
| BIRD 20 题、LLM、gold SQL、EX、正式分数 | `NOT RUN` | 属于 S3/S4；本步没有运行。 |
| 官方 comparator | `NOT READY` | 候选 revision/hash 已锁定，未硬化、未运行。 |
| JOIN/LIMIT/EXPLAIN 策略 | `DRAFT` | `benchmark-bird.yaml` 仍为 `DRAFT_PENDING_STEP8`，S3 继续硬化。 |
| `EXPLAIN` fail-open | `KNOWN DESIGN` | 由执行阶段数据库只读授权兜底，不是 EXPLAIN 的授权能力；S3 优化。 |

## 6. 实际证据

### 6.1 8.7a 离线安装校验

- 校验器：`eval/scripts/verify-bird-s2.ps1`。
- 检查项：14 项。
- 结果：`PASS`，14/14，退出码 0。
- 机器记录：`eval/datasets/bird/verification/s2-install-check.json`，8,218 bytes，SHA-256=`562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF`。
- 两次运行输出均为 8,218 bytes，SHA-256 均为 `562E1800...`，字节完全一致。
- 篡改测试：向临时副本的 `precheck.json` 追加一个空格后，子进程退出码 1、状态 `FAIL`，失败检查为 `machine_artifacts.integrity`；临时目录按明确路径清理。
- 8.7a 历史报告：`eval/reports/S2_STEP_8_7A.md`，10,953 bytes，SHA-256=`08E9E24AA89E53180C297B85C1C8C845D63D9FB0AB8AACA41BCDEB12C0793C31`。

### 6.2 8.7b2 真实双库最终隔离

- 测试类：`src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/S2FinalIsolationJdbcSmokeTest.java`，33,626 bytes，SHA-256=`1F0BA6E68DE9CEEA388B662F989973C847C1E29F6544664FC414187A77C746E3`。
- 聚焦结果：`Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`。
- 并发：40 个混合任务、4 线程、固定种子 `20261129L`，`maxActive=4`，全部结果正确。
- 结构：`formula_1` 13 表/94 列/19 外键；`student_club` 8 表/48 列/8 外键；探针 `circuits=72`、`event=42`。
- 写拒绝：客户端 `S1009`；服务端写、跨库、管理表访问 `1142`。
- 业务 DataSource：连接尝试 0。
- 模型：`ChatModel` 为 Mockito mock，没有调用真实模型。

| 证据 | 字节 | SHA-256 |
|---|---:|---|
| `target/s2-step-8.7b2-focused.log` | 4,115 | `53250687AABC400C772D55366ABEBC49BFDE6A451DE9A9B6F1917BE431DBF3A2` |
| `target/s2-step-8.7b2-full.log` | 61,988 | `1C5DD51C80E55A664F6AC7ECF1AC1F8E70DE5DD2747A9E5F04A5600C290A5E3D` |
| `target/s2-step-8.7b2-preflight.log` | 647 | `8921A1F3D4CBB58E7E2B24BAC4E236DB34F835C26966E7901AC509BBA4756968` |
| `target/s2-step-8.7b2-cleanup.log` | 698 | `7A0FF77C48E0BCFC846676446657DA4DA8B1F2EE1A8BD5FD9D394C42A567CD27` |

### 6.3 8.7c 本步收口

- 预检：输入、五份机器产物和三份人类文档的字节与 hash 均与已验收记录一致；8.7c 开始时两个新产物不存在；`BIRD_EVAL_*` 环境变量为 0；本机 13307/13308 监听为 0。
- 收口后人类文档：
  - `eval/datasets/bird/exports/README.md`：7,503 bytes，SHA-256=`98CB98AC58EEFCEEEB4BDA4F03C118ADD6447E32DA4E2DDF9145AEE64F2F3935`。
  - `eval/datasets/bird/exports/precheck-report.md`：4,274 bytes，SHA-256=`3C7F6B5991F26E7AA60784FD044C4DB77614EFC5FB1E5CC58B89E5A8AF2EEEE8`。
  - `eval/reports/S2_STEP_8_6B2B.md`：12,257 bytes，SHA-256=`40DF362A8A8CDB2A45D27A933D25478D45E0C89E1822FEDCE18BD5C53A40D2D8`。
- manifest：25,922 bytes，SHA-256=`F43B8416399E03F6CD0E336DBF1D535AF8BED6E606CB81C5C336F292F62AE8F7`。
- 最终验收 JSON：12,643 bytes，SHA-256=`CB7D2B3A8CB2635D942824A1D3360EB52AA1119A578A503F80B16F1B0A3DD162`。
- 校验器：39,936 bytes，SHA-256=`BC25B277B29880CFDE4114B69C6C637D7F9FCA0A1B5CB397F7055583623C2A58`。

## 7. 已知设计：EXPLAIN fail-open 与数据库权限兜底

### 7.1 代码事实

`ExplainPrecheckService.check(targetDataSource, finalSql)` 的异常分支是：

- 仅当异常满足 `SQLState=HY000` 且错误码 `3024` 时，判定为 EXPLAIN 超时并 `block`；
- 其他 `SQLException` 或 `Exception` 记录 WARN 后返回 `allow`，即 fail-open。

这意味着 EXPLAIN 不是授权组件。它用于发现明显的大表扫描或 JOIN 扩张风险，但不能替代执行阶段的数据库权限控制。

### 7.2 8.7b2 的实际路径

8.7b2 故意发起了两个跨目标负向探针：

- 用 `student_club.event` 打到 `formula_1`；
- 用 `formula_1.circuits` 打到 `student_club`。

两次 EXPLAIN 都因权限被拒，日志出现“EXPLAIN 预检查失败……按 fail-open 放行”；随后实际执行被 MySQL 以 `1142` 拒绝，测试断言通过。真正阻止跨库/越权访问的是执行阶段的数据库只读授权，不是 EXPLAIN。

### 7.3 风险

- 如果未来目标账号权限扩大，EXPLAIN 的 fail-open 不会提供安全兜底。
- 如果 EXPLAIN 因非权限原因失败，预检查也不会拦截；SQL 仍会进入执行阶段，由数据库权限、SQL Guard 或执行错误决定结果。
- 不能把本节的测试结果表述为“EXPLAIN 已完整验证通过”或“EXPLAIN 已拦截越权”。

### 7.4 S3 待优化

- 将权限/授权类错误改为 fail-closed。
- 只对明确分类的“元数据暂时不可用”保留 fail-open，并记录 reason code。
- 增加指标和测试：`1142` 权限拒绝、语法错误、EXPLAIN 超时、连接失败。
- 执行阶段继续保持最小权限；EXPLAIN 只作为性能/风险提示。

本节同时写入 `manifest.json` 的 `known_risks`、三份人类文档的适用限制、`verification/README.md` 和 `S2_HANDOFF.md`。

## 8. S1 遗留问题与管理链路

- `docs/evaluation/S1_HANDOFF.md` 记录 S1 已于 2026-11-25 验收为 `DONE`，但仍保留 `agentx_session` 已知问题。
- S2 没有修复该问题，也没有在 S2 重新验收认证、会话、trace 写入管理库。
- 8.7b2 证明的是公开 BIRD 目标与业务主 DataSource 的隔离，不能替代管理链路验收。
- 因此 S2-C3 的“公开目标隔离”是 `PASS`，“认证/会话/trace 写入管理库”是 `NOT_REVALIDATED_IN_S2`，整体为 `PARTIAL`。

## 9. 未运行与未就绪

- 未运行 BIRD 20 题。
- 未进行 LLM 推理；8.7c 没有调用真实模型。
- 未执行 gold SQL。
- 未运行官方 comparator，未生成 EX 或正式 BIRD 分数。
- 未重跑业务回归。
- 未重新验收认证、会话、trace 写入管理库。
- 未完成 S3 的 JOIN/LIMIT/EXPLAIN 策略硬化。
- 未完成本地完整 MySQL 数据包 hash 复算；当前运行时由锁定镜像实例化。

## 10. 验证与确定性

### 10.1 8.7c 离线校验

连续两次运行：

```text
S2 install check: PASS (14/14 checks passed)
```

- 两次退出码：0。
- 两次输出：8,218 bytes。
- 两次 SHA-256：`562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF`。
- 14 项检查全部 `PASS`，0 failed，0 skipped。
- 篡改测试 `PASS`。

### 10.2 静态检查

- `S2_HANDOFF.md` YAML 可解析。
- `manifest.json` 和 `s2-final-acceptance.json` JSON 可解析。
- 三份人类文档的敏感模式扫描为 0 命中。
- 用户 SSH 密码未出现在工作区。
- 未修改五份机器产物、`benchmark-bird.yaml`、生产 Java、主 DataSource 或 Docker 资源。

## 11. 边界与清理

- 未建立 SSH 隧道，未连接 MySQL，未操作 Docker，未调用 LLM。
- 未运行 BIRD 题目，未执行 gold SQL，未生成 EX 或正式分数。
- 未删除任何文件；未执行批量删除或 `prune`。
- 未修改五份机器产物：两个 Schema 快照、四工具 Schema、20 题目标映射和 `precheck.json`。
- 未修改 `application.yml`、`DodoAgent`、`SchemaCatalogService`、主 DataSource 或业务入口。
- 8.7c 只更新文档、manifest、校验器、校验记录和交接记录。

## 12. 最终状态与下一步

当前 S2 状态：

```text
ACCEPTED_2026-11-29
engineering_status=DONE
formal_acceptance=true
accepted_by_user=true
```

结案更新已于 2026-11-29 完成：

- 把 `engineering_status` 改为 `DONE`；
- 把 `formal_acceptance` 改为 `true`；
- 把 Step 8.7 加入 `confirmed_steps`；
- 更新 `docs/EVALUATION_TASKS.md` 的 0.5 状态表。

S2 的验收不改变以下边界：S2-C3 管理链路仍为 `PARTIAL`，BIRD 20 题、LLM 推理、gold SQL、官方 EX 和正式分数尚未运行，`EXPLAIN` fail-open 继续作为 S3 待优化项保留。

下一步属于 S3：固定 comparator 契约、硬化 JOIN/LIMIT/EXPLAIN 策略、把 EXPLAIN 权限错误改为 fail-closed，并准备 20 题执行、gold SQL、EX 和正式分数流程。

