# S2 Step 8.3 汇总：student_club 第二 BIRD 目标

- 日期：2026-11-28（Asia/Shanghai）
- 汇总状态：`ACCEPTED_2026-11-28`
- 目标：把 `student_club` 建成独立、只读、可重启且与 `formula_1`、管理库隔离的第二 BIRD 评测目标
- 验收边界：只覆盖运行目标、首轮真实核验和一次受控 stop/start 持久性；不覆盖 Java/JDBC 双目标接入、20 题选题或正式 BIRD 分数

## 子步骤索引

| 子步骤 | 状态 | 报告 | 主要证据 |
|---|---|---|---|
| 8.3a 初始化与 smoke 资产 | `ACCEPTED_2026-11-28` | `eval/reports/S2_STEP_8_3A.md` | 脚本、双 profile 和静态交叉检查 |
| 8.3b1 独立目标与首轮核验 | `ACCEPTED_2026-11-28` | `eval/reports/S2_STEP_8_3B1.md` | `/opt/dii-eval/evidence/step-8.3b1/`，manifest `dd795a41...03bf` |
| 8.3b2a 重启前只读基线 | `ACCEPTED_2026-11-28` | 本汇总及 8.3b2 报告 | `/opt/dii-eval/evidence/step-8.3b2/before/`，manifest `d77c2d1e...2e51` |
| 8.3b2b 受控 stop/start 与比较 | `ACCEPTED_2026-11-28` | `eval/reports/S2_STEP_8_3B2.md` | `/opt/dii-eval/evidence/step-8.3b2/after/`，manifest `dd3ca6a5...84da` |
| 8.3b2c 报告与 manifest 收口 | `ACCEPTED_2026-11-28` | 本文档、8.3b2 报告 | 本机报告 hash 与 manifest 字段断言 |

## 运行目标

| 项目 | 值 |
|---|---|
| target_id | `bird-mini-dev/student_club` |
| db_id | `student_club` |
| 容器 | `bird_studentclub_eval_v2` |
| 容器 ID | `40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161` |
| 镜像 ID | `sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0` |
| MySQL | `8.4.0` |
| 命名卷 | `bird_minidev_studentclub_data_v2` |
| 网络 | `bird_eval_studentclub_net` |
| 端口 | `127.0.0.1:13308->3306` |
| 只读账号 | `bird_ro@%` |
| 对象计数 | 8 表 / 48 列 / 8 外键约束 / 8 主键约束 / 9 主键列 |

## 关键结果

- `8.3b1` 已证明目标可连接、seed 已导入、`bird_ro` 仅能读取 `student_club.*`，写和跨库访问均被拒绝。
- `8.3b2a` 已保存重启前基线：smoke `PASS`、`failures=[]`，8 表行数和 checksum 可作为 before 对照。
- `8.3b2b` 对同一容器执行一次受控 stop/start：
  - 容器 ID、镜像、命名卷、网络、端口和创建时间均未变化。
  - `StartedAt` 按预期变化，顶层 `RestartCount` 仍为 `0`。
  - 重启后 smoke `PASS`，smoke 与 metadata 均与 before 字节一致。
  - 8 表行数和 checksum 全部一致，对象计数仍为 `8/48/8/8/9`。
  - `bird_ro` 仍只有 `SELECT`，写/跨库仍返回 `1142`。
  - `formula_1` 和管理 MySQL 的启动时间、重启计数和端口均未变化。
- `8.3b2c` 已把上述实际结果写入报告，并把 `student_club` 的持久性状态收口为 `VERIFIED`；用户已于 2026-11-28 验收。

## 证据链

服务器目录：

```text
/opt/dii-eval/evidence/step-8.3b2/before/
/opt/dii-eval/evidence/step-8.3b2/after/
```

本机目录：

```text
target/step-8.3b2/before/
target/step-8.3b2/after/
```

| 证据集 | manifest 条目 | manifest SHA-256 | 本地校验 |
|---|---:|---|---|
| before | 9 | `d77c2d1e7c57be35918c9d96019a58b24d8960e5ac1668941140b4ac971b2e51` | 9/9 |
| after | 17 | `dd3ca6a57014c283a022195e48049c68e50a94645840f43ca97150a2d75084da` | 17/17 |

after 目录共 18 个文件；第 18 个是 `evidence-manifest.sha256` 自身，manifest 覆盖其余 17 个 payload 文件。

关键 hashes：

```text
smoke:     1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f
metadata:  71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7
comparison:971e53e7169925eb0bb3d164984fed2935ffe381b939c37d12e3b3a83ba87c84
```

## 比较工具偏差

首版 after 比较脚本产生过一次假阴性：

- 误用 `State.RestartCount`，而 Docker inspect 的计数在顶层 `RestartCount`。
- 对未重启的 peer 容器做了过严的整行文本比较，把命令输出格式差异误判为状态变化。

失败证据保留为 `comparison-v1-overstrict.*`。修正后比较 31 项全部为真，`OVERALL=PASS`。该偏差已写入 8.3b2 报告，不影响重启前后实际数据一致性结论。

## 未完成

- Java/JDBC 双目标注册、`benchmark-bird.yaml` 双目标配置和真实接入：Step 8.4。
- annotations 下载、10+10 题选择和 `subset-20.jsonl`：后续 Step。
- 官方 EX 候选脚本的条数、异常、超时和连接契约测试：S3。
- 正式 BIRD SQL 正确性评分：尚未开始。
- 失败容器 `bird_studentclub_eval_v2_init_failed_20261128T0755Z` 仍保留；清理需按明确名称另行批准。

## 验收状态

- 8.3a：`ACCEPTED_2026-11-28`
- 8.3b1：`ACCEPTED_2026-11-28`
- 8.3b2a：`ACCEPTED_2026-11-28`
- 8.3b2b：`ACCEPTED_2026-11-28`
- 8.3b2c：`ACCEPTED_2026-11-28`

本次汇总不把 S2 整体标记为完成。S2 仍缺少双目标 Java 接入、20 题工程子集、annotations、比较器联调和正式运行。
