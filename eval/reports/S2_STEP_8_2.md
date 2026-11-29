# S2 Step 8.2：student_club 镜像拉取与静态检查

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 8.2」
- 验收依据：用户于 2026-11-28 明确回复「验收通过 Step 8.2」
- 边界：不启动 MySQL、不建立持久容器/卷/网络/端口、不连接数据库、不执行 SQL、不修改 Java、不下载 annotations、不选题

## 目标

拉取已锁定的 `student_club` `linux/amd64` 镜像，并只检查镜像元数据和内部静态文件：

1. 确认镜像 digest、Image ID、架构和本地大小。
2. 确认 MySQL 镜像版本与 manifest 声明一致。
3. 确认 `/opt/dii/seed.sql.gz` 存在、gzip 完整、SHA-256 可复算。
4. 从 seed 头部和表定义确认目标数据库名与 8 张表集合。
5. 确认没有启动 MySQL、没有创建持久容器、卷、网络或端口。

本步不验证真实数据库的表/列/外键元数据，也不表示 `student_club` 已接入 Java 评测链路。

## 锁定输入

| 项目 | 值 |
|---|---|
| 上游仓库 | `3036197201/bird-mini-dev-mysql` |
| 上游 tag | `harbor-minidev1024-r1-student_club-e01d879b2beb-1e876b3a` |
| 多架构 digest | `sha256:4cbd9142d1df0e43a770090fc416f973b62ee04f28699b66f234e7694974e08e` |
| linux/amd64 digest | `sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd` |
| manifest 压缩大小 | `746,035,213` bytes |
| 实际传输通道 | `dockerproxy.net` |

## 只读预检

服务器与 Docker 状态：

```text
hostname=lavm-h22qo14fh5
server_arch=x86_64
docker_engine=25.0.5
root_avail=23G
image_before_pull=ABSENT
parallel_docker_pull=0
formula1_container=running
```

`dockerproxy.net` 的 `/v2/` 探测返回 HTTP 200，耗时约 1.14 秒。预检没有拉取镜像、启动容器或修改 Docker 配置。

## 镜像拉取

按锁定 amd64 digest 拉取：

```text
docker pull --platform linux/amd64 \
  dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd
```

结果：

```text
19 layers: Already exists
1 layer:  Pulling fs layer -> Download complete -> Pull complete
Digest:  sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd
Status:  Downloaded newer image
```

大部分层复用了既有 `formula_1` 镜像内容，因此本次只新增下载一个差异层。拉取后根分区仍为约 23 GB 可用。

执行偏差：后台启动命令的 shell 分组顺序导致首次 PID 文件写入为空；拉取随后正常完成，通过进程结束、pull 日志和 `docker image inspect` 三重确认，未据此伪造 PID 证据。

## 镜像元数据

| 项目 | 实测值 |
|---|---|
| Image ID | `sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0` |
| 本地大小 | `1,733,571,066` bytes |
| 架构 / OS | `amd64` / `linux` |
| RootFS 层数 | `20` |
| 镜像 OS | `Oracle Linux Server 9.4` |
| MySQL package | `8.4.0-1.el9` |
| `mysqld --version` | `8.4.0` |
| Entrypoint | `/opt/dii-venv/bin/python /opt/dii/bootstrap.py` |
| 默认 CMD | `sleep infinity` |
| 发布端口 | 无 |
| RepoDigest | `dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd` |

`image-inspect.json` 中的 `MYSQL_PWD` 值已在服务器证据里替换为 `[REDACTED]`，报告、manifest 和交接记录均不包含该值。

## 静态容器检查

检查容器参数：

```text
--rm
--network none
--read-only
--platform linux/amd64
--entrypoint /bin/sh
无端口、无卷、无持久容器
```

覆盖默认 entrypoint，避免执行 `/opt/dii/bootstrap.py` 或启动 MySQL。

### 探针执行偏差

前两次探针脚本分别因容器内 `/bin/sh` 的语法和反引号解析失败而退出 2；未启动 MySQL，容器因 `--rm` 被移除。之后改用不包含命令替换和反引号的简单脚本，第三次退出 0 并生成有效证据。

### seed 与表集合

```text
seed_path=/opt/dii/seed.sql.gz
seed_size_bytes=430120
seed_sha256=e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b
gzip_integrity=OK
dump_path=/opt/bird/dumps/student_club.sql.gz
dump_sha256=e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b
seed_vs_dump=IDENTICAL_BY_SHA256
seed_header_database=student_club
table_count=8
```

`cmp` 在镜像内不可用，因此没有把二进制逐字节比较写成成功；两份文件的 SHA-256 完全相同，作为同一内容证据。

seed 中排序后的表名：

```text
attendance
budget
event
expense
income
major
member
zip_code
```

该集合与 Step 8.1 的官方静态 8 表集合完全一致。顺序与官方 Schema 文本不同，按集合比较，不把顺序差异当作结构差异。

## 关键发现

镜像内：

```text
/opt/dii/bootstrap.py   EXISTS
/opt/dii/seed.sql.gz    EXISTS
/opt/dii/public.json    MISSING
/tests                  ABSENT
```

`bootstrap.py` 会读取 `/tests/bootstrap.json` 或 `/opt/dii/public.json` 中的 `database_name`；当前镜像没有内置 `/opt/dii/public.json`。因此不能直接依赖默认 bootstrap 启动；Step 8.3 必须显式设计配置注入，或改用标准 MySQL entrypoint 加初始化脚本。该发现不是 MySQL 启动失败或运行验收，只是静态缺口。

## 隔离与残留检查

```text
IMAGE_CONTAINERS=0
PORT_13308_LISTENING=NO
STUDENT_VOLUMES=0
persistent_container_created=NO
network_created=NO
port_exposed=NO
mysql_started=NO
sql_executed=NO
```

既有 `bird_formula1_eval_v2` 未被修改。本步没有执行批量删除、`docker prune` 或任何镜像/卷清理。

## 证据

服务器目录：`/opt/dii-eval/evidence/step-8.2/`

| 文件 | 大小 | SHA-256 |
|---|---:|---|
| `pull.log` | 1,192 bytes | `6AE1C11D67683F0AC316117D708E8718D2247CCC13FFADCB8680D46447ABC882` |
| `image-inspect.json`（已脱敏） | 7,083 bytes | `0E6763BBA766536607BB66F8CADC16F3B5E8D1945C837641939AB1E0D5222306` |
| `static-probe.txt` | 1,002 bytes | `C39D9109CEDA77D8012D9C58C77D43A29ACC80956ECF4E8F8C87114A509FAA67` |
| `static-config-probe.txt` | 2,990 bytes | `DB421BBA16D3A55437207357687167D52D77971A4D788C38A2E18B34A447F752` |
| `static-config-name.txt` | 365 bytes | `4EE563D03518572478C2D34FB79B5B3953D3A1D1F96D9E1F3F5BD85143939EF1` |
| `static-layout.txt` | 262 bytes | `333022605CE645BA35CDB189D4795DDE8112B3E9A0E4BD4EC595D2B51E8ED677` |
| `summary.txt` | 1,212 bytes | `57E3B9BC3FE01F39B0BFADF0AD2AFD2215AA58BD15FEFC679BD9A8FC578FB75A` |

静态门禁：

```text
manifest.json JSON        PASS
S2_HANDOFF.md YAML       PASS
git diff --check          PASS（exit 0；仅 LF/CRLF 规范化提示）
敏感信息扫描              PASS
服务器证据 hash 复核      PASS
SSH 会话关闭              PASS
```

## 未完成与风险

- 尚未启动 MySQL，未证明 `student_club` 实际数据库名、表、列、类型、主键和外键。
- 默认 bootstrap 缺少内置 `/opt/dii/public.json`，运行方案必须解决配置注入或改用标准 MySQL entrypoint。
- 尚未创建独立容器、卷、网络、只读账号或 `13308` 端口。
- 尚未扩展 `EvaluationTargetRegistry` 或 `benchmark-bird.yaml`。
- 尚未下载 annotations、选择 20 题或执行 EX。
- `dockerproxy.net` 是第三方传输端点；digest 一致只证明内容按锁定值交付，不证明来源的长期可用性或再分发许可。

## 验收状态

`ACCEPTED_2026-11-28`

本步只能称为“镜像已拉取并完成静态检查”，不能称为“student_club 目标已接入”。
