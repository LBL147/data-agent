# S2 Step 8.3a：student_club 无数据库初始化与 Smoke 资产

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 8.3a」
- 边界：不连接 SSH/MySQL、不操作 Docker、不创建容器/卷/网络/端口、不执行 DDL/DML、不下载 annotations、不选题、不调用 LLM

## 目标

在实际启动第二个 MySQL 目标前，先固定以下无数据库资产：

1. `student_club` seed 路径、SHA-256、数据库名和 8 张表白名单。
2. 只允许 `bird_ro` 读取 `student_club.*` 的初始化流程。
3. `formula_1` 与 `student_club` 两套 smoke 期望元数据。
4. `student_club` 的 8 表、48 列、8 外键、8 主键约束/9 主键列静态基线。
5. 不依赖缺失的 `/opt/dii/public.json` 或默认 bootstrap。

本步只证明脚本和 profile 静态一致，不证明 MySQL 已启动、数据已导入或第二个目标已接入。

## 实际改动

### 新增初始化脚本

文件：`eval/scripts/bird-student-club-initdb.sh`

锁定内容：

| 项目 | 固定值 |
|---|---|
| 数据库 | `student_club` |
| seed | `/opt/bird/dumps/student_club.sql.gz` |
| seed SHA-256 | `e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b` |
| 表数量 | `8` |
| 表集合 | `attendance, budget, event, expense, income, major, member, zip_code` |

行为：

- 导入前复算 seed SHA-256 并执行 `gzip -t`。
- 使用已修正的 socket 连接参数，不依赖默认客户端协议。
- 仅创建 `student_club`。
- 导入后按排序后的完整表集合比较，出现缺表或多余表立即失败。
- 创建或轮换 `bird_ro@localhost`、`bird_ro@%`，只授予 `SELECT student_club.*`。
- 只读密码通过标准输入传给 MySQL，不出现在 `mysql -e` 命令行参数中。
- 不修改已验收的 `eval/scripts/bird-mysql-initdb.sh`。

### 扩展 Smoke Profile

文件：`eval/scripts/bird-target-smoke.py`

新增 `formula_1` 与 `student_club` 两套不可变 profile。默认不传参数时仍校验 `formula_1`；显式使用 `--db-id student_club` 时校验第二个目标。

`student_club` 期望值：

```text
tables=8
columns=48
foreign_keys=8
primary_key_constraints=8
primary_key_columns=9
mysql_version=8.4.0
read_only_user=bird_ro
```

新增运行期检查：

- `DATABASE()`、`CURRENT_USER()` 和 MySQL 版本。
- 表/列/外键/主键约束/主键列计数。
- 精确表集合。
- 仅有 `SELECT` 授权。
- 写操作被拒、跨库查询被拒。
- 不出现 `formula_1`、`dodo_agentx` 和业务管理表。
- 行数与 `CHECKSUM TABLE` 仅记录，不输出数据行样例。

新增不进数据库的 `--profile-check`，且 `pymysql` 改为运行时按需导入。

### Profile 指纹

| db_id | 表/列/外键/主键约束/主键列 | profile SHA-256 |
|---|---|---|
| `formula_1` | 13 / 94 / 19 / 13 / 17 | `f3bd4c69338e37f387d26ba202e31bbacdbfe80a288b352148a14e006ad88b17` |
| `student_club` | 8 / 48 / 8 / 8 / 9 | `e3285a49d0a9f53e9a1f373028f22d6eb6faa8f7f90217e4165ec7fa3cf8c40d` |

## 静态验证

环境：

```text
Python 3.12.10
GNU bash 5.2.37（Git Bash）
BIRD_EVAL_ENV_COUNT=0
LOCAL_13307_LISTENING=False
LOCAL_13308_LISTENING=False
local_pymysql=ABSENT
```

### 语法与解析

| 检查 | 结果 |
|---|---|
| `bash -n eval/scripts/bird-student-club-initdb.sh` | `PASS`，exit 0，无输出 |
| Python AST 解析 | `PASS`，exit 0 |
| `git diff --check` | `PASS`，exit 0；仅 LF/CRLF 规范化提示 |
| 新增/修改文件尾部空白扫描 | `PASS`，0 命中；补足未跟踪文件不在 `git diff` 中的覆盖 |

### Profile 自检

命令：

```powershell
python eval/scripts/bird-target-smoke.py --profile-check
```

结果：

```text
EXIT=0
status=PASS
errors=[]
```

本机未安装 `pymysql`，该命令仍成功，证明 profile 自检不会打开数据库连接。

### 官方 Schema 交叉核对

使用当前 smoke profile 与锁定的 `eval/datasets/bird/schema/mysql.json` 交叉核对：

```text
formula_1:   tables=13, PK constraints=13, PK columns=17, FKs=19, all_checks=true
student_club: tables=8,  PK constraints=8,  PK columns=9,  FKs=8,  all_checks=true
EXIT=0
```

该核对复用 Step 8.1 的静态结构基线，不连接真实 MySQL。

### 负向运行守卫

在没有 `pymysql` 的本机执行：

```powershell
python eval/scripts/bird-target-smoke.py --db-id student_club
```

结果：

```text
EXIT=1
pymysql is required for a runtime smoke; --profile-check does not need it
```

该退出是预期守卫，不是接入失败；本步没有建立数据库连接。

### 安全扫描

| 检查 | 结果 |
|---|---|
| 凭据/API Key 常见字面量扫描 | `PASS`，0 命中 |
| gold/标准答案/参考 SQL 标记扫描 | `PASS`，0 命中 |
| 生成 `__pycache__` | 已按明确单文件路径清理，确认不存在 |

## 证据

| 文件 | 大小 | SHA-256 |
|---|---:|---|
| `eval/scripts/bird-student-club-initdb.sh` | 3,124 bytes | `e7c344dd015a4acc9f65537108bf1da559431e0dbfab933ba1121957488a7c7d` |
| `eval/scripts/bird-target-smoke.py` | 16,946 bytes | `c68627d7b8dffe5322755357e8e703ef151d7ebe1fa1b61eca0eab9484e95dcd` |
| `target/step-8.3a-profile-check.json` | 1,730 bytes | `2409a65247821ffcceb1915b15360a210c8d2358c334cd9ec5760403fa8cc356` |
| `target/step-8.3a-profile-official-crosscheck.json` | 660 bytes | `fcec8f664d082f0cfd5f85411f2892dbeb518bb85fb777822c73b02d6d641794` |
| `target/step-8.3a-bash-n.log` | 0 bytes | `e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855` |
| `target/step-8.3a-ast-parse.log` | 50 bytes | `f0481dd741d044b5ee7bfd3eca3d8ebe60c0857701ecb2f7107dd05ecd084915` |
| `target/step-8.3a-git-diff-check.log` | 376 bytes | `b5d106133748d451e1055faeee5fc70970dd93a59871e0499109b35e61c22ce7` |
| `target/step-8.3a-runtime-guard.log` | 75 bytes | `57936341f9345412bac349c48b26920ad46c9c3adb7e7036765a88f31f694fbf` |
| `target/step-8.3a-environment.txt` | 81 bytes | `2dacf79139867c75a53dd4c2362cca241bf2d0f628d2b5ebdf733690b33acff3` |

`target/` 已被 Git 忽略，不进入提交。

## 执行偏差

- 第一次临时交叉校验器因 `importlib` 未先注册 `sys.modules` 而失败；修正校验器后重跑通过，产品脚本未因此修改。
- 有两条验证命令误走未安装的 WSL，日志被错误输出覆盖；切回 PowerShell 后重新执行并以最终 exit 0 为准，未执行数据库或 Docker 操作。

## 未完成与风险

- `student_club` MySQL 尚未启动，真实数据库名、引擎、表/列/主外键和授权仍未运行验证。
- Profile 中的 8/48/8/8/9 是官方静态基线，不是运行库验收结果。
- 初始化脚本尚未在真实 MySQL 8.4.0 上执行。
- 尚未创建容器、卷、网络、端口或只读账号。
- 尚未扩展 Java 目标注册表或 `benchmark-bird.yaml`。
- 尚未下载 annotations、选择 20 题、执行 SQL 或比较器。

## 验收状态

`ACCEPTED_2026-11-28`

用户明确回复「验收通过 Step 8.3a」。该验收只覆盖无数据库脚本、双目标 profile 和静态验证；只有后续 Step 8.3b 真实启动、导入并核验通过后，才能声明 `student_club` 运行目标已建立。本步不能称为“第二个 db_id 已接入”或“S2 已验收”。
