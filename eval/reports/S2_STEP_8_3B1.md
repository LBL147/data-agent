# S2 Step 8.3b1：student_club 独立运行目标与首轮真实核验

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 8.3b1」
- 目标：创建 `student_club` 独立只读 MySQL 目标，导入锁定 seed，完成首轮真实元数据、授权和隔离核验
- 未覆盖：停止/启动持久性、Java/JDBC 接入、annotations、选题、LLM、EX、正式评分

## 边界

- 只操作专用资源 `bird_eval_studentclub_net`、`bird_minidev_studentclub_data_v2` 和 `bird_studentclub_eval_v2`。
- 不修改 `formula_1` 容器/卷/端口/账号，不重启管理 MySQL `13306`，不访问 `dodo_agentx`。
- 不修改 Java、`EvaluationTargetRegistry`、`benchmark-bird.yaml`、`application.yml` 或 DodoAgent 主 DataSource。
- 不下载 annotations、不选题、不调用 LLM、不执行 EX。
- 密码值未打印、未写入仓库、未写入命令参数、未复制到本机；只记录文件存在性和权限。

## 预检

服务器为 `lavm-h22qo14fh5`，架构 `x86_64`，Docker client/server 均为 `25.0.5`。执行时根分区为 59G，总用量 34G，可用 23G（60%）。锁定镜像已存在：

```text
image_id=sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0
size=1733571066
arch=amd64
os=linux
repo_digest=dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd
```

预检时 `13308` 未监听；`bird_formula1_eval_v2` 仍运行且只绑定 `127.0.0.1:13307`；管理 MySQL 仍运行在 `13306`。未发现拟用网络、卷或容器名冲突。

镜像静态探针未启动 MySQL，确认：

- `/usr/local/bin/docker-entrypoint.sh` 存在且可执行。
- `/etc/mysql/conf.d` 和 `/docker-entrypoint-initdb.d` 存在。
- `bash`、`gzip`、`sha256sum`、`awk`、`mysqld`、`mysql` 可用，`mysqld` 为 8.4.0。
- `/opt/dii-venv/bin/python` 可导入 `pymysql 1.4.6`。
- seed 为 430,120 bytes，SHA-256 为 `e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b`，gzip 完整性通过。
- `/opt/dii/public.json` 不存在；本轮没有运行默认 `bootstrap.py`。

## 资产与资源

以下文件已布置到服务器 `/opt/dii-eval/student-club-v2`，服务器复算 hash 与本地一致：

| 文件 | 大小 | 权限 | SHA-256 |
|---|---:|---:|---|
| `bird-mysql.cnf` | 272 bytes | `0644` | `45d004f6199265bf97ffd04bb9834a6933ca73050eed1e8229814219666a904d` |
| `bird-student-club-initdb.sh` | 3,124 bytes | `0755` | `e7c344dd015a4acc9f65537108bf1da559431e0dbfab933ba1121957488a7c7d` |
| `bird-target-smoke.py` | 16,946 bytes | `0644` | `c68627d7b8dffe5322755357e8e703ef151d7ebe1fa1b61eca0eab9484e95dcd` |

`bash -n` 通过（exit 0）。两个 secret 文件由服务器本地随机生成，大小为 64 个 hex 字符，权限 `0600`、属主 `root:root`；没有记录、打印或下载其内容。

创建并核验的隔离资源：

| 资源 | 实际值 |
|---|---|
| 网络 | `bird_eval_studentclub_net`，ID `0f2f3d07fd8c9643ef29db65d6d4e2c09468f50e19e08bfefabc281058beefa5` |
| 卷 | `bird_minidev_studentclub_data_v2` |
| 容器 | `bird_studentclub_eval_v2` |
| 容器 ID | `40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161` |
| 端口 | `127.0.0.1:13308->3306` |
| 重启策略 | `unless-stopped` |
| 网络成员 | 仅 `bird_studentclub_eval_v2` |

## 自动初始化失败与手动恢复

首次容器 `d4c5a94e08c39b1a69c4106afe0cb7cff4d79dc5a53de88eba51f3e8c22ec2b9` 启动后，entrypoint 完成 MySQL datadir 初始化和临时服务器启动，但在专用初始化脚本执行前退出：

```text
ERROR 1045 (28000): Access denied for user 'root'@'localhost' (using password: YES)
```

证据指向镜像内置环境 `MYSQL_USER=dii`、`MYSQL_PWD=dii` 干扰了 entrypoint 的 root socket 命令。随后直接重启失败容器时，又因旧容器中的 `/var/run/mysqld/mysqld.sock` 遗留文件无法绑定 socket 而退出。该失败容器没有被删除，已保留并改名为：

```text
bird_studentclub_eval_v2_init_failed_20261128T0755Z
```

在同一命名卷上创建正式容器时显式覆盖了镜像的默认账号环境：

```text
-e MYSQL_USER=
-e MYSQL_PWD=
```

正式容器启动后，用显式 `-h localhost` 的 socket 连接确认 root 仍为初始化空密码，再将其切换为本地 root secret。关键 socket 约定必须是：

```text
mysql --no-defaults -h localhost --protocol=socket \
  --socket=/var/run/mysqld/mysqld.sock -uroot
```

省略 `-h localhost` 时曾复现 `ERROR 2047 (HY000): Wrong or unknown protocol`。root 密码切换结果为：空密码登录由成功变为拒绝，secret 登录由拒绝变为成功。之后执行：

```text
docker exec \
  -e BIRD_RO_PASSWORD_FILE=/run/secrets/bird_ro_password \
  -e MYSQL_ROOT_PASSWORD_FILE=/run/secrets/root_password \
  bird_studentclub_eval_v2 \
  /docker-entrypoint-initdb.d/10-student-club.sh
```

手动初始化 `INIT_EXIT=0`，日志包含：

```text
[bird-student-club-init] seed hash and gzip integrity OK
[bird-student-club-init] table set OK: 8 tables
[bird-student-club-init] init complete
version=8.4.0
```

因此本步的 `student_club` 是真实导入并核验通过的，但“自动初始化成功”不成立；以后重建目标时应优先在 `docker run` 阶段覆盖 `MYSQL_USER`、`MYSQL_PWD` 为空，若仍失败则按上述手动步骤恢复。

## Smoke 真实结果

在正式容器内用 `bird_ro` 运行：

```text
/opt/dii-venv/bin/python /opt/dii-eval/bird-target-smoke.py --db-id student_club
```

结果为 `SMOKE_EXIT=0`、`status=PASS`、`failures=[]`。关键实测值：

收尾时在容器仍为 `running`、重启策略为 `unless-stopped` 的状态下复跑一次，`FINAL_SMOKE_RC=0`，输出 SHA-256 仍为 `1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f`。

| 检查 | 实测 |
|---|---|
| `DATABASE()` | `student_club` |
| `CURRENT_USER()` | `bird_ro@%` |
| `VERSION()` | `8.4.0` |
| 表/列/外键 | `8 / 48 / 8` |
| 主键约束/主键列 | `8 / 9` |
| 授权 | `GRANT USAGE ON *.*`、`GRANT SELECT ON student_club.*` |
| 写探针 | 拒绝，MySQL error `1142` |
| 跨库 `mysql.user` | 拒绝，MySQL error `1142` |
| 可见数据库 | `information_schema`、`performance_schema`、`student_club` |
| 残留 `__bird_write_probe` | 0 |

导入后的行数仅为结果记录，没有导出任何数据行：

```text
attendance=326, budget=52, event=42, expense=32,
income=36, major=113, member=33, zip_code=41877
```

逐表物理元数据已保存为 `metadata.json`，包含表/列/`COLUMN_TYPE`/可空性/序号/主键列/外键边，未保存业务行：

| 表 | 列数 | 主键列 | 外键数 |
|---|---:|---|---:|
| `attendance` | 2 | `link_to_event, link_to_member` | 2 |
| `budget` | 7 | `budget_id` | 1 |
| `event` | 7 | `event_id` | 0 |
| `expense` | 7 | `expense_id` | 2 |
| `income` | 6 | `income_id` | 1 |
| `major` | 4 | `major_id` | 0 |
| `member` | 9 | `member_id` | 2 |
| `zip_code` | 6 | `zip_code` | 0 |

实测 8 条外键边：

```text
attendance.link_to_event -> event.event_id
attendance.link_to_member -> member.member_id
budget.link_to_event -> event.event_id
expense.link_to_budget -> budget.budget_id
expense.link_to_member -> member.member_id
income.link_to_member -> member.member_id
member.link_to_major -> major.major_id
member.zip -> zip_code.zip_code
```

## 隔离结果

- `bird_eval_studentclub_net` 的容器成员只有 `bird_studentclub_eval_v2`。
- 新目标只监听 `127.0.0.1:13308`，没有公网监听。
- `bird_formula1_eval_v2` 仍为 running，只监听 `127.0.0.1:13307`。
- 管理 MySQL `mysql` 仍为 running，镜像 `mysql:8.0.32`，`13306` 状态未变；本轮未访问其数据库。
- 目标库中没有 `formula_1` 或 `dodo_agentx`；没有 `__bird_write_probe`。
- 失败容器被保留为证据，不影响正式容器的端口和名称。

## 证据

服务器证据目录：`/opt/dii-eval/evidence/step-8.3b1/`

最终证据清单共 29 个文件，清单自身 SHA-256：

```text
dd795a417f0566408d357abf1297e5307c937945b6e627f51379fbcefdde03bf  evidence-manifest.sha256
```

关键证据：

| 文件 | 大小 | SHA-256 |
|---|---:|---|
| `preflight.txt` | 1,824 bytes | `18c1bb3a9d127cd1be4e7205a1f8493ba30b4e1ed12d4ffc69d1ed775399f14c` |
| `image-static-probe.txt` | 893 bytes | `c967a002da232cf3727fd3f9678dea3f9a64566d8ba3d20111b1c48968913b0a` |
| `staging-verify.txt` | 484 bytes | `b2a7d9d677ad8867a3de281ac61b2c512433e7dfe7ad24c929828fdbf09af43c` |
| `container-init.log` | 3,069 bytes | `917504eeab1a9ae2eba2a522a0241c638ae58183bb97028be442dc434ae8bb3c` |
| `manual-init.log` | 697 bytes | `e8fe26037eb2f99070898491529e5c7c2b935141662e78900e3b4b3ee8aaceb5` |
| `smoke.json` | 2,870 bytes | `1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f` |
| `final-smoke-recheck.json` | 2,870 bytes | `1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f` |
| `metadata.json` | 15,440 bytes | `71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7` |
| `isolation.txt` | 2,395 bytes | `eff19d354c927ed96607e3e83d0e8335bfd95d8acf574b83069b0fcc0c23075e` |
| `summary.txt` | 1,887 bytes | `05506852a2d45a7e4e9d8cc95a99c032f9e19710ce98f7367d6449b813c43a3e` |

证据已下载到本地 `target/step-8.3b1/`，29/29 文件与服务器清单 hash 一致；本地扫描未发现 secret 值。`target/` 已被 Git 忽略，不进入提交。

## 执行偏差

- 首次自动初始化失败，失败容器按证据保留，没有删除；正式容器是在同一卷上重建的。不能把本步写成“entrypoint 自动初始化成功”。
- 第一次临时元数据生成脚本遗漏 `finally`，产生 `SyntaxError`，没有写出有效 JSON；修正后重跑生成 15,440-byte `metadata.json`，最终结果有效。
- 宿主机没有容器内 `/opt/dii-venv/bin/python`，一条摘要格式化命令在 smoke 已成功后被 shell 拒绝；随后用下载到本地的 JSON 复核，不影响 smoke 的 `SMOKE_EXIT=0`。

## 未完成与风险

- 停止后重启的数据、元数据、行数和 checksum 持久性尚未验证，属于 Step 8.3b2。
- Java/JDBC 目标注册、`benchmark-bird.yaml` 双目标配置和真实 JDBC 接入尚未执行，属于 Step 8.4。
- 尚未下载 annotations、选题、运行 LLM、执行 EX 或产生正式 BIRD 分数。
- 失败容器 `bird_studentclub_eval_v2_init_failed_20261128T0755Z` 仍保留；如需清理，必须按明确名称另行申请批准。
- 本步只证明 `student_club` 首轮真实运行核验通过，不等于 S2 整体接入验收。

## 验收状态

`ACCEPTED_2026-11-28`

用户明确回复「验收通过 Step 8.3b1」。该验收覆盖真实运行目标、seed 导入、只读授权、首轮元数据与隔离结果；不覆盖停止/启动持久性，也不表示 Step 8.3b2 已执行或双目标接入完成。
