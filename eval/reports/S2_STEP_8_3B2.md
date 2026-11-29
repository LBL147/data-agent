# S2 Step 8.3b2：student_club 停止/启动持久性验证

- 日期：2026-11-28（Asia/Shanghai）
- Step 8.3b2b 状态：`ACCEPTED_2026-11-28`
- 本文档收口（Step 8.3b2c）状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 8.3b2b」
- 验收依据：用户明确回复「验收通过 Step 8.3b2b」
- 目标：验证同一个 `student_club` 容器停止再启动后，数据卷、元数据、只读授权和隔离状态保持不变
- 未覆盖：Java/JDBC 双目标接入、annotations、20 题选题、LLM、EX、正式 BIRD 分数

## 结论摘要

- 只执行一次 `docker stop --time 30 bird_studentclub_eval_v2` 和一次 `docker start bird_studentclub_eval_v2`。
- 停止退出码为 `0`，MySQL 日志确认 `Shutdown complete (mysqld 8.4.0)`。
- 启动后约 3 秒 MySQL 就绪；容器 ID、镜像、命名卷、网络、端口和创建时间均未变化。
- `StartedAt` 按预期变化；顶层 `RestartCount` 仍为 `0`。Docker 的 `RestartCount` 统计重启策略触发的自动重启，不统计手动 `stop/start`。
- 重启后 smoke `PASS`、`failures=[]`，15/15 检查为真。
- smoke 与 metadata 均与重启前字节一致；8 表行数和逐表 checksum 全部一致。
- 表/列/外键约束/主键约束/主键列仍为 `8/48/8/8/9`。
- `bird_ro` 仍只有 `SELECT`；写探针和跨库探针仍由服务端以 `1142` 拒绝。
- `formula_1` 和管理 MySQL 的 `StartedAt`、`RestartCount` 与端口均未变化。
- 本结论只覆盖同一容器、同一命名卷的一次手动 stop/start，不等同于备份恢复或灾难恢复。

## 批准与边界

用户明确批准 Step 8.3b2b 后，只执行以下操作：

1. 对 `bird_studentclub_eval_v2` 执行一次限时 30 秒的 `docker stop`。
2. 确认目标端口关闭，并确认 `formula_1` 的 `13307` 和管理 MySQL 的 `13306` 不受影响。
3. 用 `docker start` 启动同一个容器，等待 MySQL ready。
4. 采集 after 证据并与 before 比较。

未执行：

- 容器重建、seed 重导入、DDL/DML、`docker rm`、`docker volume rm`、`prune` 或批量删除。
- 对 `formula_1`、管理 MySQL 或 `dodo_agentx` 的访问和修改。
- Java、`EvaluationTargetRegistry`、`benchmark-bird.yaml`、`application.yml` 或主 DataSource 修改。
- annotations 下载、选题、LLM 调用或 EX。

## 运行资源

| 项目 | 值 |
|---|---|
| 目标 | `bird-mini-dev/student_club` |
| 容器 | `bird_studentclub_eval_v2` |
| 容器 ID | `40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161` |
| 容器创建时间 | `2026-11-28T07:57:39.019299669Z` |
| 镜像 ID | `sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0` |
| 命名卷 | `bird_minidev_studentclub_data_v2` |
| 卷创建时间 | `2026-11-28T15:55:07+08:00` |
| 网络 | `bird_eval_studentclub_net` |
| 网络 ID | `0f2f3d07fd8c9643ef29db65d6d4e2c09468f50e19e08bfefabc281058beefa5` |
| 端口 | `127.0.0.1:13308->3306` |
| 重启策略 | `unless-stopped` |
| MySQL | `8.4.0` |
| 数据库 | `student_club` |
| 账号 | `bird_ro@%` |

## 受控停止

| 项目 | 实际值 |
|---|---|
| 停止命令 | `docker stop --time 30 bird_studentclub_eval_v2` |
| 停止开始 | `2026-11-28T16:22:44+0800` |
| 停止完成 | `2026-11-28T16:22:45.777338803Z` |
| 退出码 | `0` |
| MySQL 日志 | `Received SHUTDOWN`；`Shutdown complete (mysqld 8.4.0)` |
| 停止后 `13308` | 已关闭 |
| 停止后 `13307` | 仍监听，`formula_1` 未受影响 |
| 停止后 `13306` | 仍监听，管理 MySQL 未受影响 |

停止后没有执行 `docker kill`，也没有删除或重建容器。

## 启动与就绪

| 项目 | 实际值 |
|---|---|
| 启动命令 | `docker start bird_studentclub_eval_v2` |
| 启动请求 | `2026-11-28T16:23:19+0800` |
| 启动退出码 | `0` |
| 新 `StartedAt` | `2026-11-28T08:23:20.137197699Z` |
| MySQL 就绪 | `2026-11-28T16:23:22+0800` |
| 就绪轮询 | 第 2 次成功 |

启动日志包含正常的 MySQL 启动、InnoDB 初始化和 `ready for connections`。另有非致命的自签 CA、`NO_ZERO_DATE` SQL mode 和 pid-file 目录权限警告，没有启动失败。

## 身份与持久化资源

| 检查 | before | after | 结果 |
|---|---|---|---|
| 容器 ID | `40e4c214...ecc161` | `40e4c214...ecc161` | 相同 |
| 镜像 ID | `sha256:5762a402...c4ab0` | 同左 | 相同 |
| 容器创建时间 | `2026-11-28T07:57:39.019299669Z` | 同左 | 相同 |
| 命名卷 | `bird_minidev_studentclub_data_v2` | 同左 | 相同 |
| 卷创建时间 | `2026-11-28T15:55:07+08:00` | 同左 | 相同 |
| 卷挂载点 | `/var/lib/docker/volumes/bird_minidev_studentclub_data_v2/_data` | 同左 | 相同 |
| 网络 ID | `0f2f3d07...beefa5` | 同左 | 相同 |
| 网络成员 | 仅 `bird_studentclub_eval_v2` | 同左 | 相同 |
| 端口 | `127.0.0.1:13308->3306` | 同左 | 相同 |
| 重启策略 | `unless-stopped` | 同左 | 相同 |
| `StartedAt` | `2026-11-28T07:57:39.347458128Z` | `2026-11-28T08:23:20.137197699Z` | 按预期变化 |
| 顶层 `RestartCount` | `0` | `0` | 手动 stop/start 不增加 |

容器和卷的创建时间未变化，说明没有通过新容器或新卷重建数据。

## 数据与元数据比较

重启后 smoke 结果：

```text
status=PASS
failures=[]
checks=15/15 true
mysql_version=8.4.0
database=student_club
current_user=bird_ro@%
tables/columns/FK constraints/PK constraints/PK columns=8/48/8/8/9
```

字节级 hash：

```text
smoke before/after:
1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f

metadata before/after:
71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7
```

smoke 与 metadata 均为字节完全一致，metadata 对象也完全相等。

行数：

| 表 | 行数 | before/after |
|---|---:|---|
| `attendance` | 326 | 一致 |
| `budget` | 52 | 一致 |
| `event` | 42 | 一致 |
| `expense` | 32 | 一致 |
| `income` | 36 | 一致 |
| `major` | 113 | 一致 |
| `member` | 33 | 一致 |
| `zip_code` | 41877 | 一致 |

`CHECKSUM TABLE`：

| 表 | checksum |
|---|---:|
| `attendance` | 1818586072 |
| `budget` | 67878675 |
| `event` | 3477586838 |
| `expense` | 3263177745 |
| `income` | 2094414797 |
| `major` | 2695558497 |
| `member` | 1960476262 |
| `zip_code` | 875376616 |

8 张表的行数和 checksum 均与重启前一致。

## 授权与隔离

- 只读账号仍为 `bird_ro@%`，授权仍为：
  - `GRANT USAGE ON *.* TO bird_ro@%`
  - `GRANT SELECT ON student_club.* TO bird_ro@%`
- 写探针被服务端拒绝，错误码 `1142`。
- 跨库探针被服务端拒绝，错误码 `1142`。
- 可见数据库只有 `information_schema`、`performance_schema`、`student_club`。
- 不可见 `formula_1` 和 `dodo_agentx`。
- 没有残留 `__bird_write_probe`。
- `formula_1` 仍为 running、`RestartCount=0`、`StartedAt=2026-11-27T13:32:52.667748409Z`，只监听 `127.0.0.1:13307`。
- 管理 MySQL 仍为 running、`RestartCount=0`、`StartedAt=2026-03-23T09:35:28.509768483Z`，`13306` 正常监听。

## 证据

服务器目录：`/opt/dii-eval/evidence/step-8.3b2/`

本机目录：`target/step-8.3b2/`

重启前基线：

- `before/` 目录共 9 个 manifest 条目，本地 9/9 匹配。
- before manifest SHA-256：`d77c2d1e7c57be35918c9d96019a58b24d8960e5ac1668941140b4ac971b2e51`
- before state SHA-256：`0c5245ab47fdbfb4062d00a48ff10d1930c6cf9edc3ba265c94d4abb420744fa`

重启后证据：

- `after/` 目录共 18 个文件，其中 manifest 覆盖 17 个 payload 文件。
- 服务器和本地均为 17/17 hash 匹配。
- after manifest SHA-256：`dd3ca6a57014c283a022195e48049c68e50a94645840f43ca97150a2d75084da`

关键 after 文件：

| 文件 | 大小 | SHA-256 |
|---|---:|---|
| `container-inspect.json` | 14,493 bytes | `c2570de08713530b088ec142cf7dbc360ad04edefcfc2c9b997c383b7cd2911b` |
| `volume-inspect.json` | 435 bytes | `490e16911287b614976ef13efa00e640be1dc0cb4325f8997d891dac70bdb7ca` |
| `network-inspect.json` | 1,298 bytes | `425e774ae83780db91da236a58a3727e7b01802003b5223b9bd5f713921a1be6` |
| `state.txt` | 3,488 bytes | `e6b8da1bacf771d394e675fe26d0028fade9e956d1924e8bb8ce7fa5e3a8f833` |
| `smoke.json` | 2,870 bytes | `1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f` |
| `metadata.json` | 15,440 bytes | `71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7` |
| `startup.log` | 1,637 bytes | `5608be5e3720bada726902efaedd77256f74596815e0de6426225b0c3b533987` |
| `shutdown.log` | 368 bytes | `a0197483ee2a8311d3bb6f63639c0db245205a841b45218ddec4f57e3a016213` |
| `transition.log` | 1,115 bytes | `35be47ba40d6193d151f40df434b3a24c80641508ef0d65437bbc7e4afa42584` |
| `comparison.json` | 5,194 bytes | `971e53e7169925eb0bb3d164984fed2935ffe381b939c37d12e3b3a83ba87c84` |
| `comparison.txt` | 1,695 bytes | `527f2f0d3276e5ede3df620a427a70db5323e6d2e2958323c6b95500d9b4c18f` |
| `summary.txt` | 4,455 bytes | `5075c216881dbb7a27e125326c974ff545c6f3416d12aa733d40c1593438bd5b` |

## 比较工具的偏差与修正

首版比较脚本产生了一次假阴性：

- 把 Docker 顶层 `RestartCount` 误读为 `State.RestartCount`，得到 `None`。
- 对未重启的 `formula_1` 和管理 MySQL 做了过严的整行文本比较；before/after 的命令输出格式不同，但运行状态、重启计数和启动时间没有变化。

失败输出保留为：

- `comparison-v1-overstrict.json`（4,394 bytes，`cc76b2ae7844b87a31f47886858b209bd657fda6162115a9178f1198c551eef5`）
- `comparison-v1-overstrict.txt`（1,595 bytes，`a769a6d06edbf2618da301b314efd0d5ce3117712e1de7f944bb60d42a84c2b9`）

修正后的比较读取顶层 `RestartCount`，按 `running/restart_count/started_at` 和预期端口比较 peer，并增加容器、卷、网络的创建标识和规范化 mounts 比较。最终 31 项检查全部为真，`OVERALL=PASS`。

## 验证

- 服务器 `evidence-manifest.sha256` 校验：17/17 通过。
- 本地 `evidence-manifest.sha256` 校验：17/17 通过。
- 服务器与本地 manifest SHA-256 均为 `dd3ca6...84da`。
- 敏感信息扫描未发现实际凭据；`container-inspect.json` 中只有空的 `MYSQL_PWD=` 环境覆盖标记。
- 交接记录 YAML 解析通过。
- `git diff --check` 通过。

## 未完成与风险

- `student_club` 的 Java/JDBC 注册、`benchmark-bird.yaml` 双目标配置和真实 JDBC 接入尚未执行，属于 Step 8.4。
- annotations 尚未下载，20 题工程子集尚未选择。
- 官方 EX 候选脚本尚未完成 S3 的条数、异常、超时和连接契约测试。
- 本次验证仅覆盖手动 stop/start；不是备份恢复、灾难恢复或宿主整机重启验证。
- 失败容器 `bird_studentclub_eval_v2_init_failed_20261128T0755Z` 仍保留。清理必须按明确名称另行申请批准。

## 验收状态

Step 8.3b2b：`ACCEPTED_2026-11-28`

用户明确回复「验收通过 Step 8.3b2b」。该验收覆盖同一容器、同一命名卷的一次受控 stop/start、前后数据/元数据/授权/隔离比较，以及证据 hash。该验收不覆盖 Step 8.4 双目标接入或正式 BIRD 评分。

Step 8.3b2c：`ACCEPTED_2026-11-28`

用户明确回复「验收通过 Step 8.3b2c」。该验收确认持久性报告、Step 8.3 汇总索引、manifest 持久性字段和本机校验结果。该验收仍不覆盖 Step 8.4 双目标接入、20 题工程子集或正式 BIRD 评分。
