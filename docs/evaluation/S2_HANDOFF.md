session: S2
engineering_status: IN_PROGRESS
learning_phase: practice
step_1_1_status: ACCEPTED
step_1_2_status: ACCEPTED
step_2_1_status: ACCEPTED
step_2_2_status: RUNTIME_VERIFIED_EPHEMERAL
step_2_2c_status: ACCEPTED
step_2_2d_status: ACCEPTED
step_2_2e_status: ACCEPTED
step_3_1_status: ACCEPTED
step_3_2_status: ACCEPTED_2026-11-27
step_4_1_status: ACCEPTED_2026-11-27
step_4_2a_status: ACCEPTED_2026-11-27
step_4_2b_status: ACCEPTED_2026-11-27
confirmed_theory_points:
  - 1
  - 2
  - 3
current_theory_point: null
current_step: "Step 4.2b 已获用户验收；下一步待展示 Step 5 方案。未获批前不实施 Step 5。"
confirmed_steps:
  - "Step 1.1"
  - "Step 1.2"
  - "Step 2.1"
  - "Step 2.2c"
  - "Step 2.2d"
  - "Step 2.2e"
  - "Step 3.1"
  - "Step 3.2"
  - "Step 4.1"
  - "Step 4.2a"
  - "Step 4.2b"
executed_steps:
  - "Step 1.1：只读核实 BIRD Mini-Dev MySQL 来源、版本、文件 hash、引擎和比较器候选"
  - "Step 1.2：创建 eval/datasets/bird/manifest.json，记录已核实来源、文件 hash、镜像 digest、EX 候选脚本、evidence 输入口径和两个候选 db_id；仅做静态验证。"
  - "Step 2.1：完成服务器 Docker/卷/网络/端口和镜像可达性只读预检；docker.1panel.live 返回与锁定值一致的 formula_1 多架构及 amd64 digest；尚未拉取镜像、启动容器或连接 MySQL。"
  - "Step 2.2a：已完成 formula_1 镜像拉取（dockerproxy.net，锁定 amd64 digest）；镜像 ID、大小、架构和 RepoDigest 已实测，尚未启动镜像、建卷或连接 MySQL。"
  - "Step 2.2b：用临时 --network none --read-only /bin/sh 容器读取镜像内部；确认 seed hash、gzip 完整性、13 张表 DDL 和外部配置缺口；未启动 MySQL、未建卷。"
  - "Step 2.2c：用只读配置启动临时 MySQL，验证运行时库名、只读授权和真实 Schema；停止并删除临时容器，未接业务网络或持久化数据卷。"
  - "Step 2.2d：创建 formula_1 持久隔离 MySQL 目标（专用网络 bird_eval_net、命名卷 bird_minidev_formula1_data_v2、容器 bird_formula1_eval_v2、仅监听 127.0.0.1:13307、bird_ro 只读账号）；完成重启持久性验证；用户验收通过；失败容器/卷已按明确名称清理；手动初始化恢复步骤已记录。未修改 Java，未接入 LLM，未选题。"
  - "Step 2.2e：新增独立 EvaluationTarget、唯一 formula_1 目标注册表、只读 Hikari 连接池和 3 个聚焦 JDBC 测试；通过 SSH 本机隧道连接 127.0.0.1:13307，验证 13 表/94 列/19 外键、只读授权、客户端只读拒绝、服务端 1142 拒绝和管理库隔离；未修改主 DataSource、DodoAgent、SchemaProvider 或 application.yml。"
  - "Step 3.1：新增 EvaluationSchemaRef；扩展 EvaluationTarget 的 connectionProfileId/schema；注册表增加 target_id/db_id 双向索引、只读账号校验、管理库/端口/公网 host 拒绝和 schemaKey 唯一性检查；formula_1 使用 13 张表 identity 映射；新增 10 个纯单测。未连接数据库、未建隧道、未改主链路。"
  - "Step 3.2：通过 SSH 本机转发 127.0.0.1:13307 连接 formula_1，运行真实 EvaluationTargetJdbcSmokeTest 和全量测试；验证 db_id 查找、13 表映射、只读授权、写拒绝和跨库隔离；服务器 smoke 通过并保存证据；临时密码文件已清理。未修改生产代码、未导入数据、未重跑初始化脚本。"
  - "Step 4.1：新增不可变 EvaluationExecutionContext 和 EvaluationTargetResolver；为 ExplainPrecheckService、ReadOnlyQueryRunner、MschemaIntrospector 增加显式 DataSource 重载；原有业务方法继续使用主 DataSource；新增无数据库单测，未连接 BIRD、未修改 AgentController/DodoAgent。"
  - "Step 4.2a：新增评测专用 EvaluationDataSourceManager、EvaluationQueryService、EvaluationQueryOutcome 和 EvaluationSchemaService；增加 metadata-only 自省开关；完成 18 个聚焦测试和 117 个全量测试；未连接 BIRD、未执行 SQL、未修改 AgentController/DodoAgent/application.yml。"
  - "Step 4.2b：通过仅绑定 127.0.0.1:13307 的 SSH 转发连接 formula_1，运行真实 Formula1PipelineSmokeTest；验证 13 表/94 列/19 外键、EXPLAIN/JDBC、bird_ro@%、MySQL 8.4.0、circuits=72、管理库隔离和 mysql.user 的 1142 拒绝；聚焦 3/3 通过，随后关闭隧道、清理临时凭据，并在无 BIRD 配置进程中完成 120 个全量测试（9 个环境门控跳过）。未修改生产代码，未接入 Agent/LLM，未跑正式 20 题。"
pending_confirmation: "Step 5 方案尚未展示或批准；批准前不实现最终 BirdSchemaProvider、缓存隔离、受控样例值、第二个 db_id、Agent/LLM 接入或正式 20 题"
approved_scope: "Step 1.1 及用户要求重试后的官方直连只读核实：访问官方 BIRD 站点、GitHub、Hugging Face API、Docker Hub 和 OCI registry；只读取小体积标注/Schema 元数据并在内存复算 hash，不落盘数据、不拉取镜像层、不连接数据库、不执行 DDL/DML、不修改 Java 或评测脚本。Step 1.2：仅新增 eval/datasets/bird/manifest.json 并更新本交接记录；不下载数据、不拉取镜像层、不连接数据库、不选择 20 题、不修改 Java/脚本。Step 2.2d：用户明确批准执行持久隔离目标；已创建专用网络、命名数据卷、持久容器、loopback 端口和只读账号，未修改 Java、未接入 LLM、未选题、未接触管理库 13306；用户验收通过后，仅按明确名称清理失败容器 bird_formula1_eval 和失败卷 bird_minidev_formula1_data，不执行批量删除或 prune。Step 2.2e：用户回复「下一步」批准执行 Java 接入测试；仅新增 eval/targets 下的目标/注册表/只读连接池、一个聚焦 JDBC 测试和脱敏报告，未修改主 DataSource、DodoAgent、ReadOnlyQueryRunner、SchemaProvider 或 application.yml。Step 4.2a：用户明确回复「批准仅执行 Step 4.2a。请严格保持不连库、不改主业务入口的边界」，仅新增评测专用目标池/查询/自省组件及纯单测，未连接 BIRD、未建立 SSH 隧道、未读取密码、未执行 SQL、未修改业务入口或 application.yml。"
step_3_1_approved_scope: "用户回复「下一步」批准执行 Step 3.1；仅新增/修改 eval.targets 下的 EvaluationSchemaRef、EvaluationTarget、EvaluationTargetRegistry 和测试；未连接数据库、未建 SSH 隧道、未修改主 DataSource、DodoAgent、ReadOnlyQueryRunner、SchemaProvider 或 application.yml，未选题、未拉取 student_club。"
step_3_2_approved_scope: "用户明确回复「批准 Step 3.2」，要求严格执行方案并彻底清理临时密码文件；仅建立 127.0.0.1:13307 SSH 本机转发、临时复制只读密码、运行现有 JDBC/全量测试和服务器 smoke；未修改生产代码、未导入数据、未执行 DDL/DML、未重跑初始化脚本、未删除容器/镜像/卷。"
step_4_2b_approved_scope: "用户回复「下一步」，批准执行 Step 4.2b；仅通过 127.0.0.1:13307 SSH 本机转发连接 formula_1，临时复制只读密码并运行真实聚焦/全量测试；不访问管理库 13306，不重跑初始化脚本，不执行 DDL/DML，不改 Docker/端口/容器/镜像/数据卷，不接入 AgentController/DodoAgent/LLM，不选题，不拉取 student_club，不跑正式 20 题。测试后必须停止隧道、按明确单文件路径清理临时凭据。"
last_user_confirmation: "2026-11-27：用户验收 Step 2.2d 并批准精准清理；随后回复「下一步」，批准执行 Step 2.2e Java 接入测试；完成测试后用户再次回复「下一步」，据此将 Step 2.2e 记为验收通过，并批准展示 Step 3 方案；随后回复「下一步」，批准执行 Step 3.1；完成纯单测后再次回复「下一步」，据此验收 Step 3.1 并进入 Step 3.2 方案展示；随后明确回复「批准 Step 3.2」，并强调测试后彻底清理临时密码文件；Step 3.2 执行完成后用户再次回复「下一步」，据此验收 Step 3.2；随后明确批准 Step 4.1 并限定只做无数据库单元测试；Step 4.1 完成后用户明确回复「验收通过 Step 4.1」，并要求展示 Step 4.2 方案、等待批准；随后明确回复「批准仅执行 Step 4.2a。请严格保持不连库、不改主业务入口的边界。跑完专项测试和全量测试后，展示结果并停下等验收。」；Step 4.2a 完成后用户明确回复「验收通过 Step 4.2a」，并要求展示 Step 4.2b 具体方案、等待批准；随后回复「下一步」，批准执行 Step 4.2b；Step 4.2b 完成后用户明确回复「验收通过 Step 4.2b」。"
actual_validation:
  - "2026-11-27：用户确认 Step 2.2c 验收通过；临时容器已停止并删除，匿名卷已移除；本记录不改写先前实测值。"
  - "2026-11-27：用户授权持续处理直至拉取完成；已停止前两次无实质进展的 docker pull，保留 Docker 缓存，改用 dockerproxy.net 的同一 amd64 digest。"
  - "2026-11-27：dockerproxy.net 完成 formula_1 镜像拉取；docker image inspect 返回 ID=sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf、SIZE=1738726348、ARCH=amd64、OS=linux、RepoDigests=[dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:64065f11b9a422d868a71b816da8e594ca475f4dae3ad8b0ffcb33f1a324a3a8]。"
  - "2026-11-27：镜像 manifest 为 20 层，压缩层总计 751,190,715 字节；本地镜像解压后大小 1,738,726,348 字节；拉取完成后根分区 34G used/23G avail（60%），没有剩余 docker pull 进程。"
  - "2026-11-27：镜像元数据确认 MYSQL_VERSION=8.4.0-1.el9、MYSQL_MAJOR=8.4；当时尚未完成 seed.sql.gz 文件 hash、数据库名和真实表/字段布局的实测，后续 Step 2.2b 已补做静态检查。"
  - "2026-11-27：失败路径已验证：docker.1ms.run 返回上游限流，docker.1panel.live 反复停在大层传输；dockerproxy.net 完成拉取。第三方镜像源只作为传输通道，最终内容由锁定的 RepoDigest 识别。"
  - "2026-11-27：Step 2.2a 拉取阶段没有启动 MySQL、没有创建数据卷、没有连接数据库、没有导入数据、没有修改 Java；Step 2.2b 另行执行。"
  - "2026-11-27：Step 2.2b 使用临时 --network none、--read-only、无端口、无卷的 /bin/sh 容器检查镜像；命令退出码 0，没有启动 MySQL，也没有残留临时容器。"
  - "2026-11-27：Step 2.2b 确认 /opt/dii/seed.sql.gz 为 5,585,402 字节，gzip 完整性通过，SHA-256=2eac45f5eda92f867e544053d04e0d476a633e5635b3501ea3fd95f85ec31022；与 /opt/bird/dumps/formula_1.sql.gz 完全同 hash。"
  - "2026-11-27：seed dump 头部声明 Database: formula_1；提取到 13 张表：circuits、constructorResults、constructorStandings、constructors、driverStandings、drivers、lapTimes、pitStops、qualifying、races、results、seasons、status。"
  - "2026-11-27：DDL 提取结果 7,797 字节，SHA-256=9d1c3adeee5b72766fec5ca43aca116e6d75ab3fd2934d727cb1c371c4b3fa22；13 表共 94 列、19 个外键；主键/唯一键已读取，未读取数据行。"
  - "2026-11-27：镜像内只有 bootstrap.py 和 seed.sql.gz；bootstrap.py 从 /opt/dii/public.json 或运行时挂载的 /tests/bootstrap.json 读取 database_name，镜像内没有 public.json。因此运行时实际数据库名仍未验证，不能只凭 seed 头部宣称已验收。"
  - "2026-11-27：镜像还包含 /opt/bird/dumps 下 11 个 db_id 的 dump；本次只静态检查 formula_1，不能据此认为其他 db_id 已接入。"
  - "2026-11-27：Step 2.2c 使用 /tests/bootstrap.json 只读配置启动临时容器，配置 database_name=formula_1、allow_write=false、allow_create=false；容器使用 --network none，没有发布端口，没有命名数据卷。"
  - "2026-11-27：临时容器约 8 秒后出现 /tmp/dii-ready=fresh-verifier；启动日志显示 database=formula_1、table_count=13，没有导入失败或 MySQL 启动失败。"
  - "2026-11-27：通过容器内 pymysql 查询确认 CURRENT_USER=dii@localhost、DATABASE()=formula_1、TABLE_COUNT=13、COLUMN_COUNT=94、FOREIGN_KEY_COUNT=19。"
  - "2026-11-27：SHOW GRANTS 只返回 GRANT USAGE ON *.* 和 GRANT SELECT ON formula_1.*；临时 dii 账号没有写入、DDL 或跨库权限。"
  - "2026-11-27：镜像声明的 VOLUME /var/lib/mysql 使 Docker 自动创建了一个匿名卷；--rm 停止容器后该匿名卷已移除，卷数量回到原来的 12 个，没有保留持久化 BIRD 数据卷。"
  - "2026-11-27：容器内 `mysql` CLI 出现 ERROR 2047 协议错误，但 Python pymysql 通过 socket 成功完成验证；这是客户端兼容性问题，不是数据库初始化失败，后续连接实现需避开该客户端问题。"
  - "2026-11-27：临时容器已停止并删除，没有发布端口、没有连接业务 13306 MySQL、没有修改 Java/配置；根分区仍为 34G used/23G avail。"
  - "2026-11-27：docker.1ms.run 的 formula_1 manifest 校验显示 amd64 digest=sha256:64065f11...a3a8；MULTI_DIGEST_OK 和 AMD64_DIGEST_OK 均通过。"
  - "2026-11-27：这证明 1ms 可作为同一锁定内容的候选传输通道，但镜像层尚未拉取；1panel 的失败记录保留，不删除其缓存。"
  - "2026-11-27：docker.1ms.run 后台拉取 PID 22597 运行约 2 分 04 秒时状态为 Sl；日志显示多个层 Waiting/Downloading/Verifying/Download complete；镜像尚未提交，不能判定成功或停滞。"
  - "2026-11-27：用户执行 kill 16728 后，ps 已无 PID 16728，ps -ef 已无 docker pull，按锁定 digest 查询仍为 No such image；第二次拉取中止，不能计为成功。"
  - "2026-11-27：本步没有启动容器、创建数据卷或连接 MySQL；已完成层可能留在 Docker 缓存中，未执行任何清理。"
  - "2026-11-27：用户执行 kill 5230 后，ps 已无 PID 5230，ps -ef 已无 docker pull；随后启动 nohup 后台拉取，PID=16728，日志为 /tmp/bird-formula1-pull.log。"
  - "2026-11-27：新的后台拉取 PID 16728 运行约 1 分 11 秒时仍存活；日志显示多个层在 Download/Verify/Pull complete，镜像尚未提交，根分区 25G 可用；尚不能把镜像状态记为已下载或已验收。"
  - "2026-11-27：PID 16728 运行约 6 分 15 秒时仍为 Sl；日志继续新增 Verifying Checksum、Download complete 记录，但镜像仍为 No such image、根分区仍为 25G；说明拉取仍在进行，不能判定停滞或成功。"
  - "2026-11-27：19:26:44–19:27:44 四次采样均显示 PID 5230 存活、根分区可用空间恒为 24G、镜像仍为 IMAGE_NOT_READY；结合 19:04 启动至今（约 23 分钟）判定本次拉取停滞，不能计为成功。"
  - "2026-11-27：停滞判定不删除已下载层、不删除镜像缓存、不创建容器或卷、不连接 MySQL；重试仍需用户明确批准。"
  - "2026-11-27：SSH 重连后检查发现 `docker pull` 进程 PID 5230 仍在运行；按锁定 digest 查询镜像仍返回 No such image；根分区从 25G avail 变为 24G avail，说明已有部分镜像层落盘。"
  - "2026-11-27：该状态是拉取进行中，不是成功也不是失败；在 PID 5230 结束前不得启动第二次 docker pull。"
  - "2026-11-27：Step 2.2a 第一次拉取过程中 SSH 客户端中断；重新登录后 `ps -ef` 无 docker pull 进程，按锁定 amd64 digest 执行 docker image inspect 返回 `No such image`，根分区仍为 59G/32G used/25G avail。"
  - "2026-11-27：该失败不证明镜像内容或加速器失效；只能判定本次拉取没有完成，且不能把部分下载当作镜像已就绪。"
  - "2026-11-27：用户回复“下一步”，Step 2.1 进入 confirmed_steps；本记录不把 Step 2.2 视为已执行。"
  - "2026-11-27：Step 2.1 用户手动预检显示 Docker Engine 25.0.5、linux/amd64 可用；服务器 hostname=lavm-h22qo14fh5。"
  - "2026-11-27：服务器已有 mcp-server-chart、minio、rag-pgvector、mysql、redis、portainer 等业务容器；其中管理 MySQL 为 8.0.32，映射 13306。没有发现 BIRD 候选容器。"
  - "2026-11-27：服务器根分区 59G，已用 32G，剩余 25G（57%）。这只表示当前容量可能足够，不能替代镜像解压、数据卷和导入后的容量验收。"
  - "2026-11-27：补充只读检查显示 22 个已有镜像、22 个容器（6 个运行中）、12 个卷和多个业务网络；没有 BIRD 镜像、容器、卷或专用网络；候选端口 13307/13308 当前未被监听。"
  - "2026-11-27：`docker system df` 的卷逻辑大小与根分区剩余空间口径不一致，容量不能只凭该项结论；必须拉取镜像前后分别记录实际磁盘与镜像大小。"
  - "2026-11-27：Registry 初次检查 `getent hosts registry-1.docker.io` 只显示 IPv6 地址；后续 `getent ahostsv4` 已解析 IPv4，因此 IPv6 不可达不是 DNS 记录缺失。"
  - "2026-11-27：Registry IPv4 解析到 199.96.58.85，但 `curl -4 -I --max-time 10 https://registry-1.docker.io/v2/` 连接超时；这是当前直连网络结果，尚未证明所有镜像加速器或代理都不可用。"
  - "2026-11-27：Hugging Face 当前 revision 的文件树只包含标注、baseline inference、Schema 和发布 manifest，没有 MySQL 数据库 dump；不能用这些文件替代 BIRD MySQL 数据安装。"
  - "2026-11-27：Docker daemon 的 RegistryConfig.Mirrors 为 docker.1ms.run、docker.1panel.live、docker.ketches.cn；未配置 HTTP/HTTPS/ALL_PROXY 环境变量；阿里云 Registry 返回 401，属于 Registry API 正常可达响应。"
  - "2026-11-27：上述三个镜像加速器均为第三方服务，不能把端点可达当作来源可信证明；本步没有执行 docker pull。"
  - "2026-11-27：镜像加速器 /v2/ 只读探测结果：docker.1ms.run=401/0.217s，docker.1panel.live=200/1.162s，docker.ketches.cn=502/1.693s；美国网络节点下前两个可达，ketches 暂不可用。"
  - "2026-11-27：在 manifest 校验前，加速器可达只证明传输端点可用；随后 docker.1panel.live 的 formula_1 manifest/digest 校验通过。"
  - "2026-11-27：SSH 登录提示自上次成功登录以来存在大量失败尝试；本轮未修改 SSH、防火墙或任何安全设置。"
  - "2026-11-27：Step 2.1 已完成候选端口、`docker images`、停止容器、卷、网络和 BIRD 命名冲突检查；docker.1panel.live 的 `formula_1` amd64 manifest digest 为 `sha256:64065f11...a3a8`，多架构 digest `sha256:4a94ece4...e6fe` 和 amd64 digest 均校验通过。"
  - "2026-11-27：`docker.1panel.live` 仅作为传输通道使用；镜像层尚未下载，seed.sql.gz hash、容器内数据库名和真实表/字段布局仍未核实。"
  - "2026-11-27：用户回复“下一步”，Step 1.2 的 BIRD 来源 manifest 进入 confirmed_steps；本次不重新执行或修改其来源值。"
  - "2026-11-27：Step 1.2 新增 eval/datasets/bird/manifest.json，记录 BIRD Mini-Dev MySQL 的 pinned revision、release branch commit、标注/Schema/发布 manifest 的大小与 SHA-256、MySQL 引擎候选、两个候选镜像 digest、EX 候选脚本 revision/hash、evidence-on 主口径、候选 db_id 和未确认项。"
  - "2026-11-27：manifest 经 PowerShell ConvertFrom-Json 解析通过；2 个文件条目、2 个候选镜像、candidate_db_ids=formula_1,student_club、gold_sql_visible=false、local_dataset_present=false、formal_acceptance=false 均通过静态校验。"
  - "2026-11-27：manifest 未包含 SQL 语句正文；文件 SHA-256=304BFD04B76577222CED4AC6201C1D0509E9972A9FFFF04FF60FB424678CE670；git diff --check 退出码 0。"
  - "2026-11-27：Step 1.2 未下载 BIRD 数据文件、未拉取 Docker 镜像层、未连接数据库、未执行 DDL/DML、未创建 subset-20.jsonl、未修改 Java 或评测脚本。"
  - "2026-11-27：Step 2 规划前的本机只读环境核对：未发现 docker 或 mysql 客户端；ssh/scp 可用，OpenSSH 9.5p1；C 盘剩余 53.90GB；未连接任何服务器。"
  - "2026-11-27：用户回复“下一步”，接受 Step 1.1 的候选来源、hash、MySQL 引擎、镜像 digest 和 EX 候选脚本作为后续基线。"
  - "官方 BIRD 站点确认 2026-10-28 发布 Mini-Dev 2026 更新，涉及 SQLite、MySQL 和 PostgreSQL；更新数据和 baseline 指向 Hugging Face。"
  - "官方 Hugging Face API 直连返回 HTTP 200：dataset id=birdsql/bird_mini_dev，revision sha=5b256b5a9c17478f06ed6912612e9a14d17065c8，lastModified=2026-10-27 18:19:04，private=false，gated=false，license=cc-by-sa-4.0。"
  - "HF refs 确认 main=5b256b5a9c17478f06ed6912612e9a14d17065c8，release/minidev1024-20261026=20d681f71f4293d720746d788783ba6e5c66a553，pre-minidev1024-20261026=38456f73809981345bc3dbc8758a81955de18a1c。"
  - "官方 GitHub 仓库 bird-bench/mini_dev 默认分支 main 的候选 HEAD 为 1c49a375e76c471e218564da3f4617513d33e371，提交时间 2026-10-29T06:57:55Z；仓库没有 GitHub release 或 tag。"
  - "MySQL 标注 data/mini_dev_mysql.jsonl 直连下载到内存后复算：大小 474,422 字节，SHA-256=4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6，与发布 manifest 一致；Git blob SHA-1=c7400db696a4b0530b4e0238e0ca47df2d9940ee。"
  - "MySQL 标注实际为 500 行，question_id 恰为 0-499，字段为 question_id/db_id/question/evidence/SQL/difficulty；365 行有非空 evidence。SQL 字段只作评测元数据，不进入模型输入。"
  - "MySQL 实际 db_id 题量：california_schools=49、card_games=69、codebase_community=31、debit_card_specializing=14、european_football_2=31、financial=46、formula_1=55、student_club=37、superhero=50、thrombosis_prediction=86、toxicology=32。"
  - "MySQL 实际难度分布为 challenging=460、moderate=32、simple=8；这与 README 的 30%/50%/20% 不一致，README 难度比例不能用于抽样定额，应以数据字段为准。"
  - "data/manifest.json 直连复算：大小 2,195 字节，SHA-256=66ddb0e39e4ee6a443abff8e8f915674ec1602a36e9f1c763f4750414bcf4611；声明 release=Mini-Dev 1024、revision=colleague_review_fixes_20261025、rows_per_dialect=500。"
  - "MySQL baseline Schema 文件 baseline_inference/schemas/mysql.json 直连下载到内存后复算：大小 76,862 字节，SHA-256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce，与官方 validate_baseline_inference.py 固定值一致；覆盖 11 个 db_id。"
  - "baseline_inference/README.md 明确只把每行的 prompt 发给模型；SQL 字段是评测元数据，不得作为模型输入。这与 gold 隔离要求一致。"
  - "Docker Hub 仓库 3036197201/bird-mini-dev-mysql 直连可读：last_updated=2026-10-25 21:36:41，共 13 个 tag，其中 11 个为按 db_id 发布的 2026 MySQL 镜像，另有 runtime 和旧 tag。"
  - "候选公式库镜像 harbor-minidev1024-r1-formula_1-2eac45f5eda9-1e876b3a：多架构 digest=sha256:4a94ece4453a89b7b53b407197571183d222d93b44433eb93dceeb79a5b5e6fe；amd64 digest=sha256:64065f11b9a422d868a71b816da8e594ca475f4dae3ad8b0ffcb33f1a324a3a8；amd64 大小 751,190,715 字节。"
  - "候选学生社团镜像 harbor-minidev1024-r1-student_club-e01d879b2beb-1e876b3a：多架构 digest=sha256:4cbd9142d1df0e43a770090fc416f973b62ee04f28699b66f234e7694974e08e；amd64 digest=sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd；amd64 大小 746,035,213 字节。"
  - "备选 california_schools 镜像 harbor-minidev1024-r1-california_schools-21791f6fdd99-1e876b3a：多架构 digest=sha256:e9c8bcca72d2a09bfbf49a6bf59d179e9bc0bf79d35fd89ed82b0619dd3e5308；amd64 digest=sha256:c1134e5729dae9ec4f6f539cd7f7fece7f1b6252cfd3d79896f840aa4376bb1b。"
  - "镜像配置元数据确认 MySQL 精确版本 MYSQL_VERSION=8.4.0-1.el9、MYSQL_MAJOR=8.4；镜像使用 bootstrap 入口，包含 seed.sql.gz 初始化资源，暴露 3306/33060，数据卷为 /var/lib/mysql。"
  - "当前未拉取镜像层，因此 seed.sql.gz 的文件级 SHA-256、容器内实际数据库名和表/字段布局仍未核实；不能仅凭镜像 tag 宣称运行布局已验收。"
  - "官方 EX 候选脚本文件固定于 GitHub HEAD 1c49a375e76c471e218564da3f4617513d33e371，最近修改提交 f9d2750c9b53639820c9d47f6d7a5e5025c780ab（2025-09-19）；SHA-256：evaluation_ex.py=DA1BBCD4530BE83692D7C650C814EA9704BB710D0C953EB75D02CCB38233CF89；evaluation_utils.py=F6943D249CAAC5AEAEF9BCE21D43DBF29DCEF85A0C965A76DF032A9542F308BF；run_evaluation.sh=22E9F3E0254CF92895C40B08E08F52C846BE76A8B22479F413F9FF3714C1EE87。"
  - "候选 EX 的 calculate_ex 使用 set(predicted_res)==set(ground_truth_res)：忽略行顺序和重复行，但同一行内的列顺序仍影响判断；默认每题超时 30 秒，执行异常或超时记 0 分，分母为全部查询。"
  - "候选 EX 脚本含硬编码数据库连接参数，MySQL 固定连接单库 BIRD；这些连接值不得复制到交接、日志或代码中。脚本用 zip 配对预测和 gold，未显式检查条数，S3 不能原样当作生产验证器。"
  - "官方旧完整包 https://bird-bench.oss-cn-beijing.aliyuncs.com/minidev.zip 为 2024-06-20 的历史候选，Content-Length=800943648、MD5=7beb6dab11e65f0fde563e644a1ea319，不替代 2026 当前数据。"
  - "GitHub 仓库锁定提交下没有 LICENSE、LICENSE.md 或 COPYING 文件；许可证证据来自 HF 数据卡 cc-by-sa-4.0，正式再分发仍需人工确认条款。"
  - "本轮没有落盘 BIRD 数据文件、没有拉取任何 Docker 镜像层、没有连接数据库、没有执行 DDL/DML、没有修改 Java/脚本，也没有创建 eval/datasets/bird 或正式 20 题子集。"
  - "2026-11-27：用户明确批准执行 Step 2.2d；本轮只处理持久隔离目标，没有进入 Step 2.2e，没有修改 Java/application.yml，也没有连接或改动管理 MySQL 13306。"
  - "2026-11-27：创建专用 bridge 网络 bird_eval_net（ID e3a2dddb5ed88574c884ce6aec61e28fbe830f55ecc6caece3fb2a41875859f1）；检查时网络内只有 bird_formula1_eval_v2，管理容器未接入。"
  - "2026-11-27：创建命名卷 bird_minidev_formula1_data_v2（local driver，挂载点 /var/lib/docker/volumes/bird_minidev_formula1_data_v2/_data）；创建容器 bird_formula1_eval_v2（ID 2da3614efc6869abe59b332d1bb1fbf38a298ac5b91845d06c57dc75cbda58e3），仅发布 127.0.0.1:13307->3306/tcp。"
  - "2026-11-27：容器使用镜像 ID sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf，RepoDigest 锁定为 sha256:64065f11b9a422d868a71b816da8e594ca475f4dae3ad8b0ffcb33f1a324a3a8；运行时 MySQL 版本 8.4.0。"
  - "2026-11-27：标准 entrypoint 首次自动初始化在 CREATE DATABASE 处失败，日志为 ERROR 2047 (HY000): Wrong or unknown protocol；失败容器 bird_formula1_eval 退出码 1。不能把首次自动初始化记为成功。"
  - "2026-11-27：初始化脚本已改为 mysql --no-defaults --host=localhost --socket=/var/run/mysqld/mysqld.sock，并增加从 /run/secrets/root_password 读取 root 密码的兜底；随后在同一已初始化的持久 datadir 上手动补执行成功，导入与只读账号创建完成。未对全新空卷再次验证自动初始化。"
  - "2026-11-27：持久目标实测 database=formula_1、MySQL 8.4.0、13 张表、94 列、19 个外键约束；13 张表的行数和 CHECKSUM TABLE 值已记录。"
  - "2026-11-27：bird_ro@% 的 SHOW GRANTS 只有 USAGE ON *.* 和 SELECT ON formula_1.*；CREATE TABLE 探针被拒（错误码 1142），查询 mysql.user 被拒（错误码 1142）；SHOW DATABASES 无 dodo_agentx、无 student_club，业务表不存在。"
  - "2026-11-27：完成容器停止/启动持久性验证；重启前后 step-2.2d-before.json 与 step-2.2d-after.json 均为 2,452 字节且 SHA-256 同为 2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903；表/列/外键、全部行数、全部 checksum、授权和隔离检查一致，输出 PERSISTENCE_COMPARE_OK。"
  - "2026-11-27：重启后日志显示只启动现有 datadir，没有再次导入 seed；容器当前状态 running、RestartCount=0，重启策略已由 no 更新为 unless-stopped，并已通过 docker inspect 复核生效。"
  - "2026-11-27：2.2d 证据保存在 /opt/dii-eval/evidence/：before/after JSON、final inspect/ps/ports/logs、v2 完整日志、失败容器日志与 inspect、失败卷 inspect、summary.txt；summary SHA-256=d27e6218be3e962a3292354ebab259da921e4d7713208561214d8c34f4312e2a，final inspect SHA-256=1d5d2cce4479918b53181c8bd31a2023f75f30b47257871c73c1761710d96145。"
  - "2026-11-27：本步新增 eval/config/bird-mysql.cnf、eval/scripts/bird-mysql-initdb.sh、eval/scripts/bird-target-smoke.py；本地与服务器 SHA-256 一致，分别为 45D004F6199265BF97FFD04BB9834A6933CA73050EED1E8229814219666A904D、9720BE1854CCC4656988C039994298E1F1EA6B98F97F3388DA7ED523172BB495、4038E383D6D71D941D4D34ABD044D2CB417AA14BE544BD5F29C5757C6A18F379。"
  - "2026-11-27：本步没有测试服务器整机重启；只验证了容器停止/启动。也没有建立 Java 的独立 EvaluationTarget、目标注册表、连接池或 JDBC 探针，这些属于尚未开始的 Step 2.2e。"
  - "2026-11-27：用户明确验收 Step 2.2d 通过；该验收只覆盖持久隔离目标、容器重启持久性、只读授权和隔离边界，不覆盖服务器整机重启，也不覆盖 Java 接入。"
  - "2026-11-27：按用户批准执行精准清理，未使用批量删除或 prune。清理前证据：容器 bird_formula1_eval（exited，exit=1，restart=no）、卷 bird_minidev_formula1_data（204M）；清理命令仅为 docker rm bird_formula1_eval 和 docker volume rm bird_minidev_formula1_data。"
  - "2026-11-27：清理后 docker inspect bird_formula1_eval 返回 No such object，docker volume inspect bird_minidev_formula1_data 返回 no such volume；bird_formula1_eval_v2 仍为 running、restart=unless-stopped、仅 127.0.0.1:13307；清理后 smoke 退出码 0，failures=[]，post-cleanup JSON 与 before/after JSON 的 SHA-256 同为 2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903。"
  - "2026-11-27：已生成手动初始化恢复记录 /opt/dii-eval/evidence/step-2.2d-manual-init-runbook.txt（SHA-256=0027c7b8a4be57c1b7ec2fb880db2cf85f12bd6c272173c4ae19b102d5e85696）；交接记录下方 step_2_2d_init_recovery 固化实际命令。该记录明确：自动初始化失败时可在同一已初始化 datadir 上手补执行，但不得对已验收的 v2 再次执行。"
  - "2026-11-27：用户回复「下一步」，批准执行 Step 2.2e。新增 EvaluationTarget、EvaluationTargetRegistry、EvaluationDataSourceFactory 和 EvaluationTargetJdbcSmokeTest；未修改主 DataSource、DodoAgent、ReadOnlyQueryRunner、SchemaProvider 或 application.yml。"
  - "2026-11-27：原计划包名 eval.target 被仓库 .gitignore 的 target/ 规则误忽略；已改为 eval.targets，并按明确路径删除旧空目录 src/main/java/.../eval/target 与 src/test/java/.../eval/target，未使用批量删除。surefire-reports 中 22:01 的旧包报告仅作历史残留，不计入最终计数。"
  - "2026-11-27：初始 mvn 使用默认 JDK 17，报「不支持发行版本 21」；改用已核实的 JDK 21.0.7 后 mvn -DskipTests test-compile 通过。该失败是环境 JDK，不是新增代码缺陷。"
  - "2026-11-27：首次聚焦测试为 3 run / 1 failure / 0 errors / 0 skipped。失败原因是测试预期 MySQL 错误码 1142，但 Hikari/Connector-J 先在客户端以 SQLState S1009、错误码 0 拒绝 CREATE TABLE；没有创建表。测试已改为同时验证客户端只读拒绝和服务端账号 1142 拒绝，生产代码未改。"
  - "2026-11-27：修正后聚焦测试通过：Tests run: 3, Failures: 0, Errors: 0, Skipped: 0，耗时 8.083s；覆盖只读连接、13 表/94 列/19 外键、授权、客户端写拒绝、服务端 1142 写拒绝、跨库 1142 拒绝和未知目标拒绝。"
  - "2026-11-27：全量 mvn test 通过：Tests run: 80, Failures: 0, Errors: 0, Skipped: 4；4 个跳过项是既有 TraceMigrationIntegrationTest(2) 和 TraceWriteHealthProbeIntegrationTest(2) 因环境变量未配置跳过，不是本步失败。"
  - "2026-11-27：测试通过 SSH 本机隧道 127.0.0.1:13307 -> 服务器 127.0.0.1:13307 连接；本地 13307 仅监听 loopback，未使用 <服务器公网IP>:13307，也未修改 Docker 端口绑定。只读密码从仓库外临时文件读取，测试后已删除该文件，隧道已停止。"
  - "2026-11-27：测试后再次执行服务器 smoke：SMOKE_EXIT=0、failures=[]、SHA-256=2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903；目标仍为 13 表，未留下 __java_eval_write_probe。脱敏报告为 eval/reports/S2_STEP_2_2E.md。"
  - "2026-11-27：未配置 BIRD_EVAL_* 时，EvaluationTargetJdbcSmokeTest 为 3 run / 0 failures / 0 errors / 2 skipped；跳过的是两个真实联库测试，不能把跳过计为通过。"
  - "2026-11-27：改包后的最新全量报告时间为 22:04；排除 22:01 的旧包历史报告后，最终计数为 80 run / 0 failures / 0 errors / 4 skipped，其中 eval.targets 的 3 个测试全部执行、0 skipped。"
  - "2026-11-27：最终服务器 smoke 证据落盘为 /opt/dii-eval/evidence/step-2.2e-final-smoke.json；退出码 0、大小 2,452 字节、SHA-256=2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903、failures=[]。"
  - "2026-11-27：最终 smoke 后容器 bird_formula1_eval_v2 仍 running、restart=unless-stopped、仅 127.0.0.1:13307->3306/tcp；随后停止 SSH 隧道，实测本地 13307 不再监听，并按明确路径删除仓库外密码文件，实测该文件不存在。"
  - "2026-11-27：Step 2.2e 当时仍为 RUNTIME_VERIFIED_PENDING_HUMAN；后续用户再次回复「下一步」，本记录已改为 ACCEPTED，确认步骤列表加入 Step 2.2e。"
  - "2026-11-27：用户回复「下一步」，批准执行 Step 3.1；仅修改 eval.targets 下的模型、注册表和测试，未连接数据库、未建隧道、未修改主 DataSource/DodoAgent/SchemaProvider/application.yml。"
  - "2026-11-27：新增 EvaluationSchemaRef（catalogId/schemaName/dataRevision/engineVersion/tableMappings/cacheKey）；EvaluationTarget 增加 connectionProfileId 与 schema 引用，并增加 loopback host 和 schema/database 一致性校验。"
  - "2026-11-27：EvaluationTargetRegistry 增加 target_id/db_id 双索引、只读账号校验、管理库 13306/dodo_agentx 拒绝、公网 host 拒绝、重复 targetId/dbId/schemaKey 拒绝，以及同端点不同 database 支持；formula_1 使用 13 张表 identity 映射。"
  - "2026-11-27：Step 3.1 编译通过（JDK 21.0.7 / Maven 3.8.8）；EvaluationTargetRegistryTest 为 10 run / 0 failures / 0 errors / 0 skipped。"
  - "2026-11-27：未配置 BIRD_EVAL_* 时 EvaluationTargetJdbcSmokeTest 为 3 run / 0 failures / 0 errors / 2 skipped；两个联库测试未连接数据库，不能把跳过计为通过。"
  - "2026-11-27：Step 3.1 全量 mvn test 为 90 run / 0 failures / 0 errors / 6 skipped；6 个跳过项为 2 个 JDBC 联库测试 + 4 个既有 trace 环境门控测试，不是失败。"
  - "2026-11-27：Step 3.1 当时仅完成注册表与纯单测；后续用户回复「下一步」，已改为 ACCEPTED，确认步骤列表加入 Step 3.1。"
  - "2026-11-27：用户明确批准 Step 3.2；仅建立 127.0.0.1:13307 的 SSH 本机转发，确认本机 13307 空闲、服务器容器 running 且仅监听 127.0.0.1:13307、容器内 /run/secrets/bird_ro_password 可读。未修改 Docker 端口、容器、镜像或数据卷。"
  - "2026-11-27：服务器只读密码临时落到 /tmp/bird_ro_password.step3.2（权限 600），再用 scp 复制到仓库外 $env:USERPROFILE\\.dodo-eval\\bird_ro_password；仅校验长度为 48 字符，未打印密码内容。"
  - "2026-11-27：真实 JDBC 聚焦测试通过：EvaluationTargetJdbcSmokeTest 为 3 run / 0 failures / 0 errors / 0 skipped，耗时约 4.3-6.5s；验证 requireByDbId/requireByTargetId、13 表映射、94 列、19 外键、只读授权、客户端 S1009 写拒绝、服务端 1142 写拒绝、mysql.user 跨库拒绝和 SHOW DATABASES 隔离。"
  - "2026-11-27：配置 BIRD_EVAL_* 后全量 mvn test 通过：90 run / 0 failures / 0 errors / 4 skipped；4 个跳过项仅为既有 TraceMigrationIntegrationTest(2) 和 TraceWriteHealthProbeIntegrationTest(2) 的环境门控，不是本步失败。"
  - "2026-11-27：服务器最终 smoke 退出码 0，failures=[]；证据 /opt/dii-eval/evidence/step-3.2-final-smoke.json 为 2,452 字节，SHA-256=2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903；容器仍 running，仅 127.0.0.1:13307->3306/tcp。"
  - "2026-11-27：清理完成：SSH 隧道已停止，实测本机 13307 不再监听；本机密码文件已按明确路径删除且不存在；服务器 /tmp/bird_ro_password.step3.2 已按明确路径删除且不存在；测试日志中未发现密码字符串。"
  - "2026-11-27：Step 3.2 执行完成后用户再次回复「下一步」，本记录已将状态改为 ACCEPTED_2026-11-27，确认步骤列表加入 Step 3.2。"
  - "2026-11-27：用户明确批准 Step 4.1，要求不改动业务入口、增加显式 DataSource 重载、只做无数据库单元测试；本轮仅修改评测上下文/解析器和三个服务重载，未修改 AgentController、DodoAgent、application.yml 或主 DataSource。"
  - "2026-11-27：Step 4.1 新增 EvaluationExecutionContext（不可变 target）和 EvaluationTargetResolver（按 trusted targetId 解析，未知/空白 ID 拒绝）。上下文不持有 DataSource 或密码。"
  - "2026-11-27：ExplainPrecheckService 和 ReadOnlyQueryRunner 保留原业务方法，新增显式 DataSource 重载；业务方法继续使用原主 DataSource。MschemaIntrospector 新增显式 DataSource/JdbcTemplate 自省路径，异步样例采集捕获传入的目标模板。"
  - "2026-11-27：Step 4.1 聚焦测试通过：EvaluationExecutionContextTest 3、ExplainPrecheckServiceDataSourceTest 3、ReadOnlyQueryRunnerDataSourceTest 3、MschemaIntrospectorDataSourceTest 2，合计 11 run / 0 failures / 0 errors / 0 skipped。"
  - "2026-11-27：Step 4.1 全量 mvn test 通过：101 run / 0 failures / 0 errors / 6 skipped；6 个 skipped 为 2 个 JDBC 联库测试和 4 个既有 trace 环境门控测试，未将跳过计为通过。"
  - "2026-11-27：Step 4.1 未建立 SSH 隧道、未读取 BIRD 密码、未连接 formula_1 或管理库、未调用 LLM、未执行 SQL；git diff --check 通过。"
  - "2026-11-27：用户明确批准仅执行 Step 4.2a，并要求保持不连库、不改主业务入口；本步仅新增评测专用目标池、查询编排、Schema 自省和纯单测，未修改 AgentController、DodoAgent、application.yml 或普通业务入口。"
  - "2026-11-27：Step 4.2a 新增 EvaluationDataSourceManager，按 target_id 懒加载并复用独立只读池；不同目标隔离，伪造/未知目标在连接前拒绝，支持单目标关闭和统一关闭。"
  - "2026-11-27：Step 4.2a 新增 EvaluationQueryService/EvaluationQueryOutcome，执行 Guard → 目标 EXPLAIN → 目标 JDBC；Guard 或 EXPLAIN 拒绝时不执行后续 JDBC，不执行业务 DataScopeRewriter。"
  - "2026-11-27：Step 4.2a 新增 EvaluationSchemaService，强制数据库名和目标物理表集合完全匹配；MschemaIntrospector 增加 metadata-only 开关，原业务默认样例采集行为不变。"
  - "2026-11-27：Step 4.2a 聚焦测试通过：EvaluationDataSourceManagerTest 7、EvaluationQueryServiceTest 4、EvaluationSchemaServiceTest 4、MschemaIntrospectorDataSourceTest 3，合计 18 run / 0 failures / 0 errors / 0 skipped。"
  - "2026-11-27：Step 4.2a 全量 mvn test 通过：117 run / 0 failures / 0 errors / 6 skipped；6 个 skipped 为 2 个 JDBC 联库测试和 4 个既有 trace 环境门控测试，未将跳过计为通过。"
  - "2026-11-27：Step 4.2a 未建立 SSH 隧道、未读取 BIRD 密码、未连接 formula_1 或管理库、未调用 LLM、未执行 SQL；git diff --check 通过。当前 Guard 仍使用业务 LIMIT 配置，不将本次结果当作 BIRD 官方语义或正式分数。"
  - "2026-11-27：用户明确回复「验收通过 Step 4.2a」，本记录将 Step 4.2a 状态改为 ACCEPTED_2026-11-27 并加入 confirmed_steps；验收只覆盖无数据库流水线组装、目标池隔离和 Schema 约束，不覆盖 formula_1 真实连接。"
source_candidate:
  canonical_dataset_id: birdsql/bird_mini_dev
  canonical_dataset_url: https://huggingface.co/datasets/birdsql/bird_mini_dev
  candidate_revision: 5b256b5a9c17478f06ed6912612e9a14d17065c8
  candidate_release_branch: release/minidev1024-20261026
  candidate_release_commit: 20d681f71f4293d720746d788783ba6e5c66a553
  official_code_repository: https://github.com/bird-bench/mini_dev
  official_code_commit: 1c49a375e76c471e218564da3f4617513d33e371
  mysql_image_repository: https://hub.docker.com/r/3036197201/bird-mini-dev-mysql
  mysql_engine: "8.4.0-1.el9"
  lock_status: VERIFIED_CANDIDATE_PENDING_HUMAN
step_1_2_artifacts:
  manifest_path: "eval/datasets/bird/manifest.json"
  manifest_sha256: "F660DBFFFE2C1A3FB8DCA77C3B049040785A7C7E6407C1698228480A8AC09485"
  validation_status: "STATIC_PASS_ACCEPTED"
candidate_subset_policy:
  required_db_ids: 2
  required_questions: 20
  per_db_questions: 10
  candidate_db_ids:
    - formula_1
    - student_club
  alternate_db_id: california_schools
  actual_candidate_distribution: "formula_1: 54 challenging + 1 moderate; student_club: 33 challenging + 3 moderate + 1 simple"
  difficulty_policy: "按实际数据保留难度构成，不强行套用 README 的 30/50/20；目标仍为两库各 10 题"
  evidence_policy_candidate: "主结果使用官方 question+evidence；无 evidence 消融另列为非官方口径，二者均禁止读取 gold SQL"
  selection_policy: "按 question_id 确定性筛选，覆盖有/无 evidence，排除已知歧义或 gold 争议项并留痕；Step 8 才正式锁定"
  status: "候选方法与两个候选 db_id 已具备镜像/Digest 并写入 manifest；尚未选择任何题目"
step_2_2d_target:
  status: "ACCEPTED_2026-11-27"
  target_id: "bird-mini-dev/formula_1"
  container: "bird_formula1_eval_v2"
  container_id: "2da3614efc6869abe59b332d1bb1fbf38a298ac5b91845d06c57dc75cbda58e3"
  image_id: "sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf"
  repo_digest: "sha256:64065f11b9a422d868a71b816da8e594ca475f4dae3ad8b0ffcb33f1a324a3a8"
  mysql_version: "8.4.0"
  database: "formula_1"
  network: "bird_eval_net"
  volume: "bird_minidev_formula1_data_v2"
  port: "127.0.0.1:13307->3306/tcp"
  restart_policy: "unless-stopped"
  schema: "13 tables / 94 columns / 19 foreign keys"
  read_only_user: "bird_ro"
  cleanup:
    removed_container: "bird_formula1_eval"
    removed_volume: "bird_minidev_formula1_data"
    commands:
      - "docker rm bird_formula1_eval"
      - "docker volume rm bird_minidev_formula1_data"
    verification: "清理后两个名称均返回 No such object/no such volume；bird_formula1_eval_v2 仍 running；清理后 smoke exit=0、failures=[]"
    evidence:
      - "/opt/dii-eval/evidence/step-2.2d-cleanup-before.txt SHA-256=8ef12937027c9a6a65f8d94f8df63c17c58046be41bca0269b3f2ba8ea0fa045"
      - "/opt/dii-eval/evidence/step-2.2d-cleanup-after.txt SHA-256=6bc1e3526c96faf67305ff2a01469898772c26d9af975ee99822d23da12ea10e"
      - "/opt/dii-eval/evidence/step-2.2d-post-cleanup.json SHA-256=2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903"
step_2_2d_init_recovery:
  label: "官方 entrypoint 自动初始化失败缺陷的手动恢复步骤（已实测，按用户要求特别标注）"
  scope_note: "实测只证明本镜像/本环境的首次自动初始化失败；根因证据指向 initdb 内 mysql CLI 的默认连接/协议与 entrypoint 启动方式不兼容，不能扩大归因为所有环境必然复现。"
  symptom: "首次自动初始化在 CREATE DATABASE 处失败：ERROR 2047 (HY000): Wrong or unknown protocol；失败容器 bird_formula1_eval 退出码 1。"
  root_cause_evidence: "修正前 initdb 使用 mysql CLI 默认连接参数；改为 mysql --no-defaults --host=localhost --socket=/var/run/mysqld/mysqld.sock 后，在同一已初始化 datadir 上手动执行成功。未对全新空卷再次验证自动初始化。"
  exact_observed_commands:
    - "docker start bird_formula1_eval_v2"
    - "sleep 8"
    - "docker ps -a --filter name=bird_formula1_eval_v2 --format 'STATUS={{.Status}} PORTS={{.Ports}}'"
    - "docker logs --tail 60 bird_formula1_eval_v2 2>&1 | tail -50"
    - "docker exec bird_formula1_eval_v2 /docker-entrypoint-initdb.d/10-formula1.sh"
    - "echo INIT_EXIT=$?"
    - "docker exec bird_formula1_eval_v2 /opt/dii-venv/bin/python /opt/dii-eval/bird-target-smoke.py > /opt/dii-eval/evidence/step-2.2d-before.json"
    - "echo SMOKE_EXIT=$?"
  safer_readiness_check: "重建时建议先用 docker exec 容器内 Python socket 连接 127.0.0.1:3306 轮询就绪，再执行 docker exec .../10-formula1.sh；不要只依赖固定 sleep 8。"
  expected_evidence:
    - "INIT_EXIT=0"
    - "[bird-init] seed hash OK: 2eac45f5eda92f867e544053d04e0d476a633e5635b3501ea3fd95f85ec31022"
    - "[bird-init] creating database formula_1"
    - "[bird-init] analyzed 13 tables"
    - "[bird-init] init complete"
    - "SMOKE_EXIT=0；JSON failures=[]；所有 checks=true"
  runbook_path: "/opt/dii-eval/evidence/step-2.2d-manual-init-runbook.txt"
  runbook_sha256: "0027c7b8a4be57c1b7ec2fb880db2cf85f12bd6c272173c4ae19b102d5e85696"
  warnings:
    - "只在全新或尚未验收的数据卷上使用；dump 含 DROP TABLE，重复执行会重建表并覆盖数据。"
    - "绝不对已验收的 bird_formula1_eval_v2 再次执行该手动初始化命令。"
    - "自动初始化若成功，无需执行本恢复步骤；只有确认 CREATE DATABASE 阶段失败才进入本流程。"
step_2_2e_plan:
  status: "ACCEPTED_2026-11-27"
  goal: "用独立、只读、非 Spring 主数据源的 Java 测试证明可以连接 bird-mini-dev/formula_1，并验证 Schema、权限和隔离边界。"
  non_goals:
    - "不实现 BirdSchemaProvider，不修改 SchemaProvider/SchemaCatalogService/MschemaProvider/MschemaCacheService。"
    - "不修改 DodoAgent、ReadOnlyQueryRunner、ExplainPrecheckService、application.yml 或主 DataSource。"
    - "不接入 LLM、不选题、不拉取 student_club、不执行正式 20 题评测。"
  files_to_add:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTarget.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceFactory.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetJdbcSmokeTest.java"
    - "eval/reports/S2_STEP_2_2E.md"
  local_connection:
    transport: "SSH 本机端口转发 127.0.0.1:13307 -> 服务器 127.0.0.1:13307；不修改 Docker 端口绑定，不公开 13307"
    env_vars:
      - "BIRD_EVAL_TARGET_ID=bird-mini-dev/formula_1"
      - "BIRD_EVAL_JDBC_URL=jdbc:mysql://127.0.0.1:13307/formula_1?..."
      - "BIRD_EVAL_DB_USER=bird_ro"
      - "BIRD_EVAL_DB_PASSWORD_FILE=<仓库外的本地临时密码文件>"
  contract_validation:
    - "Registry 仅允许 target_id=bird-mini-dev/formula_1，且 JDBC host=127.0.0.1、port=13307、database=formula_1、user=bird_ro。"
    - "Registry 拒绝未知 target_id、13306、dodo_agentx 及其他数据库；拒绝发生在建立连接前。"
    - "Hikari 连接池 maximumPoolSize=2、minimumIdle=0、readOnly=true、connectionTimeout=5s；不注册为 Spring Bean。"
  jdbc_assertions:
    - "Connection.isReadOnly()=true；DATABASE()=formula_1；VERSION()=8.4.0；CURRENT_USER() 以 bird_ro@ 开头。"
    - "13 张表、94 列、19 个外键；表名集合与 formula_1 已知集合完全一致。"
    - "SHOW GRANTS 只有 USAGE ON *.* 和 SELECT ON formula_1.*。"
    - "CREATE TABLE 先被客户端只读保护拒绝（SQLState S1009、错误码 0），绕过只读标志后由 MySQL 账号拒绝（1142）；mysql.user 跨库查询被拒绝（1142）；SHOW DATABASES 无 dodo_agentx、无 student_club。"
  verification:
    focused_command: "mvn -Dtest=EvaluationTargetJdbcSmokeTest test"
    expected: "3 tests run, 0 failures, 0 errors, 0 skipped（密码只从环境/仓库外文件读取，不打印）。"
    evidence: "将脱敏后的命令、测试计数和关键断言写入 eval/reports/S2_STEP_2_2E.md，并更新本交接记录。"
  approval_required: true
  result:
    execute_status: "ACCEPTED_2026-11-27"
    accepted_by_user: "2026-11-27，用户回复「下一步」；本轮据此进入 Step 3 方案展示"
    compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
    focused_tests: "3 run / 0 failures / 0 errors / 0 skipped"
    full_tests: "80 run / 0 failures / 0 errors / 4 skipped（既有环境变量门控测试）"
    server_smoke_exit: 0
    server_smoke_sha256: "2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903"
    final_smoke_evidence: "/opt/dii-eval/evidence/step-2.2e-final-smoke.json（2,452 字节；SHA-256 同上；2026-11-27 22:05）"
    container_after_smoke: "bird_formula1_eval_v2 running；restart=unless-stopped；仅 127.0.0.1:13307->3306/tcp"
    report: "eval/reports/S2_STEP_2_2E.md"
    temporary_resources: "SSH 隧道已停止，实测本地 13307 不再监听；仓库外本地密码文件已按明确路径删除，实测不存在；13307 未公开"
step_3_plan:
  status: "STEP_3_1_AND_3_2_ACCEPTED_2026-11-27"
  goal: "建立可信的 target_id/db_id → 连接配置、catalog/schema 标识和表映射注册表；先以 formula_1 为唯一真实目标，证明查找、隔离和拒绝规则，不接入主查询链路。"
  scope_decision:
    - "只做注册表模型、双向查找和表映射；本步不实现 BirdSchemaProvider，不修改 DodoAgent、SchemaProvider、ReadOnlyQueryRunner、ExplainPrecheckService 或 application.yml。"
    - "不新增外部 target 配置文件；沿用代码内不可变定义 + BIRD_EVAL_* 连接凭据，避免在第 7 步 benchmark-bird 配置定型前引入第二套配置源。"
  model_changes:
    - "新增 EvaluationSchemaRef：catalogId、schemaName、dataRevision、engineVersion、tableMappings；cacheKey 由这些字段确定性生成。"
    - "EvaluationTarget 增加 connectionProfileId 和 schema 引用；保留现有 JDBC URL、dbId、host、port 一致性校验。"
    - "tableMappings 使用 physical→canonical 显式映射；formula_1 采用 13 张表 identity 映射，不隐式复用 dodo_agentx 业务 Schema。"
  registry_changes:
    - "按 target_id 和 db_id 建立双索引，提供 requireByTargetId/requireByDbId；未知 ID 在建立连接前拒绝。"
    - "拒绝重复 target_id、重复 db_id、重复 schema cacheKey，避免不同 db_id 串用 Schema 或缓存。"
    - "允许同一 host/port 下不同 database 的逻辑目标，证明不是每个 db_id 必须新建数据源；连接仍按目标独立只读创建。"
    - "继续拒绝 13306、dodo_agentx、公网 host、以及 dbId 与 JDBC path 不一致的定义。"
  files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationSchemaRef.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistryTest.java"
    modify:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTarget.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetJdbcSmokeTest.java"
    docs_after_execution:
      - "eval/reports/S2_STEP_3.md"
      - "docs/evaluation/S2_HANDOFF.md"
  substeps:
    - "Step 3.1：模型、注册表、纯单测；不连数据库，不改主链路。完成即停止等待复核。"
    - "Step 3.2：单独批准后，适配 JDBC smoke 测试，通过 SSH 本机隧道验证 formula_1 的真实表映射；完成即停止等待复核。"
  verification:
    unit_command: "mvn -Dtest=EvaluationTargetRegistryTest test"
    unit_expected: "覆盖双向查找、未知目标、重复 target_id/db_id/schemaKey、同端点不同 database、跨库 URL、13306、公网 host 和表映射唯一性；0 failures。"
    jdbc_command: "mvn -Dtest=EvaluationTargetJdbcSmokeTest test"
    jdbc_expected: "3 run / 0 failures / 0 errors / 0 skipped；registry.requireByDbId('formula_1') 与 requireByTargetId(...) 返回同一目标，实际 13 表与 tableMappings 完全一致。"
    full_command: "mvn test"
    full_expected: "在 Step 2.2e 的 80 个测试基础上增加 10 个纯单测；未配置环境时 90 run / 0 failures / 0 errors / 6 skipped，其中 2 个 JDBC 联库和 4 个 trace 环境门控跳过。"
    real_db_boundary: "Step 3.2 需要重新建立 127.0.0.1:13307 SSH 隧道并临时提供仓库外密码文件；执行前另行展示命令并等待批准，完成后停止隧道并删除临时密码文件。"
  non_goals:
    - "不实现 BIRD SchemaProvider，不修改 SchemaCatalogService/MschemaCacheService，不接入 DodoAgent。"
    - "不拉取 student_club，不选择 20 题，不调用 LLM，不执行正式评测。"
  approval_required: true
step_3_1_result:
  status: "ACCEPTED_2026-11-27"
  accepted_by_user: "2026-11-27，用户再次回复「下一步」"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  focused_tests: "EvaluationTargetRegistryTest: 10 run / 0 failures / 0 errors / 0 skipped"
  jdbc_without_env: "EvaluationTargetJdbcSmokeTest: 3 run / 0 failures / 0 errors / 2 skipped；未连接数据库"
  full_tests: "mvn test: 90 run / 0 failures / 0 errors / 6 skipped（2 个 JDBC 联库 + 4 个既有 trace 环境门控）"
  new_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationSchemaRef.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistryTest.java"
  modified_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTarget.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetJdbcSmokeTest.java"
  report: "eval/reports/S2_STEP_3.md"
  not_done:
    - "Step 3.2 已在后续执行并通过真实 JDBC/服务器 smoke，已获用户验收。"
    - "未实现 BirdSchemaProvider，未接入 DodoAgent/SchemaProvider/ReadOnlyQueryRunner。"
step_3_2_plan:
  status: "ACCEPTED_2026-11-27"
  goal: "用现有 EvaluationTargetJdbcSmokeTest 通过 SSH 本机转发连接 formula_1，验证 db_id 查找、13 表映射、只读授权和管理库隔离。"
  code_changes_expected: "无生产代码修改；只运行现有测试。若测试失败，先报告并停止，不擅自修改代码或数据库。"
  preconditions:
    - "服务器容器 bird_formula1_eval_v2 仍为 running，服务器仅监听 127.0.0.1:13307。"
    - "本机 13307 当前未被其他进程监听；若被占用则停止并报告，不终止未知进程。"
    - "SSH 登录使用现有凭据；密码只在交互提示中输入，不写入仓库、脚本或日志。"
  transport:
    - "启动 SSH 本机转发：127.0.0.1:13307 -> 服务器 127.0.0.1:13307；不修改 Docker 端口绑定，不公开 13307。"
    - "验证容器状态、服务器端口和本机隧道均正常后才运行测试。"
  password_handling:
    - "服务器端从容器 /run/secrets/bird_ro_password 读取到 /tmp/bird_ro_password.step3.2，权限设为 600。"
    - "通过 scp 复制到仓库外路径 $env:USERPROFILE\\.dodo-eval\\bird_ro_password；不 cat、不 echo 密码。"
    - "只检查密码文件长度在 32-128 字符范围内；不打印内容。"
  env_vars:
    - "BIRD_EVAL_TARGET_ID=bird-mini-dev/formula_1"
    - "BIRD_EVAL_JDBC_URL=jdbc:mysql://127.0.0.1:13307/formula_1?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    - "BIRD_EVAL_DB_USER=bird_ro"
    - "BIRD_EVAL_DB_PASSWORD_FILE=$env:USERPROFILE\\.dodo-eval\\bird_ro_password"
  verification:
    focused_command: "mvn -Dtest=EvaluationTargetJdbcSmokeTest test"
    focused_expected: "3 run / 0 failures / 0 errors / 0 skipped；requireByDbId 与 requireByTargetId 返回同一目标，实际 13 表与 tableMappings 完全一致。"
    full_command: "mvn test"
    full_expected: "90 run / 0 failures / 0 errors / 4 skipped（仅既有 trace 环境门控测试）。"
    server_smoke: "docker exec bird_formula1_eval_v2 /opt/dii-venv/bin/python /opt/dii-eval/bird-target-smoke.py > /opt/dii-eval/evidence/step-3.2-final-smoke.json；预期 exit=0、failures=[]、hash 与 2476fab5... 一致。"
  assertions:
    - "DATABASE()=formula_1、VERSION()=8.4.0、CURRENT_USER() 以 bird_ro@ 开头。"
    - "13 表/94 列/19 外键；实际表名集合与 EvaluationSchemaRef.tableMappings 完全一致。"
    - "SHOW GRANTS 仅 USAGE ON *.* 和 SELECT ON formula_1.*；客户端写拒绝 S1009、服务端写拒绝 1142、mysql.user 跨库拒绝 1142。"
    - "SHOW DATABASES 无 dodo_agentx、无 student_club；不创建持久表，不导入数据，不执行初始化脚本。"
  evidence:
    - "测试日志保存到 target/step-3.2-jdbc.log（target/ 已在 .gitignore）。"
    - "服务器 smoke 证据保存到 /opt/dii-eval/evidence/step-3.2-final-smoke.json，并记录大小和 SHA-256。"
  cleanup:
    - "停止 SSH 隧道，实测本机 13307 不再监听。"
    - "按明确路径删除本机密码文件 $env:USERPROFILE\\.dodo-eval\\bird_ro_password 和服务器 /tmp/bird_ro_password.step3.2，并确认不存在。"
    - "不删除容器、镜像或数据卷；不执行 docker prune、不重跑初始化脚本。"
  approval_required: true
step_3_2_result:
  status: "ACCEPTED_2026-11-27"
  accepted_by_user: "2026-11-27，用户回复「下一步」"
  focused_tests: "EvaluationTargetJdbcSmokeTest: 3 run / 0 failures / 0 errors / 0 skipped"
  full_tests: "mvn test: 90 run / 0 failures / 0 errors / 4 skipped（仅既有 trace 环境门控）"
  server_smoke_exit: 0
  server_smoke_evidence: "/opt/dii-eval/evidence/step-3.2-final-smoke.json"
  server_smoke_bytes: 2452
  server_smoke_sha256: "2476fab54c9245a57f3b08ce85a07fc4e8d6c5ce891cdc665a84ee95d8217903"
  container_after: "bird_formula1_eval_v2 running；仅 127.0.0.1:13307->3306/tcp"
  cleanup_verified:
    - "本机 13307 不再监听"
    - "本机 C:\\Users\\l'b'l\\.dodo-eval\\bird_ro_password 不存在"
    - "服务器 /tmp/bird_ro_password.step3.2 不存在"
    - "测试日志中未发现密码字符串"
  not_done:
    - "未接入 SchemaProvider/DodoAgent/ReadOnlyQueryRunner。"
    - "未拉取 student_club、未选题、未调用 LLM、未执行正式 20 题评测。"
unresolved:
  - "Registry IPv4 可解析但 HTTPS 连接超时；当前不能直接拉取 Docker Hub 镜像，也不能据此宣布所有代理或加速路径不可用。"
  - "docker.1panel.live 能读取 formula_1 的多架构和 amd64 manifest/digest，但拉取会停在大层；docker.1ms.run 出现上游限流；两者均不能提供稳定传输保证。"
  - "docker.ketches.cn 当前返回 502，不纳入候选传输路径；第三方加速器的运维方可观察请求元数据，不能把可达或同名镜像当作来源可信证明。"
  - "当前 HF 数据树没有 MySQL 数据库 dump；Docker 镜像仍是已核实的 Mini-Dev MySQL 数据入口，不能擅自改用历史压缩包或 SQLite。"
  - "服务器 SSH 出现大量失败登录尝试；当前 root 密码登录不应作为自动化凭据，建议配置公钥并限制来源，本轮不擅自修改安全设置。"
  - "formula_1 镜像已落盘并核对 RepoDigest；seed hash、13 表/94 列/19 个外键、持久目标 database_name=formula_1 和 bird_ro 只读授权已在持久隔离容器验证；Java 独立只读连接、EvaluationTarget 和连接池已在 Step 2.2e 通过测试，但尚未接入 DodoAgent/SchemaProvider。"
  - "docker.1ms.run 出现上游限流，docker.1panel.live 反复停在大层传输；dockerproxy.net 已成功交付锁定 amd64 镜像，但这不证明该第三方源的长期可用性。"
  - "2026 数据更新后官方 EX 入口仍以 GitHub 候选脚本为证据；S3 需固定脚本、补条数/异常/超时契约测试后才能用于正式评分。"
  - "20 题只确定抽样方法，尚未选题或人工审核。"
  - "上游 evidence 开关、两个最终 db_id 和许可证条款仍需用户签认。"
  - "镜像拉取、静态检查、临时隔离启动、formula_1 持久隔离目标和 Java 独立只读连接测试已完成；SchemaProvider 接入、目标上下文改造、student_club 接入和正式 20 题评测仍未开始。"
  - "容器内 `mysql` CLI 出现协议错误（ERROR 2047），pymysql 验证正常；后续连接实现需固定并测试客户端/驱动，不能假定该 CLI 可用。"
  - "student_club 镜像尚未拉取或运行时核验；当前只验证了 formula_1。"
  - "Step 2.2d 只读核实：镜像默认入口为 /opt/dii-venv/bin/python /opt/dii/bootstrap.py，bootstrap 固定使用 /tmp/dii-mysqldata，且目录存在即抛出 Refusing to reuse a MySQL cluster；空命名卷挂到该路径也会使检查失败。镜像同时保留标准 /usr/local/bin/docker-entrypoint.sh 和 /docker-entrypoint-initdb.d，可在 /var/lib/mysql 命名卷上走首次初始化、后续跳过初始化的标准 MySQL 生命周期。"
  - "2026-11-27：经用户明确批准，失败容器 bird_formula1_eval 和失败卷 bird_minidev_formula1_data（清理前约 204M）已按精确名称删除；清理前后证据保留，未执行批量删除、prune 或镜像清理。"
  - "Step 2.2d 尚未证明全新空卷上的自动初始化可一次成功；当前 v2 是首次自动 init 失败后，在已初始化 datadir 上用修正脚本手动补执行成功。若要证明可重复初始化，需另行批准使用一次性新卷做受控验证。"
  - "Step 2.2d 只验证了容器 stop/start 持久性，尚未测试服务器整机重启；unless-stopped 策略已生效，但宿主重启后的恢复仍需在获得批准后单独验证。"
  - "Step 2.2e 已获用户验收：EvaluationTarget、目标注册表、只读 Hikari 连接池和聚焦 JDBC 测试已建立，但尚未接入 DodoAgent、ReadOnlyQueryRunner 或 SchemaProvider。"
  - "Step 2.2e 的联库测试依赖 BIRD_EVAL_* 环境变量和 SSH 隧道；未配置时两个联库测试会跳过，不能把跳过计为通过。测试后隧道已停止、仓库外密码文件已删除；重跑需重新建立隧道并临时复制密码。"
  - "Step 2.2e 报告目录中的旧包 .txt/.xml（eval.target）是改包前历史残留；最终计数只取最新 eval.targets 报告与其余当前套件，不能把 22:01 的旧报告重复累加。"
  - "2.2e 只支持 formula_1；student_club 尚未拉取、安装、注册或做 Java 连接测试。目标注册表扩展到第二个 db_id 属于后续 Step。"
  - "2026-11-27：Step 4.2b 首先运行无数据库的 mvn test-compile，发现新增 Formula1PipelineSmokeTest 缺少 EvaluationSchemaService 包导入；只修正测试导入后编译通过。未配置 BIRD_EVAL_* 时未提前连接数据库。"
  - "2026-11-27：SSH 只读预检确认 hostname=lavm-h22qo14fh5、容器 bird_formula1_eval_v2 为 running、restart=unless-stopped、仅 127.0.0.1:13307->3306/tcp、Image ID=sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf；33060 未发布。"
  - "2026-11-27：真实聚焦 Formula1PipelineSmokeTest 结果为 3 run / 0 failures / 0 errors / 0 skipped；实测 Schema=13 表/94 列/19 外键且样例值为空，目标库=formula_1，账号以 bird_ro@ 开头，版本=8.4.0，circuits=72。"
  - "2026-11-27：目标只读连接实测 SHOW DATABASES 无 dodo_agentx 和 student_club；查询 mysql.user 被服务端以 1142 拒绝。测试中的主 DataSource 使用显式拒绝连接替身，EXPLAIN/JDBC/Schema 均未借用业务库。"
  - "2026-11-27：无 BIRD_EVAL_*、无 SSH 隧道的全量测试结果为 120 run / 0 failures / 0 errors / 9 skipped；9 个跳过包括 Formula1PipelineSmokeTest 3、EvaluationTargetJdbcSmokeTest 2、TraceMigrationIntegrationTest 2、TraceWriteHealthProbeIntegrationTest 2，均未计为通过。"
  - "2026-11-27：Step 4.2b 证据哈希：聚焦日志 SHA-256=D6DD00AD6FC356996E10254D23991F3AC422D1FCEE4880FEF78BA1480341096A；全量日志 SHA-256=A71FEA19BCDCAD714DA465AFC62928832C0CF3CAD14C3B665ADBFB952394AC01；全量后 Formula1 Surefire XML 为 3 skipped，不能替代聚焦通过日志。"
  - "2026-11-27：测试后 SSH 隧道已停止并确认本机 13307 不再监听；本地临时密码文件已按明确单文件路径删除；服务器 /tmp/bird_ro_password.step4.2b 已用 unlink 删除，二次 SSH 检查确认不存在；未删除容器、镜像、数据卷，未执行 prune。"
  - "2026-11-27：git diff --check 通过；Step 4.2b 未修改生产代码，只新增真实环境门控测试、修正该测试导入，并新增报告/更新交接记录。"
  - "2026-11-27：用户明确回复「验收通过 Step 4.2b」，据此仅将该子步记为 ACCEPTED；这不表示 S2 完整交付或 Step 5 已获批准。"
step_4_plan:
  status: "STEP_4_2B_ACCEPTED_STEP_5_PENDING_PLAN"
  goal: "为公开评测请求建立不可变目标上下文，让 Guard 后的 EXPLAIN、JDBC 执行和 Schema 自省都只使用该目标的只读连接；业务默认链路继续使用原主 DataSource。"
  observed_gaps:
    - "ChatRequest 只有 query/conversationId/online/fileIds，没有 targetId；普通 /agent/stream 不能选择 BIRD 目标。"
    - "AgentController 只通过 RunnableParams.toolParams 注入可信 userId，尚无可信 targetId 注入点。"
    - "DodoAgent 在启动时一次性构建 deferredTools；ExecuteSqlTool、ExplainPrecheckService、ReadOnlyQueryRunner 和 MschemaIntrospector 当前均绑定主 DataSource。"
    - "MschemaIntrospector 的样例值采集使用 CompletableFuture.runAsync；不能依赖未传播的 ThreadLocal。"
  design_decisions:
    - "新增单独的评测入口；普通 /agent/stream 不接受 targetId，避免业务请求误入 BIRD 目标。"
    - "targetId 只由已认证的评测 Runner 请求提供，并在进入 LLM/工具前通过 EvaluationTargetRegistry 校验；模型不得自行选择目标。"
    - "评测工具使用目标专属的只读 DataSource/组件；认证、会话、Skills、暂停和 trace 继续使用原管理 DataSource。"
    - "EXPLAIN、JDBC 和 Schema 自省只通过显式参数接收目标 DataSource/上下文，不使用全局可变 DataSource 或未传播的 ThreadLocal。"
  step_4_1:
    status: "ACCEPTED_2026-11-27"
    accepted_by_user: "2026-11-27，用户明确回复「验收通过 Step 4.1」"
    goal: "建立不可变上下文、可信 targetId 解析和目标感知的 EXPLAIN/JDBC/Schema 接口；只做无数据库的连接契约与单元测试。"
    expected_files:
      - "eval/targets: 新增不可变 EvaluationExecutionContext/解析器；必要时补充目标 DataSource 生命周期接口。"
      - "ExplainPrecheckService: 保留现有业务方法，增加显式 DataSource 重载。"
      - "ReadOnlyQueryRunner: 保留现有业务方法，增加显式 DataSource 重载。"
      - "MschemaIntrospector: 增加显式 DataSource/JdbcTemplate 自省路径，确保异步样例采集捕获显式目标。"
      - "本子步不改动 AgentController/DodoAgent 的业务入口，只定义后续可信 targetId 接线的上下文契约；实际接线放在 Step 4.2。"
      - "测试: 上下文不可变性、未知/空白 targetId 拒绝、业务默认路径不变、两个目标并发不串用、异步 Schema 采集不借用主库。"
    non_goals:
      - "不连接 formula_1，不建 SSH 隧道，不读取只读密码，不调用 LLM，不执行 SQL。"
      - "不实现最终 BirdSchemaProvider，不选题，不拉取 student_club，不进入正式评测。"
    verification: "聚焦新增单测和既有全量测试；未连接数据库时任何 JDBC 环境门控测试仍按 skipped 记录，不能把跳过计为通过。"
  step_4_2:
    status: "STEP_4_2B_ACCEPTED_2026-11-27"
    goal: "把 Step 4.1 的目标感知接口接入评测查询链路，并用 formula_1 真实只读连接验证 EXPLAIN、JDBC 和 Schema 自省。"
    boundary:
      - "只建立评测专用查询/自省链路，不修改普通 /agent/stream、AgentController 或 DodoAgent 的业务装配。"
      - "认证、会话、Skills、暂停和 trace 继续使用原管理 DataSource；评测连接只查询公开目标。"
      - "评测链路不执行业务 DataScopeRewriter 改写；当前 SqlSafetyGuard 仍会按业务阈值补 LIMIT，这一步只验证目标上下文接线，不把结果当作 BIRD 官方最终语义或正式分数。"
      - "不实现最终 BirdSchemaProvider，不修改 application.yml 全局开关，不选题，不拉取 student_club。"
    step_4_2a:
      status: "ACCEPTED_2026-11-27"
      accepted_by_user: "2026-11-27，用户明确回复「验收通过 Step 4.2a」"
      goal: "在不连接数据库的前提下，建立目标 DataSource 生命周期管理、评测查询服务和受约束的 Schema 自省服务，并用纯单测证明多目标隔离。"
      files:
        new:
          - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceManager.java"
          - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryOutcome.java"
          - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryService.java"
          - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java"
          - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceManagerTest.java"
          - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryServiceTest.java"
          - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaServiceTest.java"
        modify:
          - "src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java：增加 metadata-only 选项，评测自省默认不采集样例值；原业务默认行为保持不变。"
          - "src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospectorDataSourceTest.java：验证关闭样例采集后不访问 JdbcTemplate。"
        docs_after_execution:
          - "eval/reports/S2_STEP_4_2A.md"
          - "docs/evaluation/S2_HANDOFF.md"
      design:
        - "新增评测组件不注册为默认 Spring bean，不改变应用启动和业务工具装配；后续由评测 Runner 显式构建。"
        - "EvaluationDataSourceManager 按已解析 target 懒加载独立 Hikari 只读池，按 target_id 缓存；同目标复用，不同目标绝不共用；提供显式 close(target_id) 和 close 全量关闭。"
        - "Manager 在建立连接前重新通过注册表确认 target_id 与不可变 target 完全一致，拒绝伪造上下文或未知目标。"
        - "EvaluationQueryService 只接收 EvaluationExecutionContext，依次执行 Guard → 目标 EXPLAIN → 目标 ReadOnlyQueryRunner；Guard 拒绝或 EXPLAIN 拦截时不执行 JDBC。"
        - "返回值记录 target_id/db_id/schema_key、原始 SQL、Guard 后 SQL、EXPLAIN 结论、SqlResult；不执行 DataScope 改写，也不接触主 DataSource。"
        - "EvaluationSchemaService 从目标连接读取元数据，强制校验 db_id 和物理表集合与 EvaluationSchemaRef.tableMappings 完全一致；不一致整体失败。"
        - "本子步只做 metadata-only 自省，受控样例值留给 Step 5；避免 94 列异步样例采集导致 5 秒上限下的不稳定结果。"
      verification:
        - "Manager：同目标复用、不同目标隔离、伪造/未知目标拒绝、关闭单个池不影响另一个池、并发获取不串用。"
        - "Query：Guard 失败不 EXPLAIN/不执行；EXPLAIN 拦截不执行；成功路径把同一个目标 DataSource 传给 EXPLAIN 和 JDBC；不调用业务 DataScopeRewriter。"
        - "Schema：13 表完全匹配才通过；缺表、多表、错 db_id 均拒绝；metadata-only 不发起样例值查询。"
        - "运行聚焦测试、全量 mvn test 和 git diff --check；2 个 JDBC 联库测试仍按 skipped 记录，不能把跳过计为通过。"
      result:
        compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
        focused_tests: "18 run / 0 failures / 0 errors / 0 skipped"
        focused_classes:
          - "EvaluationDataSourceManagerTest: 7"
          - "EvaluationQueryServiceTest: 4"
          - "EvaluationSchemaServiceTest: 4"
          - "MschemaIntrospectorDataSourceTest: 3"
        full_tests: "117 run / 0 failures / 0 errors / 6 skipped"
        skipped: "2 个 JDBC 联库测试 + 4 个既有 trace 环境门控测试；未将跳过计为通过"
        no_database_touched: true
        report: "eval/reports/S2_STEP_4_2A.md"
      non_goals:
        - "不连接 formula_1、不建 SSH 隧道、不读取密码、不执行 SQL、不调用 LLM。"
        - "不修改 AgentController/DodoAgent/application.yml，不建立 HTTP 评测入口，不实现最终 BIRD SchemaProvider。"
    step_4_2b:
      status: "ACCEPTED_2026-11-27"
      accepted_by_user: "2026-11-27，用户明确回复「验收通过 Step 4.2b」"
      goal: "使用 Step 4.2a 的真实评测查询/自省链路连接 formula_1，验证目标连接、Schema、EXPLAIN、JDBC 和只读隔离；不进入 Agent/LLM/正式评分。"
      expected_files:
        new:
          - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/query/Formula1PipelineSmokeTest.java"
          - "eval/reports/S2_STEP_4_2B.md"
        modify:
          - "docs/evaluation/S2_HANDOFF.md"
        production_code: "计划无生产代码修改；若真实验证发现 Step 4.2a 缺陷，先报告实际失败并停止，不擅自扩大范围。"
      preconditions:
        - "Step 4.2a 已验收；服务器容器 bird_formula1_eval_v2 仍为 running，服务器只监听 127.0.0.1:13307。"
        - "本机 13307 当前未监听；若被未知进程占用则停止并报告，不终止未知进程。"
        - "SSH 登录只使用现有凭据；密码仅在交互提示中输入，不写入仓库、脚本、命令参数或日志。"
        - "不访问管理库 13306，不拉取 student_club，不重跑初始化脚本。"
      real_test_design:
        - "新增环境门控测试 Formula1PipelineSmokeTest；未配置 BIRD_EVAL_* 时 assume-skip，不建立连接。"
        - "用真实 EvaluationTargetRegistry/EvaluationTargetResolver 构造 formula_1 上下文；主 DataSource 使用显式拒绝连接的替身，确保三步只访问目标池。"
        - "Schema：通过 EvaluationSchemaService 以 metadata-only 方式自省，断言 db_id=formula_1、13 张物理表与注册表完全一致、94 列、19 外键、样例值为空。"
        - "查询：用真实 SqlSafetyGuard、ExplainPrecheckService 和 ReadOnlyQueryRunner 组装 EvaluationQueryService；执行 SELECT DATABASE(), CURRENT_USER(), VERSION() 和 SELECT COUNT(*) FROM circuits，断言 EXPLAIN 通过、JDBC 成功、数据库/账号/版本正确且 circuit_count>0。"
        - "隔离：在目标连接上只读执行 SHOW DATABASES，断言无 dodo_agentx 和 student_club；执行 SELECT COUNT(*) FROM mysql.user，预期服务端 1142 拒绝。"
        - "不重新执行 CREATE TABLE 等写探针；写拒绝复用 Step 3.2 已验收的服务端 1142 与客户端只读证据。"
      transport_and_secret:
        - "服务器只读预检：docker inspect/port 只读确认容器、镜像 digest、restart 策略和 127.0.0.1:13307 绑定。"
        - "建立仅本机 SSH 转发：127.0.0.1:13307 -> 服务器 127.0.0.1:13307；退出时关闭。"
        - "服务器端仅在 /tmp/bird_ro_password.step4.2b 临时保存密码，权限 600；再复制到仓库外 $env:USERPROFILE\\.dodo-eval\\bird_ro_password.step4.2b。"
        - "只检查密码文件长度在 32-128 字符，不打印内容；BIRD_EVAL_* 只注入测试进程，不写入用户环境或仓库。"
      verification:
        - "真实聚焦测试：mvn -Dtest=Formula1PipelineSmokeTest test；预期 3 run / 0 failures / 0 errors / 0 skipped。"
        - "后置全量测试在不注入 BIRD_EVAL_* 的进程中运行：预期 120 run / 0 failures / 0 errors / 9 skipped（新真实测试 3、现有 JDBC 联库 2、既有 trace 4），不使用跳过项冒充真实通过。"
        - "将真实测试日志保存到 target/step-4.2b-pipeline.log（target/ 已忽略），报告记录实际值、测试计数、Surefire XML 与 SHA-256。"
        - "git diff --check 通过；若无生产代码差异，明确记录只有测试和交接文档变化。"
      cleanup:
        - "无论成功/失败，停止 SSH 转发并实测本机 13307 不再监听。"
        - "按明确单文件路径删除 $env:USERPROFILE\\.dodo-eval\\bird_ro_password.step4.2b 和服务器 /tmp/bird_ro_password.step4.2b，并确认不存在。"
        - "不删除容器、镜像或数据卷，不执行 docker prune，不重跑初始化脚本，不修改数据库。"
      result:
        compile: "PASS（JDK 21.0.7 / Maven 3.8.8；修正测试缺少 EvaluationSchemaService 导入后 test-compile 通过）"
        focused_tests: "3 run / 0 failures / 0 errors / 0 skipped"
        full_tests: "120 run / 0 failures / 0 errors / 9 skipped"
        skipped: "Formula1PipelineSmokeTest 3（全量进程未注入环境变量）+ EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
        schema: "13 表 / 94 列 / 19 外键；样例值为空；表集合与注册表一致"
        runtime: "DATABASE()=formula_1；CURRENT_USER()=bird_ro@%；VERSION()=8.4.0；circuits=72"
        isolation: "目标连接只读；SHOW DATABASES 无 dodo_agentx/student_club；查询 mysql.user 返回服务端 1142"
        transport: "仅本机 127.0.0.1:13307 SSH 转发；测试后关闭并确认不再监听"
        cleanup: "本地和服务器临时密码文件均按明确单文件路径删除并确认不存在；未删除容器/镜像/数据卷，未执行 prune"
        evidence:
          - "target/step-4.2b-pipeline.log SHA-256=D6DD00AD6FC356996E10254D23991F3AC422D1FCEE4880FEF78BA1480341096A"
          - "target/step-4.2b-full.log SHA-256=A71FEA19BCDCAD714DA465AFC62928832C0CF3CAD14C3B665ADBFB952394AC01"
        report: "eval/reports/S2_STEP_4_2B.md"
        production_code_changed: false
        acceptance: "ACCEPTED_2026-11-27；用户明确回复「验收通过 Step 4.2b」"
      approval_required: true
    approval_required: true
  approval_required: true
step_4_1_result:
  status: "ACCEPTED_2026-11-27"
  accepted_by_user: "2026-11-27，用户明确回复「验收通过 Step 4.1」"
  focused_tests: "11 run / 0 failures / 0 errors / 0 skipped"
  focused_classes:
    - "EvaluationExecutionContextTest: 3"
    - "ExplainPrecheckServiceDataSourceTest: 3"
    - "ReadOnlyQueryRunnerDataSourceTest: 3"
    - "MschemaIntrospectorDataSourceTest: 2"
  full_tests: "101 run / 0 failures / 0 errors / 6 skipped"
  skipped: "2 个 JDBC 联库测试 + 4 个既有 trace 环境门控测试；未将跳过计为通过"
  new_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationExecutionContext.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetResolver.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationExecutionContextTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/service/ExplainPrecheckServiceDataSourceTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/service/ReadOnlyQueryRunnerDataSourceTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospectorDataSourceTest.java"
  modified_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/service/ExplainPrecheckService.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/service/ReadOnlyQueryRunner.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java"
  no_database_touched: true
  report: "eval/reports/S2_STEP_4_1.md"
  not_done:
    - "未接入 AgentController/DodoAgent，未建立评测入口，未连接 formula_1。"
    - "未实现最终 BirdSchemaProvider，未进入 Step 4.2、选题或正式评测。"
step_4_2a_result:
  status: "ACCEPTED_2026-11-27"
  accepted_by_user: "2026-11-27，用户明确回复「验收通过 Step 4.2a」"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  focused_tests: "18 run / 0 failures / 0 errors / 0 skipped"
  focused_classes:
    - "EvaluationDataSourceManagerTest: 7"
    - "EvaluationQueryServiceTest: 4"
    - "EvaluationSchemaServiceTest: 4"
    - "MschemaIntrospectorDataSourceTest: 3"
  full_tests: "117 run / 0 failures / 0 errors / 6 skipped"
  skipped: "2 个 JDBC 联库测试 + 4 个既有 trace 环境门控测试；未将跳过计为通过"
  new_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceManager.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryOutcome.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryService.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationDataSourceManagerTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTestFixtures.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/query/EvaluationQueryServiceTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaServiceTest.java"
  modified_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospectorDataSourceTest.java"
  no_database_touched: true
  report: "eval/reports/S2_STEP_4_2A.md"
  not_done:
    - "未连接 formula_1，未验证真实 13 表/94 列/19 外键、EXPLAIN 或只读查询。"
    - "未接入 AgentController/DodoAgent/application.yml，未实现最终 BirdSchemaProvider。"
    - "Step 4.2b 已在后续执行并获用户验收；Step 4.2a 报告不包含其真实联库结果。"
step_4_2b_result:
  status: "ACCEPTED_2026-11-27"
  accepted_by_user: "2026-11-27，用户明确回复「验收通过 Step 4.2b」"
  approved_by_user: "2026-11-27，用户回复「下一步」批准执行 Step 4.2b"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  precheck: "服务器 lavm-h22qo14fh5；容器 bird_formula1_eval_v2 running；restart=unless-stopped；仅 127.0.0.1:13307->3306/tcp；Image ID=sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf"
  focused_tests: "3 run / 0 failures / 0 errors / 0 skipped"
  full_tests: "120 run / 0 failures / 0 errors / 9 skipped"
  skipped: "Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  schema: "13 表 / 94 列 / 19 外键；样例值为空；表集合与注册表一致"
  runtime: "DATABASE()=formula_1；CURRENT_USER()=bird_ro@%；VERSION()=8.4.0；circuits=72"
  isolation: "目标连接只读；SHOW DATABASES 无 dodo_agentx/student_club；查询 mysql.user 返回服务端 1142；主 DataSource 使用显式拒绝连接替身"
  evidence:
    - "target/step-4.2b-pipeline.log SHA-256=D6DD00AD6FC356996E10254D23991F3AC422D1FCEE4880FEF78BA1480341096A"
    - "target/step-4.2b-full.log SHA-256=A71FEA19BCDCAD714DA465AFC62928832C0CF3CAD14C3B665ADBFB952394AC01"
  cleanup: "SSH 隧道已停止；本机 13307 不再监听；本地及服务器临时密码文件已按明确单文件路径删除并确认不存在；未删除容器/镜像/数据卷，未执行 prune"
  no_production_code_changed: true
  no_ddl_dml: true
  no_llm_or_formal_score: true
  report: "eval/reports/S2_STEP_4_2B.md"
  not_done:
    - "未接入 AgentController/DodoAgent/普通聊天入口，未调用 LLM。"
    - "未实现最终 BirdSchemaProvider，未接入缓存隔离和受控样例值。"
    - "未选题，未接入第二个 db_id，未拉取 student_club，未运行 BIRD 比较器或正式 20 题。"
  acceptance: "ACCEPTED_2026-11-27；用户明确验收 Step 4.2b，仅代表该子步通过"
next_action: "向用户展示 Step 5 的具体方案并等待批准；未获批前不实现 BirdSchemaProvider、缓存隔离、受控样例值、第二个 db_id、Agent/LLM 接入或正式 20 题。"
