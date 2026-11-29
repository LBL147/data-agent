session: S2
engineering_status: DONE
learning_phase: acceptance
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
step_5_1_status: ACCEPTED_2026-11-28
step_5_2a_status: ACCEPTED_2026-11-28
step_5_2b_status: ACCEPTED_2026-11-28
step_5_2c_status: ACCEPTED_2026-11-28
step_5_3a_status: ACCEPTED_2026-11-28
step_5_3b1_status: ACCEPTED_2026-11-28
step_5_3b2_status: ACCEPTED_2026-11-28
step_6_1_status: ACCEPTED_2026-11-28
step_6_2_status: ACCEPTED_2026-11-28
step_6_3a_status: ACCEPTED_2026-11-28
step_6_3b_status: ACCEPTED_2026-11-28
step_7_1_status: ACCEPTED_2026-11-28
step_7_2a_status: ACCEPTED_2026-11-28
step_7_2b1_status: ACCEPTED_2026-11-28
step_7_2b2_status: ACCEPTED_2026-11-28
step_7_status: ACCEPTED_2026-11-28
step_8_1_status: ACCEPTED_2026-11-28
step_8_2_status: ACCEPTED_2026-11-28
step_8_3_status: ACCEPTED_2026-11-28
step_8_3a_status: ACCEPTED_2026-11-28
step_8_3b1_status: ACCEPTED_2026-11-28
step_8_3b2a_status: ACCEPTED_2026-11-28
step_8_3b2b_status: ACCEPTED_2026-11-28
step_8_3b2c_status: ACCEPTED_2026-11-28
step_8_4_status: ACCEPTED_2026-11-28
step_8_4a_status: ACCEPTED_2026-11-28
step_8_4b_status: ACCEPTED_2026-11-28
step_8_5_status: ACCEPTED_2026-11-28
step_8_5a_status: ACCEPTED_2026-11-28
step_8_5b_status: ACCEPTED_2026-11-28
step_8_5b1_status: ACCEPTED_2026-11-28
step_8_5b2_status: ACCEPTED_2026-11-28
step_8_6_status: ACCEPTED_2026-11-29
step_8_6a_status: ACCEPTED_2026-11-28
step_8_6b1_status: ACCEPTED_2026-11-28
step_8_6b2_status: ACCEPTED_2026-11-29
step_8_6b2a_status: ACCEPTED_2026-11-29
step_8_6b2b_status: ACCEPTED_2026-11-29
step_8_7_status: ACCEPTED_2026-11-29
step_8_7a_status: ACCEPTED_2026-11-29
step_8_7b_status: ACCEPTED_2026-11-29
step_8_7b1_status: ACCEPTED_2026-11-29
step_8_7b2_status: ACCEPTED_2026-11-29
step_8_7b3_status: MERGED_INTO_8_7C_2026-11-29
step_8_7c_status: ACCEPTED_2026-11-29
confirmed_theory_points:
  - 1
  - 2
  - 3
current_theory_point: null
current_step: "S2 已于 2026-11-29 正式验收结案；Step 8.7c 和 Step 8.7 已加入 confirmed_steps，下一步属于 S3。"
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
  - "Step 5.1"
  - "Step 5.2a"
  - "Step 5.2b"
  - "Step 5.2c"
  - "Step 5.3a"
  - "Step 5.3b1"
  - "Step 5.3b2"
  - "Step 6.1"
  - "Step 6.2"
  - "Step 6.3a"
  - "Step 6.3b"
  - "Step 7.1"
  - "Step 7.2a"
  - "Step 7.2b1"
  - "Step 7.2b2"
  - "Step 8.1"
  - "Step 8.2"
  - "Step 8.3a"
  - "Step 8.3b1"
  - "Step 8.3b2a"
  - "Step 8.3b2b"
  - "Step 8.3b2c"
  - "Step 8.4a"
  - "Step 8.4b"
  - "Step 8.5a"
  - "Step 8.5b1"
  - "Step 8.5b2"
  - "Step 8.6a"
  - "Step 8.6b1"
  - "Step 8.6b2a"
  - "Step 8.6b2b"
  - "Step 8.7a"
  - "Step 8.7b1"
  - "Step 8.7b2"
  - "Step 8.7c"
  - "Step 8.7"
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
  - "Step 5.1：新增评测 Schema 快照、确定性 hash、复合缓存键、目标表名规范化、评测专用内存缓存和实现现有 SchemaProvider 接口的 BirdSchemaProvider；新增 21 个测试，聚焦 25/25、全量 141 个测试（9 个环境门控跳过）通过；未连接数据库、未建隧道、未接入 Spring/DodoAgent/AgentController，未采集样例值。"
  - "Step 5.2a：按锁定 revision 下载 BIRD 官方 baseline_inference/schemas/mysql.json，实测 76,862 bytes、SHA-256 与 manifest 一致；保存到 eval/datasets/bird/schema/mysql.json，审计 11 个 db_id 和 formula_1 的 13 表/94 列/19 外键、93/94 字段文字描述、94/94 字段示例、0 个独立表级描述，未发现 gold SQL；未连接数据库、未操作 Docker、未修改 Java。"
  - "Step 5.2b：新增 BirdSchemaDescription、严格解析器和 EvaluationSchemaDescriptionOverlay；真实官方文件解析为 13 表/94 列/19 外键/93 条文字描述/94 个示例，合并时保持物理类型、可空性、主外键、表注释和样例不变；新增 12 个无数据库测试，聚焦 12/12、全量 153 个测试（9 个环境门控跳过）通过；未接入 EvaluationSchemaService/Provider/Runner，未连接数据库。"
  - "Step 5.2c：新增 BirdSchemaDescriptionCatalog，锁定文件字节先校验大小/SHA-256 再按 db_id 解析并做实例缓存；EvaluationSchemaService 增加规范化后合并官方描述的描述型快照，新增 metadata-plus-official-descriptions-v1 policy，验证 hash/cache/Provider 输出与 metadata-only 隔离；新增 5 个无数据库测试，聚焦 5/5、全量 158 个测试（9 个环境门控跳过）通过；未连接数据库、未接入 Runner/Prompt。"
  - "Step 5.3a：新增环境门控的 Formula1SchemaParityJdbcSmokeTest；通过仅绑定 127.0.0.1:13307 的 SSH 转发对真实 formula_1 做只读元数据核验，验证 13 表/94 列/19 外键、94/94 COLUMN_TYPE 与官方 Schema 严格一致、93/94 条官方描述、主键集合和 Schema hash；聚焦 1/1 通过，清理隧道与两端临时密码文件后完成 159 个全量测试（10 个环境门控跳过）。用户已验收；未进入第二 db_id、受控样例、Runner 或 20 题。"
  - "Step 5.3b1：新增受控样例预算策略和评测专用样例采集器，扩展描述型快照为 metadata-plus-official-descriptions-and-target-samples-v1，并接入 EvaluationSchemaService；仅用 Mock JDBC 证明类型/敏感列过滤、预算、确定性 SQL、清洗、fail-closed、hash/cache/Provider 隔离；新增 7 个无数据库测试，聚焦 7/7、全量 166 个测试（10 个环境门控跳过）通过；未连接数据库、未采集真实样例值、未进入 Step 5.3b2。"
  - "Step 5.3b2：新增环境门控的 Formula1TargetSamplesJdbcSmokeTest；通过仅绑定 127.0.0.1:13307 的 SSH 转发对真实 formula_1 做只读受控样例采集，验证 13 表/94 列/19 外键/93 条描述、33 个文本类候选列、28 列/80 个值、每列最多 3 个、单值最多 23 code points、四列直接查询来源对照、hash/cache/Provider 输出和清理；聚焦 1/1 通过，清理隧道与两端临时密码文件后完成 167 个全量测试（11 个环境门控跳过）。未保存样例值、未进入第二 db_id、Runner 或 20 题。"
  - "Step 6.1：新增 BirdPromptIsolationContractTest 和静态审计报告；用合成 13 表 formula_1 快照验证 BirdSchemaProvider 只暴露目标表、拒绝管理/未知表、不输出 Sakila 业务词根；审计 SystemPrompt/currentTime、YAML Sakila glossary、DodoAgent 工具面、固定 MSchema 缓存和无数据范围样例 SQL 风险；聚焦 4/4、无数据库全量 171 run / 0 failures / 0 errors / 11 skipped 通过，未修改生产代码或连接数据库。"
  - "Step 6.2：为 MschemaCacheService 增加 data-agent.schema.provider=mschema 条件装配、读取 collect-examples 并默认 false，为 MschemaIntrospector 增加显式 collectExamples 重载，新增 MschemaCacheSamplePolicyTest；聚焦 6/6、无数据库全量 174 run / 0 failures / 0 errors / 11 skipped 通过；未连接数据库、未操作 Docker、未接入 Runner/Prompt；用户已验收通过。"
  - "Step 6.3a：新增 BirdPrompt 与 BirdPromptBuilder，从 EvaluationSchemaSnapshot 和目标 Schema 生成独立 BIRD 提示词，支持可选官方 evidence、空白问题拒绝和确定性输出；新增 5 个隔离测试，并用合成快照生成 943 bytes 提示词预览；聚焦 9/9、无数据库全量 179 run / 0 failures / 0 errors / 11 skipped 通过；未连接数据库、未调用 LLM、未接入 Runner/Prompt；用户已验收通过。"
  - "Step 6.3b：将 BIRD 提示词契约升级为 bird-prompt-isolation-v2；为题面和 evidence 增加 4,000/8,000 code points 上限，为 Schema 和整段提示词增加 200,000 code points 上限；拒绝 NUL 和其他 ISO 控制字符，保留换行/制表符，并把外部文本中的【】转义为[]；新增 6 个输入边界测试，并用 emoji 验证按 code point 计数；聚焦 15/15、无数据库全量 185 run / 0 failures / 0 errors / 11 skipped 通过；未连接数据库、未调用 LLM、未接入 Runner/Prompt；用户已验收通过。"
  - "Step 7.1：新增独立 benchmark-bird 配置、不可变配置模型和 fail-closed 加载器，锁定 formula_1、提示词隔离、四工具白名单、只读/单语句/危险语句防护、官方 evidence 和 gold SQL 禁止；显式保留 JOIN/LIMIT/EXPLAIN 待验证项；新增 13 个无数据库测试，聚焦 13/13、全量 198 run / 0 failures / 0 errors / 11 skipped 通过；未连接数据库、未调用 LLM、未接入 Runner/Prompt、未修改业务入口；用户已验收通过。"
  - "Step 7.2a：新增 BIRD 专用四工具集和探针结果渲染器，工具只绑定单一 EvaluationSchemaSnapshot，校验 target_id/db_id/schema_policy 一致，构造评测专用 SqlSafetyGuard 和 EvaluationQueryService；executeSql 不含 userId/targetId/dbId 参数；新增 10 个无数据库测试，聚焦 10/10、全量 208 run / 0 failures / 0 errors / 11 skipped 通过；未接入 Spring/Agent/LLM/真实数据库、未修改业务入口；用户已验收通过。"
  - "Step 7.2b1：新增 BirdEvaluationAgentFactory，从独立 BIRD 配置、提示词、Schema 快照和四工具集构造 ReactAgent；显式关闭 session/trace/askUser，不设置 dataSource 或 deferredTools；新增 7 个 Mock ChatModel/无数据库测试，聚焦 7/7、全量 215 run / 0 failures / 0 errors / 11 skipped 通过；未调用模型推理、未连接数据库、未接入 Runner、未修改业务入口；用户已验收通过。"
  - "Step 7.2b2：新增环境门控的真实模型单题冒烟，使用 deepseek-chat 对合成 formula_1 形状快照调用一次隔离 BIRD Agent；模型调用 describeTables 并返回 SELECT circuitId FROM circuits；数据库打开 0、连接 0、EXPLAIN/Runner 调用 0；聚焦 1/1、无凭据全量 216 run / 0 failures / 0 errors / 12 skipped 通过；未连接 MySQL/SSH/Docker、未接入 Runner、未产生正式评分；用户已验收通过。"
  - "Step 8.1：静态审计锁定的官方 mysql.json；student_club 解析为 8 表/48 列/8 外键/8 主键约束/9 主键列，48/48 字段有描述、47/48 有非空示例，表集合与 formula_1 完全不相交；新增 4 个审计测试，聚焦 4/4、无数据库全量 220 run / 0 failures / 0 errors / 12 skipped 通过；未连接数据库、未操作 Docker、未选题。"
  - "Step 8.2：按锁定 linux/amd64 digest 从 dockerproxy.net 拉取 student_club 镜像；Image ID=sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0、MySQL 8.4.0-1.el9、seed 430,120 bytes 且 SHA-256=e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b，seed 表集合与 8 张官方静态表一致；发现 /opt/dii/public.json 缺失，默认 bootstrap 不可直接依赖；未启动 MySQL、未建容器/卷/端口、未执行 SQL。"
  - "Step 8.3a：新增 student_club 专用初始化脚本，锁定 seed hash、8 表集合、仅 SELECT 授权和无 bootstrap 路径；扩展 smoke 为 formula_1/student_club 双 profile，新增不连库的 profile 自检、主键计数和跨目标隔离断言。静态核对 formula_1=13/94/19/13/17，student_club=8/48/8/8/9，语法/profile/官方 Schema 交叉检查均通过；未连接 SSH/MySQL、未操作 Docker、未执行 SQL、未启动运行目标；用户已验收通过。"
  - "Step 8.3b1：在服务器创建 student_club 专用网络、命名卷、loopback 端口和只读目标；按锁定 seed 导入并实测 MySQL 8.4.0、8 表/48 列/8 外键/8 主键约束/9 主键列、bird_ro 仅 SELECT、写/跨库 1142 拒绝、无 __bird_write_probe、网络仅含目标容器。镜像默认 MYSQL_USER/MYSQL_PWD 导致 entrypoint 自动初始化失败；失败容器保留，正式容器在同一卷上以空账号环境重建后，通过显式 -h localhost 的 socket 完成 root 密码切换并手动执行初始化脚本。smoke PASS、failures=[]；持久性未测试，未进入 8.3b2；用户已验收。"
  - "Step 8.3b2a：只读采集 student_club 重启前基线，未执行 stop/start；保存容器/卷/网络/端口 inspect、smoke、metadata、行数/checksum 和隔离证据。容器仍 running、RestartCount=0、StartedAt 未变化；smoke/metadata 与已验收 8.3b1 字节一致，9/9 证据本地匹配。用户已验收；持久性仍未测试，8.3b2b 未批准。"
  - "Step 8.3b2b：经用户明确批准，仅对 bird_studentclub_eval_v2 执行一次 docker stop --time 30 和一次 docker start；停止退出码 0，MySQL 日志显示 Shutdown complete，重启后 MySQL 就绪。容器 ID、镜像、命名卷、网络、端口、创建时间和挂载配置均未变，StartedAt 变化为预期。after smoke PASS、failures=[]，smoke 与 metadata 均与 before 字节一致；8 表行数和 checksum 全部一致，计数 8/48/8/8/9，bird_ro 仍仅 SELECT，写/跨库仍 1142 拒绝；formula_1 和管理 MySQL 的启动时间、RestartCount 与端口不变。after 证据服务器与本地各 17/17 manifest 匹配。用户已验收。"
  - "Step 8.3b2c：新增 eval/reports/S2_STEP_8_3B2.md 和 S2_STEP_8_3.md；把 manifest 的 student_club status/runtime_status 收口为 RUNTIME_VERIFIED、restart_persistence_status 收口为 VERIFIED，并写入 after 证据 hash、行列一致性和验证范围；保留 formal_acceptance=false。JSON 字段断言、YAML 解析和 git diff --check 通过。"
  - "Step 8.4a：在无数据库边界内为 EvaluationTargetRegistry 增加 student_club 目标，为 benchmark-bird.yaml 增加 formula_1/student_club 双目标配置，并让 BenchmarkBirdConfigLoader、BirdEvaluationAgentFactory、BirdEvaluationToolset 按 Schema 快照 db_id 精确选择目标；补充双目标查找、8 表隔离、端口、配置拒绝、工具集和 Agent 绑定测试。聚焦 46/46、无 BIRD_EVAL_* 全量 228 run / 0 failures / 0 errors / 12 skipped 通过；未连接 SSH/MySQL、未操作 Docker、未调用 LLM、未下载 annotations、未选题。报告为 eval/reports/S2_STEP_8_4A.md（8,016 bytes，SHA-256=43E13339BD7A778B085AF04544C49915E7DE5C8995C3F471FE88C65B7F9824D0）；用户已验收。"
  - "Step 8.4b：新增环境门控的 DualTargetJdbcSmokeTest，通过仅绑定 127.0.0.1 的 SSH 双端口转发同时连接 formula_1 与 student_club，完成真实 JDBC 元数据自省、只读拒绝、跨目标隔离、3 轮交替查询和 2 线程并发查询；聚焦 4/4 通过，清除 BIRD_EVAL_* 后全量 232 run / 0 failures / 0 errors / 16 skipped。formula_1=13 表/94 列/19 外键，student_club=8 表/48 列/8 外键；两库行数探针分别为 circuits=72、event=42。未修改生产代码、未调用 LLM、未下载 annotations、未选题、未执行正式 BIRD 评分。报告为 eval/reports/S2_STEP_8_4B.md（8,264 bytes，SHA-256=B5B0F2C2F7CAC85B8909BEF53F7B1500E81341A10655E7AC354A92A7773E1D5D）；状态 ACCEPTED_2026-11-28，用户已验收。"
  - "Step 8.5a：按锁定 HF revision 5b256b5a9c17478f06ed6912612e9a14d17065c8 下载 data/mini_dev_mysql.jsonl 到 eval/datasets/bird/annotations/；HTTP 200，474,422 bytes、SHA-256 与 manifest 一致；JSONL 审计为 500 行、题号 0-499 唯一连续、11 个 db_id、365 条非空 evidence，formula_1=55、student_club=37；未选题、未连接数据库、未操作 Docker、未调用 LLM、未执行 gold SQL。报告为 eval/reports/S2_STEP_8_5A.md（5,024 bytes，SHA-256=16EFEB1EE36F1304D89025EFCDC34C7FC385D21FC0DD5E00A90F6755D0F4073F）；状态 ACCEPTED_2026-11-28，用户已验收。"
  - "Step 8.5b1：按固定 seed s2-subset-v1 和分层哈希规则生成 20 题候选，formula_1 10 题（9 challenging+1 moderate）、student_club 10 题（7 challenging+2 moderate+1 simple），每库 7 条 evidence/3 条空 evidence；候选文件 13,979 bytes、SHA-256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12，不含 SQL 字段；报告为 eval/reports/S2_STEP_8_5B1.md（13,461 bytes，SHA-256=4C22707FF2F5184E77442332DB663B27464B3E9152AE2F2C1405DB9F0B40A8AD），状态 ACCEPTED_2026-11-28，用户已验收。manifest selection_status 仍为 NOT_SELECTED；未创建正式 subset-20.jsonl，未连接数据库、未调用 LLM、未执行 gold SQL。"
  - "Step 8.5b2：把已验收的 20 题候选逐字节冻结为 eval/datasets/bird/subset-20.jsonl（20 行、formula_1/student_club 各 10 题、13,979 bytes、SHA-256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12、无 SQL 字段）；manifest 收口为 selection_status=SELECTED、freeze_status=FROZEN，并写入来源、题号/目标映射、配额和子集指纹（17,192 bytes、SHA-256=0C4075EF7484E3BF7E8DB1AA5A937699A3F24F9FA9C43630F1D38A0570DB9E8F）；报告为 eval/reports/S2_STEP_8_5B2.md（4,263 bytes、SHA-256=DA7132CE36371BF28234D7B84B3AB34E5199592B3A74DDC7C10CA67A5DE1F048），状态 ACCEPTED_2026-11-28，用户已验收；Step 8.5/8.5b 收口。formal_acceptance 保持 false；未连接数据库、未操作 Docker、未调用 LLM、未执行 gold SQL。"
  - "Step 8.6a：新增无数据库 BirdEvaluationArtifactExporter，确定性生成 Schema 快照、四工具 Schema 和 20 题目标映射；专项 3/3、无 BIRD_EVAL_* 全量 235 run / 0 failures / 0 errors / 16 skipped 通过。未连接 SSH/MySQL、未操作 Docker、未调用 LLM、未执行 gold SQL，未生成真实双库 Schema 或预检查报告。报告为 eval/reports/S2_STEP_8_6A.md（8,416 bytes，SHA-256=48ECD858A8F2DC8D65663996E324ED35CD11B3AFAA1C31919DE547486264D0FE）；状态 ACCEPTED_2026-11-28，用户已验收。"
  - "Step 8.6b1：新增锁定 20 题子集读取器和双目标 Bundle 导出编排器；专项 8/8、无 BIRD_EVAL_* 全量 243 run / 0 failures / 0 errors / 16 skipped 通过。未连接 SSH/MySQL、未读取密码、未操作 Docker、未调用 LLM、未执行 gold SQL，未生成 eval/datasets/bird/exports/ 或真实双库预检查。报告为 eval/reports/S2_STEP_8_6B1.md；用户回复「下一步」，按既有惯例验收 Step 8.6b1。该验收不覆盖 Step 8.6b2、真实双库导出、20 题正式预检查或正式 BIRD 评分。"
  - "Step 8.6b2a：新增锁定官方 Schema 的双目标导出预检查、环境门控真实导出入口和 PowerShell 启动脚本；聚焦 6 run / 0 failures / 0 errors / 1 skipped（5 个预检查测试通过，真实 JDBC 测试因 BIRD_EVAL_* 未配置跳过），无 BIRD_EVAL_* 全量 249 run / 0 failures / 0 errors / 17 skipped。未连接 SSH/MySQL、未读取密码、未操作 Docker、未调用 LLM、未执行 gold SQL，未生成 eval/datasets/bird/exports/、正式预检查报告或 BIRD 分数。报告为 eval/reports/S2_STEP_8_6B2A.md；状态 ACCEPTED_2026-11-29，用户已验收。"
  - "Step 8.6b2b：用户明确批准后，真实只读连接 formula_1/student_club，首次预检查在写文件前拒绝 29 个类型文本 mismatch（16+13），根因为 JDBC 基础类型丢失 varchar 长度；新增评测专用 EvaluationColumnTypeEnricher 读取 information_schema.COLUMN_TYPE，不放宽预检查、不手改结果。第二次真实导出 PASS，生成五产物；formula_1=13 表/94 列/19 外键/93 描述/28 列 80 样例，student_club=8 表/48 列/8 外键/48 描述/37 列 106 样例，schema hash 分别为 84c7cfed... 和 aa5ae709...。11 项结构预检查全 PASS，20 题映射 10+10，独立复核 ARTIFACT_RECHECK=PASS；真实导出测试 1/1、类型/预检查专项 9/9；清理隧道和两份临时密码后，无凭据全量 253 run / 0 failures / 0 errors / 17 skipped。人读产物为 exports/README.md、exports/precheck-report.md、eval/reports/S2_STEP_8_6B2B.md；manifest 为 24,341 bytes、SHA-256=F3E301D1783144B1FF325D81EFD54E4ED6EE1B3FE793BE86620C3B732748FBA7。状态 ACCEPTED_2026-11-29，用户已验收；未进入 Step 8.7，formal_acceptance 保持 false。"
  - "Step 8.7a：新增离线校验器 eval/scripts/verify-bird-s2.ps1 和 verification/s2-install-check.json；锁定 3 个输入、5 份机器产物、3 份人类文档的大小/SHA-256，校验 20 题 10+10 映射、两个 Schema 结构/hash/表集合、四工具契约、敏感字段和题面/evidence 泄漏；首次 12/14 因 listTables 空参数绑定和篡改临时父目录清理问题失败，修复后 14/14 PASS；篡改副本单字节后子校验退出 1、machine_artifacts.integrity 失败；连续两次输出 8,051 bytes 且 SHA-256=D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875 完全一致；报告为 eval/reports/S2_STEP_8_7A.md，用户已验收。未连接 SSH/MySQL、未操作 Docker、未调用 LLM、未运行 BIRD 题目或 gold SQL。"
pending_confirmation: null
approved_scope: "Step 1.1 及用户要求重试后的官方直连只读核实：访问官方 BIRD 站点、GitHub、Hugging Face API、Docker Hub 和 OCI registry；只读取小体积标注/Schema 元数据并在内存复算 hash，不落盘数据、不拉取镜像层、不连接数据库、不执行 DDL/DML、不修改 Java 或评测脚本。Step 1.2：仅新增 eval/datasets/bird/manifest.json 并更新本交接记录；不下载数据、不拉取镜像层、不连接数据库、不选择 20 题、不修改 Java/脚本。Step 2.2d：用户明确批准执行持久隔离目标；已创建专用网络、命名数据卷、持久容器、loopback 端口和只读账号，未修改 Java、未接入 LLM、未选题、未接触管理库 13306；用户验收通过后，仅按明确名称清理失败容器 bird_formula1_eval 和失败卷 bird_minidev_formula1_data，不执行批量删除或 prune。Step 2.2e：用户回复「下一步」批准执行 Java 接入测试；仅新增 eval/targets 下的目标/注册表/只读连接池、一个聚焦 JDBC 测试和脱敏报告，未修改主 DataSource、DodoAgent、ReadOnlyQueryRunner、SchemaProvider 或 application.yml。Step 4.2a：用户明确回复「批准仅执行 Step 4.2a。请严格保持不连库、不改主业务入口的边界」，仅新增评测专用目标池/查询/自省组件及纯单测，未连接 BIRD、未建立 SSH 隧道、未读取密码、未执行 SQL、未修改业务入口或 application.yml。"
step_3_1_approved_scope: "用户回复「下一步」批准执行 Step 3.1；仅新增/修改 eval.targets 下的 EvaluationSchemaRef、EvaluationTarget、EvaluationTargetRegistry 和测试；未连接数据库、未建 SSH 隧道、未修改主 DataSource、DodoAgent、ReadOnlyQueryRunner、SchemaProvider 或 application.yml，未选题、未拉取 student_club。"
step_3_2_approved_scope: "用户明确回复「批准 Step 3.2」，要求严格执行方案并彻底清理临时密码文件；仅建立 127.0.0.1:13307 SSH 本机转发、临时复制只读密码、运行现有 JDBC/全量测试和服务器 smoke；未修改生产代码、未导入数据、未执行 DDL/DML、未重跑初始化脚本、未删除容器/镜像/卷。"
step_4_2b_approved_scope: "用户回复「下一步」，批准执行 Step 4.2b；仅通过 127.0.0.1:13307 SSH 本机转发连接 formula_1，临时复制只读密码并运行真实聚焦/全量测试；不访问管理库 13306，不重跑初始化脚本，不执行 DDL/DML，不改 Docker/端口/容器/镜像/数据卷，不接入 AgentController/DodoAgent/LLM，不选题，不拉取 student_club，不跑正式 20 题。测试后必须停止隧道、按明确单文件路径清理临时凭据。"
step_5_1_approved_scope: "用户查看 Step 5 方案后回复「下一步」，批准执行 Step 5.1；仅实现评测 Schema 快照、确定性 hash、复合缓存键、目标表名规范化、评测专用内存缓存和绑定快照的 BirdSchemaProvider，并运行无数据库单测/全量测试；不连接 formula_1、不建 SSH 隧道、不读取密码、不下载数据、不调用 LLM、不采集样例值、不修改 SchemaProvider 接口、主 DataSource、DodoAgent、AgentController 或 application.yml。"
step_5_3a_approved_scope: "用户明确回复「批准 Step 5.3a」；仅新增环境门控的真实只读列级一致性测试和报告，通过只绑定 127.0.0.1:13307 的 SSH 转发读取 formula_1 的 information_schema 元数据；不执行 DDL/DML、不采集业务行或样例值、不访问管理库 13306、不连接第二个 db_id、不修改生产代码、Docker、主 DataSource、Runner 或 Prompt。测试后必须关闭隧道并按明确单文件路径清理本地及服务器临时密码文件。"
step_5_3b1_approved_scope: "用户明确回复「批准 Step 5.3b1」；仅实现受控目标样例预算策略、评测专用样例采集器、独立快照 policy 和 EvaluationSchemaService 装配，并运行 Mock JDBC 单测/全量测试；不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不采集或保存真实 formula_1 样例值、不允许官方 rawExamples 进入 Mschema/Prompt、不修改业务 MschemaIntrospector/SchemaProvider 接口/主 DataSource/application.yml/DodoAgent/AgentController、不进入 Step 5.3b2、第二个 db_id、Runner 或正式 20 题。"
step_5_3b2_approved_scope: "用户明确回复「批准 Step 5.3b2」；仅新增环境门控的真实只读受控样例测试和报告，通过只绑定 127.0.0.1:13307 的 SSH 转发连接 formula_1；使用 bird_ro 只读账号和默认样例预算；不执行 DDL/DML、不导入数据、不读取 gold/参考 SQL、不访问管理库 13306、不连接第二个 db_id、不修改生产代码、Docker、主 DataSource、SchemaProvider 接口、Runner 或 Prompt；测试后必须关闭隧道并按明确单文件路径清理本地及服务器临时密码文件。"
step_6_2_approved_scope: "用户明确回复「批准执行 Step 6.2」；仅允许为 MschemaCacheService 增加 provider 条件装配、读取 collect-examples 并默认 false，为 MschemaIntrospector 增加显式 collectExamples 重载，更新本地 application.yml，新增无数据库策略测试、报告和交接记录；不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL，不修改主 DataSource、DodoAgent、SchemaProvider 接口、Runner、Prompt 或评测目标，不进入第二个 db_id、正式 20 题或 Step 7。"
step_6_3a_approved_scope: "用户明确回复「批准 Step 6.3a」；仅允许新增独立 BirdPrompt/BirdPromptBuilder、无数据库隔离测试、合成提示词预览、报告和交接记录；不修改业务 SystemPrompt、DodoAgent、SchemaCatalogService、MschemaCacheService、application.yml、主 DataSource、Runner 或评测目标，不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL，不创建 benchmark-bird.yaml，不进入 Step 7。"
step_6_3b_approved_scope: "用户明确回复「批准 Step 6.3b」；仅允许修改 BirdPromptBuilder、同步 BirdPromptIsolationTest 的契约版本断言、新增 BirdPromptInputBoundaryTest、报告和交接记录；不修改 BirdPrompt 记录结构、BirdSchemaProvider、EvaluationSchemaService、业务 SystemPrompt、DodoAgent、application.yml、主 DataSource、Runner 或评测目标；不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL，不创建 benchmark-bird.yaml，不进入 Step 7。"
step_7_1_approved_scope: "用户明确回复「批准 Step 7.1」；仅允许新增 eval/config/benchmark-bird.yaml、BenchmarkBirdConfig、BenchmarkBirdConfigLoader、BenchmarkBirdConfigTest、报告和交接记录；配置只声明评测目标策略，不携带 JDBC URL、账号、密码或 API Key；不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不接入 Runner/Prompt，不修改 SystemPrompt、DodoAgent、application.yml、主 DataSource、SqlSafetyGuard、SchemaCatalogService、EvaluationTargetRegistry 或业务入口，不进入 Step 7.2、第二个 db_id 或正式 20 题。"
step_7_2a_approved_scope: "用户明确回复「批准 Step 7.2a」；仅允许新增 eval.agent 下的 BirdEvaluationToolset、BirdEvaluationSqlRenderer、对应无数据库测试、报告和交接记录；只构造 BIRD 专用四工具集，绑定单一 Schema 快照和显式评测目标查询链；不注册 Spring Bean、不接入 Agent/LLM/Runner、不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不修改 DodoAgent、AgentController、SystemPrompt、application.yml、业务工具、主 DataSource、SchemaCatalogService、EvaluationTargetRegistry 或业务入口，不进入 Step 7.2b、第二个 db_id 或正式 20 题。"
step_7_2b1_approved_scope: "用户明确回复「批准 Step 7.2b1」；仅允许新增 eval.agent 下的 BirdEvaluationAgentFactory、对应无 LLM/无数据库测试、报告和交接记录；只装配独立 ReactAgent，绑定 BIRD 提示词、四工具和单一 Schema 快照，显式关闭 session/trace/askUser，不设置 dataSource 或 deferredTools；不调用模型推理、不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不修改 DodoAgent、AgentController、SystemPrompt、application.yml、业务工具、主 DataSource、Runner 或业务入口，不进入真实模型冒烟、第二个 db_id 或正式 20 题。"
step_7_2b2_approved_scope: "用户明确回复「批准执行 Step 7.2b2」；仅允许新增环境门控的真实模型单题冒烟测试、报告和交接记录；只使用一题、最多 4 个 Agent 轮次、合成 formula_1 形状快照和真实 DeepSeek ChatModel；凭据仅从环境变量或现有安全配置注入，不打印、不落盘；数据库 opener 固定 DB_DISABLED，Explain/Runner 使用测试替身；不连接 MySQL、不建 SSH 隧道、不操作 Docker、不访问管理库、不读取 gold、不接入 Runner、不产生正式 EX，不进入第二个 db_id、20 题或 Step 8。"
step_8_1_approved_scope: "用户明确回复「批准执行 Step 8.1」；仅允许静态审计锁定官方 mysql.json 中的 student_club，并新增审计测试、报告和交接记录；不连接数据库、不建 SSH 隧道、不读取只读密码、不操作 Docker、不下载 annotations、不调用 LLM、不运行 SQL、不修改生产代码、EvaluationTargetRegistry、benchmark-bird.yaml、业务配置或主 DataSource，不选择 20 题，不进入 Step 8.2。"
step_8_2_approved_scope: "用户明确回复「批准执行 Step 8.2」；仅允许通过服务器只读预检和 dockerproxy.net 按锁定 amd64 digest 拉取 student_club 镜像，并用 --rm --network none --read-only --entrypoint /bin/sh 临时探针检查镜像元数据、seed hash/gzip、数据库名和 CREATE TABLE 表名集合；不启动 MySQL、不运行默认 bootstrap、不建持久容器、卷、网络、端口或数据库账号、不执行 SQL、不修改 formula_1 目标、不下载 annotations、不选题、不修改 Java 或进入 Step 8.3。"
step_8_3a_approved_scope: "用户明确回复「批准执行 Step 8.3a」；仅允许新增 student_club 专用初始化脚本、扩展 bird-target-smoke.py 的双目标 profile、运行不连库的静态/语法/profile 校验、更新报告和交接记录；不连接 SSH/MySQL、不读取密码、不操作 Docker、不创建容器/卷/网络/端口/账号、不执行 SQL、不修改 formula_1 初始化脚本/目标、不修改 Java、EvaluationTargetRegistry 或 benchmark-bird.yaml，不下载 annotations、不选题、不进入 Step 8.3b。"
step_8_3b1_approved_scope: "用户明确回复「批准执行 Step 8.3b1」；仅允许在 lavm-h22qo14fh5 上按锁定 amd64 镜像创建 student_club 专用网络、命名卷、容器和 127.0.0.1:13308 端口，布置已锁定配置/初始化/smoke 资产和本地随机 secret，导入锁定 seed，完成首轮真实元数据/只读授权/隔离核验并更新报告和交接记录；不修改 formula_1 容器/卷/端口/账号，不访问管理库 13306，不修改 Java/EvaluationTargetRegistry/benchmark-bird.yaml/application.yml/主 DataSource，不下载 annotations、不选题、不调用 LLM、不执行 EX，不测试重启持久性（留给 8.3b2）。"
step_8_3b2a_approved_scope: "用户回复「下一步」，按当前方案解释为仅批准 Step 8.3b2a 只读基线；允许在服务器创建 /opt/dii-eval/evidence/step-8.3b2/before/，读取容器/卷/网络/端口状态，运行 student_club 只读 smoke 和 information_schema 元数据采集，记录行数/checksum/授权/隔离并下载证据；不执行 docker stop/start、不导入 seed、不执行 DDL/DML、不停止 formula_1 或管理 MySQL、不修改 Java/配置/主 DataSource，不进入 8.3b2b。"
step_8_3b2b_approved_scope: "用户明确回复「批准执行 Step 8.3b2b」；仅允许对 bird_studentclub_eval_v2 执行一次 docker stop --time 30 和一次 docker start，采集 after 证据并比较同一容器、同一命名卷上的 row_counts/checksum/metadata/授权/隔离；不重建容器、不重新导入 seed、不访问管理库 13306、不操作 formula_1、不修改 Java/配置/主 DataSource，不执行 prune/rm，不进入 8.3b2c。"
step_8_3b2c_approved_scope: "用户明确回复「批准执行 Step 8.3b2c」；仅允许新增 S2_STEP_8_3B2.md 和 S2_STEP_8_3.md、更新 eval/datasets/bird/manifest.json 的 student_club 持久性状态与证据字段、更新本交接记录；不连接 SSH/MySQL、不操作 Docker、不改 Java/注册表/配置/主 DataSource，不下载 annotations、不选题、不调用 LLM、不执行 EX，不进入 8.4。"
step_8_4a_approved_scope: "用户明确回复「批准执行 Step 8.4a」；仅允许无数据库地扩展 EvaluationTargetRegistry、BenchmarkBirdConfig、BenchmarkBirdConfigLoader、benchmark-bird.yaml、BirdEvaluationAgentFactory、BirdEvaluationToolset 及相关测试和报告；允许按 Schema 快照 db_id 绑定 formula_1 或 student_club 并 fail-closed 拒绝错配；不连接 SSH/MySQL、不读取密码、不操作 Docker、不调用 LLM、不下载 annotations、不选题、不执行 SQL、不修改业务 DataSource/DodoAgent/application.yml，不进入 8.4b。"
step_8_4b_approved_scope: "用户明确回复「批准执行 Step 8.4b」；仅允许新增环境门控的双目标真实 Java/JDBC 冒烟测试和报告，通过只绑定 127.0.0.1 的 SSH 双端口转发连接 formula_1(13307) 与 student_club(13308)；允许临时读取两个 bird_ro 密码文件、验证真实元数据/只读拒绝/跨目标隔离/交替与并发查询，并在结束后关闭隧道、逐个删除两端临时密码文件；不修改生产代码、application.yml、DodoAgent、主 DataSource、SqlSafetyGuard、benchmark-bird.yaml 或 Docker 容器/卷/网络；不调用 LLM、不下载 annotations、不选题、不执行正式 BIRD 评分，不进入 Step 8.5。"
step_8_5a_approved_scope: "用户明确回复「批准执行 Step 8.5a」；仅允许按锁定 HF revision 下载 data/mini_dev_mysql.jsonl，先写 target 临时文件并校验大小/SHA-256，再落到 eval/datasets/bird/annotations/mini_dev_mysql.jsonl；允许解析 JSONL、统计题号/db_id/evidence/难度、计算无正文内容 hash、生成审计 JSON 和报告、更新 manifest 与交接记录；不选择 20 题、不生成 subset-20.jsonl、不连接 SSH/MySQL、不操作 Docker、不调用 LLM、不执行 gold SQL、不修改 Java/配置/主 DataSource，不进入 Step 8.5b。"
step_8_5b1_approved_scope: "用户明确回复「批准执行 Step 8.5b1」；仅允许读取锁定 annotations 的 question_id/db_id/question/evidence/difficulty，不使用参考 SQL，不调用模型；按固定 seed 和分层哈希生成 formula_1 10 题 + student_club 10 题候选，生成 target 候选 JSONL 和审核报告、更新交接记录；不创建正式 subset-20.jsonl、不修改 manifest 选题状态、不连接数据库、不操作 Docker、不调用 LLM、不执行 gold SQL、不修改 Java/配置/主 DataSource，不进入 Step 8.5b2。"
step_8_5b2_approved_scope: "用户明确回复「批准执行 Step 8.5b2」；仅允许把已验收候选原样冻结为 eval/datasets/bird/subset-20.jsonl，更新 eval/datasets/bird/manifest.json 的选题/冻结/映射/指纹字段，新增 Step 8.5b2 报告并更新本交接记录；不重新选题、不改题目或 evidence、不在子集或 manifest 中加入参考 SQL，不导出 Schema、不连接数据库、不操作 Docker、不调用 LLM、不执行 gold SQL、不修改 Java/配置/主 DataSource，不进入 Step 8.6。"
step_8_6a_approved_scope: "用户明确回复「批准执行 Step 8.6a」；按上一段实际执行边界，仅允许新增无数据库的 BIRD 评测产物导出器、对应专项测试、日志、报告和交接记录；只构造 Schema 快照、四工具 Schema、20 题目标映射的安全确定性导出能力；不连接 SSH/MySQL、不读取密码、不操作 Docker、不调用 LLM、不执行 gold SQL、不修改业务入口/主 DataSource/EvaluationTargetRegistry/benchmark-bird.yaml，不生成真实双库导出或预检查报告，不进入 Step 8.6b。"
step_8_6b1_approved_scope: "用户明确回复「批准执行 Step 8.6b1」；仅允许新增无数据库的 20 题锁定子集读取器、双目标 Bundle 导出编排器、对应专项测试、日志、报告和交接记录；允许读取已冻结 subset-20.jsonl、使用两个已校验 Schema 快照和真实四工具定义，在临时目录验证五个产物、确定性、目标映射和安全拒绝边界；不连接 SSH/MySQL、不读取密码、不操作 Docker、不调用 LLM、不执行 gold SQL、不修改业务入口/主 DataSource/EvaluationTargetRegistry/benchmark-bird.yaml，不生成正式 eval/datasets/bird/exports/ 或真实双库预检查，不进入 Step 8.6b2。"
step_8_6b2a_approved_scope: "用户明确回复「批准执行 Step 8.6b2a」；仅允许在无数据库边界内新增真实导出前的官方 Schema 预检查、环境门控的 JDBC 真实导出入口、PowerShell 启动脚本、专项测试、日志、报告和交接记录；允许对照锁定 mysql.json 检查目标表/字段集合、规范化类型、主外键、字段描述、artifact policy、引擎版本和受控样例预算；不建立 SSH 隧道、不连接 MySQL、不读取密码文件、不操作 Docker、不调用 LLM、不执行 SQL/gold SQL、不生成 eval/datasets/bird/exports/ 或正式双库产物，不进入 Step 8.6b2b。"
step_8_6b2b_approved_scope: "用户明确回复「批准执行 Step 8.6b2b」；仅允许通过只绑定本机的 SSH 双端口转发，对 formula_1 与 student_club 执行真实只读连接、锁定 Schema/子集读取、双目标官方 Schema 对齐预检查、五产物正式导出、只读复核、文档/manifest/交接记录更新、隧道关闭和精确临时文件清理；允许临时读取两个只读密码并运行无凭据全量测试；不调用 LLM、不运行 BIRD 题目、不执行 gold SQL、不生成 EX 或正式分数，不修改业务入口、application.yml、DodoAgent、主 DataSource、SchemaCatalogService、benchmark-bird.yaml 或 Docker 资源，不覆盖已有五产物，不进入 Step 8.7。"
step_8_7a_approved_scope: "用户明确回复「批准执行 Step 8.7a」；仅允许离线校验锁定输入、五份机器产物、三份人类文档、20 题目标映射、四工具契约、敏感字段和题面/evidence 泄漏，允许在 target 临时副本中执行单字节篡改测试和确定性双跑，允许新增校验脚本、verification/README.md、S2_STEP_8_7A.md 并更新本交接记录；不建立 SSH 隧道、不连接 MySQL、不操作 Docker、不调用 LLM、不运行 BIRD 题目、不执行 gold SQL、不生成 EX 或正式分数，不修改五份机器产物、三份人类文档、manifest.json、benchmark-bird.yaml、生产代码、业务 DataSource 或 Docker 资源，不执行 Step 8.7b 或 8.7c。"
step_8_7b1_approved_scope: "用户明确回复「批准执行 Step 8.7b1」；仅允许新增 S2FinalIsolationJdbcSmokeTest 测试类，在 JDK 21 下执行无数据库 test-compile，清空 BIRD_EVAL_* 后执行 6 个环境门控测试并做静态边界检查，更新本交接记录；不建立 SSH 隧道、不连接 MySQL、不读取密码文件、不操作 Docker、不调用 LLM、不运行 BIRD 题目、不执行 gold SQL、不生成 EX 或正式分数；不修改五份机器产物、三份人类文档、manifest.json、benchmark-bird.yaml、生产代码、主 DataSource 或 Docker 资源；不执行 Step 8.7b2、8.7b3 或 8.7c。"
step_8_7b2_approved_scope: "用户明确回复「批准执行 Step 8.7b2。多线程真实并发与业务库绝缘测试非常关键，请严格执行。跑完压测并完成彻底清理后，停下等验收。」；仅批准真实只读连接 formula_1/student_club、建立 127.0.0.1:13307/13308 SSH 双端口转发、临时读取两个 bird_ro 密码、运行 S2FinalIsolationJdbcSmokeTest 的 6 个真实测试、清理隧道/凭据/环境变量，并在清理后执行无凭据全量测试；不修改生产代码、主 DataSource、application.yml、DodoAgent、SchemaCatalogService、benchmark-bird.yaml 或 Docker 资源；不调用 LLM、不运行 BIRD 20 题、不执行 gold SQL、不生成 EX 或正式分数；不执行 Step 8.7b3 或 8.7c。"
step_8_7c_approved_scope: "用户明确回复「批准执行 Step 8.7c。报告口径非常透明，把 EXPLAIN 兜底逻辑和 S1 遗留问题明确列出是对交付质量负责。请严格执行并重新跑完 14 项离线校验，完成后展示最终文件清单，停下等我做 S2 最终宣判。」；仅批准离线收口：更新 S2 最终报告、机器可读验收 JSON、manifest、三份人类文档、verification/README、校验器预期 hash、s2-install-check 和交接记录；允许在 target 下写证据日志；不建立 SSH 隧道、不连接 MySQL、不操作 Docker、不调用 LLM、不运行 BIRD 20 题、不执行 gold SQL、不生成 EX 或正式分数；不修改五份机器产物、benchmark-bird.yaml、生产 Java、主 DataSource 或 Docker 资源；不把 S2 标为 DONE 或 formal_acceptance=true。"
step_8_approval_history:
  - "2026-11-28：用户批准执行 Step 8.1，仅做 student_club 官方 Schema 静态审计。"
  - "2026-11-28：用户批准执行 Step 8.2，仅拉取锁定镜像并做无 MySQL 的静态检查。"
  - "2026-11-28：用户批准执行 Step 8.3a，仅做 student_club 初始化与 smoke 资产的无数据库实现和静态验证。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.3a」，验收无数据库脚本和静态验证结果，不覆盖 student_club 运行目标。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.3b1」，据此执行 student_club 真实创建、导入和首轮核验；本步完成后等待验收，不自动进入 8.3b2。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.3b1」，据此将 Step 8.3b1 标记为 ACCEPTED 并加入 confirmed_steps；持久性仍属未执行的 Step 8.3b2。"
  - "2026-11-28：用户回复「下一步」，按方案仅批准 Step 8.3b2a 只读重启前基线；不包含 stop/start，8.3b2b 仍需单独批准。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.3b2a」，据此将 Step 8.3b2a 标记为 ACCEPTED 并加入 confirmed_steps；该验收不覆盖 stop/start 持久性。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.3b2b」，据此仅执行一次 student_club 目标容器 stop/start；完成后等待验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.3b2b」，据此将 Step 8.3b2b 标记为 ACCEPTED 并加入 confirmed_steps；manifest persistence 仍待 8.3b2c 更新。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.3b2c」，据此生成报告并更新 manifest 持久性字段；完成后等待验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.3b2c」，据此将 Step 8.3b2c 标记为 ACCEPTED 并加入 confirmed_steps；Step 8.3 完成。该验收不覆盖 Step 8.4、20 题或正式 BIRD 评分。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.4a」，据此仅执行无数据库双目标注册、配置、Agent/工具集绑定和单测；不连接 SSH/MySQL、不操作 Docker、不调用 LLM、不下载 annotations、不选题；完成后等待验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.4a」，据此将 Step 8.4a 标记为 ACCEPTED 并加入 confirmed_steps；不表示 Step 8.4b、annotations、20 题或正式 BIRD 评分完成。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.4b」，据此执行真实双目标 Java/JDBC 只读验证；完成后状态为 EXECUTED_PENDING_HUMAN，等待用户验收，不自动进入 Step 8.5。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.4b」，据此将 Step 8.4b 标记为 ACCEPTED 并加入 confirmed_steps；Step 8.4 完成。该验收不覆盖 annotations、20 题或正式 BIRD 评分。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.5a」，据此仅下载并审计 annotations；不选题、不连库、不调用 LLM；完成后等待验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.5a」，据此将 Step 8.5a 标记为 ACCEPTED 并加入 confirmed_steps；Step 8.5 仍进行中，8.5b 未批准。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.5b1」，据此生成 10+10 候选和审核报告；不冻结正式子集、不使用参考 SQL、不调用模型；完成后等待验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.5b1」，据此将 Step 8.5b1 标记为 ACCEPTED 并加入 confirmed_steps；该验收只覆盖候选生成和审核材料，不覆盖正式 subset-20.jsonl 冻结或正式 BIRD 评分。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.5b2」，据此冻结正式 20 题子集、更新 manifest 和交接记录；完成后等待验收，不进入 Step 8.6。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.5b2」，据此将 Step 8.5b2 标记为 ACCEPTED 并加入 confirmed_steps；Step 8.5b 与 Step 8.5 的组成子步均已完成。该验收不覆盖 Step 8.6、Step 8.7 或正式 BIRD 评分。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.6a」，据此仅执行无数据库导出器、专项测试、报告和交接记录；批准不包含真实双库导出、SSH/MySQL、Docker、LLM、gold SQL 或正式 BIRD 评分；完成后等待验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 8.6a」，据此将 Step 8.6a 标记为 ACCEPTED 并加入 confirmed_steps；该验收覆盖无数据库导出器、专项/全量测试、报告和交接记录，不覆盖 Step 8.6b、真实双库导出、20 题预检查或正式 BIRD 评分。"
  - "2026-11-28：用户明确回复「批准执行 Step 8.6b1」，据此仅执行无数据库 Bundle 导出编排、专项测试、报告和交接记录；不包含真实双库导出、SSH/MySQL、Docker、LLM、gold SQL 或正式 BIRD 评分；完成后等待验收，不进入 Step 8.6b2。"
  - "2026-11-28：用户回复「下一步」。按本项目此前对无歧义「下一步」的惯例，解释为验收 Step 8.6b1；该解释不扩展到真实双库导出或 Step 8.6b2 的执行批准。"
  - "2026-11-29：用户明确回复「批准执行 Step 8.6b2a」，据此仅执行无数据库预检查、环境门控运行入口、PowerShell 启动脚本、测试、报告和交接记录；不包含 SSH/MySQL、Docker、密码读取、LLM、SQL/gold SQL 或真实双库导出；完成后等待验收，不进入 Step 8.6b2b。"
  - "2026-11-29：用户明确回复「验收通过 Step 8.6b2a。代码和运行入口准备得很充分」，据此将 Step 8.6b2a 标记为 ACCEPTED 并加入 confirmed_steps；该验收不覆盖真实双库导出或 Step 8.6b2b。"
  - "2026-11-29：用户明确回复「批准执行 Step 8.6b2b。请严格执行双库真实只读导出，确保 precheck 全绿且不遗漏任何 mismatch。跑完导出和清理后，展示最终产物结构并停下等验收。」，据此执行真实只读导出、复核、清理和全量测试；完成后状态为 EXECUTED_PENDING_HUMAN_ACCEPTANCE_2026-11-29，等待验收，不进入 Step 8.7。"
  - "2026-11-29：用户明确回复「验收通过 Step 8.6b2b。真实双库导出非常成功，拦截并修复 JDBC 类型差异的操作极其专业。请展示 Step 8.7（最终隔离验证与 S2 总交付验收）的具体方案，等待批准。」，据此将 Step 8.6b2b 标记为 ACCEPTED 并加入 confirmed_steps；该验收只覆盖 8.6b2b，不表示 Step 8.7 或 S2 已完成。"
  - "2026-11-29：用户明确回复「批准执行 Step 8.7a」，据此执行离线安装包完整性、20 题映射、敏感字段/泄漏扫描、篡改测试、确定性双跑、说明文档和交接记录更新；不连接 SSH/MySQL、不操作 Docker、不调用 LLM、不运行 BIRD 题目或 gold SQL；完成后状态为 EXECUTED_PENDING_HUMAN_ACCEPTANCE_2026-11-29，等待验收，不进入 Step 8.7b。"
  - "2026-11-29：用户明确回复「验收通过 Step 8.7a」，据此将 Step 8.7a 标记为 ACCEPTED 并加入 confirmed_steps；该验收只覆盖离线安装校验、20 题映射、篡改测试、确定性双跑、说明文档和交接记录，不表示 Step 8.7b、8.7c 或 S2 总验收完成。"
  - "2026-11-29：用户明确回复「批准执行 Step 8.7b1」，据此仅新增最终隔离测试类、JDK 21 无数据库编译、清空 BIRD_EVAL_* 后的门控测试、静态检查和交接记录更新；完成后状态为 EXECUTED_PENDING_HUMAN_ACCEPTANCE_2026-11-29，等待验收，不进入 8.7b2。"
  - "2026-11-29：用户明确回复「验收通过 Step 8.7b1。环境门控和编译验证做得很到位。请展示 Step 8.7b2（真实双库连接并发压测）的具体方案，等待批准。」，据此将 Step 8.7b1 标记为 ACCEPTED 并加入 confirmed_steps；该验收只覆盖测试类、JDK 21 编译、门控测试、静态检查和交接记录，不表示真实双库隔离通过，也不批准 8.7b2 执行。"
  - "2026-11-29：用户明确回复「批准执行 Step 8.7b2。多线程真实并发与业务库绝缘测试非常关键，请严格执行。跑完压测并完成彻底清理后，停下等验收。」，据此执行真实双库只读连接、6 个最终隔离测试、清理和无凭据全量回归；完成后状态为 EXECUTED_PENDING_HUMAN_ACCEPTANCE_2026-11-29，等待验收，不进入 8.7b3。"
  - "2026-11-29：用户明确回复「验收通过 Step 8.7b2。并发压测和业务库绝缘非常完美。请在接下来的 Step 8.7c 中，务必把这个 EXPLAIN fail-open 但被数据库权限兜底的逻辑，作为已知设计或待优化项（留给 S3）明确写进最终交付文档里，保持绝对的透明。请展示 Step 8.7c（S2 最终交付与封箱报告）的具体方案，等待批准」，据此将 Step 8.7b2 标记为 ACCEPTED 并加入 confirmed_steps；该验收只覆盖真实 6/6、清理和全量回归，不执行 8.7c。"
  - "2026-11-29：用户明确回复「批准执行 Step 8.7c。报告口径非常透明，把 EXPLAIN 兜底逻辑和 S1 遗留问题明确列出是对交付质量负责。请严格执行并重新跑完 14 项离线校验，完成后展示最终文件清单，停下等我做 S2 最终宣判。」；据此执行文档收口、manifest/三份人类文档更新、14 项离线校验确定性双跑、最终报告与验收 JSON 生成；完成后状态为 EXECUTED_PENDING_HUMAN_ACCEPTANCE，等待 S2 最终宣判。"
  - "2026-11-29：用户明确回复「验收通过 S2。S2 正式结案。」，据此完成 S2 最终结案：engineering_status=DONE、formal_acceptance=true、accepted_by_user=true，Step 8.7c 和 Step 8.7 加入 confirmed_steps；同步更新最终报告、验收 JSON、manifest、三份人类文档、校验器和 0.5 状态表。"
last_user_confirmation: "2026-11-29：用户明确回复「验收通过 S2。S2 正式结案。」；据此将 S2 标记为 DONE，formal_acceptance=true、accepted_by_user=true，Step 8.7c 和 Step 8.7 加入 confirmed_steps，并更新 docs/EVALUATION_TASKS.md 的 0.5 状态表。"
last_user_confirmation_history:
  last_user_confirmation: "2026-11-27：用户验收 Step 2.2d 并批准精准清理；随后回复「下一步」，批准执行 Step 2.2e Java 接入测试；完成测试后用户再次回复「下一步」，据此将 Step 2.2e 记为验收通过，并批准展示 Step 3 方案；随后回复「下一步」，批准执行 Step 3.1；完成纯单测后再次回复「下一步」，据此验收 Step 3.1 并进入 Step 3.2 方案展示；随后明确回复「批准 Step 3.2」，并强调测试后彻底清理临时密码文件；Step 3.2 执行完成后用户再次回复「下一步」，据此验收 Step 3.2；随后明确批准 Step 4.1 并限定只做无数据库单元测试；Step 4.1 完成后用户明确回复「验收通过 Step 4.1」，并要求展示 Step 4.2 方案、等待批准；随后明确回复「批准仅执行 Step 4.2a。请严格保持不连库、不改主业务入口的边界。跑完专项测试和全量测试后，展示结果并停下等验收。」；Step 4.2a 完成后用户明确回复「验收通过 Step 4.2a」，并要求展示 Step 4.2b 具体方案、等待批准；随后回复「下一步」，批准执行 Step 4.2b；Step 4.2b 完成后用户明确回复「验收通过 Step 4.2b」；随后查看 Step 5 方案并回复「下一步」，批准执行 Step 5.1；Step 5.1 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.1」；随后用户明确回复「批准 Step 5.2a」；Step 5.2a 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.2a」；随后用户明确回复「批准 Step 5.2b」；Step 5.2b 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.2b」；随后用户明确回复「批准 Step 5.2c」；Step 5.2c 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.2c」；随后用户明确回复「批准 Step 5.3a」；Step 5.3a 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.3a」；随后用户明确回复「批准 Step 5.3b1」；Step 5.3b1 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.3b1」；随后用户明确回复「批准 Step 5.3b2」；Step 5.3b2 完成后用户于 2026-11-28 明确回复「验收通过 Step 5.3b2」；Step 6.3a 完成后用户于 2026-11-28 明确回复「验收通过 Step 6.3a」；Step 6.3b 完成后用户于 2026-11-28 明确回复「验收通过 Step 6.3b」；随后用户明确回复「批准 Step 7.1」；Step 7.1 完成后用户于 2026-11-28 明确回复「验收通过 Step 7.1」；随后用户明确回复「批准 Step 7.2a」；Step 7.2a 完成后用户于 2026-11-28 明确回复「验收通过 Step 7.2a」；随后用户明确回复「批准 Step 7.2b1」；Step 7.2b1 完成后用户于 2026-11-28 明确回复「验收通过 Step 7.2b1」；随后用户明确回复「批准执行 Step 7.2b2」；Step 7.2b2 完成后用户于 2026-11-28 明确确认验收，并要求总结 Step 7 后自行提交 Git；随后用户验收 Step 8.3b2a 并明确回复「批准执行 Step 8.3b2b」，随后明确回复「验收通过 Step 8.3b2b」。"
  step_8_6b2a_approval: "2026-11-29：用户明确回复「批准执行 Step 8.6b2a」；仅批准官方 Schema 预检查、环境门控真实导出入口、PowerShell 启动脚本和对应无数据库测试，不批准真实双库导出或 Step 8.6b2b。"
  step_8_6b2a_acceptance: "2026-11-29：用户明确回复「验收通过 Step 8.6b2a」并评价代码与运行入口准备充分；仅验收无数据库预检查、运行入口、测试、报告和交接记录，不批准 Step 8.6b2b 的真实连接或导出。"
  step_8_6b2b_approval: "2026-11-29：用户明确回复「批准执行 Step 8.6b2b。请严格执行双库真实只读导出，确保 precheck 全绿且不遗漏任何 mismatch。跑完导出和清理后，展示最终产物结构并停下等验收。」；仅批准本步真实只读导出、复核、清理、测试和记录，不批准 Step 8.7、20 题运行、gold SQL、LLM 或正式评分。"
  step_8_6b2b_acceptance: "2026-11-29：用户明确回复「验收通过 Step 8.6b2b。真实双库导出非常成功，拦截并修复 JDBC 类型差异的操作极其专业。请展示 Step 8.7（最终隔离验证与 S2 总交付验收）的具体方案，等待批准。」；仅验收 8.6b2b，不表示 Step 8.7 或 S2 总验收通过。"
  step_8_7a_approval: "2026-11-29：用户明确回复「批准执行 Step 8.7a」；仅批准离线安装包校验、20 题映射、敏感字段/泄漏扫描、临时副本篡改测试、确定性双跑、verification/README.md、S2_STEP_8_7A.md 和交接记录更新；不批准 SSH/MySQL、Docker、LLM、BIRD 题目运行、gold SQL、EX 或正式评分，不批准修改五份机器产物、三份人类文档、manifest.json、benchmark-bird.yaml 或生产代码，不批准 Step 8.7b 或 8.7c。"
  step_8_7a_acceptance: "2026-11-29：用户明确回复「验收通过 Step 8.7a」；据此将 Step 8.7a 标记为 ACCEPTED 并加入 confirmed_steps。该验收只覆盖离线安装校验、20 题映射、篡改测试、确定性双跑、说明文档和交接记录，不覆盖 Step 8.7b、8.7c 或 S2 总验收。"
  step_8_7b1_approval: "2026-11-29：用户明确回复「批准执行 Step 8.7b1」；仅批准新增最终隔离测试类、JDK 21 无数据库编译、清空 BIRD_EVAL_* 后的门控测试、静态检查和交接记录更新；不批准 SSH/MySQL、密码文件读取、Docker、LLM、BIRD 题目运行、gold SQL、正式评分，不批准 8.7b2、8.7b3 或 8.7c。"
  step_8_7b1_acceptance: "2026-11-29：用户明确回复「验收通过 Step 8.7b1。环境门控和编译验证做得很到位。请展示 Step 8.7b2（真实双库连接并发压测）的具体方案，等待批准。」；据此将 Step 8.7b1 标记为 ACCEPTED 并加入 confirmed_steps。该验收只覆盖测试类、JDK 21 编译、门控测试、静态检查和交接记录，不覆盖真实双库隔离、8.7b2、8.7b3 或 8.7c。"
  step_8_7b2_approval: "2026-11-29：用户明确回复「批准执行 Step 8.7b2。多线程真实并发与业务库绝缘测试非常关键，请严格执行。跑完压测并完成彻底清理后，停下等验收。」；仅批准真实只读连接、6 个最终隔离测试、清理和无凭据全量回归，不批准 8.7b3、8.7c、LLM、20 题、gold SQL 或正式评分。"
  step_8_7b2_acceptance: "2026-11-29：用户明确回复「验收通过 Step 8.7b2。并发压测和业务库绝缘非常完美。请在接下来的 Step 8.7c 中，务必把这个 EXPLAIN fail-open 但被数据库权限兜底的逻辑，作为已知设计或待优化项（留给 S3）明确写进最终交付文档里，保持绝对的透明。请展示 Step 8.7c（S2 最终交付与封箱报告）的具体方案，等待批准」；据此将 Step 8.7b2 标记为 ACCEPTED 并加入 confirmed_steps。该验收不覆盖 8.7c 或 S2 总验收。"
  step_8_7c_approval: "2026-11-29：用户明确回复「批准执行 Step 8.7c。报告口径非常透明，把 EXPLAIN 兜底逻辑和 S1 遗留问题明确列出是对交付质量负责。请严格执行并重新跑完 14 项离线校验，完成后展示最终文件清单，停下等我做 S2 最终宣判。」；仅批准离线收口、文档/验收记录/14 项离线校验和交接记录更新，不批准连接数据库、SSH、Docker、LLM、BIRD 20 题、gold SQL、EX 或正式评分。"
  s2_acceptance: "2026-11-29：用户明确回复「验收通过 S2。S2 正式结案。」；S2 正式验收，保留 S2-C3 PARTIAL、EXPLAIN fail-open、BIRD 20 题/LLM/gold SQL/官方 EX 未运行等已知边界。"
step_5_2b_approved_scope: "用户明确回复「批准 Step 5.2b」；仅实现官方 Schema 严格解析模型/解析器、按物理 Mschema 的描述合并层及无数据库单测；不连接数据库、不建 SSH 隧道、不操作 Docker、不修改 SchemaProvider/EvaluationSchemaService/DodoAgent/AgentController/application.yml，不把官方示例写入 Mschema 或 Prompt。"
step_5_2c_approved_scope: "用户明确回复「批准 Step 5.2c」；仅实现锁定官方描述目录、描述型 Schema 快照、独立 artifact policy、hash/cache 隔离、Provider 输出集成及无数据库测试；不连接数据库、不建 SSH 隧道、不操作 Docker、不调用 LLM、不修改 SchemaProvider 接口、主 DataSource、application.yml、DodoAgent、AgentController、Runner、Prompt 或业务入口，不把官方示例写入 Mschema 或 Prompt。"
step_5_2a_approved_scope: "用户明确回复「批准 Step 5.2a」；仅按锁定 revision 下载一个官方 baseline_inference/schemas/mysql.json，校验大小/hash，保存到明确单文件路径，只读解析结构并更新 manifest/报告；不连接数据库、不建 SSH 隧道、不操作 Docker、不修改 Java、不采集或接入 Prompt 样例值、不接触 gold SQL。"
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
  - "2026-11-28：Step 5.3a 执行前只读确认服务器 hostname=lavm-h22qo14fh5、容器 bird_formula1_eval_v2 为 running、仅服务器 127.0.0.1:13307 监听、本机 13307 空闲；SSH 隧道只绑定本机 127.0.0.1:13307。"
  - "2026-11-28：Step 5.3a 无配置门控为 1 run / 0 failures / 0 errors / 1 skipped；真实聚焦测试为 1 run / 0 failures / 0 errors / 0 skipped，确认 database=formula_1、current_user 前缀 bird_ro@、连接只读、MySQL 8.4.0。"
  - "2026-11-28：Step 5.3a 真实只读结果：13 表/94 列/19 外键/93 条文字描述；94/94 COLUMN_TYPE 与官方 Schema 严格一致，类型分布 date=2、double=6、int=53、text=17、varchar(256)=16；schemaHash=a8ccbeb2e361b2e74cede80785ea0010506c2247dc4cff1f8f8f62345ea19b88；nullable 与 columnKeys 仅为观测记录。"
  - "2026-11-28：Step 5.3a 测试后本机 13307 已无监听，本地与服务器临时密码文件均复核不存在；随后在无 BIRD_EVAL_* 的独立进程完成全量测试 159 run / 0 failures / 0 errors / 10 skipped，跳过项未计为通过，git diff --check 通过。该测试完成时 Step 5.3a 保持 PENDING_HUMAN，随后用户另行验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.3a」，据此仅将真实只读列级核验、主外键一致性、官方类型一致性、描述型快照 hash、清理和全量测试结果记为 ACCEPTED；不表示 Step 5.3b、第二个 db_id、受控样例、Runner 或正式 20 题已完成。"
  - "2026-11-28：用户明确回复「批准 Step 5.3b1」；本步仅实现受控样例策略、采集器、独立快照 policy 和 Service 装配，全部使用 Mock JDBC 与合成 Schema，不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker。"
  - "2026-11-28：Step 5.3b1 清理 ColumnTarget 未使用字段并修正 EvaluationSchemaService 过期类注释后，最终聚焦测试 7 run / 0 failures / 0 errors / 0 skipped；EvaluationSamplePolicyTest 2、EvaluationSchemaSampleCollectorTest 4、EvaluationSchemaTargetSamplesIntegrationTest 1。"
  - "2026-11-28：Step 5.3b1 在确认 BIRD_EVAL_* 环境变量不存在的进程中完成全量测试 166 run / 0 failures / 0 errors / 10 skipped；10 个跳过项为 Formula1SchemaParityJdbcSmokeTest 1、Formula1PipelineSmokeTest 3、EvaluationTargetJdbcSmokeTest 2、TraceMigrationIntegrationTest 2、TraceWriteHealthProbeIntegrationTest 2，未将跳过计为通过。"
  - "2026-11-28：Step 5.3b1 的采集器只处理 VARCHAR/CHAR/ENUM/SET/TINYTEXT/TEXT/MEDIUMTEXT，按敏感词根跳过疑似列，使用确定性排序、DISTINCT + ORDER BY + LIMIT、只读连接、query timeout、max rows、trim/长度/控制字符清洗和全库预算；任一应采集列失败时整体失败。"
  - "2026-11-28：Step 5.3b1 证明三种快照的 schemaHash/cacheKey 不同且可同时缓存，Provider 可见目标样例和官方描述但不可见官方 rawExamples（Sepang 标记）；未采集任何真实 formula_1 样例值，测试通过不等于接入验收通过。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.3b1」，据此仅将 Mock JDBC 下的预算/过滤/清洗/fail-closed/快照隔离/Provider 输出及无数据库全量测试结果记为 ACCEPTED；不表示真实 formula_1 样例采集、第二个 db_id、Runner 或正式 20 题已完成。"
  - "2026-11-28：用户明确回复「批准 Step 5.3b2」；本步仅新增真实只读受控样例测试和报告，使用 127.0.0.1:13307 SSH 转发、bird_ro 只读账号和默认样例预算；不执行写操作、不读取 gold、不访问管理库 13306、不修改生产代码。"
  - "2026-11-28：Step 5.3b2 执行前只读确认服务器容器 bird_formula1_eval_v2 为 running、restart=unless-stopped、仅 127.0.0.1:13307->3306/tcp；本机 13307 空闲；服务器与本机临时密码文件均为 49 bytes，未打印内容。"
  - "2026-11-28：Step 5.3b2 无配置门控为 1 run / 0 failures / 0 errors / 1 skipped；真实聚焦测试为 1 run / 0 failures / 0 errors / 0 skipped，确认 database=formula_1、current_user 前缀 bird_ro@、连接只读、MySQL 8.4.0。"
  - "2026-11-28：Step 5.3b2 真实结果：schemaHash=ee552465c429e6653bb41c77ca882f3b6e69a6ff0585776dc8b72406ec78b16d；13 表/94 列/19 外键/93 条描述；33 个文本类候选列中 28 列有样例，共 80 个值，每列最多 3 个，单值最多 23 code points，耗时 20,585ms。"
  - "2026-11-28：Step 5.3b2 首次真实运行因测试自身把文本类列数写成 34 而失败（实际 33）。Step 5.3a 已实测 text=17、varchar(256)=16；仅修正测试预期并补充来源说明后重跑通过，生产代码未改。首次失败日志被成功运行覆盖，未单独保留文件。"
  - "2026-11-28：Step 5.3b2 对 circuits.name、constructors.name、drivers.surname、status.status 四列执行同 SQL 直接查询对照，样例列表完全一致；Provider 输出包含 Examples 和官方描述；metadata-only、描述型、描述加样例三种 schemaHash 不同，描述型与描述加样例 cacheKey 不同，缓存可取回同一快照。"
  - "2026-11-28：Step 5.3b2 测试后本机 13307 不再监听；本地与服务器临时密码文件均按明确单文件路径删除并复核不存在；容器仍 running、restart=unless-stopped、仅 127.0.0.1:13307->3306/tcp；未删除或修改容器、镜像、网络、数据卷，未执行 prune。"
  - "2026-11-28：Step 5.3b2 随后在无 BIRD_EVAL_*、无隧道进程完成全量测试 167 run / 0 failures / 0 errors / 11 skipped；11 个跳过项为 Formula1SchemaParityJdbcSmokeTest 1、Formula1TargetSamplesJdbcSmokeTest 1、Formula1PipelineSmokeTest 3、EvaluationTargetJdbcSmokeTest 2、TraceMigrationIntegrationTest 2、TraceWriteHealthProbeIntegrationTest 2；跳过项未计为通过，git diff --check 通过。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.3b2」，据此仅将真实 formula_1 受控样例采集、四列来源对照、预算/清洗/类型边界、hash/cache/Provider 输出、清理和无数据库全量测试结果记为 ACCEPTED；不表示第二个 db_id、Runner、Prompt 或正式 20 题已完成。"
  - "2026-11-28：用户明确回复「批准执行 Step 6.1」；本步仅新增隔离契约测试、静态审计报告并更新本交接记录，不修改生产代码、不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不接入 Runner/Prompt。"
  - "2026-11-28：Step 6.1 静态审计确认：application.yml 仍为 provider=yml；dodo_agentx.yml 含 Sakila 表、glossary 和业务相对时间口径；SystemPrompt 含 currentTime 规则；DodoAgent 常驻时间工具并注册业务 Schema/术语工具；sql/init.sql 含 agentx_*、sys_*、user_profile 等管理表。"
  - "2026-11-28：Step 6.1 还确认未修复风险：业务 MschemaIntrospector.collectExamplesAsync 的样例 SQL 为 SELECT DISTINCT ... LIMIT ...，不带数据范围条件；MschemaCacheService 使用固定 Redis key data-agent:mschema:schema，且该类为无条件 @Service、@PostConstruct 会 refresh。provider=yml 只控制 MschemaProvider，不会关闭缓存服务，因此启动时仍可能执行样例 SQL；不能写成业务样例已安全。"
  - "2026-11-28：Step 6.1 首次聚焦测试为 4 run / 2 failures / 0 errors / 0 skipped，失败均是测试自身断言过严（表清单带合成注释、缺失表提示带括号说明），生产代码未改；修正断言后聚焦测试为 4 run / 0 failures / 0 errors / 0 skipped。"
  - "2026-11-28：Step 6.1 在 BIRD_EVAL_ENV_ABSENT、本机 13307 未监听的环境中完成无数据库全量测试 171 run / 0 failures / 0 errors / 11 skipped；跳过项未计为通过。证据日志为 target/step-6.1-focused-first-failure.log（6,048 bytes，CE78ADD90E0B8327383EBEF8FF615DAC33BCF9BE696EC91D9ECE1DFD1DF3B4C6）、target/step-6.1-focused.log（2,827 bytes，05192ABFB2C409CE8F302FCBAD79A02C6F9D4D367A6C63FD758F4DC04C458F9C）和 target/step-6.1-full.log（57,989 bytes，A190FA608F058C1C4725CEC1DCFEF5A37B05C10A083140C0C60443AB8A2EF496）。"
  - "2026-11-28：Step 6.1 报告为 eval/reports/S2_STEP_6_1.md（8,918 bytes，15B18C3BC54FC02D55B94984A9A45D8DE789A010E5538869D201D07CE59E406F）；隔离契约测试文件为 8,093 bytes，SHA-256=F70AECD2ACD3D096FC5D73906FB00F5C60C8D0E5944F9311A6C3DBA4E7DF569D；git diff --check 通过，仅有 LF/CRLF 提示。"
  - "2026-11-28：用户明确回复「验收通过 Step 6.1」，据此仅将静态审计、合成 13 表 formula_1 SchemaProvider 隔离契约、测试结果和风险记录记为 ACCEPTED；不表示 DodoAgent 已接入 BIRD，也不表示业务 MSchema 样例风险已修复。"
  - "2026-11-28：复核时更正 Step 6.1 的一处审计表述：MschemaCacheService 是无条件 @Service，@PostConstruct 会执行 refresh；provider=yml 只控制 MschemaProvider，不能关闭缓存服务的启动自省和样例采集。该更正不改变测试结果，但说明样例风险路径是活跃的，Step 6.2 应优先收口。"
  - "2026-11-28：用户明确回复「批准执行 Step 6.2」；本步仅修改业务 MSchema 缓存/自省策略、本地配置、无数据库测试、报告和本交接记录，不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不修改主 DataSource、DodoAgent、SchemaProvider 接口、Runner、Prompt 或评测目标。"
  - "2026-11-28：Step 6.2 已为 MschemaCacheService 增加 @ConditionalOnProperty(data-agent.schema.provider=mschema, matchIfMissing=true)，并将 data-agent.schema.mschema.collect-examples 默认值设为 false；显式 true 仍保留兼容采集路径，但会输出不包含行级授权的警告，不能当作安全能力。"
  - "2026-11-28：Step 6.2 已为 MschemaIntrospector 增加公开的 collectExamples 重载；业务缓存和评测元数据路径显式传参，原无该参数的重载仍保留 true 以兼容旧调用。"
  - "2026-11-28：只读复核确认 src/main/resources/application.yml 被 .gitignore 第 3 行忽略，当前本地值为 provider=yml、collect-examples=false；该文件不会进入 Git 差异，部署时必须另行保证外部配置，且 matchIfMissing=true 意味着配置缺失时缓存服务仍会装配。"
  - "2026-11-28：Step 6.2 聚焦测试为 6 run / 0 failures / 0 errors / 0 skipped，BUILD SUCCESS；其中 MschemaCacheSamplePolicyTest 3 个、MschemaIntrospectorDataSourceTest 3 个。"
  - "2026-11-28：Step 6.2 无数据库全量测试为 174 run / 0 failures / 0 errors / 11 skipped，BUILD SUCCESS；11 个跳过项为 Formula1SchemaParityJdbcSmokeTest 1、Formula1TargetSamplesJdbcSmokeTest 1、Formula1PipelineSmokeTest 3、EvaluationTargetJdbcSmokeTest 2、TraceMigrationIntegrationTest 2、TraceWriteHealthProbeIntegrationTest 2，跳过项未计为通过。"
  - "2026-11-28：Step 6.2 证据为 target/step-6.2-focused.log（6,338 bytes，B5C5803A8FB6279402333806B40E1B889DFFF43E4B19F0AE3C74A6FF6051C913）、target/step-6.2-full.log（58,783 bytes，387D1262EEF9232BAE8CBE0897CEFFC4D81BD16051F8649F090CA0AB0082D043）、MschemaCacheSamplePolicyTest.java（3,393 bytes，CCC9F3BC3D6AA2DCF4C1A0D8FF48638FD67140520A439F82BEAD0B7B50B27D82）和 eval/reports/S2_STEP_6_2.md（7,938 bytes，F1D1F9276694962EBA8EC383F9AD591DBDED7372255931C3F3A73B0B491BE24D）；git diff --check 通过。"
  - "2026-11-28：Step 6.2 静态依赖核对显示主代码中只有 MschemaProvider 注入 MschemaCacheService，且两者使用同一 provider=mschema 条件；@EnableScheduling 也存在于 DodoAgentxApplication，排除缓存服务预期不会单独关闭全局调度。该核对不替代完整 Spring 上下文测试。"
  - "2026-11-28：Step 6.2 的条件装配测试只检查注解元数据，没有启动完整 Spring 上下文；因此不能宣称已用容器级证据证明 provider=yml 时 MschemaCacheService Bean 不存在。该限制已写入报告，不能因验收通过而扩大解释。"
  - "2026-11-28：用户明确回复「验收通过 Step 6.2」，据此仅将 provider 条件装配、默认关闭样例采集、显式兼容开关风险、无数据库聚焦/全量测试及记录完整性记为 ACCEPTED；不表示行级授权、共享缓存隔离、完整 Spring 上下文验证、Runner/Prompt 接入、第二个 db_id 或正式 20 题已完成。"
  - "2026-11-28：用户明确回复「批准 Step 6.3a」；本步仅新增独立 BIRD 提示词产物/组装器、无数据库隔离测试、合成提示词预览、报告和交接记录，不修改业务 SystemPrompt、DodoAgent、SchemaCatalogService、MschemaCacheService、application.yml、主 DataSource、Runner 或评测目标。"
  - "2026-11-28：Step 6.3a 新增 BirdPrompt（targetId/dbId/schemaHash/contractVersion/text）和 BirdPromptBuilder；构造器绑定 EvaluationSchemaSnapshot，按 canonical 表名排序，通过 BirdSchemaProvider 生成 Schema，evidence 非空才加入，问题为空白时拒绝，契约版本固定为 bird-prompt-isolation-v1。"
  - "2026-11-28：Step 6.3a 聚焦测试为 9 run / 0 failures / 0 errors / 0 skipped，BUILD SUCCESS；其中新增 BirdPromptIsolationTest 5 个，既有 BirdPromptIsolationContractTest 4 个。"
  - "2026-11-28：Step 6.3a 无数据库全量测试为 179 run / 0 failures / 0 errors / 11 skipped，BUILD SUCCESS；相比 Step 6.2 新增 5 个测试；11 个跳过项为 Formula1SchemaParityJdbcSmokeTest 1、Formula1TargetSamplesJdbcSmokeTest 1、Formula1PipelineSmokeTest 3、EvaluationTargetJdbcSmokeTest 2、TraceMigrationIntegrationTest 2、TraceWriteHealthProbeIntegrationTest 2，跳过项未计为通过。"
  - "2026-11-28：Step 6.3a 使用 JDK 21 + 合成 formula_1 快照生成提示词预览 target/step-6.3a-prompt-preview.txt（943 bytes，DE09AA1C7C5E12C40D07E4E1D4D66287B8062A0C0C3C14A803ACF46991B6CF77）；预览含 13 个表块、713 个字符，所有 Sakila/管理表/业务工具/时间/豆豆禁用词扫描均为 False。"
  - "2026-11-28：Step 6.3a 证据为 target/step-6.3a-focused.log（3,955 bytes，84C60FF2B5AD37DB46687C0D1DCD213D27DB904A1DED11D18ABEFD39860567E5）、target/step-6.3a-full.log（59,024 bytes，1F7D2013FCFED84F454F9F7EA807D8EC5F673B04D5054B896D18190B46760BEC）和 eval/reports/S2_STEP_6_3A.md（6,924 bytes，628BA54AB0FC24943AB5342BEE99177E3E824CA1C6E940BFE67074325291CD93）；git diff --check 通过。"
  - "2026-11-28：Step 6.3a 的隔离测试只证明字符串组装和禁用词边界，不证明模型遵守提示词、不证明真实 Agent 已接入、不证明提示注入防护或 token 预算；该限制已写入报告，本步状态保持 EXECUTED_PENDING_HUMAN，未加入 confirmed_steps。"
  - "2026-11-28：用户明确回复「批准执行 Step 7.2b2」；本步仅新增环境门控的真实模型单题冒烟、报告和本交接记录，不修改生产代码，不连接 MySQL、不建 SSH 隧道、不操作 Docker、不访问管理库、不读取 gold、不接入 Runner、不产生正式 EX。"
  - "2026-11-28：Step 7.2b2 首跑在工具集合顺序断言处失败（expected 与 actual 集合内容相同、顺序不同）；该失败发生在真实模型调用前。已改为 Set 比较，未放宽“恰好四工具”、提示词隔离、无 DataSource/session/deferred tools 或无数据库边界。"
  - "2026-11-28：Step 7.2b2 使用真实 deepseek-chat 成功完成一题冒烟；模型调用 describeTables({\"tableNames\":[\"circuits\"]})，返回 SELECT circuitId FROM circuits;。完成事件 1、错误事件 0，耗时 3051 ms，prompt/completion tokens 为 2510/55，回答 52 字符、SHA-256=6FDCF4B684208A997F679DF6626B04929807022C1AA59D71085E9B718C18CD78。"
  - "2026-11-28：Step 7.2b2 使用 13 表合成 formula_1 形状快照，schema_hash=92d894e9bacfe7831c17e438ed974fe3f7ed05be04f962e404d3bdaae96b7ae1，prompt_sha256=5B9552A831355D8DA1FB91A69F818145B71B3C2254213D38F323475D74511C4F，prompt_code_points=1599；该快照不是官方真实 Schema，不能用于评价 NL2SQL 语义质量。"
  - "2026-11-28：Step 7.2b2 的 EvaluationDataSourceManager opener 固定 DB_DISABLED；实测数据库打开 0、连接 0，ExplainPrecheckService 与 ReadOnlyQueryRunner 交互 0；未建 SSH 隧道、未操作 Docker、未访问 13306/13307。"
  - "2026-11-28：Step 7.2b2 真实模型聚焦测试为 1 run / 0 failures / 0 errors / 0 skipped，BUILD SUCCESS；无凭据全量测试为 216 run / 0 failures / 0 errors / 12 skipped，BUILD SUCCESS；新增真实模型测试在无凭据时跳过，跳过项未计为通过。"
  - "2026-11-28：Step 7.2b2 证据日志为 target/step-7.2b2-precheck.log（2,844 bytes，F9BDAC2C5CA38DF0D68F7A86C7043DF1B29526D91E9D6E25353D0BFD83378435）、target/step-7.2b2-real-model.log（4,805 bytes，E9882A6DE77979C973C560EBDF8BB1BEEB677E961D4D97712DDB40792FC4A003）、target/step-7.2b2-full.log（60,525 bytes，25842770028FB091BA04C403037DAEF272948EB9BD285DD7CA721E3F91C4BC7E）；日志凭据模式扫描无命中。"
  - "2026-11-28：Step 7.2b2 报告为 eval/reports/S2_STEP_7_2B2.md（5,917 bytes，E79282199D824B9EFB622ABC0E1BF2337C6755E8E0CBBC3D9EA15187FAE0B3F5）；测试源码 13,313 bytes，SHA-256=1DF68F014DEF17D71B98A65528D56500FC13223BC9A6E7873C3CAB4821D6D8CD；用户已验收，加入 confirmed_steps。"
  - "2026-11-28：用户明确确认 Step 7.2b2 验收通过，并要求总结 Step 7 后自行提交 Git；据此将 Step 7.1、7.2a、7.2b1、7.2b2 汇总为 Step 7 已验收。该验收不表示官方真实 Schema、EX、第二个 db_id、20 题、Runner 或 Step 8 已完成。"
  - "2026-11-29：Step 8.6b2a 完成无数据库实现；新增官方 Schema 对齐预检查、环境门控真实导出入口和 PowerShell 启动脚本。第一次 Maven 运行因环境默认 JAVA_HOME 指向 JDK 17、无法按 Java 21 release 编译而失败；切换到 JDK 21 后重跑，代码断言无失败。该失败不记为测试通过，也没有保留为最终证据日志。"
  - "2026-11-29：Step 8.6b2a 聚焦测试为 6 run / 0 failures / 0 errors / 1 skipped，其中 5 个预检查测试通过，1 个 JDBC 真实导出测试因 BIRD_EVAL_* 未配置而跳过；无 BIRD_EVAL_* 全量测试为 249 run / 0 failures / 0 errors / 17 skipped。未连接 SSH/MySQL、未读取密码、未操作 Docker、未调用 LLM、未执行 SQL/gold SQL；未生成 eval/datasets/bird/exports/ 或正式双库产物。"
  - "2026-11-29：Step 8.6b2a 报告为 eval/reports/S2_STEP_8_6B2A.md（验收记录更新后 10,429 bytes，SHA-256=D08DA99730CA5C27FCFDE9BA63D0818B52EAEFFB6EB05D695A215F9FFE6B4CFD）；用户明确回复「验收通过 Step 8.6b2a」，据此标记为 ACCEPTED_2026-11-29 并加入 confirmed_steps。benchmark-bird.yaml 的 JOIN/LIMIT/EXPLAIN 仍为 DRAFT_PENDING_STEP8。"
  - "2026-11-29：用户要求展示 Step 8.6b2b 真实连接双库、最终说明书与预检查报告方案；仅记录方案，未批准执行。当前未建立 SSH 隧道、未连接 MySQL、未读取密码、未操作 Docker、未生成 exports 或正式预检查报告。"
  - "2026-11-29：Step 8.6b2b 首次真实导出在写出五产物前被官方 Schema 预检查拒绝，共 29 个字段类型文本 mismatch：formula_1=16、student_club=13；根因为常规 JDBC 只返回 VARCHAR 等基础类型，而官方 Schema 记录 varchar(256)。未放宽预检查、未忽略 mismatch、未手改结果。"
  - "2026-11-29：Step 8.6b2b 通过真实 Formula1SchemaParityJdbcSmokeTest 直接读取 information_schema.COLUMN_TYPE，证明物理库精确类型为 date=2、double=6、int=53、text=17、varchar(256)=16；随后新增评测专用 EvaluationColumnTypeEnricher，仅在 artifact-export 入口补读精确类型并 fail-closed，未修改业务 MschemaIntrospector。"
  - "2026-11-29：Step 8.6b2b 类型/预检查专项测试 9/9 通过；第二次真实导出测试 1/1 通过，官方 Schema 对齐先 PASS 再写出五产物。formula_1=13 表/94 列/19 外键/93 描述/28 列 80 样例，student_club=8 表/48 列/8 外键/48 描述/37 列 106 样例；两库 schema hash 分别为 84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded 与 aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0。"
  - "2026-11-29：Step 8.6b2b 独立复核五产物 byte/SHA-256 全部匹配；precheck.json ok=true、11/11 checks=PASS、无 mismatch 记录（空列表字段被机器 JSON 省略）；20 题映射 10+10、20 个唯一题号、无目标错配；20 道题面和 14 条非空 evidence 的完整文本未出现在产物中；ARTIFACT_RECHECK=PASS。"
  - "2026-11-29：Step 8.6b2b 清理复核通过：SSH 隧道关闭、本机评测端口监听 0、两份仓库外临时密码文件逐个删除、空临时目录按精确路径删除、评测环境变量 0 项；两评测容器 running/RestartCount=0，管理 MySQL running/RestartCount=0，未访问管理库、未修改 Docker 资源。"
  - "2026-11-29：Step 8.6b2b 在无凭据进程中完成全量测试：253 run / 0 failures / 0 errors / 17 skipped，BUILD SUCCESS；真实导出测试回到环境门控 skipped，跳过项不计为通过。相较 8.6b2a 的 249 个测试新增 4 个类型补全单测。"
  - "2026-11-29：Step 8.6b2b 人读产物为 exports/README.md（6,616 bytes，SHA-256=08495C8148666EBC927A92801C443856A8FC454DDFC3BF54149FC5FBAD2CD3C5）、exports/precheck-report.md（3,915 bytes，SHA-256=56989D77A096E46E70633F7B409ECF07CEC2BEDF43F9A0A6E52098EE1C7D3F82）、eval/reports/S2_STEP_8_6B2B.md（11,578 bytes，SHA-256=535D0C0533FDABB88982BCAAF5451D4C8DEEBB95AF6B5C200407AAEFE165B4B6）；manifest 为 24,341 bytes、SHA-256=F3E301D1783144B1FF325D81EFD54E4ED6EE1B3FE793BE86620C3B732748FBA7。"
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
historical_unresolved_legacy:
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
  - "镜像拉取、静态检查、临时隔离启动、formula_1 持久隔离目标、Java 独立只读连接测试和 Step 5.1 的评测 Schema 底层组件已完成；BirdSchemaProvider 尚未注册到 Runner/业务入口，官方 Schema 描述、受控样例值、student_club 接入和正式 20 题评测仍未完成。"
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
  - "Step 5.1 只使用数据库元数据生成快照；镜像和数据库已有物理 Schema，不表示 BIRD 官方表/列语义描述已存在或已导入，Step 5.2 必须先核实。"
  - "Step 5.1 的 BirdSchemaProvider 未注册为 Spring Bean，也未进入评测 Runner、DodoAgent 或 AgentController；当前只是可显式构造的底层组件。"
  - "Step 5.1 未采集样例值，也未用真实 formula_1 生成快照；真实目标验证和受控样例值分别留给后续小步。"
  - "Step 5.2a 已取得官方 MySQL Schema 文本并锁定 hash；文件只有字段级描述和官方示例，没有独立表级描述，不能凭空补写表业务含义。"
  - "formula_1 的 94 个字段都带官方示例列表，其中 circuits.alt 只有示例、没有文字描述；示例尚未按受控样例策略审查，也未进入 Prompt。"
  - "官方 Schema 是 db_id→DDL 风格文本；Step 5.2b 已实现严格解析与描述合并，Step 5.2c 已完成 EvaluationSchemaService/Snapshot/Provider 的描述链路接入；列级真实库对照仍留给 Step 5.3。"
  - "Step 5.2b 的官方 rawExamples 仅保留在描述模型中用于审计，未进入 Mschema；受控样例选择、脱敏/泄露检查仍未开始。"
  - "Step 5.2b 当时尚未定义 official-description 类 artifact policy，也未验证描述加入后的 snapshot hash、缓存键和 Provider 输出；该缺口已由 Step 5.2c 补齐，当前等待用户验收。"
  - "2026-11-28：Step 5.1 新增 6 个评测 Schema 生产类和 8 个测试文件（含 fixtures），共新增 21 个测试；只修改 EvaluationSchemaService 增加快照方法，未修改 SchemaProvider 接口、主 DataSource、DodoAgent、AgentController 或 application.yml。"
  - "2026-11-28：聚焦测试 25 run / 0 failures / 0 errors / 0 skipped（21 个新增测试 + 既有 EvaluationSchemaServiceTest 4 个）；全量测试 141 run / 0 failures / 0 errors / 9 skipped。"
  - "2026-11-28：9 个跳过为 Formula1PipelineSmokeTest 3、EvaluationTargetJdbcSmokeTest 2、TraceMigrationIntegrationTest 2、TraceWriteHealthProbeIntegrationTest 2，均未计为通过。"
  - "2026-11-28：首次聚焦运行有一个新增 Mapper 测试把外键方向写反；仅修正测试断言，生产实现未改，复跑后 25/25 通过。"
  - "2026-11-28：git diff --check 通过，仅有 Git LF/CRLF 换行提示；Step 5.1 未连接数据库、未建 SSH 隧道、未下载数据、未调用 LLM、未采集样例值。"
  - "2026-11-28：Step 5.1 证据哈希：聚焦日志 SHA-256=40CF3C39FD3DFB4D3A183A651000B80E3C07746B6B50E8518EF63FD09C1D534C；全量日志 SHA-256=EE9F7357684153E88AEDD3F73EA1C192E29F64BE66862DADD43A2BB9B4B5F72A。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.1」，据此仅将 Step 5.1 记为 ACCEPTED；这只覆盖无数据库的评测 Schema 底层组件与单测，不表示 Step 5.2、真实目标验证或 S2 整体已完成。"
  - "2026-11-28：用户明确回复「批准 Step 5.2a」。按锁定 revision 下载官方 baseline_inference/schemas/mysql.json 成功，实测 size=76,862 bytes、SHA-256=5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE，与 manifest 完全一致。"
  - "2026-11-28：官方 Schema JSON 顶层为 11 个 db_id 映射到 Schema 文本字符串；formula_1 文本长度 9,647，含 13 个 CREATE TABLE、94 列、13 个主键、19 个外键；93/94 字段有文字描述、94/94 字段有官方示例列表，无独立表级描述。"
  - "2026-11-28：formula_1 的 13 张表与 Step 4.2b 已验收物理表集合完全一致；不区分大小写扫描 SELECT/INSERT/UPDATE/DELETE/DROP/ALTER/TRUNCATE 及 gold/answer/reference SQL，均为 0 个匹配。"
  - "2026-11-28：官方文件已保存为 eval/datasets/bird/schema/mysql.json，复算 hash 一致；manifest 已补充本地路径、hash、结构和公式库审计字段，JSON 解析通过。"
  - "2026-11-28：Step 5.2a 未连接数据库、未建立 SSH 隧道、未操作 Docker、未修改 Java、未调用 LLM、未把字段描述或官方示例接入 Prompt。"
  - "2026-11-28：Step 5.2a 的 git diff --check 通过，仅出现 Git LF/CRLF 换行提示；修改的 Markdown/JSON 文件无行尾空白。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.2a」，据此仅将官方文件的来源/hash/结构审计记为 ACCEPTED；解析、描述合并、示例策略和真实列级核验仍未完成。"
  - "2026-11-28：复核发现 circuits.alt 只有 `-- example: []`、没有文字描述；已将审计口径修正为 93/94 字段文字描述、94/94 字段示例，13 表/94 列/19 外键不变。"
  - "2026-11-28：Step 5.2b 新增 BirdSchemaDescription、BirdSchemaDescriptionParser、EvaluationSchemaDescriptionOverlay 和 2 个测试类，共 12 个测试；未修改 SchemaProvider、EvaluationSchemaService、BirdSchemaProvider、DodoAgent、AgentController、application.yml 或业务 DataSource。"
  - "2026-11-28：真实官方文件解析通过：formula_1 为 13 表/94 列/17 个主键列/19 外键/93 条文字描述/94 个示例；circuits.alt 保持空描述，示例不进入 Mschema。"
  - "2026-11-28：Step 5.2b 聚焦测试 12 run / 0 failures / 0 errors / 0 skipped；全量测试 153 run / 0 failures / 0 errors / 9 skipped，跳过仍是 3 个 Formula1PipelineSmokeTest、2 个 EvaluationTargetJdbcSmokeTest、2 个 TraceMigrationIntegrationTest、2 个 TraceWriteHealthProbeIntegrationTest。"
  - "2026-11-28：首次聚焦运行有 1 个测试把主键列数 17 误当主键约束数 13；生产实现未变，修正测试口径后 12/12 通过。"
  - "2026-11-28：Step 5.2b 证据哈希：聚焦日志 SHA-256=AEFFFE030D2F8317F0DBA30301789655B1C7B7DB67B46FEC7E49DF6177EA8FDC；全量日志 SHA-256=04C824F70C42D9764EC667FFE9F787A3181C61E5FD4F5615A46AE0486EA80B65。"
  - "2026-11-28：Step 5.2b 未连接数据库、未建 SSH 隧道、未操作 Docker、未调用 LLM；当步新增代码尚未接入 EvaluationSchemaService/Snapshot/BirdSchemaProvider/Runner，其中 Service/Snapshot/Provider 接入已由 Step 5.2c 补齐，Runner 仍未接入。"
  - "2026-11-28：Step 5.2b 的 git diff --check 通过（exit 0），仅有 Git 对未来 LF/CRLF 换行的提示，没有行尾空白错误；报告与交接记录无旧审批占位状态残留，随后用户明确验收。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.2b」，据此仅将官方 Schema 严格解析器和描述合并层记为 ACCEPTED；这只覆盖无数据库实现与单测，不表示描述型快照接入、真实库列级核验、第二个 db_id 或 S2 整体完成。"
  - "2026-11-28：用户明确回复「批准 Step 5.2c」。新增 BirdSchemaDescriptionCatalog，读取锁定官方文件一次并先校验 76,862 bytes 和 SHA-256，再使用同一份字节按 db_id 严格解析；解析缓存为实例级。"
  - "2026-11-28：EvaluationSchemaService 先完成物理 Schema 自省和规范表名映射，再按 context.dbId 选择官方描述合并；新增 metadata-plus-official-descriptions-v1 policy。官方类型和 rawExamples 未进入快照或 Provider 输出。"
  - "2026-11-28：Step 5.2c 聚焦测试 5 run / 0 failures / 0 errors / 0 skipped；全量测试 158 run / 0 failures / 0 errors / 9 skipped，跳过仍是 3 个 Formula1PipelineSmokeTest、2 个 EvaluationTargetJdbcSmokeTest、2 个 TraceMigrationIntegrationTest、2 个 TraceWriteHealthProbeIntegrationTest。"
  - "2026-11-28：Step 5.2c 证据哈希：聚焦日志 SHA-256=34C21AA14683A42365BC31C0CEBC500FC98799BE5548AF6CCF2E23F6FFF20622；全量日志 SHA-256=BA441A1957B098664618049D1515F53A114328CAA2B48326CD27FBA475909F0E。"
  - "2026-11-28：Step 5.2c 未连接数据库、未建 SSH 隧道、未操作 Docker、未调用 LLM、未修改 SchemaProvider 接口、主 DataSource、application.yml、DodoAgent、AgentController、Runner 或 Prompt；集成测试使用合成物理 Schema，不是真实库列级一致性证据。"
  - "2026-11-28：用户明确回复「验收通过 Step 5.2c」，据此仅将锁定官方描述目录、描述型快照、artifact policy、hash/cache 隔离和 Provider 输出接入记为 ACCEPTED；这不覆盖真实库列级一致性、第二个 db_id、Runner 或正式 20 题。"
unresolved:
  - "2026-11-29 用户明确回复「验收通过 S2。S2 正式结案。」；S2 工程交付已完成并通过 14 项离线校验和 8.7b2 真实双库最终隔离，formal_acceptance=true。以下事项仍作为已知边界保留，不因 S2 结案而消失。"
  - "BIRD 20 题、LLM 推理、gold SQL、官方 EX 和正式分数均未运行。"
  - "官方 comparator 仍为 CANDIDATE_PENDING_S3_HARDENING；条数、异常、超时和连接契约未硬化。"
  - "benchmark-bird.yaml 的 JOIN/LIMIT/EXPLAIN 仍为 DRAFT_PENDING_STEP8，S3 必须继续硬化。"
  - "EXPLAIN 预检查在非超时 SQLException/Exception 上 fail-open；跨库/越权最终由执行阶段数据库只读授权拒绝。该行为是已知设计，S3 需将权限类错误改为 fail-closed 并补测试。"
  - "S1 的 agentx_session 已知问题未在 S2 修复；认证/会话/trace 写入管理库未在 S2 复验。"
  - "完整 MySQL 数据包未落地本地；运行时由锁定镜像实例化，本地完整数据包 hash 未复算。"
  - "镜像与 2026 Mini-Dev 数据的发布对应关系及许可证再分发条款仍待人工签认。"
  - "官方 Schema 快照提供 93/94 个字段文字描述和 94/94 个字段示例列表；alt 只有示例、没有文字描述，且文件没有独立表级描述，不得凭空补写。"
  - "当前导出快照中的样例来自目标库的受控采样，不是官方 rawExamples；官方示例列表不得在未单独审查时直接注入 Prompt。"
  - "student_club 镜像未内置 /opt/dii/public.json，且默认 MYSQL_USER/MYSQL_PWD 会干扰 entrypoint 的 root socket 初始化；首次自动初始化已失败并保留证据，重建时必须按已验证的手动恢复步骤执行。"
  - "第三方镜像源只作为传输通道；锁定 digest 命中证明本次内容一致，不证明第三方源长期可用或再分发许可。"
s2_acceptance:
  status: "ACCEPTED_2026-11-29"
  formal_acceptance: true
  accepted_by_user: true
  accepted_at: "2026-11-29"
  accepted_phrase: "验收通过 S2。S2 正式结案。"
  report: "eval/reports/S2_STEP_8_7.md"
  report_size_bytes: 17173
  report_sha256: "9299B470CD21C91D34DC1C05B2EA40725BC328B33C86C59A52ECCBE2EFFFE73D"
  machine_record: "eval/datasets/bird/verification/s2-final-acceptance.json"
  machine_record_size_bytes: 12643
  machine_record_sha256: "CB7D2B3A8CB2635D942824A1D3360EB52AA1119A578A503F80B16F1B0A3DD162"
  install_check: "eval/datasets/bird/verification/s2-install-check.json"
  install_check_size_bytes: 8218
  install_check_sha256: "562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF"
  install_check_checks: "14/14"
  criteria:
    - id: "S2-C1-MAPPING"
      status: "PASS"
    - id: "S2-C2-DUAL-SCHEMA"
      status: "PASS"
    - id: "S2-C3-ISOLATION"
      status: "PARTIAL"
      boundary: "public target isolation PASS; management auth/session/trace write NOT_REVALIDATED_IN_S2"
    - id: "S2-C4-NO-LEAKAGE"
      status: "PASS"
    - id: "S2-C5-WRITE-REJECTION-BUSINESS-PERMISSIONS"
      status: "PASS"
      boundary: "public target and static configuration scope; business regression not rerun"
  known_risks:
    - "EXPLAIN_FAIL_OPEN_NON_TIMEOUT_SQL_EXCEPTION_BACKSTOPPED_BY_EXECUTION_STAGE_READ_ONLY_GRANTS"
    - "S1_AGENTX_SESSION_KNOWN_ISSUE_NOT_REVALIDATED_IN_S2"
    - "OFFICIAL_COMPARATOR_CANDIDATE_PENDING_S3_HARDENING"
    - "BENCHMARK_JOIN_LIMIT_EXPLAIN_POLICY_DRAFT_PENDING_STEP8"
    - "LOCAL_FULL_MYSQL_DATASET_NOT_PRESENT"
    - "STUDENT_CLUB_MANUAL_INIT_OPERATIONAL_RISK"
  not_run:
    - "BIRD_20_QUESTIONS"
    - "LLM_INFERENCE"
    - "GOLD_SQL_EXECUTION"
    - "OFFICIAL_EX"
    - "FORMAL_SCORE"
    - "BUSINESS_REGRESSION"
  next_action: "S2 已正式验收结案；下一步进入 S3，固定 comparator 契约、硬化 JOIN/LIMIT/EXPLAIN、将 EXPLAIN 权限类错误改为 fail-closed，并准备 20 题执行、gold SQL、EX 和正式分数流程。"
step_4_plan:
  status: "STEP_4_2B_ACCEPTED_2026-11-27"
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
step_5_1_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-27，用户查看 Step 5 方案后回复「下一步」，批准执行 Step 5.1"
  accepted_by_user: "2026-11-28，用户明确回复「验收通过 Step 5.1」"
  goal: "在不连接数据库、不改业务入口的前提下，完成评测 Schema 快照、确定性 hash、复合缓存键、目标表名规范化和绑定快照的 BirdSchemaProvider，并用纯单测验证。"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  focused_tests: "25 run / 0 failures / 0 errors / 0 skipped（21 个新增测试 + 既有 EvaluationSchemaServiceTest 4 个）"
  full_tests: "141 run / 0 failures / 0 errors / 9 skipped"
  skipped: "Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  new_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaHasher.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaCacheKey.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaMapper.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSnapshot.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaCache.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaProvider.java"
  modified_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java：新增 snapshotMetadata 重载，保留 metadata-only 自省。"
  design:
    - "Schema hash 对表、字段、类型、主键、可空性、注释、样例和外键做确定性 SHA-256；表/字段/外键/样例顺序不影响结果。"
    - "缓存键包含 targetId/dbId/catalogId/dataRevision/engineVersion/schemaHash/artifactPolicy；评测缓存为独立内存实现，不与业务 Redis 固定 key 共用。"
    - "快照在构造时核对 db_id、注册表规范表集合、外键引用和自身 hash；不同目标不能共用同一快照。"
    - "BirdSchemaProvider 只读取构造时绑定的快照，不查数据库、不回退业务 Schema，也未注册为 Spring Bean。"
  boundaries:
    - "未连接 formula_1、未建立 SSH 隧道、未读取密码、未执行 SQL、未下载数据、未调用 LLM。"
    - "未修改 SchemaProvider 接口、MschemaCacheService、SchemaCatalogService、DodoAgent、AgentController、application.yml 或主 DataSource。"
    - "未采集受控样例值，未接入官方 BIRD Schema 描述，未接入评测 Runner 或普通聊天入口。"
  evidence:
    - "target/step-5.1-focused.log；5,461 bytes；SHA-256=40CF3C39FD3DFB4D3A183A651000B80E3C07746B6B50E8518EF63FD09C1D534C"
    - "target/step-5.1-full.log；55,351 bytes；SHA-256=EE9F7357684153E88AEDD3F73EA1C192E29F64BE66862DADD43A2BB9B4B5F72A"
  test_correction: "首次聚焦运行有一个新增 Mapper 测试把外键方向写反；仅修正测试断言，生产实现未改，复跑后 25/25 通过。"
  git_diff_check: "PASS；仅有 Git LF/CRLF 换行提示，没有空白错误。"
  report: "eval/reports/S2_STEP_5_1.md"
  not_done:
    - "未核实/导入 BIRD 官方 Schema 语义描述；物理 Schema 存在不能替代官方描述。"
    - "未采集/审查受控样例值，未用真实 formula_1 生成快照。"
    - "未接入 Runner、DodoAgent、AgentController，未选择第二 db_id，未跑正式 20 题。"
  acceptance: "ACCEPTED_2026-11-28；仅覆盖无数据库的评测 Schema 底层组件与单测，不代表 Step 5.2 或 S2 整体完成。"
step_5_2_plan:
  status: "STEP_5_2A_ACCEPTED_STEP_5_2B_ACCEPTED"
  proposed_substep: "Step 5.2a：只读核实并取得锁定 revision 的官方 MySQL Schema 描述，审计其结构与 formula_1 覆盖情况；先不改 Java、不连接数据库。"
  rationale: "现有镜像/dump 证据只能确认 formula_1 的物理 Schema；是否含 BIRD 官方表/列语义描述仍未核实。manifest 已锁定官方 baseline_inference/schemas/mysql.json 的路径、大小和 SHA-256。"
  boundary:
    - "只下载一个官方小文件，并保存到明确单文件路径；不下载数据库 dump，不拉取镜像层。"
    - "不建立 SSH 隧道，不连接 formula_1 或管理库，不启动 Docker 容器，不修改 Java、业务入口或 application.yml。"
    - "不接入 gold SQL，不采集样例值，不选题。"
  files:
    - "校验后新增 eval/datasets/bird/schema/mysql.json（官方锁定 revision 的原始 Schema 描述快照）"
    - "修改 eval/datasets/bird/manifest.json（补充本地文件路径、实际大小/hash 和审计状态）"
    - "新增 eval/reports/S2_STEP_5_2A.md"
    - "更新 docs/evaluation/S2_HANDOFF.md"
  procedure:
    - "先用锁定 revision 的直接下载地址获取 baseline_inference/schemas/mysql.json，不使用 main 或未固定 revision。"
    - "先写入 target/ 临时单文件；实测 76,862 bytes 且 SHA-256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce 后，才复制到正式路径。若大小或 hash 不一致，立即停止并报告。"
    - "只读解析 JSON，记录实际结构、db_id 数、formula_1 出现次数、表/列数量及描述字段是否存在；结构未知部分标为待核实。"
    - "把公式库的 13 个表名与已验收的 formula_1 物理表集合交叉核对；列级和数据库实际 comment 对照留给 Step 5.3。"
    - "检查文件不含 gold SQL 或参考答案字段；更新 manifest 与报告，运行 git diff --check。"
  expected_output: "一个来源可追溯、hash 可复算的官方 MySQL Schema 描述文件，以及 formula_1 结构与描述覆盖审计报告；尚不修改 Java。"
  exit_condition: "结构可解析、锁定 hash 一致、formula_1 覆盖 13 表且无 gold SQL；若任一条件不满足，停止并报告，不进入 Step 5.2b。"
  next_action: "向用户展示 Step 5.2a 实际结果并等待验收。"
step_5_2a_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准 Step 5.2a」"
  accepted_by_user: "2026-11-28，用户明确回复「验收通过 Step 5.2a」"
  source:
    revision: "5b256b5a9c17478f06ed6912612e9a14d17065c8"
    path: "baseline_inference/schemas/mysql.json"
    pinned: true
  local_file: "eval/datasets/bird/schema/mysql.json"
  size_bytes: 76862
  sha256: "5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE"
  size_hash_match: true
  root_structure: "JSON object: db_id -> schema text string"
  db_count: 11
  formula_1:
    present: true
    schema_text_length: 9647
    create_table_count: 13
    column_count: 94
    primary_key_count: 13
    foreign_key_count: 19
    columns_with_description: 93
    columns_with_comment_or_example: 94
    fields_without_text_description:
      - "alt"
    columns_with_example_list: 94
    independent_table_descriptions: 0
    table_set_matches_verified_physical_schema: true
    gold_sql_detected: false
  security_scan: "SELECT/INSERT/UPDATE/DELETE/DROP/ALTER/TRUNCATE 与 gold/answer/reference SQL 均 0 个匹配"
  manifest_updated: true
  manifest_parse: "PASS"
  no_database_touched: true
  no_ssh_tunnel: true
  no_docker_operation: true
  no_java_changed: true
  no_prompt_import: true
  report: "eval/reports/S2_STEP_5_2A.md"
  risks:
    - "官方文件只有字段级描述，没有独立表级描述。"
    - "94 个字段都带官方示例列表，但 circuits.alt 只有示例、没有文字描述；示例尚未按受控样例策略审查或接入 Prompt。"
    - "官方 Schema 是 DDL 风格文本，不是 Mschema 结构；Step 5.2b 仍需实现解析和严格校验。"
  acceptance: "ACCEPTED_2026-11-28；只覆盖官方文件来源/hash/结构审计，不覆盖解析、描述合并、示例策略或真实列级核验。"
step_5_2b_plan:
  status: "STEP_5_2B_ACCEPTED_2026-11-28"
  goal: "把官方 db_id→DDL 风格文本安全解析为结构化描述，并在不改变物理类型、主外键和样例策略的前提下，把字段描述严格合并到评测 Mschema；只做无数据库单测。"
  rationale: "Step 5.2a 已证明官方文件可用，但文件不是 Mschema；直接塞入 Prompt 会失去表/字段边界校验。必须先建立受限解析器和严格合并层。"
  expected_files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescription.java：官方单 db_id 描述模型。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionParser.java：严格解析锁定 JSON 和单 db_id Schema 文本。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionOverlay.java：按物理 Mschema 做严格表/列/键校验并合并字段描述。"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionParserTest.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionOverlayTest.java"
      - "eval/reports/S2_STEP_5_2B.md"
    modify:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaTestFixtures.java（仅按需增加测试夹具）"
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "JSON 使用严格重复键检测，只选择调用方指定的 db_id；未知 db_id 或同一 db_id 冲突直接失败。"
    - "只解析官方文件的固定 CREATE TABLE 子集，不实现通用 SQL parser；拒绝重复表/字段、未闭合括号、非 CREATE 语句、未加反引号标识符和无法识别的主外键行。"
    - "字段描述与 `; example: [...]` 分离；本步只把描述用于合并，官方示例仅检查存在性/格式，不写入快照或 Prompt。"
    - "合并时物理 Mschema 的 type/nullable/primaryKey/foreignKeys 保持权威；官方类型只作为待 Step 5.3 核对的审计信息。"
    - "官方文件没有独立表级描述，因此不生成表业务含义；物理表注释为空时保持为空。"
    - "字段注释：物理为空时使用官方描述；两者一致时保留；两者非空且冲突时失败，避免静默覆盖。"
    - "严格核对 db_id、表集合、每表字段集合和主外键集合；任一缺表、多表、缺列、多列或键集合不一致整体失败。"
  tests:
    - "用真实官方文件解析 formula_1，断言 13 表/94 列/13 个主键约束/17 个主键列/19 外键/93 条文字描述/94 个示例，且 11 个 db_id 不串用。"
    - "解析失败覆盖：未知 db_id、重复表、重复字段、畸形表块、非 CREATE 语句和未闭合示例字段。"
    - "合并成功覆盖：描述写入、物理类型/可空性/主外键不变、官方示例未进入 Mschema、表注释不被编造。"
    - "合并失败覆盖：db_id 不一致、缺表/多表、缺列/多列、主键集合不一致、外键集合不一致、物理与非空官方描述冲突。"
    - "聚焦测试和全量 Maven 测试均无数据库；9 个既有环境门控跳过继续如实记录，不计为通过。"
  boundary:
    - "不连接 formula_1 或管理库、不建 SSH 隧道、不读取密码、不操作 Docker。"
    - "不修改 SchemaProvider 接口、DodoAgent、AgentController、application.yml、业务默认 DataSource、Runner 或 Prompt。"
    - "不采集受控样例、不把官方示例写入 Mschema、不调用 LLM、不选题。"
  exit_condition: "解析器与合并层在真实官方文件和合成反例上全部测试通过；若发现格式假设不成立，保留真实失败并停止，不降级为静默跳过。"
step_5_2b_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准 Step 5.2b」"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  focused_tests: "12 run / 0 failures / 0 errors / 0 skipped"
  focused_classes:
    - "BirdSchemaDescriptionParserTest: 7"
    - "EvaluationSchemaDescriptionOverlayTest: 5"
  full_tests: "153 run / 0 failures / 0 errors / 9 skipped"
  skipped: "Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  new_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescription.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionParser.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionOverlay.java"
  new_test_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionParserTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionOverlayTest.java"
  parser_facts:
    - "官方文件只选择指定 db_id；严格 JSON 重复键检测通过。"
    - "formula_1 实测 13 表 / 94 列 / 17 个主键列 / 19 外键 / 93 条文字描述 / 94 个示例。"
    - "circuits.alt 的描述为空、rawExamples=[]；官方示例没有进入 Mschema。"
  overlay_guarantees:
    - "物理 type/nullable/primaryKey/foreignKeys、表注释和物理 examples 保持不变。"
    - "物理字段描述为空时合并官方描述；两者非空且冲突时整体失败。"
    - "db_id、表集合、字段集合、主键集合或外键集合不一致整体失败。"
  audit_correction: "Step 5.2a 的 94/94 描述口径已修正为 93/94 文字描述、94/94 示例；13 表/94 列/19 外键不变。"
  test_correction: "首次聚焦运行有 1 个测试把主键列数 17 误当主键约束数 13；生产实现未变，修正测试后 12/12 通过。"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未操作 Docker、未读取密码、未调用 LLM。"
    - "未修改 SchemaProvider、EvaluationSchemaService、EvaluationSchemaSnapshot、BirdSchemaProvider、DodoAgent、AgentController、application.yml 或业务 DataSource。"
    - "解析器/合并层尚未接入 Service/Snapshot/Provider/Runner，官方示例未进入 Prompt。"
  evidence:
    - "target/step-5.2b-focused.log；3,986 bytes；SHA-256=AEFFFE030D2F8317F0DBA30301789655B1C7B7DB67B46FEC7E49DF6177EA8FDC"
    - "target/step-5.2b-full.log；55,877 bytes；SHA-256=04C824F70C42D9764EC667FFE9F787A3181C61E5FD4F5615A46AE0486EA80B65"
  diff_check: "PASS（exit 0；仅 LF/CRLF 换行提示，无空白错误）"
  report: "eval/reports/S2_STEP_5_2B.md"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 5.2b」。仅覆盖严格解析器和描述合并层及无数据库单测，不覆盖描述型快照装配、真实库列级核验或第二 db_id。"
  next_action: "Step 5.2c 已验收；Step 5.3a 方案已展示，等待用户批准后再连接真实 formula_1。"

step_5_2c_plan:
  status: "STEP_5_2C_ACCEPTED_2026-11-28"
  goal: "把锁定的 BIRD 官方 Schema 描述接入评测 Schema 快照链路：文件大小/hash 先验、按目标 db_id 选择、规范表合并、独立 artifact policy、确定性 hash/缓存隔离和 Provider 输出，全部用无数据库测试验证。"
  rationale: "Step 5.2b 只有独立解析器和合并器，尚未形成可缓存的描述型快照；若直接把解析结果塞给 Prompt，会绕过文件来源校验、目标绑定和缓存语义。先完成受控装配，再做真实库列级核验。"
  expected_files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionCatalog.java：读取锁定文件的同一份字节、校验大小/SHA-256、按 db_id 严格解析并做实例级缓存。"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionCatalogTest.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionIntegrationTest.java"
      - "eval/reports/S2_STEP_5_2C.md"
    modify:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java：增加显式描述目录参数的快照方法，不改变现有 metadata-only 方法。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSnapshot.java：增加 `metadata-plus-official-descriptions-v1` policy 常量。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionOverlay.java：仅澄清输入是已规范化的基础 Schema，不改变合并语义。"
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "描述目录只接受显式 Path、期望大小和期望 SHA-256；读取一次字节并先校验，再用同一字节内容解析，避免校验后文件被替换。"
    - "只按 `EvaluationExecutionContext.dbId()` 选择官方描述；目录实例只做本实例缓存，不使用静态或全局跨目标缓存。"
    - "先在 `EvaluationSchemaService` 中完成物理 Schema 自省和规范表名映射，再把规范化 Schema 与官方描述合并；避免物理表前缀与官方表名不一致。"
    - "官方字段描述只写入 `Mschema` comment；物理类型、可空性、主外键、表注释和物理样例保持权威，官方类型仍不入快照，官方 rawExamples 不入 Mschema/Prompt。"
    - "新快照使用独立 policy `metadata-plus-official-descriptions-v1`；Schema hash 自动包含合并后的 comment，缓存键继续由目标、db_id、数据版本、引擎、Schema hash 和 policy 隔离。"
    - "`BirdSchemaProvider` 不需要新增数据入口，继续只渲染绑定快照；新增集成测试证明官方描述可见，而官方示例不可见。"
  tests:
    - "用真实 `eval/datasets/bird/schema/mysql.json` 和锁定大小/hash 构造目录，确认只读成功且同一实例重复选择稳定；大小或 hash 不符时在解析前失败。"
    - "分别选择 `formula_1` 与 `student_club`，断言表集合不同且不串用；未知 db_id 明确失败。"
    - "用带物理前缀的 13 表合成 Mschema 和身份映射反例验证：先规范化再合并，官方 `formula_1` 描述可完整覆盖 93/94 字段，`circuits.alt` 仍为空描述。"
    - "断言描述型快照与 metadata-only 快照的 schemaHash、artifactPolicy、cacheKey 均不同，`EvaluationSchemaCache` 可同时保存且不碰撞；重复导出的 hash 一致。"
    - "通过 `BirdSchemaProvider` 断言真实官方描述可见，`example:` 和官方样例值不可见，业务 Sakila 文本不出现。"
    - "运行聚焦测试和全量 Maven 测试；既有环境门控跳过项不计为通过。"
  boundary:
    - "不连接 formula_1 或管理库、不建 SSH 隧道、不读取密码、不操作 Docker、不导入数据、不执行 SQL。"
    - "不修改 SchemaProvider 接口、主 DataSource、application.yml、DodoAgent、AgentController、Runner、Prompt 或业务入口。"
    - "不把官方示例导入 Mschema 或 Prompt，不调用 LLM，不选题，不开始 Step 5.3 的真实库列级核对。"
    - "本步使用合成物理 Schema 只验证装配逻辑，不作为真实数据库列级一致性的证据。"
  expected_artifacts:
    - "锁定文件校验通过且按 db_id 隔离的官方描述目录。"
    - "带独立 policy、确定性 hash 和缓存键的官方描述型 Schema 快照。"
    - "Provider 可见描述但不可见官方示例的集成测试证据。"
    - "`eval/reports/S2_STEP_5_2C.md` 与更新的交接记录。"
  validation: "聚焦与全量测试通过；真实文件 hash、聚焦/全量日志 hash、git diff --check 和所有边界声明写入报告；测试通过后状态仍为 PENDING_HUMAN，等待用户验收。"
  exit_condition: "官方描述能够从锁定文件按目标 db_id 安全装配到快照，hash/cache/Provider 行为有真实文件与合成反例测试；任一 hash、db_id、表/字段/键集合或描述冲突失败时整体失败，不静默降级。"

step_5_2c_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准 Step 5.2c」"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  focused_tests: "5 run / 0 failures / 0 errors / 0 skipped"
  focused_classes:
    - "BirdSchemaDescriptionCatalogTest: 4"
    - "EvaluationSchemaDescriptionIntegrationTest: 1"
  full_tests: "158 run / 0 failures / 0 errors / 9 skipped"
  skipped: "Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  new_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionCatalog.java"
  modified_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSnapshot.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionOverlay.java"
  new_test_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdSchemaDescriptionCatalogTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaDescriptionIntegrationTest.java"
  locked_source:
    - "eval/datasets/bird/schema/mysql.json；76,862 bytes；SHA-256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce"
  verified_behavior:
    - "文件大小/hash 先验，校验与解析使用同一份内存字节；按 db_id 选择，实例内缓存，不跨目标回退。"
    - "先规范化物理表名，再合并官方描述；formula_1 的 93/94 字段获得文字描述，circuits.alt 保持空描述。"
    - "官方类型与 rawExamples 未进入快照；Provider 输出官方文字描述，但不出现 example:、Sepang International Circuit 或 Sakila。"
    - "描述型快照与 metadata-only 快照的 schemaHash、artifactPolicy、cacheKey 不同；两者可同时缓存且不碰撞，重复导出 hash 一致。"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未操作 Docker、未读取密码、未调用 LLM。"
    - "未修改 SchemaProvider 接口、主 DataSource、application.yml、DodoAgent、AgentController、Runner 或 Prompt。"
    - "集成测试使用由官方描述构造的合成物理 Schema，只证明装配逻辑，不证明真实数据库列级一致性。"
  evidence:
    - "target/step-5.2c-focused-final.log；4,010 bytes；SHA-256=34C21AA14683A42365BC31C0CEBC500FC98799BE5548AF6CCF2E23F6FFF20622"
    - "target/step-5.2c-full.log；56,413 bytes；SHA-256=BA441A1957B098664618049D1515F53A114328CAA2B48326CD27FBA475909F0E"
  diff_check: "PASS（exit 0；仅 LF/CRLF 换行提示，无空白错误）"
  report: "eval/reports/S2_STEP_5_2C.md"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 5.2c」。仅覆盖无数据库的描述目录、描述型快照、policy、hash/cache 和 Provider 输出，不覆盖真实库列级一致性、第二 db_id、Runner 或正式 20 题。"
  next_action: "向用户展示 Step 5.3a 拟议方案并等待批准；未批准前不连接真实 formula_1、不建 SSH 隧道、不新增联库测试。"

step_5_3a_plan:
  status: "STEP_5_3A_ACCEPTED_2026-11-28"
  goal: "对真实 formula_1 做只读列级核验：确认 13 表/94 列/19 外键，逐列对照官方类型与 information_schema.COLUMN_TYPE，并用真实数据库元数据生成描述型快照。"
  rationale: "Step 5.2c 使用合成物理 Schema 证明装配逻辑，尚未证明真实数据库的列名、类型、主键和外键与锁定官方 Schema 一致。必须先取得真实只读证据，才能进入受控样例或第二个 db_id。"
  expected_files:
    new:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1SchemaParityJdbcSmokeTest.java：环境门控的真实只读列级一致性测试。"
      - "eval/reports/S2_STEP_5_3A.md"
    modify:
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "复用现有 EvaluationTargetRegistry、EvaluationDataSourceManager、MschemaIntrospector 和 BirdSchemaDescriptionCatalog，不新增业务入口或主 DataSource 路径。"
    - "测试先通过真实只读连接生成 metadata-only 与 official-description 两种快照；描述型快照必须成功，借此校验 13 表、94 字段、主键集合和每个外键元组完全一致。"
    - "通过 information_schema.COLUMNS 读取同一连接的 TABLE_NAME/COLUMN_NAME/COLUMN_TYPE/IS_NULLABLE/COLUMN_KEY，不读取业务行或样例值。"
    - "官方类型按低值分布锁定为 int 53、varchar(256) 16、text 17、double 6、date 2；对照只允许大小写、首尾空白和连续空白规范化，不做 int→bigint、varchar→text 等语义别名放宽。"
    - "任一个 COLUMN_TYPE 不一致时收集全部差异后失败，不能静默映射或跳过；若真实结果与官方文件冲突，保留失败并停止。"
    - "93/94 字段应获得官方文字描述，circuits.alt 保持空描述；官方 rawExamples 仍不得进入 Mschema 或 Provider。"
    - "IS_NULLABLE 与 COLUMN_KEY 只作为真实观测记录；官方 Schema 未声明完整可空性规则，因此不声称完成官方可空性一致性验收。"
  transport:
    - "执行前只读确认服务器容器 bird_formula1_eval_v2 为 running、仅服务器 loopback 13307 监听，且本机 13307 未被其他进程占用；若占用则停止，不终止未知进程。"
    - "通过现有 SSH 凭据建立仅本机 127.0.0.1:13307 的转发，不使用公网 13307，不修改 Docker 端口、容器、镜像或卷。"
    - "服务器临时密码文件放 /tmp/bird_ro_password.step5.3a，权限 600；再复制到仓库外 $env:USERPROFILE\\.dodo-eval\\bird_ro_password.step5.3a。全程不打印密码，不写入仓库或命令参数。"
    - "测试环境只注入 BIRD_EVAL_TARGET_ID/BIRD_EVAL_JDBC_URL/BIRD_EVAL_DB_USER/BIRD_EVAL_DB_PASSWORD_FILE；使用 bird_ro 只读账号。"
  verification:
    - "真实聚焦测试预期 1 run / 0 failures / 0 errors / 0 skipped；若出现类型差异，如实记录全部差异，不把失败改写为通过。"
    - "测试后关闭 SSH 隧道并确认本机 13307 不再监听；按明确单文件路径删除本地和服务器临时密码文件，并确认不存在。"
    - "随后在无 BIRD_EVAL_*、无隧道的进程运行全量测试，预计 159 run / 9 个既有跳过 + 1 个新联库门控跳过，共 10 skipped；跳过不计为通过。"
    - "记录真实描述型快照 Schema hash、实际类型分布、表/列/主外键计数、测试日志大小/hash 和 git diff --check。"
  boundary:
    - "不执行 DDL/DML、不创建临时表、不采集业务行或样例值、不读取 gold。"
    - "不访问管理库 13306、不查询 mysql.user、不连接第二个 db_id，不开始受控样例、Runner、Prompt 或 20 题。"
    - "不修改生产代码、SchemaProvider 接口、主 DataSource、application.yml、DodoAgent 或 AgentController。"
  expected_artifacts:
    - "真实 formula_1 的 94 列类型对照结果及任何差异清单。"
    - "真实元数据生成的描述型快照 hash 与 13/94/19 结构证据。"
    - "无数据库全量测试结果及清理证据。"
    - "eval/reports/S2_STEP_5_3A.md 与更新的交接记录。"
  exit_condition: "真实只读连接的 13 表、94 列、19 外键、官方类型分布和描述型快照全部有可复核证据；存在任一差异时保留失败并停止，不进入 Step 5.3b 或 Step 6。"

step_5_3a_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准 Step 5.3a」"
  accepted_by_user: "2026-11-28，用户明确回复「验收通过 Step 5.3a」"
  new_test_file: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1SchemaParityJdbcSmokeTest.java"
  test_file_sha256: "5e04c3deddd1125ece39160b8f1f44fa6f9847ee6f0ffa63ca5ba2db9ad49599"
  locked_source: "eval/datasets/bird/schema/mysql.json；76,862 bytes；SHA-256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce"
  preflight:
    - "server_hostname=lavm-h22qo14fh5；container=bird_formula1_eval_v2；status=running。"
    - "容器镜像 ID=sha256:e940e93be26b7b609719310aac32c64fde819169406b22d412884f435c1126bf；仅 127.0.0.1:13307 -> 3306/tcp。"
    - "服务器仅监听 127.0.0.1:13307；本机测试前 13307 未监听；容器密码文件可读。"
  gate: "1 run / 0 failures / 0 errors / 1 skipped，未注入 BIRD_EVAL_* 时不会误连库。"
  focused_tests: "1 run / 0 failures / 0 errors / 0 skipped"
  focused_class:
    - "Formula1SchemaParityJdbcSmokeTest: 1"
  real_observations:
    - "database=formula_1；current_user 前缀 bird_ro@；connection_read_only=true；mysql_version=8.4.0。"
    - "tables=13；columns=94；foreignKeys=19；descriptions=93；circuits.alt 描述为空。"
    - "types={date=2, double=6, int=53, text=17, varchar(256)=16}；94/94 COLUMN_TYPE 与官方 Schema 一致，无差异清单。"
    - "nullable={NO=59, YES=35}；columnKeys={=57, MUL=15, PRI=17, UNI=5}；两项仅为真实观测，不声称完成官方可空性/列键一致性验收。"
    - "schemaHash=a8ccbeb2e361b2e74cede80785ea0010506c2247dc4cff1f8f8f62345ea19b88。"
    - "13/13 主键列集合一致；19/19 外键元组一致；官方示例未进入 Mschema。"
  cleanup: "SSH 隧道已关闭；本机 13307 不再监听；本地与服务器临时密码文件均按明确单文件路径删除并复核不存在；未删除或修改容器、镜像、网络或数据卷。"
  full_tests: "159 run / 0 failures / 0 errors / 10 skipped"
  skipped: "Formula1SchemaParityJdbcSmokeTest 1 + Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  evidence:
    - "target/step-5.3a-gate.log；2,838 bytes；SHA-256=144E01098242E7D036B488D1D23D7D5B33F4EDE0E9C5012A36C7AEBD96A9F23C"
    - "target/step-5.3a-focused-real.log；4,204 bytes；SHA-256=1F0D5D1C53EA8702E53A308C6B18DBD324F257E017854D664EC687D93EE55AD3"
    - "target/step-5.3a-full.log；56,673 bytes；SHA-256=297592AC976AEEF7ACAC8CF6A1FC730FEC6D37E01ADEC91565F38C0454A02202"
  diff_check: "PASS（exit 0；仅 LF/CRLF 换行提示，无空白错误）"
  report: "eval/reports/S2_STEP_5_3A.md"
  boundaries:
    - "未执行 DDL/DML、未创建临时表、未采集业务行或样例值、未读取 gold。"
    - "未访问管理库 13306、未查询 mysql.user、未连接第二个 db_id。"
    - "未修改生产代码、SchemaProvider 接口、主 DataSource、application.yml、DodoAgent、AgentController、Runner 或 Prompt。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 5.3a」。本步仅覆盖真实只读列级核验、主外键与官方类型一致性、描述型快照 hash、清理和无数据库全量测试，不表示第二个 db_id、受控样例、Runner 或正式 20 题已完成。"
  next_action: "等待用户指示下一步；未获新批准前不进入 Step 5.3b、受控样例、第二个 db_id、Runner 或正式 20 题。"

step_5_3b1_plan:
  status: "STEP_5_3B1_ACCEPTED_2026-11-28"
  goal: "为 formula_1 的后续受控样例采集建立可测试、可审计的无数据库实现：显式预算、列类型与敏感列过滤、确定性查询、值清洗、fail-closed、独立 artifact policy 及 Service 装配。"
  rationale: "Step 5.3a 已证明真实元数据与官方 Schema 一致，但还没有任何样例值进入 Prompt 的受控路径。若直接在真实库上试查询或把官方 rawExamples 塞入 Mschema，会绕过预算、敏感列过滤、目标绑定和缓存语义。先用 Mock JDBC 固化行为，再在下一步单独批准真实只读采集。"
  expected_files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSamplePolicy.java：四项正数预算及默认值 3/30/120/2s。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSampleCollector.java：评测专用、有界、fail-closed 的样例采集器。"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSamplePolicyTest.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSampleCollectorTest.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaTargetSamplesIntegrationTest.java"
      - "eval/reports/S2_STEP_5_3B1.md"
    modify:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSnapshot.java：新增 metadata-plus-official-descriptions-and-target-samples-v1 policy。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java：新增描述加目标样例的快照装配方法，并修正过期类注释。"
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "只采集 VARCHAR/CHAR/ENUM/SET/TINYTEXT/TEXT/MEDIUMTEXT；按表名+列名规范化 token 跳过密码、密钥、token、邮箱、电话、地址、证件号、银行卡等疑似敏感列。"
    - "采集顺序按表名、列名排序；每列执行 SELECT DISTINCT ... WHERE ... IS NOT NULL ORDER BY ... LIMIT n；标识符反引号转义。"
    - "连接显式只读，Statement 设置 query timeout 和 max rows；值 trim、去空、拒绝超长及控制/格式/换行字符，去重排序。"
    - "全库预算耗尽即停止；任一应采集列 SQL 失败时整体失败，不返回部分样例。"
    - "Service 先在物理表名下采集，再映射规范表名并合并官方描述；新快照使用独立 policy，hash/cacheKey 与 metadata-only、描述型快照隔离。"
    - "官方 rawExamples 不进入 Mschema/Prompt；样例只写入物理字段的 examples，供 Provider 渲染。"
  tests:
    - "预算默认值和四项非正数拒绝。"
    - "文本列采集、INT/敏感列跳过、旧 examples 清空、SQL/只读/timeout/maxRows 断言。"
    - "全库预算和稳定顺序；任一列 SQL 失败时整体失败。"
    - "三种快照 hash/cacheKey 不同且可同时缓存；Provider 可见目标样例和官方描述，但不可见官方 rawExamples 与物理表前缀。"
    - "运行聚焦测试和全量 Maven 测试；既有环境门控跳过项不计为通过。"
  boundary:
    - "不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不采集或保存真实 formula_1 值。"
    - "不修改业务 MschemaIntrospector、SchemaProvider 接口、BirdSchemaProvider 业务入口、主 DataSource、application.yml、DodoAgent、AgentController。"
    - "不使用 gold SQL，不把官方 rawExamples 写入 Mschema 或 Prompt，不调用 LLM，不选题。"
    - "不进入 Step 5.3b2、第二个 db_id、Runner 或正式 20 题。"
  expected_artifacts:
    - "有界、确定性、fail-closed 的评测样例策略与采集器。"
    - "独立 policy 的描述加目标样例快照和 hash/cache/Provider 隔离证据。"
    - "7 个无数据库测试、全量测试结果和日志指纹。"
    - "eval/reports/S2_STEP_5_3B1.md 与更新后的交接记录。"
  validation: "聚焦测试与无数据库全量测试通过；日志大小/SHA-256、git diff --check 和边界声明写入报告；测试后状态为 EXECUTED_PENDING_HUMAN，等待用户验收。"
  exit_condition: "样例采集的类型/敏感列过滤、预算、确定性、清洗、fail-closed、快照隔离和 Provider 输出均有测试证据；任一过滤或失败路径不成立时保持失败，不进入真实采集。"

step_5_3b1_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准 Step 5.3b1」"
  accepted_by_user: "2026-11-28，用户明确回复「验收通过 Step 5.3b1」"
  compile: "PASS（JDK 21.0.7 / Maven 3.8.8）"
  focused_tests: "7 run / 0 failures / 0 errors / 0 skipped"
  focused_classes:
    - "EvaluationSamplePolicyTest: 2"
    - "EvaluationSchemaSampleCollectorTest: 4"
    - "EvaluationSchemaTargetSamplesIntegrationTest: 1"
  full_tests: "166 run / 0 failures / 0 errors / 10 skipped"
  skipped: "Formula1SchemaParityJdbcSmokeTest 1 + Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  new_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSamplePolicy.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSampleCollector.java"
  modified_production_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSnapshot.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java"
  new_test_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSamplePolicyTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaSampleCollectorTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaTargetSamplesIntegrationTest.java"
  verified_behavior:
    - "默认预算 3 值/列、30 code points、120 总值、2s 超时；非正数预算拒绝。"
    - "只采集文本类字段；敏感词根列与 INT 列不查询；无可采集列时不打开连接。"
    - "SQL 使用 DISTINCT/IS NOT NULL/ORDER BY/LIMIT，连接只读，Statement 设置 timeout 与 max rows；值 trim、去空、去重排序、拒绝超长和控制字符。"
    - "全库预算按稳定表列顺序生效；任一应采集列失败时整体失败并保留表列定位。"
    - "描述加目标样例快照 policy 为 metadata-plus-official-descriptions-and-target-samples-v1；与 metadata-only、描述型快照的 schemaHash/cacheKey 不同且可同时缓存。"
    - "Provider 可见目标样例和官方描述，不可见官方 rawExamples（Sepang 标记）与物理表前缀。"
  boundaries:
    - "只用 Mock JDBC 与合成 Mschema；未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未采集真实 formula_1 样例值。"
    - "未修改业务 MschemaIntrospector、SchemaProvider 接口、BirdSchemaProvider 业务入口、主 DataSource、application.yml、DodoAgent 或 AgentController。"
    - "未使用 gold SQL，未把官方 rawExamples 写入 Mschema/Prompt，未调用 LLM，未选题。"
    - "未进入 Step 5.3b2、第二个 db_id、Runner 或正式 20 题。"
  evidence:
    - "target/step-5.3b1-focused-final.log；5,153 bytes；SHA-256=BD635D47F9E7B4B2778A5CF3312C555DC2A2C90F02C6F37C41DA633144CADB23"
    - "target/step-5.3b1-full.log；57,468 bytes；SHA-256=2622386EB0AD78FD5272DB0D3408A6E922812FB856A5AEEBEA5FE419AE38C8E9"
  diff_check: "PASS（exit 0；仅 LF/CRLF 换行提示，无空白错误）"
  report: "eval/reports/S2_STEP_5_3B1.md"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 5.3b1」。仅覆盖 Mock JDBC 下的采集与装配行为，不证明真实 formula_1 样例质量、敏感列覆盖、权限或代表性。"
  next_action: "向用户展示 Step 5.3b2 拟议方案并等待批准；未批准前不连接真实 formula_1、不建 SSH 隧道、不采集真实样例值。"

step_5_3b2_plan:
  status: "STEP_5_3B2_ACCEPTED_2026-11-28"
  goal: "在真实 formula_1 只读目标上验证受控样例采集：用默认预算生成描述加目标样例快照，审计样例数量/长度/排序/去重/类型边界，并证明样例值来自真实目标而非官方 rawExamples。"
  rationale: "Step 5.3b1 只用 Mock JDBC 证明实现逻辑，不能证明真实库的可读权限、实际样例分布、查询耗时、清洗后的结果或 Provider 输出。Step 5 要求通过现有 SchemaProvider 接入受控样例，因此需要在明确批准后做一次有界真实只读验证。"
  expected_files:
    new:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1TargetSamplesJdbcSmokeTest.java：环境门控的真实只读样例采集测试。"
      - "eval/reports/S2_STEP_5_3B2.md"
    modify:
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "复用 EvaluationTargetRegistry.fromEnvironment、EvaluationTargetResolver、EvaluationDataSourceManager、MschemaIntrospector、EvaluationSchemaService、BirdSchemaDescriptionCatalog、EvaluationSamplePolicy.DEFAULT 和 EvaluationSchemaSampleCollector，不新增业务入口。"
    - "测试调用 snapshotMetadataWithOfficialDescriptionsAndTargetSamples，一次生成描述加目标样例快照；同时生成 metadata-only 与描述型快照，断言三种 schemaHash/cacheKey 不同。"
    - "断言 13 表/94 列/19 外键/93 条官方描述，circuits.alt 仍为空描述；官方 rawExamples 不进入 Mschema。"
    - "断言只有文本类字段可能带样例；每列最多 3 个值、每值最多 30 code points、全库最多 120 个值；每个字段的值已排序、去重、非空，且不含换行/控制/格式字符。"
    - "对抽样列做同 SQL 的直接查询对照，证明快照样例来自真实 formula_1；失败信息只输出表名/列名/计数/长度，不输出样例值。"
    - "Provider 输出断言包含官方描述和 Examples 标记；缓存可按键取回同一快照。日志只输出聚合统计和 hash，不打印样例值。"
  transport:
    - "执行前只读确认服务器容器 bird_formula1_eval_v2 为 running、仅服务器 loopback 13307 监听、本机 13307 未被占用；若被占用则停止，不终止未知进程。"
    - "通过现有 SSH 凭据建立仅绑定本机 127.0.0.1:13307 的转发，不使用公网 13307，不修改 Docker 端口/容器/镜像/卷。"
    - "服务器临时密码文件使用明确单文件路径 /tmp/bird_ro_password.step5.3b2，权限 600；复制到仓库外 $env:USERPROFILE\\.dodo-eval\\bird_ro_password.step5.3b2。全程不打印密码，不写入仓库或命令参数。"
    - "只注入 BIRD_EVAL_TARGET_ID/BIRD_EVAL_JDBC_URL/BIRD_EVAL_DB_USER/BIRD_EVAL_DB_PASSWORD_FILE；使用 bird_ro 只读账号。"
  verification:
    - "真实聚焦测试预期 1 run / 0 failures / 0 errors / 0 skipped；若样例分布或清洗结果与预期不符，保留真实结果并停止，不改测试迁就通过。"
    - "记录 sampledColumns、sampledValues、每列 0/1/2/3 值分布、最大 code points、schemaHash、耗时和失败列；不记录样例原文。"
    - "测试后关闭 SSH 隧道并确认本机 13307 不再监听；按明确单文件路径删除本地和服务器临时密码文件并复核不存在。"
    - "随后在无 BIRD_EVAL_*、无隧道的进程运行全量测试；新增 1 个环境门控跳过，预计 167 run / 0 failures / 0 errors / 11 skipped，跳过不计为通过。"
    - "记录聚焦/全量日志大小与 SHA-256、git diff --check，并更新报告和交接记录。"
  boundary:
    - "不执行 DDL/DML、不创建临时表、不导入数据、不读取 gold 或参考 SQL、不访问管理库 13306、不连接第二个 db_id。"
    - "不修改生产代码、业务 MschemaIntrospector、SchemaProvider 接口、BirdSchemaProvider 业务入口、主 DataSource、application.yml、DodoAgent、AgentController、Runner 或 Prompt。"
    - "不把样例值写入仓库、报告或日志；不把官方 rawExamples 当作样例来源；不调用 LLM、不选题、不跑正式 20 题。"
    - "若真实测试暴露生产代码缺陷，停止并展示证据，等待单独批准后再改代码。"
  expected_artifacts:
    - "真实 formula_1 的描述加目标样例快照 hash 与聚合样例统计。"
    - "样例来源对照、预算/长度/排序/去重/类型边界和 Provider 输出证据。"
    - "隧道关闭、临时凭据清理、无数据库全量测试和日志指纹。"
    - "eval/reports/S2_STEP_5_3B2.md 与更新后的交接记录。"
  exit_condition: "真实只读测试证明受控样例确实来自 formula_1，且预算、类型边界、清洗、排序去重、描述合并、hash/cache 和 Provider 输出均符合约束；任一约束失败或出现未批准的数据访问时停止。"

step_5_3b2_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准 Step 5.3b2」"
  accepted_by_user: "2026-11-28，用户明确回复「验收通过 Step 5.3b2」"
  new_test_file: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/Formula1TargetSamplesJdbcSmokeTest.java"
  test_file_size: "16,291 bytes"
  test_file_sha256: "C77781275F9DA0C7940B9744610A39C0150270CD38C28A854B984E7165CC4610"
  locked_source: "eval/datasets/bird/schema/mysql.json；76,862 bytes；SHA-256=5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce"
  preflight:
    - "server_hostname=lavm-h22qo14fh5；container=bird_formula1_eval_v2；status=running；restart=unless-stopped。"
    - "仅 127.0.0.1:13307 -> 3306/tcp；本机 13307 测试前未监听；服务器与本机临时密码文件均为 49 bytes。"
  gate: "1 run / 0 failures / 0 errors / 1 skipped，未注入 BIRD_EVAL_* 时不会误连库。"
  focused_tests: "1 run / 0 failures / 0 errors / 0 skipped"
  focused_class:
    - "Formula1TargetSamplesJdbcSmokeTest: 1"
  real_observations:
    - "database=formula_1；current_user 前缀 bird_ro@；connection_read_only=true；mysql_version=8.4.0。"
    - "schemaHash=ee552465c429e6653bb41c77ca882f3b6e69a6ff0585776dc8b72406ec78b16d。"
    - "tables=13；columns=94；foreignKeys=19；descriptions=93；circuits.alt 描述为空。"
    - "eligibleColumns=33（text 17 + varchar(256) 16）；sampledColumns=28；totalValues=80；maxValuesPerColumn=3；maxCodePoints=23；elapsedMs=20585。"
    - "非文本字段无样例；样例均排序、去重、非空、无控制/换行字符，未超过每列 3 个、全库 120 个和单值 30 code points 预算。"
  provenance: "circuits.name、constructors.name、drivers.surname、status.status 四列与同 SQL 直接查询结果完全一致，证明样例来自真实 formula_1，不是官方 rawExamples；日志未输出样例原文。"
  snapshot_guarantees:
    - "metadata-only、描述型、描述加样例三种 schemaHash 互不相同；描述型与描述加样例 cacheKey 不同。"
    - "EvaluationSchemaCache 可按 combined.cacheKey 取回同一快照。"
    - "BirdSchemaProvider 输出包含 Examples: [ 和官方描述 full name of circuit。"
  first_run_correction: "首次真实运行失败于测试自身预期 34 列，实际 33 列；Step 5.3a 已实测 text=17、varchar(256)=16，故只修正测试预期并重跑，生产代码未改。首次失败日志已被成功运行覆盖，未单独保留文件。"
  cleanup: "SSH 隧道已关闭；本机 13307 不再监听；本地与服务器临时密码文件均按明确单文件路径删除并复核不存在；容器仍 running、restart=unless-stopped、仅 127.0.0.1:13307->3306/tcp；未删除或修改容器、镜像、网络、数据卷，未执行 prune。"
  full_tests: "167 run / 0 failures / 0 errors / 11 skipped"
  skipped: "Formula1SchemaParityJdbcSmokeTest 1 + Formula1TargetSamplesJdbcSmokeTest 1 + Formula1PipelineSmokeTest 3 + EvaluationTargetJdbcSmokeTest 2 + TraceMigrationIntegrationTest 2 + TraceWriteHealthProbeIntegrationTest 2；未将跳过计为通过"
  evidence:
    - "target/step-5.3b2-gate.log；2,840 bytes；SHA-256=79BB8A254BBC04EC6E7814A18A9FFF3A93945465497CED7B7ECC3FF5D89661D2"
    - "target/step-5.3b2-focused-real.log；5,082 bytes；SHA-256=180A07CFE4635DAD4A13E1A0224646F7776E723366F38C7232EBF35D52EA0357"
    - "target/step-5.3b2-full.log；57,733 bytes；SHA-256=9E29D006BB171806380194F572492F7E45541A0DAFC1993A8FC3852AC00A616C"
  diff_check: "PASS（exit 0；仅 LF/CRLF 换行提示，无空白错误）"
  report: "eval/reports/S2_STEP_5_3B2.md"
  boundaries:
    - "只读取真实 formula_1 的元数据和有界文本样例；未执行 DDL/DML、未导入数据、未读取 gold、未访问管理库 13306、未连接第二个 db_id。"
    - "未修改生产代码、业务 MschemaIntrospector、SchemaProvider 接口、BirdSchemaProvider 业务入口、主 DataSource、application.yml、DodoAgent、AgentController、Runner 或 Prompt。"
    - "样例值未写入仓库、报告或日志；未调用 LLM、未选题、未跑正式 20 题。"
  risks:
    - "33 个文本类候选列中有 5 列没有样例；本次只记录聚合数量，未逐列分类原因。"
    - "未人工逐值审查 80 个样例；敏感列判断仍是名称启发式，不能替代完整数据分类。"
    - "仅覆盖 formula_1，不覆盖第二个 db_id、Runner、Prompt 或正式 20 题。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 5.3b2」。仅覆盖真实 formula_1 受控样例采集与清理，不表示第二个 db_id、Runner、Prompt 或正式 20 题已完成。"
  next_action: "Step 6.1 已获用户验收；见 step_6_1_result 和 step_6_2_plan。"

step_6_1_plan:
  status: "ACCEPTED_2026-11-28"
  goal: "在不修改生产代码的前提下，盘点 BIRD 提示词可能接触到的业务内容，并用无数据库契约测试锁定当前评测 SchemaProvider 的表集合隔离；同时记录业务 MSchema 样例的潜在越权风险，供下一步决策。"
  rationale: "Step 5.3b2 已证明评测 Schema 快照能读取真实 formula_1，但尚未把它接入任何 Agent/Prompt。当前业务入口仍是 YAML Sakila 模式，包含 Sakila 表、术语表、currentTime 规则和业务工具；若直接把 DodoAgent 用于 BIRD，会把业务内容带进提示词。先审计并锁定隔离边界，再做生产改造。"
  expected_files:
    new:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdPromptIsolationContractTest.java：合成 13 表 formula_1 快照，验证 BirdSchemaProvider 只暴露目标表、拒绝管理表，且不出现 Sakila 术语。"
      - "eval/reports/S2_STEP_6_1.md：泄漏面矩阵、当前证据、风险和下一步建议。"
    modify:
      - "docs/evaluation/S2_HANDOFF.md"
  audit_matrix:
    - "SystemPrompt：业务身份 + currentTime 规则；不含 Sakila 词，但不是 BIRD 专用提示词，不能直接复用。"
    - "SchemaCatalogService/schema/dodo_agentx.yml：Sakila 表、业务术语和相对时间口径；当前 application.yml 为 provider=yml，业务入口会加载；BIRD 路径不得使用。"
    - "LookupGlossaryTool：从 YAML glossary 构建，DodoAgent 作为延迟工具注册；直接复用 DodoAgent 会把 Sakila 术语带进 BIRD。"
    - "MschemaProvider/MschemaCacheService：业务库自省和固定 Redis key；MschemaCacheService 为无条件 @Service，@PostConstruct 会 refresh，provider=yml 不会关闭该路径；BIRD 必须使用 BirdSchemaProvider，不得复用该缓存。"
    - "TimeTool：常驻 currentTime 工具；BIRD 相对时间应由数据/题目定义决定，不能默认使用系统当前时间。"
    - "DodoAgent 工具面：Skills、文件、Tavily、图表、TodoWrite、Grep 等与 BIRD 无关，BIRD 工具集必须单独装配。"
    - "管理表：agentx_session/agentx_conversation/agentx_file/agentx_trace/agentx_skill/agentx_memory/agentx_pause_state/sys_user 等位于业务库；formula_1 目标不包含它们，BirdSchemaProvider 必须拒绝未知表。"
  latent_risk:
    - "业务 MSchema 的 collectExamplesAsync 使用 SELECT DISTINCT ... LIMIT，不带数据范围条件；MschemaCacheService 以固定 key 全用户共享，且不受 provider=yml 条件约束。启动 refresh 可能执行样例采集；样例可能包含用户无权查看的行，是待修复风险，不能当作已安全。"
  tests:
    - "用 EvaluationSchemaTestFixtures 构造 13 表 formula_1 合成快照，断言 listTables 只出现 13 个 BIRD 表名，不出现任何 agentx_*、sys_* 或 user_profile。"
    - "断言 describeTables 对 circuits 等目标表输出字段/描述/样例；对管理表返回未找到，不输出管理表字段或内容。"
    - "断言 Provider 输出不出现 sakila、film、rental、payment、staff、store 等业务词根；测试只证明当前隔离契约，不证明真实 Agent 已接线。"
    - "运行聚焦测试和无数据库全量测试；跳过项不计为通过。"
  boundary:
    - "不修改生产代码、SystemPrompt、DodoAgent、SchemaCatalogService、application.yml、主 DataSource 或任何业务入口。"
    - "不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不接入 Runner/Prompt。"
    - "不把审计结果写成已修复；业务 MSchema 样例风险和 currentTime/Sakila 隔离仍需后续生产改造。"
    - "不进入第二个 db_id、正式 20 题或 Step 7 配置。"
  expected_artifacts:
    - "eval/reports/S2_STEP_6_1.md 中的泄漏面矩阵、当前证据和风险分级。"
    - "BirdPromptIsolationContractTest 的通过的隔离契约测试。"
    - "更新的交接记录和下一步选项。"
  validation: "聚焦测试与无数据库全量测试通过；报告和交接记录写入实际测试结果、日志指纹和 git diff --check；状态保持 EXECUTED_PENDING_HUMAN。"
  exit_condition: "评测 SchemaProvider 的表集合/未知表隔离有测试证据，业务提示词和样例风险有可复核的代码依据；不把审计完成当作生产隔离完成。"

step_6_1_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28，用户明确回复「批准执行 Step 6.1」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_6_1.md"
  report_size_bytes: 8918
  report_sha256: "15B18C3BC54FC02D55B94984A9A45D8DE789A010E5538869D201D07CE59E406F"
  new_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdPromptIsolationContractTest.java"
    - "eval/reports/S2_STEP_6_1.md"
  modified_files:
    - "docs/evaluation/S2_HANDOFF.md"
  test_contract:
    - "使用 EvaluationSchemaTestFixtures.formula1Context() 和内存合成 13 表快照，不读取真实数据库。"
    - "listTables 只出现 formula_1 的 13 张注册表，不出现 agentx_*、sys_*、user_profile 或 Sakila 业务词根。"
    - "describeTables 只渲染绑定快照中的目标表字段、描述和样例，不渲染物理表名。"
    - "管理表和未知表只返回未找到提示，不返回目标字段、样例或管理表字段块。"
    - "目标表与管理表混合请求时，只渲染目标表内容，并把管理表列入缺失提示。"
  static_audit:
    - "SystemPrompt 是业务 Agent 提示词，包含 currentTime 相对时间规则；不是 BIRD 专用提示词。"
    - "application.yml 仍使用 provider=yml；SchemaCatalogService 固定加载 schema/dodo_agentx.yml，该文件含 Sakila 表、术语和业务时间口径。"
    - "LookupGlossaryTool 从 YAML glossary 构建，DodoAgent 作为延迟工具注册；直接复用会把业务术语带入 BIRD。"
    - "MschemaProvider 绑定业务 CacheService；MschemaCacheService 使用固定 key data-agent:mschema:schema，且为无条件 @Service、@PostConstruct 会 refresh，provider=yml 不会关闭该路径。"
    - "MschemaIntrospector.collectExamplesAsync 的样例 SQL 为 SELECT DISTINCT ... LIMIT ...，没有数据范围条件；固定缓存全用户共享。"
    - "sql/init.sql 含 agentx_session、agentx_conversation、agentx_file、agentx_trace、agentx_skill、agentx_memory、agentx_pause_state、sys_user、sys_role、sys_dept、user_profile 等管理表。"
  tests:
    first_focused_run: "4 run / 2 failures / 0 errors / 0 skipped；失败为测试自身断言过严，生产代码未改"
    focused_after_fix: "4 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    full_no_database: "171 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    environment:
      - "BIRD_EVAL_ENV_ABSENT"
      - "LOCAL_13307_LISTENING=False"
  evidence:
    - path: "target/step-6.1-focused-first-failure.log"
      size_bytes: 6048
      sha256: "CE78ADD90E0B8327383EBEF8FF615DAC33BCF9BE696EC91D9ECE1DFD1DF3B4C6"
    - path: "target/step-6.1-focused.log"
      size_bytes: 2827
      sha256: "05192ABFB2C409CE8F302FCBAD79A02C6F9D4D367A6C63FD758F4DC04C458F9C"
    - path: "target/step-6.1-full.log"
      size_bytes: 57989
      sha256: "A190FA608F058C1C4725CEC1DCFEF5A37B05C10A083140C0C60443AB8A2EF496"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/BirdPromptIsolationContractTest.java"
      size_bytes: 8093
      sha256: "F70AECD2ACD3D096FC5D73906FB00F5C60C8D0E5944F9311A6C3DBA4E7DF569D"
  diff_check: "PASS（exit 0；仅有 Git LF/CRLF 换行提示，无空白错误）"
  boundaries:
    - "未修改生产代码、SystemPrompt、DodoAgent、SchemaCatalogService、application.yml、主 DataSource、业务入口、Runner 或 Prompt。"
    - "未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未调用 LLM、未读取 gold/参考 SQL。"
    - "未接入 Runner/Prompt，未进入第二个 db_id，未选择或执行正式 20 题。"
  risks:
    - "测试只证明评测 BirdSchemaProvider 对合成快照的隔离契约，不证明 DodoAgent 已接入 BIRD。"
    - "SystemPrompt 的 currentTime 和业务规则、YAML Sakila glossary、业务工具面尚未改造。"
    - "业务 MschemaIntrospector 的样例 SQL 无数据范围条件，固定缓存全用户共享；MschemaCacheService 不受 provider=yml 条件约束，启动 refresh 仍可能执行样例采集，不能当作已安全。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 6.1」。仅覆盖静态审计、合成 Schema 隔离契约、测试结果和风险记录，不表示 DodoAgent 已接入 BIRD 或业务 MSchema 样例风险已修复。"
  next_action: "向用户展示 Step 6.2 方案并等待批准；不修改生产代码、不接入 Runner/Prompt、不进入第二个 db_id 或正式 20 题。"

step_6_2_plan:
  status: "ACCEPTED_2026-11-28"
  goal: "先收口业务 MSchema 的活跃样例泄露面：provider=yml 时不再初始化缓存服务，provider=mschema 时默认不执行样例 SQL；保留显式兼容开关但不宣称其安全。"
  rationale: "Step 6.1 复核发现 MschemaCacheService 是无条件 @Service，@PostConstruct 会调用 refresh；provider=yml 只控制 MschemaProvider，不会关闭缓存服务。其固定 Redis key 和 MschemaIntrospector 的无数据范围 SELECT DISTINCT 样例 SQL 可能在启动时把跨用户行值写入共享缓存。先做默认关闭和条件装配，避免在 BIRD 接入前继续扩大风险。"
  recommended_decision: "默认 data-agent.schema.mschema.collect-examples=false；业务 MSchema Prompt 暂时不展示样例。保留显式 true 仅用于受控兼容测试，必须在行级授权和缓存隔离验证后才能讨论生产开启。"
  expected_files:
    modify:
      - "src/main/resources/application.yml：在 data-agent.schema.mschema 下增加 collect-examples: false"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaCacheService.java：增加 provider 条件装配、读取 collect-examples 并传给自省器"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java：增加带 collectExamples 的公开自省重载，复用现有 metadata-only 路径"
      - "docs/evaluation/S2_HANDOFF.md"
    new:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaCacheSamplePolicyTest.java"
      - "原计划另建 MschemaIntrospectorSamplePolicyTest；实际未新建，复用既有 MschemaIntrospectorDataSourceTest 的 metadata-only 用例，并在报告中记录该决定。"
      - "eval/reports/S2_STEP_6_2.md"
  proposed_behavior:
    - "provider=yml 时 MschemaCacheService 不装配，不执行启动 refresh；MschemaProvider 仍按既有条件保持 yml 路径。"
    - "provider=mschema 时 MschemaCacheService 使用 collect-examples 配置；默认 false，不执行任何样例 SQL，字段 examples 为空。"
    - "显式 true 时保留原有样例采集，但启动日志明确警告该开关不解决行级授权，不能写成安全能力。"
    - "固定 Redis key 在样例关闭后只保存无样例的元数据；BIRD Provider/Runner/Prompt 不变。"
  tests:
    - "使用 Mockito/合成 JDBC 验证 collectExamples=false 时样例 SQL 和执行次数为 0，examples 为空。"
    - "验证 collectExamples=true 的受控兼容路径仍可工作，但只作为测试证据，不作为生产安全结论。"
    - "验证 MschemaCacheService 的默认值与 refresh 调用参数；若可稳定建立上下文，再验证 provider=yml 时不装配缓存服务。"
    - "运行聚焦测试和无数据库全量测试；11 个既有环境门控跳过项不计为通过。"
  boundaries:
    - "不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL。"
    - "不修改 BIRD Provider、Runner、Prompt、DodoAgent、SchemaProvider 接口、主 DataSource 或评测目标。"
    - "不把关闭样例写成业务 MSchema 已完成行级授权；仍需后续按用户/部门 scope 的样例与缓存隔离方案。"
    - "不进入第二个 db_id、正式 20 题或 Step 7。"
  expected_artifacts:
    - "eval/reports/S2_STEP_6_2.md 中的默认策略、测试结果、兼容开关风险和行为影响。"
    - "聚焦测试与无数据库全量测试结果、日志指纹和 git diff --check。"
    - "更新后的交接记录和下一步选项。"
  validation: "聚焦测试与无数据库全量测试通过；报告和交接记录记录实际配置、测试日志和边界；执行后先为 EXECUTED_PENDING_HUMAN，用户已验收，当前为 ACCEPTED_2026-11-28。"
  exit_condition: "provider=yml 不初始化缓存服务；provider=mschema 默认不采集样例；测试证明样例 SQL 未执行；不把兼容开关写成已获得行级授权。"

step_6_2_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准执行 Step 6.2」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_6_2.md"
  report_size_bytes: 7938
  report_sha256: "F1D1F9276694962EBA8EC383F9AD591DBDED7372255931C3F3A73B0B491BE24D"
  code_changes:
    - "MschemaCacheService：增加 @ConditionalOnProperty(data-agent.schema.provider=mschema, matchIfMissing=true)。"
    - "MschemaCacheService：构造器读取 data-agent.schema.mschema.collect-examples，代码默认 false；refresh 显式传给自省器；true 时输出无行级授权警告。"
    - "MschemaIntrospector：增加公开 readSchema(catalog, schema, excludeTables, collectExamples) 重载；旧重载继续默认 true 以兼容。"
    - "application.yml：本地配置 provider=yml、collect-examples=false；该文件被 Git 忽略，不属于受跟踪差异。"
  intended_behavior:
    - "provider=yml 时按注解条件不装配 MschemaCacheService，预期不执行启动 refresh。"
    - "provider=mschema 且未显式配置时，业务缓存 collectExamples=false，不执行样例 SQL，字段 examples 为空。"
    - "显式 collect-examples=true 保留兼容路径，但样例仍不受行级授权保护，固定 Redis key 仍为全用户共享。"
  tests:
    focused: "6 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    focused_breakdown: "MschemaCacheSamplePolicyTest 3；MschemaIntrospectorDataSourceTest 3"
    full_no_database: "174 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "Formula1SchemaParityJdbcSmokeTest 1；Formula1TargetSamplesJdbcSmokeTest 1；Formula1PipelineSmokeTest 3；EvaluationTargetJdbcSmokeTest 2；TraceMigrationIntegrationTest 2；TraceWriteHealthProbeIntegrationTest 2"
    environment:
      - "BIRD_EVAL_ENV_ABSENT"
      - "LOCAL_13307_LISTENING=False"
    limitation: "条件装配测试只检查 @ConditionalOnProperty 注解元数据，未启动完整 Spring 上下文，不能宣称已用容器级证据证明 provider=yml 时 MschemaCacheService Bean 不存在。"
  evidence:
    - path: "target/step-6.2-focused.log"
      size_bytes: 6338
      sha256: "B5C5803A8FB6279402333806B40E1B889DFFF43E4B19F0AE3C74A6FF6051C913"
    - path: "target/step-6.2-full.log"
      size_bytes: 58783
      sha256: "387D1262EEF9232BAE8CBE0897CEFFC4D81BD16051F8649F090CA0AB0082D043"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaCacheSamplePolicyTest.java"
      size_bytes: 3393
      sha256: "CCC9F3BC3D6AA2DCF4C1A0D8FF48638FD67140520A439F82BEAD0B7B50B27D82"
  diff_check: "PASS（exit 0；仅有 Git LF/CRLF 换行提示，无空白错误）"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未调用 LLM、未读取 gold/参考 SQL。"
    - "未修改主 DataSource、DodoAgent、SchemaProvider 接口、Runner、Prompt 或评测目标。"
    - "未进入第二个 db_id、正式 20 题或 Step 7。"
  risks:
    - "行级授权尚未实现；固定 Redis key 尚未按用户、部门或数据范围分区。"
    - "显式 collect-examples=true 仍不安全，不能用于生产结论。"
    - "application.yml 被 Git 忽略，且 matchIfMissing=true 意味着外部配置缺失时缓存服务仍会装配；部署配置需单独管理。"
    - "未做完整 Spring 上下文条件装配测试，也未在真实数据库审计日志中验证样例 SQL 执行次数。"
  static_dependency_check: "主代码中只有 MschemaProvider 注入 MschemaCacheService，两者使用同一 provider=mschema 条件；@EnableScheduling 也存在于 DodoAgentxApplication，排除缓存服务预期不会单独关闭全局调度。该结果来自静态检索，不是上下文级测试。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 6.2」。仅覆盖 provider 条件装配、默认关闭样例采集、显式兼容开关风险、无数据库测试和记录完整性，不表示行级授权、共享缓存隔离、完整 Spring 上下文验证、Runner/Prompt 接入、第二个 db_id 或正式 20 题已完成。"
  next_action: "Step 6.3b 已验收通过，见 step_6_3b_result；下一步展示 Step 7 的配置与提示词声明方案，等待用户批准。"

step_6_3a_plan:
  status: "ACCEPTED_2026-11-28"
  parent_step: "S2 Step 6"
  title: "独立 BIRD 提示词组装器与泄漏契约"
  goal: "新增一个纯代码、无数据库的 BIRD 提示词组装边界，只接收当前 target_id、db_id、Schema hash、目标 Schema、官方 evidence 和问题，生成可测试的 BIRD prompt；明确拒绝业务 SystemPrompt、Sakila glossary、业务相对时间规则、管理表和业务工具声明。"
  why_now: "Step 6.1 已证明业务 SystemPrompt 含豆豆身份、Skills 规则和 currentTime；DodoAgent 还常驻时间、文件、搜索、图表和业务 Schema 工具。Step 6.2 已关闭默认业务 MSchema 样例采集。现在需要先建立提示词隔离层，再由 Step 7 实现 benchmark-bird 配置和实际 Agent/Runner 装配。"
  recommended_scope: "只做 Step 6.3a，不直接改 DodoAgent 或 SystemPrompt，避免影响线上业务助手，也避免把“新增一个字符串拼装器”误写成 BIRD Agent 已接入。"
  non_goals:
    - "不修改业务 SystemPrompt、DodoAgent、SchemaCatalogService、YamlSchemaProvider、MschemaProvider、主 DataSource 或 application.yml。"
    - "不创建 eval/config/benchmark-bird.yaml；该配置、实际 Agent 工具面和模型装配属于 Step 7。"
    - "不接 Runner、不调用 LLM、不连接数据库、不建 SSH 隧道、不操作 Docker、不读取 gold/参考 SQL。"
    - "不决定 S3 的最终 SQL 提交格式、不选题、不进入第二个 db_id 或正式 20 题。"
  files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPrompt.java：不可变提示词产物，记录 target_id、db_id、schemaHash、contractVersion 和 text。"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java：从 EvaluationSchemaSnapshot、问题和非空 evidence 构造 BIRD prompt；只使用 BirdSchemaProvider 暴露的目标 Schema。"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java：无数据库隔离契约测试。"
      - "eval/reports/S2_STEP_6_3A.md：方案执行后的实际结果、证据、限制和验收状态。"
    modify:
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "BirdPromptBuilder 不依赖 Spring 容器，不注入 SchemaCatalogService、UserContextBuilder、SkillManager 或 TimeTool。"
    - "构造时接收一个 EvaluationSchemaSnapshot，明确读取 context.targetId()、context.dbId()、schemaHash()。"
    - "Schema 文本通过现有 BirdSchemaProvider.describeTables(全部注册 canonical 表) 生成，继续复用 Step 5 的目标表裁剪和未知表拒绝边界。"
    - "输入问题必须非空白；evidence 可选，为空时不生成 evidence 段；不接收 gold、参考 SQL 或人工裁决输入。"
    - "固定 contractVersion，例如 bird-prompt-isolation-v1，便于后续 trace 和回归定位。"
  prompt_contract:
    - "包含：BIRD 任务身份、target_id、db_id、schemaHash、目标 Schema、问题，以及存在时的官方 evidence。"
    - "不包含：豆豆身份、Sakila 表名或 glossary、currentTime 相对时间规则、SkillsTool、tool_search、Tavily、文件工具、图表工具、管理表名。"
    - "不包含：gold SQL、reference SQL、人工裁决、历史业务会话记忆或上一个 db_id 的 Schema。"
    - "同一 snapshot、问题、evidence 重复生成的文本完全一致；不同 db_id/schemaHash 的产物可区分。"
  tests:
    - "用合成 formula_1 快照验证 prompt 包含全部 13 张目标表、db_id、target_id、schemaHash 和 contractVersion。"
    - "验证 prompt 不出现 sakila、film、rental、payment、staff、store、agentx_、sys_、user_profile 等业务/管理表词根。"
    - "验证 prompt 不出现 currentTime、SkillsTool、tool_search、Tavily、Filesystem、Grep、chart 等业务工具或时间声明。"
    - "验证官方 evidence 仅在非空时出现，且 prompt 不出现 gold/reference SQL 内容。"
    - "验证空白问题被拒绝；同一输入确定性一致；不同 db_id 或 schemaHash 不串用。"
  verification:
    focused: "mvn -Dtest=BirdPromptIsolationTest,BirdPromptIsolationContractTest test；0 failures、0 errors。"
    full: "mvn test；无数据库环境门控测试跳过项如实记录，不计为通过。"
    static: "git diff --check 通过；报告记录文件 hash、测试计数和边界。"
  expected_artifacts:
    - "BirdPrompt、BirdPromptBuilder、BirdPromptIsolationTest。"
    - "eval/reports/S2_STEP_6_3A.md 中的实际 prompt 摘要、泄漏检查、测试结果和未完成项。"
    - "更新后的 S2 交接记录，状态先为 EXECUTED_PENDING_HUMAN，等待用户验收。"
  approval_required: true
  exit_condition: "在不改业务入口的前提下，存在可复用的独立 BIRD prompt 组装器；测试证明业务/管理/工具/时间内容不会进入输出，且未接 Runner/LLM；仍需 Step 7 才能声明 BIRD Agent 装配完成。"

step_6_3a_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 6.3a」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_6_3A.md"
  report_size_bytes: 6924
  report_sha256: "628BA54AB0FC24943AB5342BEE99177E3E824CA1C6E940BFE67074325291CD93"
  new_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPrompt.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java"
    - "eval/reports/S2_STEP_6_3A.md"
  modified_files:
    - "docs/evaluation/S2_HANDOFF.md"
  actual_behavior:
    - "BirdPromptBuilder 绑定单个 EvaluationSchemaSnapshot，按 canonical 表名排序。"
    - "Schema 文本来自现有 BirdSchemaProvider，不读取业务 YAML 或主数据源。"
    - "提示词包含 target_id、db_id、schemaHash、prompt_contract、目标 Schema、可选 evidence 和问题。"
    - "空白问题拒绝；空 evidence 省略段落；同输入输出确定性一致。"
    - "未注册 Spring Bean，未修改业务 SystemPrompt/DodoAgent/application.yml，未接 Runner/LLM。"
  tests:
    focused: "9 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    new_tests: "BirdPromptIsolationTest 5 个"
    full_no_database: "179 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "Formula1SchemaParityJdbcSmokeTest 1；Formula1TargetSamplesJdbcSmokeTest 1；Formula1PipelineSmokeTest 3；EvaluationTargetJdbcSmokeTest 2；TraceMigrationIntegrationTest 2；TraceWriteHealthProbeIntegrationTest 2"
    environment:
      - "BIRD_EVAL_ENV_ABSENT=True"
      - "LOCAL_13307_LISTENING=False"
  preview:
    path: "target/step-6.3a-prompt-preview.txt"
    size_bytes: 943
    characters: 713
    table_blocks: 13
    sha256: "DE09AA1C7C5E12C40D07E4E1D4D66287B8062A0C0C3C14A803ACF46991B6CF77"
    note: "使用合成 formula_1 快照，表只有表名、没有真实字段内容；不连接数据库。"
  evidence:
    - path: "target/step-6.3a-focused.log"
      size_bytes: 3955
      sha256: "84C60FF2B5AD37DB46687C0D1DCD213D27DB904A1DED11D18ABEFD39860567E5"
    - path: "target/step-6.3a-full.log"
      size_bytes: 59024
      sha256: "1F7D2013FCFED84F454F9F7EA807D8EC5F673B04D5054B896D18190B46760BEC"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPrompt.java"
      size_bytes: 837
      sha256: "DC88ED2180B7CDC5F2B8F25E6F0C7C2ACEC3B94D8CE5032546D5036CCCA0B69B"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java"
      size_bytes: 3450
      sha256: "D0119C0DE1942CAF4FEFB5E793027CD1F44F64927E513BAB08451C27F77E6ED7"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java"
      size_bytes: 10037
      sha256: "994B80BF2EF2E700392426E390F91F10E3D530634CA84428FE7BCC8D0C3BAE5A"
  diff_check: "PASS（exit 0；仅有 Git LF/CRLF 换行提示，无空白错误）"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未调用 LLM、未读取 gold/参考 SQL。"
    - "未修改业务 SystemPrompt、DodoAgent、SchemaCatalogService、MschemaCacheService、application.yml、主 DataSource、Runner 或评测目标。"
    - "未创建 benchmark-bird.yaml，未进入 Step 7、第二个 db_id 或正式 20 题。"
  risks:
    - "测试只证明字符串隔离与确定性，不证明模型遵守提示词。"
    - "question/evidence 的提示注入清洗、真实 Schema 长度/token 预算尚未实现。"
    - "未接入 DodoAgent/Spring AI/Runner，不能写成 BIRD Agent 已接通。"
    - "未实现行级授权或 gold 访问隔离。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 6.3a」。仅覆盖独立提示词组装器、无数据库隔离测试、合成提示词预览和记录完整性；不表示模型遵守提示词、Agent/Runner 已接入、真实 Schema 长度/token 预算、行级授权或 Step 7 已完成。"
  next_action: "Step 6.3b 已验收通过，见 step_6_3b_result；下一步展示 Step 7 的配置与提示词声明方案，等待用户批准。"

step_6_3b_plan:
  status: "ACCEPTED_2026-11-28"
  parent_step: "S2 Step 6"
  title: "提示词输入规范化与字符预算"
  goal: "在 Step 6.3a 的独立 BirdPromptBuilder 上补齐输入边界：题面和 evidence 先做规范化与控制字符拒绝，分段标记做结构隔离，超长输入 fail-closed；用字符预算作为 token 预算的保守代理，不静默截断题意。"
  why_now: "Step 6.3a 已证明业务内容不会进入 prompt，但报告仍记录了两个未完成风险：question/evidence 没有注入边界，真实 Schema 没有长度预算。若直接进入 Step 7 接模型，题面中的伪段落或超长输入可能破坏提示词结构或超出上下文。先做无数据库、无 LLM 的输入边界，再进入 Step 7 的 benchmark 装配。"
  recommended_scope: "只修改 eval.prompt 下的 BirdPromptBuilder 并新增输入边界测试；不接 Runner/LLM，不改业务入口。"
  non_goals:
    - "不声称完成完整提示注入防护；结构隔离和拒绝策略不等于模型一定服从。"
    - "不按模型 tokenizer 精确计费；字符预算只是保守代理，真实 token 预算留到 Step 7/Runner。"
    - "不修改 Schema 渲染、EvaluationSchemaService、BirdSchemaProvider、业务 SystemPrompt、DodoAgent、application.yml 或主 DataSource。"
    - "不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL。"
  files:
    modify:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java"
    new:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptInputBoundaryTest.java"
      - "eval/reports/S2_STEP_6_3B.md"
    modify_record:
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "question 上限 4,000 code points；evidence 上限 8,000 code points；整体 prompt 上限 200,000 code points。"
    - "超限直接抛 IllegalArgumentException，错误信息包含字段与上限，不包含原文；不截断、不降级。"
    - "拒绝 NUL 和除换行、制表符外的 C0 控制字符；统一 CRLF/CR 为 LF 后再计数。"
    - "把 question/evidence 中的中文分段标记【】转义为[]，避免外部文本伪造【Schema】【Question】【Requirements】段。"
    - "契约版本升级为 bird-prompt-isolation-v2，区分 6.3a 的 v1 产物。"
    - "不改变 Schema 文本、表排序、evidence 可选段落和空白问题拒绝行为。"
  tests:
    - "题面含伪【Schema】【Requirements】时，输出只保留真实分段，原始标记被转义。"
    - "NUL 和其他控制字符被拒绝；正常换行和制表符保留。"
    - "question 4,000/4,001、evidence 8,000/8,001 code points 的边界行为正确。"
    - "整体 prompt 超过 200,000 code points 时拒绝，不返回部分产物。"
    - "正常输入仍确定性一致，契约版本为 v2，既有业务/管理/工具词根扫描仍全部未命中。"
  verification:
    focused: "mvn -Dtest=BirdPromptInputBoundaryTest,BirdPromptIsolationTest,BirdPromptIsolationContractTest test；0 failures、0 errors。"
    full: "mvn test；环境门控跳过项如实记录，不计为通过。"
    static: "git diff --check 通过；报告记录文件 hash、测试计数、字符边界和未完成风险。"
  expected_artifacts:
    - "BirdPromptBuilder 的输入规范化、控制字符拒绝、分段转义和字符预算。"
    - "BirdPromptInputBoundaryTest 和实际测试日志。"
    - "eval/reports/S2_STEP_6_3B.md 与更新后的交接记录，状态先为 EXECUTED_PENDING_HUMAN。"
  approval_required: true
  exit_condition: "题面/evidence 的超长、控制字符和伪分段输入均 fail-closed 或结构隔离；正常输入输出确定且不混入业务内容；仍未接 Runner/LLM，真实 token 预算和完整注入防护留到 Step 7。"

step_6_3b_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 6.3b」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_6_3B.md"
  report_size_bytes: 7661
  report_sha256: "D4E300B22454C6FAE46BE7D3E25AF2473BE37055205BD83C648CAC572E85943E"
  modified_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java"
  new_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptInputBoundaryTest.java"
    - "eval/reports/S2_STEP_6_3B.md"
  actual_behavior:
    - "契约版本升级为 bird-prompt-isolation-v2。"
    - "题面上限 4,000 code points；evidence 上限 8,000；Schema 和整段提示词上限 200,000。"
    - "超限、NUL 和其他 ISO 控制字符均 fail-closed，不截断、不返回部分产物。"
    - "题面/evidence 的【】转义为[]，避免伪造提示词分段。"
    - "未注册 Spring Bean，未修改业务 SystemPrompt/DodoAgent/application.yml，未接 Runner/LLM。"
  tests:
    focused: "15 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    new_tests: "BirdPromptInputBoundaryTest 6 个"
    full_no_database: "185 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "Formula1SchemaParityJdbcSmokeTest 1；Formula1TargetSamplesJdbcSmokeTest 1；Formula1PipelineSmokeTest 3；EvaluationTargetJdbcSmokeTest 2；TraceMigrationIntegrationTest 2；TraceWriteHealthProbeIntegrationTest 2"
    environment:
      - "JDK 21.0.7"
      - "Maven 3.8.8"
      - "BIRD_EVAL_ENV_ABSENT=True"
      - "LOCAL_13307_LISTENING=False"
  evidence:
    - path: "target/step-6.3b-focused.log"
      size_bytes: 4204
      sha256: "80B762BD7965844F354D679037BD249B44026918371E33EF326DC4E004E28427"
    - path: "target/step-6.3b-full.log"
      size_bytes: 59271
      sha256: "D22CF0C1728D43CD610D2438860B8A5BB2B0E00033AEF082A95B8BB92EF076F3"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptBuilder.java"
      size_bytes: 5965
      sha256: "3E9D4297C749FE90C72D3238D5C3DADD2FD934EBF3A2D250117D83340184CC43"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptInputBoundaryTest.java"
      size_bytes: 7921
      sha256: "0279DDC933320143320B24489B40D9EBF78EA8E1AD1E9C688644E90DCF6CA721"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/prompt/BirdPromptIsolationTest.java"
      size_bytes: 10050
      sha256: "B1E2BC5DCF87F42FED03489880E049D9BEA1670F76641DF8005A9EE1AFC69C13"
  diff_check: "PASS（exit 0；仅有 Git LF/CRLF 换行提示，无空白错误）"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未调用 LLM、未读取 gold/参考 SQL。"
    - "未修改 BirdPrompt 记录结构、BirdSchemaProvider、EvaluationSchemaService、业务 SystemPrompt、DodoAgent、application.yml、主 DataSource、Runner 或评测目标。"
    - "未创建 benchmark-bird.yaml，未进入 Step 7、第二个 db_id 或正式 20 题。"
  risks:
    - "字符预算不是精确 token 预算；阈值是工程初始值，需在 Step 7 按模型复核。"
    - "分段转义和字符拒绝不是完整提示注入防护，不证明模型服从。"
    - "超大 Schema 测试使用合成表注释，未测量真实官方 Schema 长度。"
    - "未接 Runner/LLM，不能写成 BIRD Agent 已接通。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 6.3b」。仅覆盖提示词输入规范化、控制字符拒绝、分段转义、字符预算、无数据库测试和记录完整性；不表示模型遵守提示词、Agent/Runner 已接入、精确 token 预算、行级授权或 Step 7 已完成。"
  next_action: "Step 7 的配置与提示词声明方案待批准；批准前不修改代码，不进入真实模型调用、第二个 db_id 或正式 20 题。"

step_7_1_plan:
  status: "ACCEPTED_2026-11-28"
  parent_step: "S2 Step 7"
  title: "独立 benchmark-bird 配置与严格加载"
  goal: "为 BIRD 公开评测建立独立、可审查的配置声明，锁定目标、提示词隔离、工具白名单、只读 SQL 策略、evidence 边界和待验证差异；用无数据库测试保证未知字段、业务提示词、业务工具、gold SQL 和凭据均 fail-closed。"
  why_now: "Step 6 已证明独立提示词和输入边界可用，但尚未把公开评测需要的目标、工具、SQL 和 evidence 策略写成独立契约。若直接进入 Agent/Runner 装配，业务配置、工具面和 SQL 策略可能被隐式继承。"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 7.1」"
  recommended_scope: "只新增 eval.config 下的配置模型/加载器和独立 YAML，并增加无数据库配置测试、报告与交接记录；不接 Runner/LLM，不改业务入口。"
  files:
    new:
      - "eval/config/benchmark-bird.yaml"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigTest.java"
      - "eval/reports/S2_STEP_7_1.md"
    modify_record:
      - "docs/evaluation/S2_HANDOFF.md"
  non_goals:
    - "不把配置接入 Spring、DodoAgent、AgentController、Runner、Prompt 或工具工厂。"
    - "不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL。"
    - "不修改 SystemPrompt、application.yml、主 DataSource、SqlSafetyGuard、SchemaCatalogService、EvaluationTargetRegistry 或业务入口。"
    - "不新增第二个 db_id、不创建 20 题子集、不产生公开评测成绩。"
  design:
    - "配置版本 benchmark-bird-v1、profile benchmark-bird、状态 DRAFT_PENDING_STEP8。"
    - "只引用 bird-mini-dev/formula_1；Schema policy 使用官方描述和受控目标样例版本；提示词契约使用 bird-prompt-isolation-v2。"
    - "业务 glossary、当前时间、Skills、会话文件禁止进入 BIRD 提示词；官方 evidence 允许，gold SQL 禁止。"
    - "工具白名单严格为 listTables、describeTables、validateSql、executeSql；必需业务工具禁用且不得冲突；deferred tool search 关闭。"
    - "SQL 只读、单语句、危险语句防护开启；JOIN 上限、最终 SQL LIMIT 和 EXPLAIN 策略显式记录并标注待验证状态。"
    - "加载器拒绝未知字段、敏感文本、错误 target/db_id 组合、错误契约版本和非安全 SQL 策略；配置不含连接串或凭据。"
  tests:
    - "加载真实仓库 YAML，核对版本、目标、提示词、工具、SQL 和 evidence 值。"
    - "拒绝未知顶层/嵌套字段、目标不一致、业务提示词、错误契约版本、业务工具、deferred tool search、非安全 SQL、gold SQL、凭据、缺失待核实项和不完整 JOIN 声明。"
  verification:
    focused: "mvn -Dtest=BenchmarkBirdConfigTest test；0 failures、0 errors。"
    full: "mvn test；环境门控跳过项如实记录，不计为通过。"
    static: "git diff --check 和 git diff --cached --check 通过；报告记录文件 hash、测试计数和边界。"
  expected_artifacts:
    - "独立 YAML、不可变配置模型和严格加载器。"
    - "13 个无数据库配置测试和实际测试日志。"
    - "报告与更新后的交接记录，状态先为 EXECUTED_PENDING_HUMAN。"
  approval_required: true
  exit_condition: "配置能独立表达 BIRD 目标、提示词、工具和 SQL 边界；错误或危险配置 fail-closed；仍未接入运行时、真实数据库或模型。"

step_7_1_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 7.1」"
  accepted_by_user: "2026-11-28：用户明确回复「验收通过 Step 7.1」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_7_1.md"
  report_size_bytes: 9399
  report_sha256: "B0450E2B2DB2DB0E10E90859B62C6E9401CCCC1B534EE2DEF0AA365162461E48"
  new_files:
    - "eval/config/benchmark-bird.yaml"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigTest.java"
    - "eval/reports/S2_STEP_7_1.md"
  modified_files:
    - "docs/evaluation/S2_HANDOFF.md"
  actual_behavior:
    - "配置仅引用 bird-mini-dev/formula_1，未携带 JDBC URL、账号、密码或 API Key。"
    - "提示词身份为 bird-mini-dev-text-to-sql；业务 glossary、当前时间、Skills 和会话文件禁止；官方 evidence 允许，gold SQL 禁止。"
    - "工具白名单严格为 listTables、describeTables、validateSql、executeSql；业务/通用工具明确禁用；deferred tool search 关闭。"
    - "SQL 只读、单语句、危险语句防护开启；JOIN/LIMIT/EXPLAIN 差异显式标记为 PENDING_STEP8 或 PENDING_S3。"
    - "加载器拒绝未知字段、敏感文本、错误目标、错误契约和非安全策略；未注册 Spring Bean，未接运行时。"
  tests:
    focused: "13 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    new_tests: "BenchmarkBirdConfigTest 13 个"
    full_no_database: "198 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "Formula1SchemaParityJdbcSmokeTest 1；Formula1TargetSamplesJdbcSmokeTest 1；Formula1PipelineSmokeTest 3；EvaluationTargetJdbcSmokeTest 2；TraceMigrationIntegrationTest 2；TraceWriteHealthProbeIntegrationTest 2"
    environment:
      - "JDK 21.0.7"
      - "Maven 3.8.8"
      - "BIRD_EVAL_ENV_COUNT=0"
      - "LOCAL_13307_LISTENING=False"
  evidence:
    - path: "target/step-7.1-focused.log"
      size_bytes: 3701
      sha256: "BD369E5271B740B01926E8A7F6AD95B65B207775711D189C331BA93DBF84242D"
    - path: "target/step-7.1-full.log"
      size_bytes: 59510
      sha256: "56FB6CBCE9E71165CEE87F2A07CF0C0189EB85A6A89498D4FB1CB127AB6C43B1"
    - path: "eval/config/benchmark-bird.yaml"
      size_bytes: 1591
      sha256: "748878993C51C490982F40D692A51D01326DDD08A820853922B7CCA9399AFAB6"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java"
      size_bytes: 2725
      sha256: "2AA28E7D40FBF7CCE3F2EB7BF40874103F1AA388F3A8A69A35FA47B27CEA1DF9"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java"
      size_bytes: 11365
      sha256: "E8707D6EAD0AA605A792DFF49E23DD133398511CF0E79C172D28DBA93ABC976E"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigTest.java"
      size_bytes: 8340
      sha256: "70CCCD848EDBEDC95D37F65F541ACD40236DFA7297AE0E8CD67EFF35627ACB65"
  execution_baseline:
    head: "2ae22a5"
    worktree_clean_before_report: true
  diff_check: "PASS（git diff --check 与 git diff --cached --check 均为 exit 0；测试执行时无未提交改动）"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未调用 LLM、未读取 gold/参考 SQL。"
    - "未修改 SystemPrompt、DodoAgent、AgentController、application.yml、主 DataSource、SqlSafetyGuard、SchemaCatalogService、EvaluationTargetRegistry、Runner 或业务入口。"
    - "未把配置注册为 Spring Bean，未装配工具，未进入 Step 7.2、第二个 db_id 或正式 20 题。"
  risks:
    - "配置尚未被运行时读取；工具白名单只是声明，不能证明运行时业务工具不可达。"
    - "仅覆盖 formula_1；第二个 db_id 和 20 题工程子集仍属于 Step 8。"
    - "max_joins=3 与 EXPLAIN business_block 是否适合真实 BIRD 查询待 Step 8 实测。"
    - "最终 SQL 不自动 LIMIT 尚未实现，留待 S3 独立执行验证器。"
    - "字符预算不是精确 token 预算，未按实际模型 tokenizer 复核。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 7.1」。仅覆盖独立配置、严格加载器、13 个无数据库测试和记录完整性；不表示配置已接入运行时、BIRD Agent/Runner 已接通、真实数据库已评测、第二个 db_id/20 题已完成或 Step 7/Step 8 全部完成。"
  next_action: "向用户展示 Step 7.2 装配方案并等待批准；未批准前不修改业务入口、不接入 Runner/LLM、不连接数据库、不进入第二个 db_id 或正式 20 题。"

step_7_2a_plan:
  status: "ACCEPTED_2026-11-28"
  parent_step: "S2 Step 7.2"
  title: "BIRD 专用工具集隔离"
  goal: "在不接入模型和数据库的前提下，建立只绑定单一 BIRD Schema 快照的四工具集，证明工具名、参数、Schema 来源、目标上下文和 SQL 策略与业务链路隔离。"
  why_now: "Step 7.1 只完成配置声明；现有 ListTablesTool、DescribeTablesTool、ValidateSqlTool、ExecuteSqlTool 绑定业务 Schema、SQL Guard、userId 和主 DataSource，不能直接用于公开评测。先隔离工具层，再谈 Agent/LLM 装配。"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 7.2a」"
  recommended_scope: "只新增 eval.agent 下的专用工具集、探针结果渲染器、无数据库测试、报告和交接记录；不接 Spring/Agent/LLM/真实数据库。"
  files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRenderer.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolsetTest.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRendererTest.java"
      - "eval/reports/S2_STEP_7_2A.md"
    modify_record:
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "工厂校验 benchmark 配置的 target_id、db_id、schema_policy 与 Schema 快照完全一致。"
    - "使用配置值构造评测专用 SqlSafetyGuard，不修改业务 Guard Bean。"
    - "使用 EvaluationQueryService、目标 EXPLAIN 和显式目标 ReadOnlyQueryRunner 组成探针查询链。"
    - "只导出 listTables、describeTables、validateSql、executeSql；不出现 userId/targetId/dbId 工具参数。"
    - "工具集不是 Spring Bean，不注册延迟工具搜索，不引用业务工具、DataScope、SensitiveFilter 或业务 Schema 服务。"
    - "validateSql/executeSql 只用于探针；最终 SQL 与 LIMIT 语义仍属 S3。"
  tests:
    - "验证恰好四个回调、非 Spring 组件、无用户/目标参数。"
    - "验证 Schema 工具只读取 formula_1 快照并拒绝未知表。"
    - "验证目标不一致时在开池前失败。"
    - "验证探针 LIMIT、DDL/多语句拒绝、Guard 拒绝、EXPLAIN 拒绝和成功预览。"
    - "验证预览最多 20 行、空结果与失败输出明确。"
  verification:
    focused: "mvn -Dtest=BirdEvaluationToolsetTest,BirdEvaluationSqlRendererTest test；0 failures、0 errors。"
    full: "mvn test；环境门控跳过项如实记录，不计为通过。"
    static: "检查新增源码无 Spring Bean、业务工具、DataScope、SensitiveFilter、业务 Schema/Prompt/DodoAgent 引用；git diff --check 通过。"
  expected_artifacts:
    - "BIRD 专用四工具集和探针结果渲染器。"
    - "10 个无数据库测试和实际测试日志。"
    - "报告与更新后的交接记录，状态先为 EXECUTED_PENDING_HUMAN。"
  approval_required: true
  exit_condition: "工具集只能暴露四个 BIRD 探针工具，绑定单一目标和 Schema 快照，不携带业务身份/数据源；未接模型仍可独立验证。"

step_7_2a_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 7.2a」"
  accepted_by_user: "2026-11-28：用户明确回复「验收通过 Step 7.2a」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_7_2A.md"
  report_size_bytes: 9530
  report_sha256: "DBF76B0B07C3D743C7E1B671C094C41C6B5B06E7543DE114AFF529B604C07FD3"
  new_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRenderer.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolsetTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRendererTest.java"
    - "eval/reports/S2_STEP_7_2A.md"
  modified_files:
    - "docs/evaluation/S2_HANDOFF.md"
  actual_behavior:
    - "工具回调严格为 listTables、describeTables、validateSql、executeSql。"
    - "工具集不是 Spring Bean；未引用业务工具、DataScopeRewriter、SensitiveFilter、SchemaCatalogService、MschemaCacheService、SystemPrompt 或 DodoAgent。"
    - "配置 target_id/db_id/schema_policy 与快照不一致时在打开目标池前拒绝。"
    - "使用 probe_max_rows=200 和 benchmark_effective max_joins=3 构造评测专用 SqlSafetyGuard。"
    - "executeSql(String sql) 无 userId/targetId/dbId 参数，固定使用快照上下文。"
    - "Guard 拒绝不打开目标池或调用 EXPLAIN；EXPLAIN 拒绝不调用 JDBC。"
    - "探针结果预览最多 20 行，明确标注不是最终 SQL 提交。"
    - "未注册 Spring Bean，未接入 Agent/LLM/Runner。"
  tests:
    focused: "10 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    new_tests: "BirdEvaluationToolsetTest 8 个；BirdEvaluationSqlRendererTest 2 个"
    first_run: "首跑 10 run / 1 failure；渲染器测试误要求失败分支包含最终提交尾注，修正测试断言后通过，未放宽安全检查。"
    full_no_database: "208 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "Formula1SchemaParityJdbcSmokeTest 1；Formula1TargetSamplesJdbcSmokeTest 1；Formula1PipelineSmokeTest 3；EvaluationTargetJdbcSmokeTest 2；TraceMigrationIntegrationTest 2；TraceWriteHealthProbeIntegrationTest 2"
    environment:
      - "JDK 21.0.7"
      - "Maven 3.8.8"
      - "BIRD_EVAL_ENV_COUNT=0"
      - "LOCAL_13307_LISTENING=False"
  evidence:
    - path: "target/step-7.2a-focused.log"
      size_bytes: 4854
      sha256: "91E9FD1E35D2EAA1D01B261ADE511973BA922B72C51B72DAECF85B7C727CBC6B"
    - path: "target/step-7.2a-full.log"
      size_bytes: 60005
      sha256: "9AA4E95DB1527CA32DDD3A6604BA6B22F6AE6AE3FD22AE05D81FBF193FE6A3B6"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java"
      size_bytes: 9747
      sha256: "55D7ED1A45AB2E973DACA7CA4FD8784601D8AF6509049538C3CCD282317824C4"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRenderer.java"
      size_bytes: 4698
      sha256: "94C4EED977C44BEC263F03476511332C8C0E9D8317DA396E559327DDE0E2ED0B"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolsetTest.java"
      size_bytes: 10269
      sha256: "EFF2A41D0363DE7E83CCBEB38BF05C1C7BD1DD4A8F1F9ED831A587C6382656F4"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationSqlRendererTest.java"
      size_bytes: 2987
      sha256: "3435D100C0E30B32E2E70D26D25C75D8478094F7736E309C25D54066825D99AC"
  static_audit:
    - "新增生产源码无 @Component/@Service。"
    - "静态搜索 userId 仅命中类注释中的说明文字；工具 Schema 和描述由测试断言不含 userId。"
    - "新增文件无行尾空白。"
  diff_check: "PASS（git diff --check 与 git diff --cached --check 均为 exit 0）"
  boundaries:
    - "未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker、未调用 LLM。"
    - "未修改 DodoAgent、AgentController、SystemPrompt、application.yml、业务工具、主 DataSource、SqlSafetyGuard、ExplainPrecheckService、ReadOnlyQueryRunner、SchemaCatalogService、EvaluationTargetRegistry 或 EvaluationQueryService。"
    - "未注册 Spring Bean，未接入 Agent/Runner，未进入 Step 7.2b、第二个 db_id 或正式 20 题。"
  risks:
    - "未调用 LLM，不能证明模型会选择工具、正确传参或停止探索。"
    - "未连接真实数据库，真实 EXPLAIN/JDBC 行为仍依赖既有 Step 4.2b 验证，未在本步重复。"
    - "ReadOnlyQueryRunner 的行数/超时仍由现有 Bean 配置提供；运行时装配需复核与 benchmark 配置一致。"
    - "探针结果预览不套用业务敏感字段脱敏；当前目标为公开 BIRD 数据，若未来目标含敏感数据需重评。"
    - "max_joins=3 和 EXPLAIN 拦截策略仍待 Step 8 用真实题目验证。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 7.2a」。仅覆盖 BIRD 专用四工具集、探针渲染器、10 个无数据库测试和静态边界核查；不表示 Agent/LLM 已接通、真实数据库已执行、第二个 db_id/20 题已完成或 Step 7.2 全部完成。"
  next_action: "向用户展示 Step 7.2b1（BIRD 专用 ReactAgent 装配契约）方案并等待批准；批准前不修改业务入口、不调用 LLM、不连接数据库。"

step_7_2b1_plan:
  status: "ACCEPTED_2026-11-28"
  parent_step: "S2 Step 7.2b"
  title: "BIRD 专用 ReactAgent 装配契约"
  goal: "在无 LLM 调用、无数据库连接的前提下，把 benchmark-bird 配置、BIRD 提示词、目标 Schema 快照和四工具集装配成独立 ReactAgent，并证明未继承 DodoAgent 的会话、业务工具、业务提示词和主 DataSource。"
  why_now: "Step 7.1 只声明配置，Step 7.2a 只验证工具可构造。若直接接真实模型，尚无证据证明 Agent 装配没有带入业务上下文。先用假 ChatModel 锁定装配契约，再做真实模型冒烟。"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 7.2b1」"
  recommended_scope: "只新增 eval.agent 下的 BirdEvaluationAgentFactory、无 LLM/无数据库测试、报告和交接记录；不修改 DodoAgent、AgentController、SystemPrompt、application.yml、主 DataSource、Runner 或业务入口。"
  files:
    new:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactoryTest.java"
      - "eval/reports/S2_STEP_7_2B1.md"
    modify_record:
      - "docs/evaluation/S2_HANDOFF.md"
  design:
    - "工厂显式接收 BenchmarkBirdConfig、EvaluationSchemaSnapshot、ChatModel、question/evidence、评测目标查询依赖和 maxRounds；不读取业务配置，不自行创建模型。"
    - "提示词只来自 BirdPromptBuilder；工具只来自 BirdEvaluationToolset 的四个回调。"
    - "ReactAgent 不配置 deferredTools、dataSource、业务 prompt、Skills、文件、Tavily、图表、时间、术语表或 calculate。"
    - "显式 enableSession(false)、enableTrace(false)、askUser(false)；maxRounds 由调用方显式传入并校验，测试使用 12，不把 12 写成最终生产预算。"
    - "不注册 Spring Bean，不暴露 HTTP 入口；测试使用 Mock ChatModel，不发送网络请求。"
  tests:
    - "工厂构建出的 ReactAgent 恰好暴露四个 BIRD 工具，不含 tool_search 或其他业务工具。"
    - "agent.instructions 只含当前问题、官方 evidence、目标 Schema 和 BIRD 要求，不含 Sakila、豆豆、currentTime、Skills 或管理表。"
    - "未设置 DataSource，未启用 session/trace/askUser，未注册 deferredTools。"
    - "目标或 Schema 不一致、空问题、空 ChatModel、非法 maxRounds 均 fail-closed。"
    - "构建过程不触发模型 call/stream，不打开目标连接池，不调用 EXPLAIN/JDBC。"
  verification:
    focused: "mvn -Dtest=BirdEvaluationAgentFactoryTest test；0 failures、0 errors。"
    full: "mvn test；环境门控跳过项如实记录，不计为通过。"
    static: "检查工厂和测试不引用 DodoAgent、业务工具、SchemaCatalogService、SystemPrompt、主 DataSource、Session 或 Runner；git diff --check 通过。"
  expected_artifacts:
    - "可显式构造的 BIRD 专用 ReactAgent 工厂。"
    - "无 LLM/无数据库测试和实际测试日志。"
    - "报告与更新后的交接记录，状态先为 EXECUTED_PENDING_HUMAN。"
  approval_required: true
  exit_condition: "工厂能在假 ChatModel 下构建 ReactAgent；工具恰好四个、提示词只含 BIRD 题面与目标 Schema，且无 deferredTools/dataSource/session/业务工具；仍未发生模型推理或数据库调用。"

step_7_2b1_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准 Step 7.2b1」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_7_2B1.md"
  report_size_bytes: 7939
  report_sha256: "263D3ED12F266324BEFF3D506E543E531039D9EED8301CB3E1C94256A128B32F"
  new_files:
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactoryTest.java"
    - "eval/reports/S2_STEP_7_2B1.md"
  modified_files:
    - "docs/evaluation/S2_HANDOFF.md"
  actual_behavior:
    - "工厂显式接收 config、Schema 快照、ChatModel、查询依赖、题面/evidence 和 maxRounds，不读取业务配置。"
    - "提示词只来自 BirdPromptBuilder，工具严格来自 BirdEvaluationToolset 的四个回调。"
    - "ReactAgent 显式 enableSession(false)、enableTrace(false)、askUser(false)，不设置 dataSource、deferredTools、stateStore 或业务工具。"
    - "工厂校验 prompt_contract、official evidence 策略、目标/快照一致性、题面边界和 maxRounds=1..100。"
    - "暂停状态为框架默认 InMemoryPauseStateStore，不是 JDBC 持久化状态。"
    - "工厂不是 Spring Bean，未暴露 HTTP/Runner 入口。"
  tests:
    focused: "7 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    new_tests: "BirdEvaluationAgentFactoryTest 7 个"
    first_environment_run: "默认 JAVA_HOME=JDK 17 时 Maven release 21 编译失败；切换 JDK 21.0.7 后重跑，未修改项目配置。"
    first_jdk21_run: "7 run / 2 failures；测试误要求 ChatModel 零交互，且误要求 stateStore 为 null。修正为禁止 call/stream、暂停状态必须是内存实现；未放宽安全边界。"
    full_no_database: "215 run / 0 failures / 0 errors / 11 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "Formula1SchemaParityJdbcSmokeTest 1；Formula1TargetSamplesJdbcSmokeTest 1；Formula1PipelineSmokeTest 3；EvaluationTargetJdbcSmokeTest 2；TraceMigrationIntegrationTest 2；TraceWriteHealthProbeIntegrationTest 2"
    environment:
      - "JDK 21.0.7"
      - "Maven 3.8.8"
      - "BIRD_EVAL_ENV_COUNT=0"
      - "LOCAL_13307_LISTENING=False"
  evidence:
    - path: "target/step-7.2b1-focused.log"
      size_bytes: 3726
      sha256: "3CC24665945692CE0BD107FCFCB62AB2AB7DE450014C8C805A65821F2A1CA4EA"
    - path: "target/step-7.2b1-full.log"
      size_bytes: 60255
      sha256: "9CD93AC5AF7F709E0E83F1E1F0C961636E07AC27326AF5430883BF19FF59D7E3"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java"
      size_bytes: 4544
      sha256: "AF650F864D6F1E61B01E513CAFAF2A66564358EC72DEF6E5E221B03CB6691841"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactoryTest.java"
      size_bytes: 14019
      sha256: "588AB942DE69EA5AB01A4F99119AC118B209B2B434C54DD15E45D829E11D4DA4"
  static_audit:
    - "工厂无 @Component/@Service/@Configuration。"
    - "工厂不引用 DodoAgent、AgentController、SchemaCatalogService、SystemPrompt、业务工具或主 DataSource。"
    - "工厂只把 dataSources 传给 BirdEvaluationToolset.create，ReactAgent 构建时不设置 dataSource。"
    - "测试断言四个工具、BIRD 提示词、无 session/trace/deferred tools、无目标池打开。"
    - "Spring AI 构建 ChatClient 时会读取一次 Mock ChatModel 的默认 options，但没有 call/stream；测试按此事实断言。"
    - "新增文件无行尾空白。"
  diff_check: "PASS（git diff --check 与 git diff --cached --check 均为 exit 0）"
  boundaries:
    - "未调用模型推理、未连接数据库、未建 SSH 隧道、未读取密码、未操作 Docker。"
    - "未修改 DodoAgent、AgentController、SystemPrompt、application.yml、业务工具、主 DataSource、Runner、SchemaCatalogService、EvaluationTargetRegistry 或 EvaluationQueryService。"
    - "未接入 Runner/SSE/trace/预算/并发限制，未进入 Step 7.2b2、第二个 db_id 或正式 20 题。"
  risks:
    - "未调用真实模型，不能证明模型会选择工具、正确传参、遵守提示词或停止探索。"
    - "未连接真实数据库，本步没有新增 EXPLAIN/JDBC/Schema 实测证据。"
    - "maxRounds=12 只是测试入参，不是最终评测预算。"
    - "未设计管理库 trace 接入；后续 Runner 若要采集 LLM/TOOL span，需要单独验证。"
    - "仍只覆盖 formula_1，未完成第二个 db_id 或 20 题工程子集。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 7.2b1」。本次验收只覆盖 BIRD 专用 ReactAgent 工厂、7 个无 LLM/无数据库测试、静态边界和记录完整性；不表示真实模型已调用、Runner 已接通、真实数据库已执行、第二个 db_id 或正式 20 题已完成。"
  next_action: "向用户展示 Step 7.2b2（真实模型单题冒烟，不连数据库）方案并等待批准；批准前不新增或修改代码，不调用模型，不连接数据库。"

step_7_2b2_plan:
  status: "ACCEPTED_2026-11-28"
  parent_step: "S2 Step 7.2b"
  title: "真实模型单题冒烟（不连数据库）"
  goal: "用一次单题真实模型冒烟（题目数固定为 1，Agent 最多 4 轮）验证隔离 BIRD Agent 能接收 BIRD 提示词和四个工具定义，并产生可记录的完成回答或工具事件；不执行真实数据库查询，不产生正式 EX 或公开成绩。"
  why_now: "Step 7.2b1 只用 Mock ChatModel 证明了装配契约，尚未证明真实模型端点可用、真实请求能携带 BIRD 提示词和工具、响应能被运行时正确收口。先做单题、无数据库冒烟，再决定是否进入正式 Runner 和 20 题。"
  recommended_scope: "只新增一个环境门控的真实模型冒烟测试、对应报告和交接记录；复用现有 BirdEvaluationAgentFactory、BirdEvaluationToolset 和 benchmark-bird 配置，不修改生产代码、DodoAgent、AgentController、主 DataSource、Runner、application.yml 或 Docker。"
  files:
    new:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentRealModelSmokeTest.java"
      - "eval/reports/S2_STEP_7_2B2.md"
    modify_record:
      - "docs/evaluation/S2_HANDOFF.md"
  model_access:
    - "测试只从环境变量读取非公开凭据：BIRD_EVAL_LLM_API_KEY、BIRD_EVAL_LLM_BASE_URL、BIRD_EVAL_LLM_MODEL；若环境变量缺失，执行者可在当前进程内从现有安全模型配置读取并注入子进程环境，测试本身不加载 Spring application.yml 或启动 Spring 上下文，不打印、不落盘、不写报告。"
    - "模型调用采用项目现有的 DeepSeek ChatModel 依赖，显式固定本次冒烟模型 ID 和温度；模型 ID、base URL 主机和参数写入报告，API Key 永不记录。"
    - "本次只允许一题、最多 4 个 Agent 轮次，网络请求产生费用；若模型端点不可达、鉴权失败或超时，记录 BLOCKED，不扩成批跑、不伪造回答。"
  fixture:
    - "复用 7.2b1 的 13 表 formula_1 形状合成快照，仅用于验证真实模型能收到 BIRD 提示词结构和四个工具定义；报告明确标注它不是官方真实 Schema 快照，不能据此评价 NL2SQL 语义质量。"
    - "题目固定为可由合成快照回答的单题，例如“List the circuit identifiers in the current BIRD target.”；问题、evidence、schema_hash 和 prompt hash 均写入报告。"
    - "不读取 gold SQL、参考 SQL、20 题子集或人工审核材料。"
  runtime_boundaries:
    - "用真实 EvaluationDataSourceManager 构造，但 opener 固定 fail-fast，抛 DB_DISABLED，绝不创建 Hikari 连接池、JDBC 连接或 SSH 隧道；任何 executeSql 只能得到工具级拒绝，不能访问 MySQL。"
    - "ExplainPrecheckService 与 ReadOnlyQueryRunner 使用测试替身，若被调用只返回明确拒绝，不执行 SQL。"
    - "不启动 Docker、不访问 13306/13307、不读取数据库密码、不接触认证、会话、Skills、trace 或管理库。"
    - "使用 streamForResult 记录 ToolStart/ToolEnd/Complete，限制 maxRounds 为小值（建议 4），超时或失败即停止；不把模型回答当成正确 SQL。"
  tests:
    - "普通 mvn test 在缺少模型凭据时跳过真实调用，skipped 不计为通过。"
    - "有凭据时只执行一个题面，必须出现 Complete 事件和最终非空回答；工具调用序列只作为过程证据，只有工具调用而没有最终回答不算通过；若端点/鉴权/超时失败则测试失败并记录原因类别。"
    - "静态断言 Agent 仍只有四个 BIRD 工具、无 session/trace/dataSource/deferredTools，且没有任何数据库连接被创建。"
  verification:
    focused: "带显式环境变量运行 mvn -Dtest=BirdEvaluationAgentRealModelSmokeTest test；记录真实模型调用结果；凭据不输出。"
    full: "不带模型凭据运行 mvn test，真实模型测试应跳过；环境门控跳过项不计为通过。"
    static: "git diff --check 和 git diff --cached --check 通过；报告记录请求参数、prompt/schema hash、工具事件、耗时、响应摘要、失败类别和边界。"
  expected_artifacts:
    - "一条可复核的真实模型单题调用记录，或如实记录的 BLOCKED 结果。"
    - "隔离 BIRD Agent 的提示词/四工具/无数据库边界证据。"
    - "报告和更新后的 S2_HANDOFF.md，状态先为 EXECUTED_PENDING_HUMAN。"
  approval_required: true
  exit_condition: "真实模型端点返回可识别的完成回答或工具事件，且全过程无 JDBC/SSH/Docker 连接、无管理库访问、无正式评分；或如实记录无法调用及具体阻塞。"

step_7_2b2_result:
  status: "ACCEPTED_2026-11-28"
  approved_by_user: "2026-11-28：用户明确回复「批准执行 Step 7.2b2」"
  executed_at: "2026-11-28（Asia/Shanghai）"
  report: "eval/reports/S2_STEP_7_2B2.md"
  report_size_bytes: 5917
  report_sha256: "E79282199D824B9EFB622ABC0E1BF2337C6755E8E0CBBC3D9EA15187FAE0B3F5"
  new_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentRealModelSmokeTest.java"
    - "eval/reports/S2_STEP_7_2B2.md"
  modified_files:
    - "docs/evaluation/S2_HANDOFF.md"
  model_call:
    provider: "DeepSeek"
    model: "deepseek-chat"
    base_host: "api.deepseek.com"
    temperature: 0.0
    max_output_tokens: 1024
    max_rounds: 4
    http_timeout_seconds: 90
    stream_timeout_seconds: 120
    result: "SUCCESS"
    question: "List the circuit identifiers in the current BIRD target."
    evidence: null
    schema_input: "synthetic 13-table formula_1-shaped snapshot, not official real schema"
    schema_hash: "92d894e9bacfe7831c17e438ed974fe3f7ed05be04f962e404d3bdaae96b7ae1"
    prompt_sha256: "5B9552A831355D8DA1FB91A69F818145B71B3C2254213D38F323475D74511C4F"
    prompt_code_points: 1599
    tool_names:
      - "describeTables"
      - "validateSql"
      - "executeSql"
      - "listTables"
    tool_calls:
      - tool: "describeTables"
        arguments: "{\"tableNames\": [\"circuits\"]}"
    complete_events: 1
    error_events: 0
    elapsed_ms: 3051
    prompt_tokens: 2510
    completion_tokens: 55
    answer: "SELECT circuitId FROM circuits;"
    answer_chars: 52
    answer_sha256: "6FDCF4B684208A997F679DF6626B04929807022C1AA59D71085E9B718C18CD78"
  database_boundary:
    open_attempts: 0
    connections_created: 0
    explain_calls: 0
    runner_calls: 0
    ssh_used: false
    docker_used: false
    mysql_13306_accessed: false
    mysql_13307_accessed: false
  tests:
    focused: "1 run / 0 failures / 0 errors / 0 skipped；BUILD SUCCESS"
    precheck_without_credentials: "1 run / 0 failures / 0 errors / 1 skipped；BUILD SUCCESS"
    full_no_credentials: "216 run / 0 failures / 0 errors / 12 skipped；BUILD SUCCESS"
    skipped_not_counted_as_passed: true
    skipped_breakdown: "新增真实模型测试 1；既有 JDBC/环境门控测试 11"
    first_run: "工具集合顺序断言失败，发生在真实模型调用前；改为 Set 比较后重跑成功，未放宽任何安全边界。"
  credentials:
    source: "执行进程在内存中从现有本地安全模型配置读取，并注入子进程环境变量"
    test_env_names:
      - "BIRD_EVAL_LLM_API_KEY"
      - "BIRD_EVAL_LLM_BASE_URL"
      - "BIRD_EVAL_LLM_MODEL"
    printed_or_persisted: false
    log_secret_scan: "PASS：sk-*、Bearer *、api-key:*、authorization:* 均无命中"
  evidence:
    - path: "target/step-7.2b2-precheck.log"
      size_bytes: 2844
      sha256: "F9BDAC2C5CA38DF0D68F7A86C7043DF1B29526D91E9D6E25353D0BFD83378435"
    - path: "target/step-7.2b2-real-model.log"
      size_bytes: 4805
      sha256: "E9882A6DE77979C973C560EBDF8BB1BEEB677E961D4D97712DDB40792FC4A003"
    - path: "target/step-7.2b2-full.log"
      size_bytes: 60525
      sha256: "25842770028FB091BA04C403037DAEF272948EB9BD285DD7CA721E3F91C4BC7E"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentRealModelSmokeTest.java"
      size_bytes: 13313
      sha256: "1DF68F014DEF17D71B98A65528D56500FC13223BC9A6E7873C3CAB4821D6D8CD"
  static_audit:
    - "未修改生产代码、DodoAgent、AgentController、主 DataSource、application.yml 或 Runner。"
    - "未启动 Spring 上下文；测试为普通 JUnit，模型依赖为显式构造。"
    - "只从环境变量读取模型凭据；Key 未写入源码、报告、日志或本交接记录。"
    - "工具集合仍严格为 listTables/describeTables/validateSql/executeSql。"
    - "未启用 session/trace/askUser，未设置 dataSource 或 deferredTools。"
    - "数据库 opener 固定 DB_DISABLED；未创建 HikariDataSource，未调用 JDBC。"
  boundaries:
    - "未连接 MySQL、未建立 SSH 隧道、未启动或操作 Docker、未访问 13306/13307。"
    - "未读取 gold SQL、参考 SQL、20 题子集或人工审核材料。"
    - "未接入 Runner、SSE、trace 管理库、预算、并发或正式评分。"
    - "未进入第二个 db_id、20 题工程子集或 Step 8。"
  risks:
    - "使用 13 表合成快照，不是官方真实 13 表/94 列 Schema；不能证明真实 Schema 上的语义质量。"
    - "只跑一题，不能证明 20 题覆盖、难度分布或稳定性。"
    - "仍只有 formula_1；student_club 未接入。"
    - "模型输出具有随机性；本次会话不能证明重复运行稳定。"
    - "没有真实数据库执行、EX、执行计划、比较器或审核证据。"
    - "本次真实模型调用产生一次网络请求和费用，未扩成批跑。"
  acceptance: "ACCEPTED_2026-11-28；用户明确确认验收。只覆盖真实 deepseek-chat 接收 BIRD 提示词和四工具、调用 describeTables 并返回非空 SQL、完成事件收口、凭据不落盘和无数据库连接；不表示官方 Schema 语义质量、EX、Runner、第二个 db_id 或 20 题已完成。"
  next_action: "Step 7 已整体验收；等待用户决定是否展示 Step 8 方案。未获新批准前不进入第二个 db_id、20 题、正式 Runner、评分或 Step 8。"

step_7_summary:
  status: "ACCEPTED_2026-11-28"
  title: "独立 BIRD 配置、工具、Agent 装配与真实模型冒烟"
  sub_steps:
    - "Step 7.1：独立 benchmark-bird 配置、不可变模型、严格加载器和 13 个无数据库测试。"
    - "Step 7.2a：绑定单一 Schema 快照的四个 BIRD 工具和探针渲染器，10 个无数据库测试。"
    - "Step 7.2b1：BIRD 专用 ReactAgent 工厂，关闭 session/trace/askUser，不接主 DataSource/deferred tools，7 个 Mock 测试。"
    - "Step 7.2b2：真实 deepseek-chat 单题冒烟，调用 describeTables 并返回 SELECT circuitId FROM circuits;；数据库打开 0、连接 0。"
  test_evidence:
    latest_focused: "Step 7.2b2：1 run / 0 failures / 0 errors / 0 skipped"
    latest_full_no_database: "216 run / 0 failures / 0 errors / 12 skipped"
    skipped_not_counted_as_passed: true
  artifacts:
    - "eval/config/benchmark-bird.yaml"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/"
    - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigTest.java"
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/agent/"
    - "eval/reports/S2_STEP_7_1.md"
    - "eval/reports/S2_STEP_7_2A.md"
    - "eval/reports/S2_STEP_7_2B1.md"
    - "eval/reports/S2_STEP_7_2B2.md"
  boundaries:
    - "未修改 DodoAgent、AgentController、主 DataSource、application.yml、业务工具或业务入口。"
    - "未连接真实 MySQL、未建 SSH 隧道、未操作 Docker、未访问管理库。"
    - "未读取 gold SQL、参考 SQL、20 题子集或人工审核材料。"
    - "未接入正式 Runner、SSE、trace 管理库、预算、并发或正式评分。"
    - "真实模型冒烟使用合成 13 表快照，只证明链路连通，不证明官方真实 Schema 语义质量。"
  remaining_gaps:
    - "第二步 db_id（student_club）尚未接入。"
    - "20 题工程子集尚未选题、导出和预检查。"
    - "官方真实 Schema 快照、两库隔离、交替/并发访问验证仍属于 Step 8。"
    - "真实 SQL 执行、EX、比较器、Runner、trace 和正式报告尚未开始。"
  next_step: "Step 8 尚未开始；需先展示至少两个 db_id 的 20 题工程子集方案并等待用户批准。"

step_8_1_plan:
  goal: "在拉取 student_club 镜像或连接数据库前，仅审计锁定官方 mysql.json 的静态 Schema，确认可解析性、结构计数、描述/示例覆盖、目标隔离和 gold 标记边界。"
  rationale: "student_club 当前只有镜像 digest 和官方 Schema；先用零数据库方式锁定静态基线，可避免把镜像布局、真实元数据或 annotations 选题目混同为已验证事实。"
  planned_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/StudentClubOfficialSchemaAuditTest.java"
    - "eval/reports/S2_STEP_8_1.md"
    - "docs/evaluation/S2_HANDOFF.md"
  expected_output: "可重复运行的锁定文件审计测试、student_club 表/列/主外键/描述/示例统计、候选 identity 表映射和静态来源报告。"
  verification:
    - "使用 JDK 21 运行聚焦测试和无数据库全量测试。"
    - "复算官方文件大小和 SHA-256，并检查 gold/答案/DML 标记。"
    - "运行 git diff --check、YAML 解析和敏感信息扫描。"
  boundaries:
    - "不连接 MySQL、不建 SSH 隧道、不读取只读密码、不操作 Docker。"
    - "不下载 annotations、不调用 LLM、不执行 SQL、不选择 20 题。"
    - "不修改生产代码、EvaluationTargetRegistry、benchmark-bird.yaml、业务配置或主 DataSource。"
  exit_condition: "锁定文件 hash 一致、student_club 可解析、结构与描述计数可固定、表集合与 formula_1 隔离、无 gold/答案/DML 标记；任一条件失败时停止并报告。"

step_8_1_result:
  status: "ACCEPTED_2026-11-28"
  source:
    dataset: "birdsql/bird_mini_dev"
    revision: "5b256b5a9c17478f06ed6912612e9a14d17065c8"
    release_branch: "release/minidev1024-20261026"
    official_path: "baseline_inference/schemas/mysql.json"
    local_path: "eval/datasets/bird/schema/mysql.json"
    size_bytes: 76862
    sha256: "5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE"
    verification_level: "OFFICIAL_STATIC_SCHEMA_ONLY"
  static_audit:
    top_level_db_count: 11
    schema_text_characters: 6652
    table_count: 8
    tables:
      - event
      - major
      - zip_code
      - attendance
      - budget
      - expense
      - income
      - member
    column_count: 48
    primary_key_constraint_count: 8
    primary_key_column_count: 9
    foreign_key_count: 8
    columns_with_description: 48
    columns_with_non_empty_examples: 47
    empty_example_field: "income.notes=[]"
    type_distribution:
      text: 28
      varchar_256: 13
      int: 4
      double: 3
    table_column_counts:
      - "event=7"
      - "major=4"
      - "zip_code=6"
      - "attendance=2"
      - "budget=7"
      - "expense=7"
      - "income=6"
      - "member=9"
    foreign_key_edges:
      - "attendance.link_to_event -> event.event_id"
      - "attendance.link_to_member -> member.member_id"
      - "budget.link_to_event -> event.event_id"
      - "expense.link_to_member -> member.member_id"
      - "expense.link_to_budget -> budget.budget_id"
      - "income.link_to_member -> member.member_id"
      - "member.zip -> zip_code.zip_code"
      - "member.link_to_major -> major.major_id"
    candidate_table_mapping: "8 张表均使用 identity 映射；尚未写入 EvaluationTargetRegistry"
    isolation: "student_club 的 8 张表与 formula_1 的 13 张表集合不相交；同一 catalog 重复选择返回同一实例"
    gold_scan: "SELECT/INSERT/UPDATE/DELETE/DROP/ALTER/TRUNCATE/GOLD/ANSWER 均为 0 个命中"
  verification:
    jdk: "21"
    bird_eval_env_count: 0
    local_13307_listening: false
    focused_test: "4 run / 0 failures / 0 errors / 0 skipped"
    full_no_database_test: "220 run / 0 failures / 0 errors / 12 skipped"
    skipped_not_counted_as_passed: true
    static_checks:
      - "git diff --check PASS（exit 0，仅 LF/CRLF 规范化提示）"
      - "git diff --cached --check PASS（exit 0）"
      - "S2_HANDOFF.md YAML PASS"
      - "敏感信息扫描 PASS"
  evidence:
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/StudentClubOfficialSchemaAuditTest.java"
      size_bytes: 8838
      sha256: "BF5111D19E9E2927869725B2C622A4F4ACE7E86C7D35F972FD6A2CA5B4697099"
    - path: "target/step-8.1-focused.log"
      size_bytes: 2834
      sha256: "C7EC9B4F7DF6265FC47BF449CC1202E15DF2C7CCE8B4AB2CABC0F864B80F71F8"
    - path: "target/step-8.1-full.log"
      size_bytes: 60788
      sha256: "4A96C9F33710E3E69F32985D19D54B7D024D5D4B000E502C7EDC76AB1C2D2950"
    - path: "eval/reports/S2_STEP_8_1.md"
  modified_files:
    - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/StudentClubOfficialSchemaAuditTest.java"
    - "eval/reports/S2_STEP_8_1.md"
    - "docs/evaluation/S2_HANDOFF.md"
  static_audit_notes:
    - "只新增审计测试、报告和交接记录，未修改生产代码。"
    - "未拉取或启动 student_club 镜像，未建立容器、卷、网络、端口或只读账号。"
    - "未连接 MySQL、未建 SSH 隧道、未读取只读密码、未下载 annotations、未运行 SQL、未调用 LLM。"
    - "未扩展 EvaluationTargetRegistry 或 benchmark-bird.yaml，未选择 20 题。"
  risks:
    - "官方静态 Schema 与 student_club 镜像内真实元数据的一致性尚未验证。"
    - "镜像内数据库名、物理表名、字段类型、外键和只读权限仍需 Step 8 后续真实目标核验。"
    - "annotations 未下载，20 题尚未选择，不能把静态审计当作 20 题工程子集完成。"
    - "max_joins、LIMIT 与 EXPLAIN 的真实 BIRD 行为仍未验证。"
  acceptance: "ACCEPTED_2026-11-28；用户回复「下一步」确认进入下一阶段，按本会话既有交互约定视为验收 Step 8.1。只覆盖官方 mysql.json 中 student_club 的静态审计，不表示第二个 db_id 已接入、双目标隔离已完成或 20 题已交付。"
  next_action: "Step 8.2 方案已展示，等待用户明确批准；未批准前不拉取 student_club 镜像、不验证或修改服务器 Docker、不连接数据库、不下载 annotations、不选题。"

step_8_2_plan:
  status: "APPROVED_AND_EXECUTED_2026-11-28"
  goal: "拉取锁定的 student_club linux/amd64 镜像，只做镜像元数据和根文件系统静态检查，确认镜像版本、seed 文件、数据库名和表结构线索；不启动 MySQL、不建立目标。"
  why: "Step 8.1 只证明官方 Schema 文件可解析；镜像是否真的携带 student_club 数据、seed 是否完整、实际入口是否安全，仍必须用镜像内容核实。先完成镜像静态检查，再决定是否值得建立持久目标。"
  input:
    repository: "3036197201/bird-mini-dev-mysql"
    tag: "harbor-minidev1024-r1-student_club-e01d879b2beb-1e876b3a"
    multi_arch_digest: "sha256:4cbd9142d1df0e43a770090fc416f973b62ee04f28699b66f234e7694974e08e"
    linux_amd64_digest: "sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    manifest_compressed_size_bytes: 746035213
    primary_transport: "dockerproxy.net"
    fallback_policy: "dockerproxy.net 不可达或停滞时停止并报告，不自动切换或重复拉取；用户确认后再决定是否使用 docker.1panel.live。"
  planned_actions:
    - "通过现有 SSH 公钥连接 hostname=lavm-h22qo14fh5；若公钥认证失败立即停止并请求用户处理，不把密码写入命令或日志。"
    - "只读预检 hostname、docker version、根分区空间、镜像和网络状态；查找是否已有相同 amd64 digest，避免重复下载。"
    - "若镜像不存在，使用 dockerproxy.net 和锁定 amd64 digest 执行一次 docker pull --platform linux/amd64；detached 运行并记录 PID/日志，SSH 断开不重复发起第二次拉取。"
    - "拉取完成后用 docker image inspect 记录 Image ID、RepoDigests、Size、Architecture、Os、Env 和 Entrypoint，并确认 RepoDigest 命中锁定 digest。"
    - "用 --rm --network none --read-only --platform linux/amd64 --entrypoint /bin/sh 的临时探针容器读取镜像内部；不运行默认 bootstrap/entrypoint。"
    - "在探针中核对 mysqld 二进制版本、/opt/dii/seed.sql.gz 大小和 SHA-256、gzip 完整性、seed 声明的数据库名及 CREATE TABLE 表名集合；不输出数据行。"
    - "清理唯一命名的临时探针容器；不创建持久容器、数据卷、端口或数据库账号。"
  expected_files:
    - "eval/reports/S2_STEP_8_2.md"
    - "docs/evaluation/S2_HANDOFF.md"
    - "eval/datasets/bird/manifest.json（仅在镜像静态验证通过后更新状态和实测元数据）"
    - "服务器 /opt/dii-eval/evidence/step-8.2/ 下的 pull 日志、image inspect、seed 静态扫描和 summary"
  verification:
    - "拉取镜像为 linux/amd64，Image ID/RepoDigest 可追溯，锁定 amd64 digest 命中。"
    - "镜像内 mysqld 版本、seed 大小/hash、gzip 完整性均记录；seed 声明数据库名为 student_club。"
    - "seed 中 CREATE TABLE 表名集合与 Step 8.1 的 8 张官方静态表交叉核对；不一致时停止，不进入 Step 8.3。"
    - "确认没有启动 MySQL、没有创建持久卷/容器/端口/账号，没有执行任何 SQL。"
    - "报告和 manifest 不包含 API Key、密码、gold SQL 或数据行样例。"
  boundaries:
    - "不做 docker prune、不批量删除、不删除既有 formula_1 镜像/容器/卷/网络。"
    - "不启动 student_club MySQL，不运行 bootstrap，不初始化数据卷，不建立 Java 目标。"
    - "不下载 annotations，不选题，不调用 LLM，不执行 EX，不进入 Step 8.3。"
  stop_conditions:
    - "SSH 公钥认证失败或服务器不可达。"
    - "dockerproxy.net 拉取失败、停滞或镜像 digest 不一致。"
    - "seed 缺失、gzip 损坏、数据库名与 student_club 不符或表集合与静态 Schema 不一致。"
    - "探针容器意外启动 MySQL、挂载持久卷、暴露端口或残留未授权状态。"
  next_action: "等待用户明确批准后执行；本轮只展示方案，不进行服务器或 Docker 操作。"

step_8_2_result:
  status: "ACCEPTED_2026-11-28"
  source:
    repository: "3036197201/bird-mini-dev-mysql"
    tag: "harbor-minidev1024-r1-student_club-e01d879b2beb-1e876b3a"
    multi_arch_digest: "sha256:4cbd9142d1df0e43a770090fc416f973b62ee04f28699b66f234e7694974e08e"
    linux_amd64_digest: "sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    local_image_reference: "dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    transport: "dockerproxy.net"
    manifest_compressed_size_bytes: 746035213
  preflight:
    hostname: "lavm-h22qo14fh5"
    server_arch: "x86_64"
    docker_engine: "25.0.5"
    root_available: "23G"
    image_before_pull: "ABSENT"
    parallel_docker_pull: 0
    formula1_container: "running"
    registry_probe: "dockerproxy.net/v2 HTTP 200 in 1.141s"
  pull:
    result: "SUCCESS"
    layers_already_present: 19
    layers_downloaded: 1
    digest_reported: "sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    operational_note: "后台启动命令的分组顺序导致首次 PID 文件为空；随后以 pull 日志、docker pull 进程结束和 image inspect 三重确认完成，未把 PID 文件当作成功证据。"
  image:
    image_id: "sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0"
    local_size_bytes: 1733571066
    architecture: "amd64"
    os: "linux"
    rootfs_layers: 20
    image_os: "Oracle Linux Server 9.4"
    mysql_package_version: "8.4.0-1.el9"
    mysqld_version: "8.4.0"
    entrypoint: "/opt/dii-venv/bin/python /opt/dii/bootstrap.py"
    default_cmd: "sleep infinity"
    published_ports: []
    repo_digests:
      - "dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
  static_probe:
    mode: "--rm --network none --read-only --platform linux/amd64 --entrypoint /bin/sh"
    attempts: "前两次脚本因容器内 /bin/sh 语法和反引号解析失败退出 2，未启动 MySQL 且容器由 --rm 移除；第三次简化脚本退出 0。"
    mysql_started: false
    sql_executed: false
    volume_mounted: false
    port_published: false
    seed_path: "/opt/dii/seed.sql.gz"
    seed_size_bytes: 430120
    seed_sha256: "e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b"
    seed_gzip_ok: true
    dump_path: "/opt/bird/dumps/student_club.sql.gz"
    dump_size_bytes: 430120
    dump_sha256: "e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b"
    seed_matches_dump_sha256: true
    seed_header_database: "student_club"
    table_count: 8
    table_names:
      - attendance
      - budget
      - event
      - expense
      - income
      - major
      - member
      - zip_code
    official_static_table_set_match: true
  findings:
    - "镜像内 /opt/dii/public.json 缺失，/tests 也不存在；默认 bootstrap 读取 database_name 所需配置未内置，不能直接依赖默认 entrypoint。"
    - "Step 8.3 必须显式设计配置注入，或改用标准 MySQL entrypoint 与初始化脚本；不得把启动失败当作数据缺失。"
    - "seed 头部数据库名与镜像 tag 均指向 student_club，但真实 MySQL 数据库名仍需运行时验证。"
  isolation:
    image_containers: 0
    port_13308_listening: false
    student_volumes: 0
    persistent_container_created: false
    network_created: false
    port_exposed: false
    formula1_target_modified: false
    batch_delete_or_prune: false
  evidence_dir: "/opt/dii-eval/evidence/step-8.2/"
  evidence:
    - path: "pull.log"
      size_bytes: 1192
      sha256: "6AE1C11D67683F0AC316117D708E8718D2247CCC13FFADCB8680D46447ABC882"
    - path: "image-inspect.json"
      size_bytes: 7083
      sha256: "0E6763BBA766536607BB66F8CADC16F3B5E8D1945C837641939AB1E0D5222306"
      note: "MYSQL_PWD 值已替换为 [REDACTED]"
    - path: "static-probe.txt"
      size_bytes: 1002
      sha256: "C39D9109CEDA77D8012D9C58C77D43A29ACC80956ECF4E8F8C87114A509FAA67"
    - path: "static-config-probe.txt"
      size_bytes: 2990
      sha256: "DB421BBA16D3A55437207357687167D52D77971A4D788C38A2E18B34A447F752"
    - path: "static-config-name.txt"
      size_bytes: 365
      sha256: "4EE563D03518572478C2D34FB79B5B3953D3A1D1F96D9E1F3F5BD85143939EF1"
    - path: "static-layout.txt"
      size_bytes: 262
      sha256: "333022605CE645BA35CDB189D4795DDE8112B3E9A0E4BD4EC595D2B51E8ED677"
    - path: "summary.txt"
      size_bytes: 1212
      sha256: "57E3B9BC3FE01F39B0BFADF0AD2AFD2215AA58BD15FEFC679BD9A8FC578FB75A"
  modified_files:
    - "eval/datasets/bird/manifest.json"
    - "eval/reports/S2_STEP_8_2.md"
    - "docs/evaluation/S2_HANDOFF.md"
  boundaries:
    - "未启动 MySQL、未运行 bootstrap、未连接数据库、未执行 SQL。"
    - "未创建持久容器、数据卷、网络、端口、数据库或只读账号。"
    - "未修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、主 DataSource 或 formula_1 目标。"
    - "未下载 annotations、未选择 20 题、未调用 LLM、未执行 EX 或正式评分。"
  risks:
    - "静态 seed 表集合不等于真实数据库的表/列/类型/主外键验收。"
    - "默认 bootstrap 缺少 /opt/dii/public.json，运行方案尚未决定。"
    - "dockerproxy.net 是第三方传输端点；digest 命中证明内容交付，不证明长期可用性或再分发许可。"
  verification:
    manifest_json: "PASS"
    handoff_yaml: "PASS"
    git_diff_check: "PASS（exit 0；仅 LF/CRLF 规范化提示）"
    sensitive_scan: "PASS；MYSQL_PWD 未脱敏值 0 命中"
    server_evidence_hash_recheck: "PASS"
    ssh_session_closed: true
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.2」。只完成镜像拉取和静态检查，不表示 student_club 运行目标已建立、双目标已接入或 20 题已完成。"
  next_action: "Step 8.2 已验收；等待用户下一步指令后再展示 Step 8.3 方案。未获批准前不启动 MySQL、不建 student_club 目标、不连接数据库、不下载 annotations、不进入 Step 8.3。"

step_8_roadmap:
  - "8.1 student_club 官方 Schema 静态审计（已验收）"
  - "8.2 拉取并静态检查 student_club 镜像（已验收）"
  - "8.3a 准备 student_club 初始化与 smoke 资产（已验收）"
  - "8.3b1 创建 student_club 独立 MySQL 目标、导入并完成首轮真实核验（已验收）"
  - "8.3b2 验证重启持久性、隔离与证据，形成 Step 8.3 报告（8.3b2a/8.3b2b/8.3b2c 均已验收）"
  - "8.4a 扩展目标注册表和 benchmark-bird 双目标配置（已验收）"
  - "8.4b 真实双目标 Java/JDBC 接入与隔离验证（已验收）"
  - "8.5a 下载并核对 annotations（已验收）"
  - "8.5b1 生成 formula_1 10 题 + student_club 10 题候选并人工审核（已验收）"
  - "8.5b2 冻结 subset-20.jsonl、manifest 选题映射和交接记录（已验收；Step 8.5/8.5b 收口）"
  - "8.6a 新增确定性 Schema/工具 Schema/20 题目标映射导出器及无数据库测试（已验收）"
  - "8.6b 真实双库导出、Schema 对齐和 20 题预检查报告（8.6b2b 已验收）"
  - "8.7a 离线安装包与 20 题映射最终校验（方案已展示，等待批准）"
  - "8.7b 真实双目标最终隔离验证（未批准）"
  - "8.7c S2 总交付、验收矩阵与人工验收（未批准）"

step_8_3_plan:
  status: "8.3A_ACCEPTED_2026-11-28; 8.3B1_ACCEPTED_2026-11-28; 8.3B2A_ACCEPTED_2026-11-28; 8.3B2B_ACCEPTED_2026-11-28; 8.3B2C_ACCEPTED_2026-11-28"
  goal: "把 student_club 建成独立、只读、可重启且与 formula_1、管理库隔离的第二 BIRD 评测目标，并核对真实元数据。"
  why_split:
    - "8.3a 先锁定导入常量与 smoke 期望，失败时无需触碰服务器或数据卷。"
    - "8.3b1 再创建真实容器并做首轮元数据/权限/隔离验证。"
    - "8.3b2 最后验证停止/启动持久性并形成正式证据。"
  proposed_runtime_layout:
    target_id: "bird-mini-dev/student_club"
    db_id: "student_club"
    container: "bird_studentclub_eval_v2"
    volume: "bird_minidev_studentclub_data_v2"
    network: "bird_eval_studentclub_net"
    port: "127.0.0.1:13308->3306"
    image_amd64_digest: "sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    entrypoint: "/usr/local/bin/docker-entrypoint.sh"
    runtime_user: "bird_ro"
    secrets_mount: "/run/secrets/root_password 和 /run/secrets/bird_ro_password"
    note: "上述资源名只是下一步待批准候选，尚未创建或锁定为运行事实。"
  runtime_requirements:
    - "不运行默认 bootstrap.py；显式使用标准 MySQL entrypoint 与专用初始化脚本。"
    - "只发布 127.0.0.1:13308，不发布公网端口；不复用 formula_1 容器或数据卷。"
    - "如果自动初始化再次出现 ERROR 2047 或未完成，先保留日志，再在同一已初始化 datadir 上按明确命令手动补执行。"
    - "真实核验 8 表/48 列/8 外键/8 主键约束/9 主键列、MySQL 8.4.0、只读授权、写拒绝和跨库拒绝。"
    - "停止/启动后元数据、行数和 checksum 必须一致；不测试服务器整机重启。"
  boundaries:
    - "不改管理库 13306/dodo_agentx，不改 formula_1 目标，不替换 DodoAgent 持久化 DataSource。"
    - "不修改 Java、EvaluationTargetRegistry 或 benchmark-bird.yaml；这些属于 8.4。"
    - "不下载 annotations、不选题、不调用 LLM、不执行 EX。"
    - "失败清理只按明确容器/卷/网络名称执行，禁止批量删除和 docker prune。"
  approval_gate: "8.3b2c 已验收；Step 8.4a 已验收；Step 8.4b 尚未批准或执行。"

step_8_3a_result:
  status: "ACCEPTED_2026-11-28"
  approved_at: "2026-11-28"
  goal: "无数据库锁定 student_club 初始化、8 表集合、只读授权和 smoke 双目标期望，不启动 MySQL。"
  files:
    added:
      - path: "eval/scripts/bird-student-club-initdb.sh"
        size_bytes: 3124
        sha256: "e7c344dd015a4acc9f65537108bf1da559431e0dbfab933ba1121957488a7c7d"
      - path: "eval/reports/S2_STEP_8_3A.md"
    modified:
      - path: "eval/scripts/bird-target-smoke.py"
        size_bytes: 16946
        sha256: "c68627d7b8dffe5322755357e8e703ef151d7ebe1fa1b61eca0eab9484e95dcd"
      - path: "docs/evaluation/S2_HANDOFF.md"
  init_contract:
    db_id: "student_club"
    dump_path: "/opt/bird/dumps/student_club.sql.gz"
    dump_sha256: "e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b"
    expected_table_count: 8
    expected_tables:
      - attendance
      - budget
      - event
      - expense
      - income
      - major
      - member
      - zip_code
    database_creation: "仅 student_club"
    grant: "仅 SELECT student_club.* 给 bird_ro@localhost 和 bird_ro@%"
    bootstrap_public_json_required: false
    password_transport: "只读密码通过 MySQL 标准输入传入，不放入 mysql -e 参数"
  smoke_profiles:
    formula_1:
      tables: 13
      columns: 94
      foreign_keys: 19
      primary_key_constraints: 13
      primary_key_columns: 17
      profile_sha256: "f3bd4c69338e37f387d26ba202e31bbacdbfe80a288b352148a14e006ad88b17"
    student_club:
      tables: 8
      columns: 48
      foreign_keys: 8
      primary_key_constraints: 8
      primary_key_columns: 9
      profile_sha256: "e3285a49d0a9f53e9a1f373028f22d6eb6faa8f7f90217e4165ec7fa3cf8c40d"
    default_db_id: "formula_1"
    cli: "python eval/scripts/bird-target-smoke.py --db-id student_club；--profile-check 不连库"
  verification:
    environment:
      python: "3.12.10"
      git_bash: "5.2.37(1)-release"
      bird_eval_env_count: 0
      local_13307_listening: false
      local_13308_listening: false
      local_pymysql: "ABSENT"
    bash_syntax: "PASS，exit 0，无输出"
    python_ast_parse: "PASS，exit 0"
    profile_check: "PASS，exit 0，errors=[]"
    official_schema_crosscheck: "PASS，exit 0；formula_1=13/94/19/13/17，student_club=8/48/8/8/9"
    runtime_guard: "EXPECTED_STOP；无 pymysql 时 exit 1，未打开数据库连接"
    secret_literal_scan: "PASS，0 命中"
    gold_answer_scan: "PASS，0 命中"
    git_diff_check: "PASS，exit 0；仅 LF/CRLF 规范化提示"
    trailing_whitespace_scan: "PASS，0 命中；覆盖未跟踪新文件"
  evidence:
    profile_check:
      path: "target/step-8.3a-profile-check.json"
      size_bytes: 1730
      sha256: "2409a65247821ffcceb1915b15360a210c8d2358c334cd9ec5760403fa8cc356"
    official_crosscheck:
      path: "target/step-8.3a-profile-official-crosscheck.json"
      size_bytes: 660
      sha256: "fcec8f664d082f0cfd5f85411f2892dbeb518bb85fb777822c73b02d6d641794"
    bash_syntax_log:
      path: "target/step-8.3a-bash-n.log"
      size_bytes: 0
      sha256: "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
    runtime_guard_log:
      path: "target/step-8.3a-runtime-guard.log"
      size_bytes: 75
      sha256: "57936341f9345412bac349c48b26920ad46c9c3adb7e7036765a88f31f694fbf"
    report: "eval/reports/S2_STEP_8_3A.md"
  deviations:
    - "第一次临时官方 Schema 交叉校验器未把动态模块注册到 sys.modules，导致校验器加载失败；修正校验器后重跑通过，产品脚本未因此修改。"
    - "两条验证命令误走未安装的 WSL，日志被错误输出覆盖；切回 PowerShell 后重跑并以最终 exit 0 为准，未执行数据库或 Docker 操作。"
  boundaries:
    - "未连接 SSH 或 MySQL、未读取任何密码、未操作 Docker。"
    - "未创建容器、数据卷、网络、端口或数据库账号；未执行 SQL。"
    - "未修改 formula_1 初始化脚本、目标或管理数据源。"
    - "未修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、application.yml。"
    - "未下载 annotations、未选题、未调用 LLM、未执行 EX。"
  risks:
    - "8/48/8/8/9 仍是官方静态期望，不是 student_club 运行库验收结果。"
    - "专用初始化脚本尚未在真实 MySQL 8.4.0 上执行。"
    - "student_club 运行目标、只读账号、端口隔离和重启持久性均未验证。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.3a」。该验收只覆盖无数据库资产和静态验证，不表示 student_club 已接入或 Step 8.3 已完成。"
  next_action: "Step 8.3a 已验收；下一步只展示 Step 8.3b1 的真实创建与首轮核验方案，等待用户明确批准。未批准前不连接 SSH、不操作 Docker、不导入数据、不连接 MySQL。"

step_8_3b1_plan:
  status: "ACCEPTED_2026-11-28"
  goal: "创建 student_club 独立只读 MySQL 目标，导入锁定 seed，并完成首轮真实元数据、授权和隔离核验；本步不测试重启持久性。"
  why: "8.3a 已锁定脚本和期望值，但尚未证明 MySQL 8.4.0 能启动、seed 能导入、真实库为 8表/48列/8外键/8主键约束/9主键列，也不能证明只读授权和端口隔离。"
  proposed_resources:
    target_id: "bird-mini-dev/student_club"
    container: "bird_studentclub_eval_v2"
    volume: "bird_minidev_studentclub_data_v2"
    network: "bird_eval_studentclub_net"
    port: "127.0.0.1:13308->3306"
    image_reference: "dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    image_id: "sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0"
    mysql_version: "8.4.0"
    entrypoint: "/usr/local/bin/docker-entrypoint.sh"
    command: "mysqld"
    runtime_user: "bird_ro"
  server_staging:
    root_dir: "/opt/dii-eval/student-club-v2"
    config: "bird-mysql.cnf，复用现有评测配置，只读挂载到 /etc/mysql/conf.d/bird-eval.cnf"
    init_script: "bird-student-club-initdb.sh，只读挂载到 /docker-entrypoint-initdb.d/10-student-club.sh"
    smoke_script: "bird-target-smoke.py，只读挂载到 /opt/dii-eval/bird-target-smoke.py"
    secrets:
      - "/opt/dii-eval/student-club-v2/secrets/root_password，root:root 0600"
      - "/opt/dii-eval/student-club-v2/secrets/bird_ro_password，root:root 0600"
    secret_mounts:
      - "/run/secrets/root_password"
      - "/run/secrets/bird_ro_password"
    secret_policy: "服务器本地生成随机 hex；不打印、不写入仓库/命令参数/日志；不复制到本机。"
  planned_actions:
    - "通过现有交互式 SSH 连接 lavm-h22qo14fh5；密码只从交互输入使用，不写入文件或命令行。"
    - "只读预检：主机名、Docker、root 剩余空间、锁定镜像/digest、资源名冲突、13308 端口、formula_1 和 13306 状态。"
    - "创建专用网络 bird_eval_studentclub_net 和命名卷 bird_minidev_studentclub_data_v2；不接入任何管理容器。"
    - "在服务器 /opt/dii-eval/student-club-v2 布置配置、初始化脚本、smoke 脚本和两个 0600 secret 文件。"
    - "用标准 MySQL entrypoint 拉起容器；不运行镜像默认 bootstrap.py；只发布 127.0.0.1:13308。"
    - "等待 MySQL 就绪后检查自动初始化日志；脚本应输出 seed hash OK、8 tables、init complete。"
    - "若自动初始化再次出现 ERROR 2047 或未完成：先保存日志，再启动容器并等待 root socket 就绪，然后手动执行 /docker-entrypoint-initdb.d/10-student-club.sh；不把自动失败写成成功。"
    - "在容器内以 bird_ro 运行 bird-target-smoke.py --db-id student_club，结果写入服务器证据目录。"
    - "额外保存 information_schema 的只读元数据快照：表/列/类型/可空性/主键/外键边；不导出数据行。"
    - "记录容器 inspect/网络 inspect/卷 inspect/端口/进程/日志的脱敏证据，不输出 secret 内容。"
  acceptance_checks:
    - "DATABASE()=student_club；CURRENT_USER() 为 bird_ro；VERSION()=8.4.0。"
    - "真实表集合精确为 8 张；48 列、8 外键、8 主键约束、9 主键列。"
    - "SHOW GRANTS 仅有 USAGE ON *.* 和 SELECT ON student_club.*。"
    - "CREATE TABLE 被服务端拒绝；mysql.user 跨库查询被拒绝。"
    - "SHOW DATABASES 不出现 dodo_agentx 或 formula_1。"
    - "仅监听 127.0.0.1:13308；专用网络仅接入 bird_studentclub_eval_v2。"
    - "bird_formula1_eval_v2 仍运行且只监听 13307；未访问管理库 13306。"
    - "未残留 __bird_write_probe；未执行任何导入以外的 DDL/DML 或业务查询。"
  expected_artifacts:
    - "/opt/dii-eval/evidence/step-8.3b1/ 下的 preflight、docker inspect/port/network/volume、entrypoint 日志、smoke JSON、physical metadata、isolation 和 summary"
    - "eval/reports/S2_STEP_8_3B1.md"
    - "docs/evaluation/S2_HANDOFF.md"
    - "仅在成功后把 manifest 的 student_club runtime_status 更新为 RUNTIME_VERIFIED_PENDING_PERSISTENCE"
  stop_conditions:
    - "SSH 不可用、镜像/digest 不一致、资源名或 13308 端口冲突、磁盘不足。"
    - "标准 entrypoint 缺失、MySQL 不能就绪、init 失败无法恢复、表集合/计数不一致。"
    - "smoke 非 0、授权过宽、写或跨库未被拒绝、出现管理库/formula_1。"
    - "任何对 formula_1 或管理库的意外修改。"
  failure_policy: "立即停止并保留证据。容器/卷/网络均不自动删除；如需清理，按明确名称单独申请用户批准，禁止批量删除和 prune。"
  boundaries:
    - "不修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、application.yml 或 DodoAgent 主 DataSource；这些属于 8.4。"
    - "不修改 formula_1 容器/卷/端口/账号，不重启管理 MySQL。"
    - "不下载 annotations、不选题、不调用 LLM、不执行 EX。"
    - "不做服务器整机重启；重启持久性留给 8.3b2。"
  approval_required: false
  next_action: "已验收；下一步仅展示 Step 8.3b2 方案，等待用户明确批准。"

step_8_3b1_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.3b1」"
  report: "eval/reports/S2_STEP_8_3B1.md"
  runtime:
    target_id: "bird-mini-dev/student_club"
    container: "bird_studentclub_eval_v2"
    container_id: "40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161"
    image_reference: "dockerproxy.net/3036197201/bird-mini-dev-mysql@sha256:55bc70d3c287a2c4ef002b15e2cdb810e84a41883f83558e8ce1379005c7e9cd"
    image_id: "sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0"
    volume: "bird_minidev_studentclub_data_v2"
    network: "bird_eval_studentclub_net"
    network_id: "0f2f3d07fd8c9643ef29db65d6d4e2c09468f50e19e08bfefabc281058beefa5"
    port: "127.0.0.1:13308->3306"
    restart_policy: "unless-stopped"
    mysql_version: "8.4.0"
    database: "student_club"
    read_only_account: "bird_ro@%"
    grants:
      - "GRANT USAGE ON *.* TO `bird_ro`@`%`"
      - "GRANT SELECT ON `student_club`.* TO `bird_ro`@`%`"
    tables: 8
    columns: 48
    foreign_key_constraints: 8
    foreign_key_columns: 8
    primary_key_constraints: 8
    primary_key_columns: 9
  verification:
    smoke_status: "PASS"
    smoke_exit: 0
    smoke_failures: []
    database_check: "student_club"
    current_user_check: "bird_ro@%"
    mysql_version_check: "8.4.0"
    write_probe: "DENIED, MySQL error 1142"
    cross_database_mysql_user_probe: "DENIED, MySQL error 1142"
    visible_databases: "information_schema, performance_schema, student_club"
    write_probe_residue: 0
    network_members: "only bird_studentclub_eval_v2"
    public_port_exposed: false
    formula_1_state: "running, only 127.0.0.1:13307"
    management_mysql_13306_state: "running, not accessed"
  imported_row_counts:
    attendance: 326
    budget: 52
    event: 42
    expense: 32
    income: 36
    major: 113
    member: 33
    zip_code: 41877
  artifacts:
    report_path: "eval/reports/S2_STEP_8_3B1.md"
    report_size_bytes: 10917
    report_sha256: "fc68f6689ffaf2e1833a95d6191b40351cf729388ed5f5a5c1c90dc03b17b503"
    server_evidence_dir: "/opt/dii-eval/evidence/step-8.3b1/"
    evidence_manifest_sha256: "dd795a417f0566408d357abf1297e5307c937945b6e627f51379fbcefdde03bf"
    smoke_sha256: "1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f"
    metadata_sha256: "71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7"
    manual_init_log_sha256: "e8fe26037eb2f99070898491529e5c7c2b935141662e78900e3b4b3ee8aaceb5"
    local_evidence_dir: "target/step-8.3b1/"
    local_evidence_manifest_match: "29/29"
    secret_value_scan: "no match"
  automatic_initialization_failure:
    first_container_id: "d4c5a94e08c39b1a69c4106afe0cb7cff4d79dc5a53de88eba51f3e8c22ec2b9"
    symptom: "entrypoint exited with ERROR 1045 for root@localhost after temporary server start; dedicated init script had not run"
    cause_evidence: "image sets MYSQL_USER=dii and MYSQL_PWD=dii; entrypoint root socket command received that password"
    restart_attempt: "failed because the old container socket file could not be bound"
    retained_container: "bird_studentclub_eval_v2_init_failed_20261128T0755Z"
    deletion_performed: false
  manual_recovery:
    runtime_recreation: "same volume/network/port, with -e MYSQL_USER= and -e MYSQL_PWD= overrides"
    root_password_transition: "bootstrap empty root password -> local root secret; verified empty login denied and secret login accepted"
    required_socket_convention: "mysql --no-defaults -h localhost --protocol=socket --socket=/var/run/mysqld/mysqld.sock -uroot"
    protocol_without_host_error: "ERROR 2047 (HY000): Wrong or unknown protocol"
    init_command: "docker exec -e BIRD_RO_PASSWORD_FILE=/run/secrets/bird_ro_password -e MYSQL_ROOT_PASSWORD_FILE=/run/secrets/root_password bird_studentclub_eval_v2 /docker-entrypoint-initdb.d/10-student-club.sh"
    init_exit: 0
    init_markers:
      - "seed hash and gzip integrity OK"
      - "table set OK: 8 tables"
      - "init complete"
  deviations:
    - "自动初始化失败，不能写成 entrypoint 自动初始化成功；失败容器保留，正式容器在同一卷上重建。"
    - "首次手动 socket 命令遗漏 -h localhost，触发 ERROR 2047；加入显式 host 后成功，已记录为重建要点。"
    - "临时元数据脚本第一次遗漏 finally，产生 SyntaxError 且 JSON 为空；修正后重跑，最终 metadata.json 有效。"
  boundaries:
    - "未修改 formula_1 容器/卷/端口/账号，未访问管理库 13306。"
    - "未修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、application.yml 或 DodoAgent 主 DataSource。"
    - "未下载 annotations、未选题、未调用 LLM、未执行 EX。"
    - "未测试停止/启动持久性，未做服务器整机重启。"
  evidence_mounts:
    config: "/etc/mysql/conf.d/bird-eval.cnf"
    init_script: "/docker-entrypoint-initdb.d/10-student-club.sh"
    smoke_script: "/opt/dii-eval/bird-target-smoke.py"
    secrets:
      - "/run/secrets/root_password"
      - "/run/secrets/bird_ro_password"
  risks:
    - "manifest 的 restart_persistence_status 已由 8.3b2c 更新为 VERIFIED；验证范围仍只是同一容器的一次手动 stop/start。"
    - "目标尚未通过 Java/JDBC 注册和双目标配置接入，属于 Step 8.4。"
    - "失败容器仍保留；清理必须按明确名称另行申请批准，禁止批量删除和 prune。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.3b1」。该验收不覆盖停止/启动持久性。"
  next_action: "Step 8.3 已于 2026-11-28 完成并验收；未进入 8.4。"

step_8_3b2_plan:
  status: "8.3B2A_ACCEPTED_2026-11-28; 8.3B2B_ACCEPTED_2026-11-28; 8.3B2C_ACCEPTED_2026-11-28"
  approval_requested_for: "None; Step 8.3b2c accepted; Step 8.4 not approved"
  goal: "验证 student_club 目标在同一容器、同一命名卷上的停止/启动持久性，证明数据、元数据、只读授权和隔离状态在重启后保持不变，并形成 Step 8.3 的证据链。"
  why: "8.3b1 已证明容器当前可查询，但没有证明数据卷在 stop/start 后仍可用；不能因为当前 smoke 通过就把目标标记为可重启。"
  target_resources:
    container: "bird_studentclub_eval_v2"
    container_id: "40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161"
    volume: "bird_minidev_studentclub_data_v2"
    network: "bird_eval_studentclub_net"
    port: "127.0.0.1:13308->3306"
    mysql: "8.4.0"
    db_id: "student_club"
  substeps:
    "8.3b2a":
      status: "ACCEPTED_2026-11-28"
      nature: "read-only baseline; no stop/start"
      actions:
        - "创建 /opt/dii-eval/evidence/step-8.3b2/before/ 证据目录。"
        - "采集容器、镜像、卷、网络、端口、重启策略、实际运行状态和 restart count。"
        - "运行 student_club smoke，保存 before/smoke.json 和 stderr；保存 physical metadata JSON。"
        - "记录 8 表 row_counts、CHECKSUM TABLE、表/列/外键/主键计数、授权和可见数据库。"
        - "计算可重复的 metadata 规范化 hash，作为重启后对比基线。"
        - "再次确认 formula_1 仍只监听 127.0.0.1:13307，管理 MySQL 13306 未访问。"
      expected_result:
        - "before smoke PASS、failures=[]。"
        - "8/48/8/8/9 计数与 grant、隔离断言全部成立。"
        - "目标容器仍为 running；本子步不改变服务状态。"
      stop_after: "只展示 before 基线并等待用户批准 8.3b2b。"
    "8.3b2b":
      status: "ACCEPTED_2026-11-28"
      nature: "controlled single-target stop/start; no recreation"
      actions:
        - "仅对 bird_studentclub_eval_v2 执行 docker stop --time 30；不停止 formula_1、不停止管理 MySQL、不执行 kill。"
        - "确认目标端口 13308 关闭，formula_1 的 13307 和管理 MySQL 的 13306 不受影响。"
        - "执行 docker start bird_studentclub_eval_v2，等待 MySQL ready；确认容器 ID 未变化、卷和网络未变化。"
        - "采集 after/smoke.json、after/metadata.json、容器/网络/端口/inspect 证据。"
        - "比较 before/after 的 8 表 row_counts、逐表 checksum、元数据规范化 hash、表/列/外键/主键计数和授权。"
        - "检查无 __bird_write_probe、无 formula_1/dodo_agentx、仍只监听 127.0.0.1:13308。"
      failure_handling:
        - "启动失败、socket 仍残留或 smoke 非 PASS：立即保存完整日志，停止后续对比，不删除容器/卷，不自动重建或清理。"
        - "如需任何针对性修复，先展示具体命令并等待用户批准。"
      expected_result:
        - "同一容器 ID 恢复 running；目标 smoke PASS。"
        - "before/after row_counts 和 checksum 逐表一致。"
        - "metadata 规范化 hash 一致，授权和网络/端口隔离不变。"
      actual_result:
        - "同一容器 ID 恢复 running；smoke PASS、failures=[]。"
        - "8 表 row_counts 和 checksum 逐表一致；metadata 字节一致。"
        - "formula_1 与管理 MySQL 的 StartedAt、RestartCount 和端口不变。"
    "8.3b2c":
      status: "ACCEPTED_2026-11-28"
      actions:
        - "生成 eval/reports/S2_STEP_8_3B2.md，记录 before/after 实际证据、hash、失败处理的真实情况。"
        - "建立 eval/reports/S2_STEP_8_3.md 作为 8.3a/8.3b1/8.3b2 的汇总验收索引，不复制或夸大未验证事实。"
        - "把 manifest 的 restart_persistence_status 更新为 VERIFIED，并把 student_club 的 runtime_status/status 收口为 RUNTIME_VERIFIED；不把整体 formal_acceptance 改为 true。"
        - "更新 S2_HANDOFF.md，写入实际结果、证据 hash、未完成项和下一步。"
      actual_result:
        - "报告和汇总索引已生成；manifest 的 persistence 已更新为 VERIFIED，整体 formal_acceptance 仍为 false。"
        - "报告大小和 hash 已记录；JSON/YAML/diff 校验通过。"
        - "用户于 2026-11-28 明确回复「验收通过 Step 8.3b2c」；Step 8.3 完成。"
      stop_after: "已验收并停止；未进入 8.4。"
  comparison_contract:
    - "同一容器 ID，不重新创建容器。"
    - "同一命名卷 bird_minidev_studentclub_data_v2，不导入 seed、不重建数据。"
    - "8 张表的 row_counts 和 CHECKSUM TABLE 必须逐表一致。"
    - "metadata 规范化 hash 必须一致；表/列/外键/主键约束/主键列计数必须仍为 8/48/8/8/9。"
    - "bird_ro 授权、写拒绝、跨库拒绝和不可见 formula_1/dodo_agentx 必须保持。"
    - "端口只监听 127.0.0.1:13308，网络只含目标容器，formula_1 与管理 MySQL 不受影响。"
  boundaries:
    - "不做服务器整机重启，不执行 docker compose down、docker rm、docker volume rm 或任何 prune。"
    - "不修改/重跑 student_club seed，不执行 DDL/DML；smoke 的写探针仍须被服务端拒绝。"
    - "不修改 formula_1 容器/卷/网络/账号，不访问管理库 13306。"
    - "不修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、application.yml 或 DodoAgent 主 DataSource。"
    - "不下载 annotations、不选题、不调用 LLM、不执行 EX。"
  expected_artifacts:
    - "/opt/dii-eval/evidence/step-8.3b2/before/ 和 after/ 的 pre/post inspect、smoke、metadata、端口、网络、row count/checksum 和 comparison 证据"
    - "eval/reports/S2_STEP_8_3B2.md"
    - "eval/reports/S2_STEP_8_3.md（Step 8.3 汇总索引）"
    - "更新后的 eval/datasets/bird/manifest.json 和 docs/evaluation/S2_HANDOFF.md"
  approval_gate: "8.3b2c 已验收，manifest persistence 已更新；Step 8.3 完成，尚未进入 8.4。"

step_8_3b2a_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28"
  approval: "用户回复「下一步」，按方案仅批准 Step 8.3b2a 只读基线"
  baseline:
    target_id: "bird-mini-dev/student_club"
    container: "bird_studentclub_eval_v2"
    container_id: "40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161"
    running: true
    status: "running"
    restart_policy: "unless-stopped"
    restart_count: 0
    started_at: "2026-11-28T07:57:39.347458128Z"
    finished_at: "0001-01-01T00:00:00Z"
    image_id: "sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0"
    volume: "bird_minidev_studentclub_data_v2"
    network: "bird_eval_studentclub_net"
    port: "127.0.0.1:13308->3306"
    mysql_version: "8.4.0"
    database: "student_club"
    current_user: "bird_ro@%"
    table_count: 8
    column_count: 48
    foreign_key_constraint_count: 8
    foreign_key_column_count: 8
    primary_key_constraint_count: 8
    primary_key_column_count: 9
  smoke:
    status: "PASS"
    failures: []
    all_checks_true: true
    sha256: "1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f"
    byte_identical_to_accepted_8_3b1: true
    stderr_bytes: 0
  metadata:
    sha256: "71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7"
    byte_identical_to_accepted_8_3b1: true
    query_script_sha256: "21f0396d1020084c613107cd8488a862bc4c76fa9d287b28cc63865690a12aa7"
  row_counts:
    attendance: 326
    budget: 52
    event: 42
    expense: 32
    income: 36
    major: 113
    member: 33
    zip_code: 41877
  checksums:
    attendance: 1818586072
    budget: 67878675
    event: 3477586838
    expense: 3263177745
    income: 2094414797
    major: 2695558497
    member: 1960476262
    zip_code: 875376616
  isolation:
    loopback_13308_only: true
    network_members: "only bird_studentclub_eval_v2"
    formula_1: "running, only 127.0.0.1:13307, RestartCount=0, StartedAt unchanged"
    management_mysql: "running on 13306, RestartCount=0, StartedAt unchanged"
  no_state_change:
    stop_start_executed: false
    seed_reimported: false
    ddl_dml_executed: false
    post_baseline_recheck: "running=true, RestartCount=0, StartedAt unchanged, 127.0.0.1:13308 still listening"
  evidence:
    server_dir: "/opt/dii-eval/evidence/step-8.3b2/before/"
    local_dir: "target/step-8.3b2/before/"
    file_count: 9
    manifest_sha256: "d77c2d1e7c57be35918c9d96019a58b24d8960e5ac1668941140b4ac971b2e51"
    local_manifest_match: "9/9"
    state_sha256: "0c5245ab47fdbfb4062d00a48ff10d1930c6cf9edc3ba265c94d4abb420744fa"
    summary_sha256: "77dcadc85a7d437384b7fcda6a4b42c7d8be4795182685696e1ece7ed68b598c"
  validation:
    git_diff_check: "PASS"
    sensitive_literal_scan: "NO_MATCH"
    secret_file_scan: "NO_MATCH"
    yaml_parse: "PASS"
  boundaries:
    - "未执行 docker stop/start、未重建容器、未重新导入 seed。"
    - "未执行 DDL/DML；smoke 的写探针仍由服务端拒绝。"
    - "未修改 formula_1 或管理 MySQL，未访问管理库。"
    - "未修改 Java、评测注册表、benchmark-bird.yaml、application.yml 或主 DataSource。"
  acceptance: "用户明确回复「验收通过 Step 8.3b2a」；仅验收只读重启前基线，不覆盖停止/启动持久性。"
  next_action: "Step 8.3 已于 2026-11-28 完成并验收；未进入 8.4。"

step_8_3b2b_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.3b2b」"
  transition:
    stop_command: "docker stop --time 30 bird_studentclub_eval_v2"
    stop_exit_code: 0
    stop_started_at: "2026-11-28T16:22:44+0800"
    stopped_at: "2026-11-28T16:22:45.777338803Z"
    mysql_shutdown: "Received SHUTDOWN; Shutdown complete (mysqld 8.4.0)"
    port_13308_after_stop: "closed"
    formula_1_port_13307_after_stop: "still listening"
    management_port_13306_after_stop: "still listening"
    start_command: "docker start bird_studentclub_eval_v2"
    start_exit_code: 0
    start_requested_at: "2026-11-28T16:23:19+0800"
    started_at_after: "2026-11-28T08:23:20.137197699Z"
    mysql_ready_at: "2026-11-28T16:23:22+0800"
    mysql_ready_poll_attempts: 2
  identity:
    container: "bird_studentclub_eval_v2"
    container_id: "40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161"
    container_id_unchanged: true
    container_created: "2026-11-28T07:57:39.019299669Z"
    image_id: "sha256:5762a4028bc0253d28cd59bdf23b34fb00f0dcb7b7e6b1d4d94ac7052ddc4ab0"
    restart_count_after: 0
    restart_policy: "unless-stopped"
    volume: "bird_minidev_studentclub_data_v2"
    volume_created_at: "2026-11-28T15:55:07+08:00"
    volume_mountpoint: "/var/lib/docker/volumes/bird_minidev_studentclub_data_v2/_data"
    network: "bird_eval_studentclub_net"
    network_id: "0f2f3d07fd8c9643ef29db65d6d4e2c09468f50e19e08bfefabc281058beefa5"
    network_created: "2026-11-28T15:55:06.918572802+08:00"
    network_members: "bird_studentclub_eval_v2 only"
    port: "127.0.0.1:13308->3306"
    mounts_normalized_equal: true
  state_comparison:
    smoke_status: "PASS"
    smoke_failures: []
    smoke_checks: "15/15 true"
    smoke_sha256_before: "1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f"
    smoke_sha256_after: "1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f"
    smoke_byte_identical: true
    metadata_sha256_before: "71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7"
    metadata_sha256_after: "71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7"
    metadata_byte_identical: true
    metadata_object_equal: true
    table_count: 8
    column_count: 48
    foreign_key_constraint_count: 8
    foreign_key_column_count: 8
    primary_key_constraint_count: 8
    primary_key_column_count: 9
    row_counts_equal: true
    checksums_equal: true
    row_counts:
      attendance: 326
      budget: 52
      event: 42
      expense: 32
      income: 36
      major: 113
      member: 33
      zip_code: 41877
    checksums:
      attendance: 1818586072
      budget: 67878675
      event: 3477586838
      expense: 3263177745
      income: 2094414797
      major: 2695558497
      member: 1960476262
      zip_code: 875376616
  authorization_and_isolation:
    mysql_version: "8.4.0"
    database: "student_club"
    current_user: "bird_ro@%"
    grants:
      - "GRANT USAGE ON *.* TO `bird_ro`@`%`"
      - "GRANT SELECT ON `student_club`.* TO `bird_ro`@`%`"
    write_denied: true
    write_error_code: 1142
    cross_db_denied: true
    cross_db_error_code: 1142
    visible_databases:
      - "information_schema"
      - "performance_schema"
      - "student_club"
    formula_1_visible: false
    dodo_agentx_visible: false
    write_probe_table_absent: true
    formula_1: "running=true, RestartCount=0, StartedAt=2026-11-27T13:32:52.667748409Z, only 127.0.0.1:13307"
    management_mysql: "running=true, RestartCount=0, StartedAt=2026-03-23T09:35:28.509768483Z, 13306 listening"
  evidence:
    server_dir: "/opt/dii-eval/evidence/step-8.3b2/after/"
    local_dir: "target/step-8.3b2/after/"
    manifest_entries: 17
    directory_file_count: 18
    manifest_sha256: "dd3ca6a57014c283a022195e48049c68e50a94645840f43ca97150a2d75084da"
    local_manifest_match: "17/17"
    state_sha256: "e6b8da1bacf771d394e675fe26d0028fade9e956d1924e8bb8ce7fa5e3a8f833"
    summary_sha256: "5075c216881dbb7a27e125326c974ff545c6f3416d12aa733d40c1593438bd5b"
    comparison_json_sha256: "971e53e7169925eb0bb3d164984fed2935ffe381b939c37d12e3b3a83ba87c84"
    comparison_txt_sha256: "527f2f0d3276e5ede3df620a427a70db5323e6d2e2958323c6b95500d9b4c18f"
    comparison_v1_overstrict_json_sha256: "cc76b2ae7844b87a31f47886858b209bd657fda6162115a9178f1198c551eef5"
    comparison_v1_overstrict_txt_sha256: "a769a6d06edbf2618da301b314efd0d5ce3117712e1de7f944bb60d42a84c2b9"
  comparison_tooling_note: "首版比较脚本误用 State.RestartCount 并对未重启容器做整行文本比较，产生假阴性；失败输出保留为 comparison-v1-overstrict.*。修正后按顶层 RestartCount、peer running/restart_count/started_at、预期端口、container/volume/network 创建标识和规范化 mounts 比较，OVERALL=PASS。"
  validation:
    server_manifest_check: "PASS 17/17"
    local_manifest_check: "PASS 17/17"
    sensitive_literal_scan: "仅发现 container-inspect.json 中空的 MYSQL_PWD= 环境覆盖标记，不是凭据值"
    yaml_parse: "PASS"
    git_diff_check: "PASS"
  boundaries:
    - "只执行一次目标容器 stop/start；未重建容器、未重新导入 seed、未执行 DDL/DML。"
    - "未操作 formula_1 或管理 MySQL，未访问 13306 数据库。"
    - "未执行 docker rm、docker volume rm、prune 或任何批量删除。"
    - "未修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、application.yml 或主 DataSource。"
    - "未下载 annotations、未选题、未调用 LLM、未执行 EX。"
  not_done:
    - "未进入 Step 8.4、双目标 Java 接入或 20 题选题。"
  acceptance: "用户明确回复「验收通过 Step 8.3b2b」；验收覆盖同一容器、同一命名卷的一次受控 stop/start 及其前后证据。"
  next_action: "Step 8.3 已于 2026-11-28 完成并验收；未进入 8.4。"

step_8_3b2c_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.3b2c」"
  artifacts:
    report:
      path: "eval/reports/S2_STEP_8_3B2.md"
      size_bytes: 11333
      sha256: "2FA1E586C02E8345E79B321C9C175598EF91FF66E5C260F9CB46B4DD63B1A767"
      related_step_status: "Step 8.3b2b ACCEPTED_2026-11-28; Step 8.3b2c ACCEPTED_2026-11-28"
      document_status: "ACCEPTED_2026-11-28"
    index:
      path: "eval/reports/S2_STEP_8_3.md"
      size_bytes: 4931
      sha256: "FAAE069F92D22892406B93A0CE4B2A3010D7317CB4C1A5F5B83874B68810E721"
      status: "ACCEPTED_2026-11-28"
    manifest:
      path: "eval/datasets/bird/manifest.json"
      size_bytes: 13364
      sha256: "FD5BA57E2F591988524C8B04C01F945AFDE9CE881041639C3EC1FCE42812DB57"
  manifest_changes:
    student_club_status: "RUNTIME_VERIFIED"
    student_club_runtime_status: "RUNTIME_VERIFIED"
    restart_persistence_status: "VERIFIED"
    restart_persistence_verified_at: "2026-11-28"
    restart_persistence_container_id: "40e4c2140bbdae869cf6a151b5e4ae4d9f00fabaa60ea0552029031353ecc161"
    restart_persistence_evidence_dir: "/opt/dii-eval/evidence/step-8.3b2/after/"
    restart_persistence_evidence_manifest_sha256: "dd3ca6a57014c283a022195e48049c68e50a94645840f43ca97150a2d75084da"
    restart_persistence_smoke_sha256: "1776cee300c9c7a39739be06d65607db2ae9dc808db9fa1d0ea6da1dedcdd72f"
    restart_persistence_metadata_sha256: "71d66487cb77c74497b0a33fb79a6d8c7b30a0769441b87dc4f0c047a9b66ce7"
    restart_persistence_comparison_sha256: "971e53e7169925eb0bb3d164984fed2935ffe381b939c37d12e3b3a83ba87c84"
    restart_persistence_row_counts_equal: true
    restart_persistence_checksums_equal: true
    restart_persistence_scope: "single same-container stop/start; not backup/restore or disaster recovery"
    verification_runtime_persistence_verified: true
    verification_formal_acceptance: false
  validation:
    manifest_json_parse: "PASS"
    manifest_field_assertions: "PASS"
    handoff_yaml_parse: "PASS"
    git_diff_check: "PASS"
    java_tests: "NOT_RUN_NO_CODE_CHANGE"
  boundaries:
    - "仅新增报告、更新 manifest 和交接记录；未连接 SSH/MySQL、未操作 Docker。"
    - "未修改 Java、EvaluationTargetRegistry、benchmark-bird.yaml、application.yml 或主 DataSource。"
    - "未下载 annotations、未选题、未调用 LLM、未执行 EX。"
    - "未把整体 formal_acceptance 改为 true；未进入 8.4。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.3b2c」。该验收覆盖持久性报告、汇总索引、manifest 持久性字段和本机校验，不覆盖 Step 8.4、20 题或正式 BIRD 评分。"
  next_action: "Step 8.3 已完成并验收；停止并等待用户下一步指示，不自动进入 Step 8.4。"

step_8_4_plan:
  status: "8.4A_ACCEPTED_2026-11-28; 8.4B_ACCEPTED_2026-11-28"
  goal: "让 Java 侧同时认识 formula_1 与 student_club 两个 BIRD 目标；8.4a 用无数据库测试锁定目标选择、Schema 快照、提示词契约和工具/Agent 绑定，8.4b 用真实双目标 JDBC 验证接入、Schema 与只读隔离。"
  why_split:
    - "8.4a 先用无数据库测试锁定双目标注册、配置和绑定边界，避免把容器可查询误写成 Java 接入完成。"
    - "8.4b 再通过 SSH 本机转发分别验证 13307/13308 的真实 Java/JDBC 只读连接和隔离。"
  step_8_4a:
    status: "ACCEPTED_2026-11-28"
    approval: "用户明确回复「批准执行 Step 8.4a」"
    goal: "扩展双目标白名单、不可变配置和 Agent/工具集选择逻辑，只用单测验证。"
    planned_files:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java"
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java"
      - "eval/config/benchmark-bird.yaml"
      - "对应测试、eval/reports/S2_STEP_8_4A.md 和本交接记录"
    expected_output: "双目标注册表、严格双目标配置、按 Schema 快照 db_id 的 Agent/工具集绑定、可重复的无数据库测试与证据报告。"
    verification:
      - "配置必须恰好包含 formula_1 和 student_club，缺失、重复、未知或不匹配均 fail-closed。"
      - "student_club 必须使用独立 target_id、13308 profile 和 8 表 identity 映射，不能与 formula_1 表集合或缓存键混用。"
      - "Agent/工具集必须先按快照 db_id 选择配置，再校验 target_id；错配时在打开数据库前失败。"
      - "运行聚焦测试、清理 BIRD_EVAL_* 后的全量测试、YAML 解析和 git diff --check。"
  step_8_4b:
    status: "ACCEPTED_2026-11-28"
    approval: "用户明确回复「批准执行 Step 8.4b」"
    goal: "通过仅绑定本机的 SSH 转发，分别连接 127.0.0.1:13307 和 127.0.0.1:13308，验证真实 Java/JDBC 双目标接入、Schema 和只读隔离。"
    approval_gate: "用户已明确回复「验收通过 Step 8.4b」；本步不修改 Docker、不调用 LLM、不选题、不产生正式 BIRD 分数。"

step_8_4a_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 16:55 Asia/Shanghai"
  accepted_at: "2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.4a」"
  report:
    path: "eval/reports/S2_STEP_8_4A.md"
    size_bytes: 8016
    sha256: "43E13339BD7A778B085AF04544C49915E7DE5C8995C3F471FE88C65B7F9824D0"
    document_status: "ACCEPTED_2026-11-28"
  target_registry:
    formula_1:
      target_id: "bird-mini-dev/formula_1"
      db_id: "formula_1"
      port: 13307
      table_count: 13
    student_club:
      target_id: "bird-mini-dev/student_club"
      db_id: "student_club"
      port: 13308
      table_count: 8
      tables:
        - "event"
        - "major"
        - "zip_code"
        - "attendance"
        - "budget"
        - "expense"
        - "income"
        - "member"
    dual_environment_entrypoint: "EvaluationTargetRegistry.fromDualEnvironment()"
    compatibility: "保留 fromEnvironment()，按 BIRD_EVAL_TARGET_ID 支持单目标；新增双目标入口，密码只保存文件路径，不保存值。"
  configuration:
    path: "eval/config/benchmark-bird.yaml"
    top_level_key: "targets"
    configured_db_ids:
      - "formula_1"
      - "student_club"
    contains_credentials: false
    status: "DRAFT_PENDING_STEP8"
    note: "JOIN 上限、最终 SQL LIMIT 和 EXPLAIN 策略仍保留为待核实项，未因本步通过而验收。"
  agent_binding:
    selection_key: "Schema 快照 db_id"
    consistency_check: "配置 target_id 必须与快照 target_id 完全一致"
    fallback_to_other_target: false
    failure_point: "配置缺失或错配在打开数据库前失败"
  files:
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/targets/EvaluationTargetRegistry.java"
      size_bytes: 10102
      sha256: "478C8C1E636D603B834D225B631A60C3F15A5A93CD71B2EDFCC0F5F5B7430D26"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfig.java"
      size_bytes: 3392
      sha256: "3EE038D12B67E038C60C4FC1AE815CC9FDB64E2C1C862C0E9CC4A7A0A075542D"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/config/BenchmarkBirdConfigLoader.java"
      size_bytes: 13324
      sha256: "01D4FE5CD5DFB8A01B9B87CB5A1CD962EA5D850E50C0AC3FEBC9D609C50114AF"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationAgentFactory.java"
      size_bytes: 4934
      sha256: "5448D2C1C58745E8B94E704735E711059B846613D88C8496A34EDBE0C7FB0180"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/agent/BirdEvaluationToolset.java"
      size_bytes: 9777
      sha256: "C32B3982B470F24C43324FDEDE3F1E9D34426EFD24E5FCEA245D95287D2619F5"
    - path: "eval/config/benchmark-bird.yaml"
      size_bytes: 1789
      sha256: "F42A851B9E58A4F3FE6B72451CC0FA4F1071433CD78CA7015E6161325E300E1F"
  tests:
    environment:
      java: "21.0.7"
      maven: "3.8.8"
    focused:
      command: "mvn -Dtest=BenchmarkBirdConfigTest,EvaluationTargetRegistryTest,BirdEvaluationToolsetTest,BirdEvaluationAgentFactoryTest test"
      result: "Tests run: 46, Failures: 0, Errors: 0, Skipped: 0; BUILD SUCCESS"
      log: "target/s2-step-8.4a-focused-test.log"
      log_size_bytes: 5350
      log_sha256: "0FD1629FBAFD79043ABA5EFEC1F1A436B76BD2CDC3949EDD9941DBBAE2D2CD4E"
    full:
      command: "mvn test（清除 BIRD_EVAL_* 的独立进程）"
      result: "Tests run: 228, Failures: 0, Errors: 0, Skipped: 12; BUILD SUCCESS"
      skipped_note: "12 个跳过项均为环境门控测试，不计为通过。"
      log: "target/s2-step-8.4a-full-test.log"
      log_size_bytes: 60788
      log_sha256: "3031EE20EEBB5F389723410911825B6358E7F4BC3C3F4499DDE08CFFCFE9C425"
    first_failed_attempt:
      result: "45 run / 1 failure / 2 errors"
      reason: "测试夹具提前触发配置查找，以及对 Mock ChatModel 的断言过严"
      disposition: "修正测试设置后重跑；失败尝试未计为通过，生产逻辑未因失败断言而放宽。"
  validation:
    yaml_parse: "PASS"
    handoff_yaml_parse: "PASS"
    git_diff_check: "PASS（仅 LF/CRLF 规范化提示）"
    report_hash_recomputed: true
    code_hashes_recorded: true
  boundaries:
    - "未连接 SSH 或 MySQL，未读取密码，未创建隧道。"
    - "未操作 Docker，未创建/删除容器、卷、网络或端口。"
    - "未调用 LLM，未下载 annotations，未选题，未执行 SQL 或正式 BIRD 评分。"
    - "未修改业务 DataSource、DodoAgent、application.yml 或业务入口。"
    - "未把代码完成或单测通过当作 8.4b 真实双目标接入验收。"
  limitations:
    - "截至 Step 8.4a 验收时，尚未用真实 Java/JDBC 同时连接 13307 和 13308；该缺口后来由 Step 8.4b 补齐。"
    - "Step 8.4a 未验证 student_club 的 Java 侧真实元数据；该缺口后来由 Step 8.4b 补齐，官方描述/样例在双目标连接上的重新合并仍未执行。"
    - "Step 8.4a 未用真实密码文件验证双凭据环境路径；该缺口后来由 Step 8.4b 补齐。"
    - "formal_acceptance 仍为 false；没有正式 BIRD 分数。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.4a」。验收覆盖无数据库双目标注册、配置、Agent/工具集绑定和测试，不覆盖 Step 8.4b、20 题或正式 BIRD 评分。"
  next_action: "Step 8.4b 随后获批执行并已于 2026-11-28 验收通过；Step 8.5 未批准。"

step_8_4b_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 Asia/Shanghai"
  approval: "用户明确回复「批准执行 Step 8.4b」"
  accepted_at: "2026-11-28"
  report:
    path: "eval/reports/S2_STEP_8_4B.md"
    size_bytes: 8264
    sha256: "B5B0F2C2F7CAC85B8909BEF53F7B1500E81341A10655E7AC354A92A7773E1D5D"
    document_status: "ACCEPTED_2026-11-28"
  artifacts:
    smoke_test:
      path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/DualTargetJdbcSmokeTest.java"
      size_bytes: 18179
      sha256: "13A66C7929ECADD49C0A9A688EE6F1680408DE65A54AB7F4408146A4A188DB00"
    focused_log:
      path: "target/s2-step-8.4b-focused-test.log"
      size_bytes: 7118
      sha256: "CB65EF834EEA31F71934E2B32D9E3676F4DCDFBC5C796D09654A4997079579D5"
    full_log:
      path: "target/s2-step-8.4b-full-test.log"
      size_bytes: 61031
      sha256: "74B308060E9FEC55ECE0D20A9F903D8400402E36C7CA4382EAF0FF1048402B38"
  runtime:
    server_hostname: "lavm-h22qo14fh5"
    mysql_version: "8.4.0"
    java_version: "21.0.7"
    maven_version: "3.8.8"
    targets:
      formula_1:
        container: "bird_formula1_eval_v2"
        port: 13307
        container_state: "running"
        restart_count: 0
        started_at: "2026-11-27T13:32:52.667748409Z"
        table_count: 13
        column_count: 94
        foreign_key_count: 19
        schema_hash: "a13b8e95b1c433906a3d31989a55311c6d903f05ecd96e2767909f0a5900d74a"
      student_club:
        container: "bird_studentclub_eval_v2"
        port: 13308
        container_state: "running"
        restart_count: 0
        started_at: "2026-11-28T08:23:20.137197699Z"
        table_count: 8
        column_count: 48
        foreign_key_count: 8
        schema_hash: "82e1556fab35f54a1b5208de6cb32f4acfba3b0c94d445d3537cf381e71798b8"
  tests:
    focused:
      command: "mvn -Dtest=DualTargetJdbcSmokeTest test"
      result: "Tests run: 4, Failures: 0, Errors: 0, Skipped: 0; BUILD SUCCESS"
      duration: "约 70.53s"
    full:
      command: "mvn test（清除 BIRD_EVAL_* 的独立进程）"
      result: "Tests run: 232, Failures: 0, Errors: 0, Skipped: 16; BUILD SUCCESS"
      skipped_note: "16 个跳过项均为环境门控测试，不计为通过。"
  verified_behavior:
    jdbc_metadata: "两个目标均通过真实 JDBC/Hikari 连接读取 information_schema，表/列/外键计数与官方静态 Schema 一致。"
    schema_isolation: "两个 Schema hash 与 cache key 均不同，两库表集合完全不相交。"
    read_only: "Hikari 客户端写探针被拒绝，SQLState=S1009；原始 bird_ro 的服务端 DDL、跨目标查询和 mysql.user 查询均返回错误码 1142。"
    database_isolation: "两库均看不到另一个目标或 dodo_agentx；__java_eval_write_probe 不存在。"
    row_probes: "formula_1.circuits=72；student_club.event=42。"
    alternating_and_concurrency: "顺序交替 3 轮及 2 线程并发均返回正确 DATABASE() 和行数，未发生串库。"
  cleanup:
    ssh_tunnels: "已关闭；本机 13307/13308 监听数为 0。"
    local_temp_password_files: "按明确单文件路径逐个删除，复查不存在。"
    server_temp_password_files: "按明确单文件路径逐个删除，复查 formula_temp=absent、student_temp=absent。"
    environment_variables: "测试进程结束后 BIRD_EVAL_* 残留数为 0。"
    containers: "两个目标容器仍为 running、RestartCount=0，StartedAt、端口和容器标识未改变；未执行 Docker 操作。"
  validation:
    handoff_yaml_parse: "PASS"
    state_assertions: "PASS"
    confirmed_steps_contains_8_4b: "PASS"
    report_hash_recomputed: "PASS"
    artifact_hashes_recomputed: "PASS"
    local_tunnel_listener_recheck: "PASS（13307/13308 监听数=0）"
    local_environment_recheck: "PASS（BIRD_EVAL_* 残留数=0）"
    sensitive_literal_scan: "PASS（本步新增/修改文件未命中密码值、私钥或字面凭据模式）"
    git_diff_check: "PASS（仅 LF/CRLF 规范化提示）"
  boundaries:
    - "仅新增环境门控测试和报告、更新本交接记录；未修改生产 Java、application.yml、DodoAgent、主 DataSource、SqlSafetyGuard 或 benchmark-bird.yaml。"
    - "未创建、停止或删除容器、卷、网络或端口；未执行 docker prune。"
    - "未调用 LLM、未下载 annotations、未选题、未执行正式 EX，未产生正式 BIRD 分数。"
    - "未把单测或真实 JDBC 接入通过当作 20 题工程子集或正式评测验收。"
  limitations:
    - "本步使用 metadata-only Schema 快照，没有在双目标连接上重新合并官方描述和受控样例。"
    - "并发验证只有 2 个线程和少量查询，不等于高并发压测。"
    - "没有验证备份恢复、整机重启或跨主机容灾。"
    - "formal_acceptance 仍为 false；没有正式 BIRD 分数。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.4b」。该验收覆盖真实双目标 Java/JDBC 只读接入、Schema、连接池、交替/双线程隔离和清理，不覆盖 Step 8.5、annotations、20 题子集或正式 BIRD 评分。"
  next_action: "Step 8.4 已完成并验收；停止并等待用户下一步指示，不自动进入 Step 8.5。"

step_8_5a_plan:
  status: "ACCEPTED_2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.5a」"
  goal: "按锁定 HF revision 下载 MySQL annotations，验证文件指纹、JSONL 结构、题号连续性和题库分布；不选择 20 题。"
  source:
    dataset: "birdsql/bird_mini_dev"
    revision: "5b256b5a9c17478f06ed6912612e9a14d17065c8"
    path: "data/mini_dev_mysql.jsonl"
  planned_outputs:
    - "eval/datasets/bird/annotations/mini_dev_mysql.jsonl"
    - "target/s2-step-8.5a/annotation-audit.json"
    - "eval/reports/S2_STEP_8_5A.md"
    - "manifest 的本地 annotations 字段和本交接记录"
  verification:
    - "下载文件大小必须为 474,422 bytes，SHA-256 必须为 4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6。"
    - "JSONL 必须为 500 行，字段严格为 question_id/db_id/question/evidence/SQL/difficulty，题号唯一且连续为 0-499。"
    - "复核 11 个 db_id、365 条非空 evidence、formula_1=55、student_club=37 和实际难度分布。"
    - "报告和日志不得输出题目或参考 SQL 正文；不运行 gold SQL。"
  boundaries:
    - "不选择 20 题，不创建 subset-20.jsonl。"
    - "不连接 SSH/MySQL、不操作 Docker、不调用 LLM、不修改 Java/配置/主 DataSource。"
    - "不把 annotations 下载或审计通过当作 20 题工程子集完成。"
  stop_conditions:
    - "HTTP 失败、文件不完整、大小或 SHA-256 不匹配时停止，不使用替代来源。"
    - "JSONL 行数、字段、题号或分布不符合锁定时停止并报告。"

step_8_5a_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 Asia/Shanghai"
  approval: "用户明确回复「批准执行 Step 8.5a」"
  accepted_at: "2026-11-28"
  report:
    path: "eval/reports/S2_STEP_8_5A.md"
    size_bytes: 5024
    sha256: "16EFEB1EE36F1304D89025EFCDC34C7FC385D21FC0DD5E00A90F6755D0F4073F"
    document_status: "ACCEPTED_2026-11-28"
  source:
    dataset: "birdsql/bird_mini_dev"
    revision: "5b256b5a9c17478f06ed6912612e9a14d17065c8"
    path: "data/mini_dev_mysql.jsonl"
    url: "https://huggingface.co/datasets/birdsql/bird_mini_dev/resolve/5b256b5a9c17478f06ed6912612e9a14d17065c8/data/mini_dev_mysql.jsonl"
  download:
    http_status: 200
    temp_path: "target/s2-step-8.5a/mini_dev_mysql.jsonl.download"
    temp_file_removed_after_verified_move: true
    local_path: "eval/datasets/bird/annotations/mini_dev_mysql.jsonl"
    local_size_bytes: 474422
    local_sha256: "4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6"
    rows: 500
  audit:
    path: "target/s2-step-8.5a/annotation-audit.json"
    size_bytes: 3779
    sha256: "202E79D481902B394152E436E1F3EF086AE44543DFC6C8E9B8D23B44E0B260AE"
    field_set:
      - "SQL"
      - "db_id"
      - "difficulty"
      - "evidence"
      - "question"
      - "question_id"
    question_id:
      unique: 500
      min: 0
      max: 499
      contiguous_in_file_order: true
    db_count: 11
    evidence_nonempty_total: 365
    duplicate_question_texts: 0
    difficulty_total:
      challenging: 460
      moderate: 32
      simple: 8
    target_pool:
      formula_1:
        questions: 55
        evidence_nonempty: 41
        difficulty:
          challenging: 54
          moderate: 1
      student_club:
        questions: 37
        evidence_nonempty: 24
        difficulty:
          challenging: 33
          moderate: 3
          simple: 1
  content_hashes_without_text:
    question_id_sequence_sha256: "ffe542ecdadbbd6f7d990ff8c6712ca83b1babf9ca572bcfca927a84abbf9060"
    question_text_sha256: "d4cb7d84e5735a26ab7b21c0b0fe50575979bd407f14c43a7dc5dd5f0e8c56c2"
    gold_sql_sha256: "939b29d542d9ca9dc6a4e21a2ba2d3182cdf608e3480710887b193f4977a142a"
    note: "仅记录不可读正文 hash；题目和参考 SQL 未写入报告或交接记录。"
  manifest_update:
    path: "eval/datasets/bird/manifest.json"
    size_bytes: 15132
    sha256: "915BB06F4FA85BF73D217903D4963E3E21402C629102A19AD95E211558D21E3E"
    selection_status: "NOT_SELECTED"
    formal_acceptance: false
  validation:
    download_http_status: "PASS (200)"
    annotation_size_sha256_match: "PASS"
    jsonl_structure_audit: "PASS"
    manifest_json_parse: "PASS"
    handoff_yaml_parse: "PASS"
    confirmed_steps_contains_8_5a: "PASS"
    report_hash_recomputed: "PASS"
    audit_hash_recomputed: "PASS"
    selection_status_unchanged: "PASS"
    report_contains_no_sql_text: "PASS"
    git_diff_check: "PASS（仅 LF/CRLF 规范化提示）"
    sensitive_literal_scan: "PASS（报告和审计 JSON 未发现凭据字面量）"
  boundaries:
    - "未选择 20 题，未创建 subset-20.jsonl，未进入 Step 8.5b。"
    - "未连接 SSH/MySQL、未操作 Docker、未调用 LLM、未执行 gold SQL、未修改 Java/配置/主 DataSource。"
    - "报告与交接记录不含题目或参考 SQL 正文。"
    - "未把 annotations 下载和静态审计通过写成 20 题工程子集或正式 BIRD 评分完成。"
  limitations:
    - "尚未按两个目标各 10 题生成候选清单。"
    - "尚未验证 gold SQL 可执行性或问题语义；属于后续验证器与人工裁决。"
    - "formal_acceptance 仍为 false；没有正式 BIRD 分数。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.5a」。该验收只覆盖 annotations 下载、指纹、结构、题量和分布审计，不覆盖 Step 8.5b、20 题子集或正式 BIRD 评分。"
  next_action: "Step 8.5 仍在进行中；Step 8.5b 尚未批准，停止并等待用户下一步指示。"

step_8_5b1_plan:
  status: "ACCEPTED_2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.5b1」"
  goal: "按固定 seed 和分层哈希规则生成 formula_1 10 题 + student_club 10 题候选，供人工审核；不冻结正式子集。"
  source:
    path: "eval/datasets/bird/annotations/mini_dev_mysql.jsonl"
    sha256: "4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6"
    revision: "5b256b5a9c17478f06ed6912612e9a14d17065c8"
  selection:
    seed: "s2-subset-v1"
    hash_fields: "db_id/question_id"
    difficulty_quotas:
      formula_1:
        challenging: 9
        moderate: 1
        simple: 0
      student_club:
        challenging: 7
        moderate: 2
        simple: 1
    evidence_quotas:
      formula_1:
        evidence: 7
        empty: 3
      student_club:
        evidence: 7
        empty: 3
    sql_used_for_selection: false
    model_results_used: false
  outputs:
    - "target/s2-step-8.5b1/subset-20.candidate.jsonl"
    - "eval/reports/S2_STEP_8_5B1.md"
    - "本交接记录"
  verification:
    - "候选恰好 20 题，formula_1=10、student_club=10，题号唯一且都存在于锁定 annotations。"
    - "难度、evidence、target_id 配额完全匹配。"
    - "候选文件不含 SQL 字段；报告不含参考 SQL 正文。"
    - "固定 seed 重复生成结果一致；manifest selection_status 保持 NOT_SELECTED。"
  boundaries:
    - "不创建正式 subset-20.jsonl，不修改 manifest 选题状态，不进入 Step 8.5b2。"
    - "不连接数据库、不操作 Docker、不调用 LLM、不执行 gold SQL、不修改 Java/配置/主 DataSource。"

step_8_5b1_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 Asia/Shanghai"
  approval: "用户明确回复「批准执行 Step 8.5b1」"
  accepted_at: "2026-11-28"
  candidate:
    path: "target/s2-step-8.5b1/subset-20.candidate.jsonl"
    size_bytes: 13979
    sha256: "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12"
    rows: 20
    fields:
      - "question_id"
      - "db_id"
      - "target_id"
      - "difficulty"
      - "evidence_present"
      - "question"
      - "evidence"
      - "selection_stratum"
      - "selection_rank"
      - "selection_hash"
    contains_sql_field: false
  report:
    path: "eval/reports/S2_STEP_8_5B1.md"
    size_bytes: 13461
    sha256: "4C22707FF2F5184E77442332DB663B27464B3E9152AE2F2C1405DB9F0B40A8AD"
    document_status: "ACCEPTED_2026-11-28"
    contains_all_questions: true
    contains_all_evidence: true
    contains_sql_text: false
  selected_question_ids:
    formula_1:
      - 292
      - 282
      - 278
      - 277
      - 268
      - 294
      - 258
      - 241
      - 246
      - 242
    student_club:
      - 322
      - 330
      - 307
      - 327
      - 310
      - 314
      - 305
      - 296
      - 300
      - 297
  quota_result:
    formula_1:
      questions: 10
      challenging: 9
      moderate: 1
      simple: 0
      evidence: 7
      empty_evidence: 3
    student_club:
      questions: 10
      challenging: 7
      moderate: 2
      simple: 1
      evidence: 7
      empty_evidence: 3
    total:
      challenging: 16
      moderate: 3
      simple: 1
      evidence: 14
      empty_evidence: 6
  stratum_pools:
    formula_1_challenging_evidence:
      pool: 41
      selected: 7
    formula_1_challenging_empty:
      pool: 13
      selected: 2
    formula_1_moderate_empty:
      pool: 1
      selected: 1
    student_club_challenging_evidence:
      pool: 24
      selected: 7
    student_club_moderate_empty:
      pool: 3
      selected: 2
    student_club_simple_empty:
      pool: 1
      selected: 1
  manifest_unchanged:
    selection_status: "NOT_SELECTED"
    formal_acceptance: false
  validation:
    candidate_source_match: "PASS"
    candidate_unique_question_ids: "PASS"
    candidate_target_mapping: "PASS"
    candidate_quotas: "PASS"
    candidate_no_sql_field: "PASS"
    deterministic_selection: "PASS"
    report_contains_all_questions: "PASS"
    report_contains_all_evidence: "PASS"
    report_no_sql_text: "PASS"
    manifest_still_not_selected: "PASS"
    candidate_hash_recomputed: "PASS"
    report_hash_recomputed: "PASS"
  boundaries:
    - "未创建正式 subset-20.jsonl，未修改 manifest 选题状态，未进入 Step 8.5b2。"
    - "未连接数据库、未操作 Docker、未调用 LLM、未执行 gold SQL、未修改 Java/配置/主 DataSource。"
    - "候选和报告不含参考 SQL 正文。"
    - "未把候选清单写成已验收或正式 20 题子集。"
  limitations:
    - "候选只通过结构和可读性初筛，问题语义和 gold 正确性仍需人工审核。"
    - "本步没有验证 gold SQL 是否可执行。"
    - "formal_acceptance 仍为 false；没有正式 BIRD 分数。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.5b1」。该验收只覆盖候选生成和审核材料，不覆盖 Step 8.5b2 冻结或正式 BIRD 评分。"
  next_action: "Step 8.5b1 已验收；不得自动进入 Step 8.5b2。等待用户下一步指示后，再展示正式子集冻结方案并另行请求批准。"

step_8_5b2_plan:
  status: "ACCEPTED_2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.5b2」"
  goal: "把 Step 8.5b1 已验收的 20 题候选原样冻结为正式工程子集，并记录稳定的题号、目标和指纹映射；不导出 Schema、不运行 BIRD。"
  source:
    step: "Step 8.5b1"
    acceptance_status: "ACCEPTED_2026-11-28"
    candidate_path: "target/s2-step-8.5b1/subset-20.candidate.jsonl"
    candidate_size_bytes: 13979
    candidate_sha256: "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12"
    review_report_path: "eval/reports/S2_STEP_8_5B1.md"
    review_report_size_bytes: 13461
    review_report_sha256: "4C22707FF2F5184E77442332DB663B27464B3E9152AE2F2C1405DB9F0B40A8AD"
  outputs:
    - "eval/datasets/bird/subset-20.jsonl"
    - "eval/datasets/bird/manifest.json"
    - "eval/reports/S2_STEP_8_5B2.md"
    - "本交接记录"
  verification:
    - "候选与正式子集逐字节一致，大小和 SHA-256 一致。"
    - "正式子集 20 行、20 个唯一题号、两个 db_id 各 10 题、目标映射稳定。"
    - "正式子集无 SQL 字段；子集、manifest 和报告不含参考 SQL 正文。"
    - "manifest 可解析，冻结字段与实际子集一致，formal_acceptance 保持 false。"
  boundaries:
    - "不重新选题，不改题目、evidence、题号或目标映射。"
    - "不导出 Schema，不连接数据库，不操作 Docker，不调用 LLM，不执行 gold SQL，不进入 Step 8.6。"

step_8_5b2_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 Asia/Shanghai"
  approval: "用户明确回复「批准执行 Step 8.5b2」"
  accepted_at: "2026-11-28"
  subset:
    path: "eval/datasets/bird/subset-20.jsonl"
    size_bytes: 13979
    sha256: "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12"
    rows: 20
    unique_question_ids: 20
    contains_sql_field: false
    byte_identical_to_candidate: true
  selected_question_ids:
    formula_1:
      - 292
      - 282
      - 278
      - 277
      - 268
      - 294
      - 258
      - 241
      - 246
      - 242
    student_club:
      - 322
      - 330
      - 307
      - 327
      - 310
      - 314
      - 305
      - 296
      - 300
      - 297
  target_ids_by_db:
    formula_1: "bird-mini-dev/formula_1"
    student_club: "bird-mini-dev/student_club"
  selected_counts:
    total: 20
    by_db:
      formula_1: 10
      student_club: 10
    difficulty:
      challenging: 16
      moderate: 3
      simple: 1
    evidence:
      present: 14
      empty: 6
  manifest:
    path: "eval/datasets/bird/manifest.json"
    size_bytes: 17192
    sha256: "0C4075EF7484E3BF7E8DB1AA5A937699A3F24F9FA9C43630F1D38A0570DB9E8F"
    selection_status: "SELECTED"
    freeze_status: "FROZEN"
    formal_acceptance: false
  annotations:
    path: "eval/datasets/bird/annotations/mini_dev_mysql.jsonl"
    size_bytes: 474422
    sha256: "4012f6afbcbe12733e64ac563192ff80d87a2664d55f41fe55a3bc71e15cfdc6"
    unchanged: true
  report:
    path: "eval/reports/S2_STEP_8_5B2.md"
    size_bytes: 4263
    sha256: "DA7132CE36371BF28234D7B84B3AB34E5199592B3A74DDC7C10CA67A5DE1F048"
    document_status: "ACCEPTED_2026-11-28"
    contains_sql_text: false
  validation:
    candidate_to_formal_byte_identity: "PASS"
    subset_hash_recomputed: "PASS"
    subset_rows_unique: "PASS"
    subset_db_quota: "PASS"
    subset_target_mapping: "PASS"
    subset_no_sql_field: "PASS"
    manifest_json_parse: "PASS"
    manifest_subset_match: "PASS"
    annotations_hash_unchanged: "PASS"
    formal_acceptance_false: "PASS"
    report_no_sql_text: "PASS"
    new_artifacts_sensitive_literal_scan: "PASS；正式子集、manifest 和报告未命中凭据值"
    historical_handoff_secret_scan: "PRE_EXISTING_LITERALS_FOUND；未在本步改写历史记录"
    git_diff_check: "PASS（仅 LF/CRLF 规范化提示）"
  boundaries:
    - "未重新选题，未修改题目、evidence、题号或目标映射。"
    - "未导出 Schema，未连接数据库，未操作 Docker，未调用 LLM，未执行 gold SQL。"
    - "未把正式子集冻结写成 S2 验收完成或正式 BIRD 分数。"
  limitations:
    - "双库 Schema、工具 Schema 和 20 题预检查属于 Step 8.6。"
    - "交替/并发隔离和最终交付包属于 Step 8.7。"
    - "未验证 gold SQL 可执行性，也未运行正式 BIRD 评分。"
    - "交接记录历史段落存在旧的 MYSQL_PWD 字面量；本步新产物未新增凭据，建议后续单独做脱敏清理。"
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.5b2」。该验收覆盖正式 20 题子集冻结、manifest 选题映射和冻结审计，不覆盖 Step 8.6、Step 8.7 或正式 BIRD 评分。"
  next_action: "Step 8.5b2 已验收；不得自动进入 Step 8.6。等待用户下一步指示后，再展示 Schema 导出与预检查方案并另行请求批准。"

step_8_6a_plan:
  status: "ACCEPTED_2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.6a」"
  plan_record_note: "批准消息已由用户发送，但上一段执行中断后，交接文件未在批准时落盘方案正文。下列范围按实际实现和该批准消息补齐，用于保持可接续记录，不伪造更早存在的方案，也未把批准扩大到 Step 8.6b。"
  goal: "在不连接数据库的前提下，新增可复用的 BIRD 评测产物导出器，确定性生成单库 Schema 快照、四工具 Schema 和 20 题目标映射，并用无数据库测试验证字段、确定性、隔离和拒绝边界。"
  allowed_changes:
    - "新增 src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporter.java。"
    - "新增 src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporterTest.java。"
    - "新增 target/s2-step-8.6a-focused-test.log 和 target/s2-step-8.6a-full-test.log 作为本地测试日志。"
    - "新增 eval/reports/S2_STEP_8_6A.md，并更新本交接记录。"
  artifact_contract:
    schema_snapshot: "<db_id>.snapshot.json；稳定排序的 target/db/catalog/data revision/engine/policy/schema hash、表列类型键注释样例和外键；不序列化连接 context。"
    tool_schema: "bird-four-tools.schema.json；来自真实 BirdEvaluationToolset 的四个 ToolDefinition，按工具名排序。"
    target_map: "subset-20.target-map.json；20 行 question_id/db_id/target_id/difficulty/evidence_present，不包含题目、evidence 或参考 SQL。"
  verification:
    - "专项测试必须证明三个产物在输入顺序变化时字节一致，且写出的字节与导出字节一致。"
    - "Schema 产物不得包含 JdbcUrl、账号、密码文件路径、本机端口或另一 db_id 的表。"
    - "工具 Schema 必须恰好包含 BirdEvaluationToolset.TOOL_NAMES 的四个工具，不暴露 userId/targetId/dbId/password/jdbcUrl 参数。"
    - "20 题映射必须恰好 20 行、至少两个 db_id、题号唯一，且不包含题目、evidence 或 SQL 正文。"
    - "专项测试和清除 BIRD_EVAL_* 后的全量测试均须零失败。"
  boundaries:
    - "不连接 SSH/MySQL，不建端口转发，不读取只读密码文件，不操作 Docker。"
    - "不调用 LLM，不读取 gold/参考 SQL，不执行 SQL，不运行正式 BIRD 评分。"
    - "不修改业务入口、application.yml、DodoAgent、主 DataSource、EvaluationTargetRegistry、benchmark-bird.yaml 或 Docker 资源。"
    - "不生成真实双库 Schema 文件，不形成 20 题预检查报告，不进入 Step 8.6b。"
  stop_conditions:
    - "任何测试失败、导出结果不确定、连接细节/身份参数/参考材料进入产物、或实际修改越过上述边界时停止并报告。"
    - "不把专项测试通过、全量回归通过或文件写出成功写成 Step 8.6a 验收通过。"

step_8_6a_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 Asia/Shanghai"
  accepted_at: "2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.6a」"
  report:
    path: "eval/reports/S2_STEP_8_6A.md"
    size_bytes: 8416
    sha256: "48ECD858A8F2DC8D65663996E324ED35CD11B3AFAA1C31919DE547486264D0FE"
    document_status: "ACCEPTED_2026-11-28"
  files:
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporter.java"
      size_bytes: 17499
      sha256: "31F3A583F5098917FF626D726E294A8548E6E864178CEDA6014657C4AFF06B30"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactExporterTest.java"
      size_bytes: 12958
      sha256: "475863D2CFE5572D0C464543F872BE366F3FC56B2E4248D6F62B20AD222A8908"
    - path: "target/s2-step-8.6a-focused-test.log"
      size_bytes: 3174
      sha256: "95E7C4CF44CD0786B8252516AA3FEB3A76A6807B75ACD4E9B929BD29F0BF28EF"
    - path: "target/s2-step-8.6a-full-test.log"
      size_bytes: 61295
      sha256: "E3AB77705C66B9A3A306E6BA110B36A26568BD7701907FEDAE1490CB4EA3A93F"
  inputs:
    subset:
      path: "eval/datasets/bird/subset-20.jsonl"
      size_bytes: 13979
      sha256: "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12"
      rows: 20
      by_db:
        formula_1: 10
        student_club: 10
    manifest:
      path: "eval/datasets/bird/manifest.json"
      size_bytes: 17192
      sha256: "0C4075EF7484E3BF7E8DB1AA5A937699A3F24F9FA9C43630F1D38A0570DB9E8F"
    benchmark_config:
      path: "eval/config/benchmark-bird.yaml"
      size_bytes: 1789
      sha256: "F42A851B9E58A4F3FE6B72451CC0FA4F1071433CD78CA7015E6161325E300E1F"
  test_results:
    environment: "JDK 21.0.7; Apache Maven 3.8.8; BIRD_EVAL_* 未设置"
    focused:
      command: "mvn \"-Dtest=BirdEvaluationArtifactExporterTest\" test"
      tests_run: 3
      failures: 0
      errors: 0
      skipped: 0
      finished_at: "2026-11-28T21:12:39+08:00"
    full:
      command: "mvn test"
      tests_run: 235
      failures: 0
      errors: 0
      skipped: 16
      skipped_note: "均为环境门控的真实模型、MySQL/JDBC、Schema 对齐或 trace 集成测试；跳过项不计为通过。"
      finished_at: "2026-11-28T21:12:57+08:00"
  verification:
    schema_artifact_deterministic: "PASS；表输入顺序反转后字节与 SHA-256 一致"
    schema_artifact_excludes_connection_details: "PASS；未命中 JdbcUrl、账号、密码文件路径、端口或另一库表"
    tool_schema_deterministic: "PASS；工具回调顺序反转后字节一致"
    tool_schema_real_four_tools: "PASS；工具名集合等于 BirdEvaluationToolset.TOOL_NAMES"
    tool_schema_no_identity_parameters: "PASS；顶层属性无 userId/targetId/dbId/password/jdbcUrl"
    target_map_twenty_rows_two_dbs: "PASS；20 行，formula_1=10、student_club=10"
    target_map_no_question_evidence_sql: "PASS；字段白名单和内容断言通过"
    target_map_exact_write: "PASS；临时文件字节与导出字节一致"
    target_map_short_input_rejected: "PASS；19 行被拒绝"
    no_database_opened: "PASS；数据源 opener 未被调用"
    git_diff_check: "PASS（仅既有文件 LF/CRLF 规范化警告）"
    new_files_whitespace_check: "PASS；无尾随空白、Tab 或超过 100 字符行"
    sensitive_literal_scan: "PASS；新增文件未发现真实凭据、私钥、BIRD_EVAL_* 值或服务器地址；否定断言中的 jdbc:mysql/bird_ro/13307 为安全测试内容"
  current_artifacts:
    real_schema_exports_created: false
    real_tool_schema_created: false
    real_target_map_created: false
    precheck_report_created: false
    note: "本步只交付导出器、单测和合同；真实双库产物必须由 Step 8.6b 在锁定目标上生成并验收。"
  boundaries:
    - "未连接 SSH/MySQL，未读取只读密码，未操作 Docker，未调用 LLM，未执行 gold SQL。"
    - "未修改业务入口、application.yml、DodoAgent、主 DataSource、EvaluationTargetRegistry、benchmark-bird.yaml 或 Docker 资源。"
    - "未生成真实双库 Schema、工具 Schema 或 20 题预检查报告，未进入 Step 8.6b。"
  limitations:
    - "Schema 单测使用合成形状，不验证官方表列/外键/描述/样例正确性。"
    - "工具 Schema 单测验证真实四工具定义，但没有连接数据库执行任何工具。"
    - "20 题映射单测使用固定题号构造 10+10 行，不代替正式子集的逐题预检查。"
    - "全量测试日志含既有的 Chart MCP 连接告警和 Mockito 动态 Agent 警告，但没有失败；本步未修改相关代码。"
  formal_acceptance: false
  acceptance: "ACCEPTED_2026-11-28；用户明确回复「验收通过 Step 8.6a」。该验收覆盖无数据库导出器、专项/全量测试、报告和交接记录，不覆盖 Step 8.6b、真实双库导出、20 题预检查或正式 BIRD 评分。"
  next_action: "Step 8.6a 已验收；不得自动进入 Step 8.6b。等待用户下一步指示后，再展示真实双库导出与预检查方案并另行请求批准。"

step_8_6b1_plan:
  status: "ACCEPTED_2026-11-28"
  approval: "用户明确回复「批准执行 Step 8.6b1」"
  goal: "在不连接数据库的前提下，把冻结 20 题子集、两个已校验 Schema 快照和真实四工具定义编排为五个确定性产物，并验证双目标映射、安全字段、重复导出和拒绝覆盖边界。"
  allowed_changes:
    - "新增 src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReader.java。"
    - "新增 src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporter.java。"
    - "新增 src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReaderTest.java。"
    - "新增 src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporterTest.java。"
    - "新增 target/s2-step-8.6b1-focused-test.log 和 target/s2-step-8.6b1-full-test.log。"
    - "新增 eval/reports/S2_STEP_8_6B1.md，并更新本交接记录。"
  inputs:
    subset:
      path: "eval/datasets/bird/subset-20.jsonl"
      size_bytes: 13979
      sha256: "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12"
      rows: 20
      unique_question_ids: 20
      by_db:
        formula_1: 10
        student_club: 10
    schema_snapshots:
      count: 2
      source: "调用方提供的已校验 EvaluationSchemaSnapshot；本步测试使用合成 Schema"
      distinct_db_required: true
      distinct_target_required: true
      distinct_schema_hash_required: true
    tool_callbacks:
      count: 4
      source: "真实 BirdEvaluationToolset 的四工具定义；测试不打开数据源"
    historical_expected_structure:
      formula_1:
        tables: 13
        columns: 94
        foreign_keys: 19
        described_fields: 93
      student_club:
        tables: 8
        columns: 48
        foreign_keys: 8
        described_fields: 48
      verified_in_this_step: false
      note: "以上只是既有已验收历史基线，供 Step 8.6b2 真实导出时复核；本步未重新连接数据库验证。"
  artifact_contract:
    - "formula_1.snapshot.json：复用 8.6a 的安全 Schema 快照导出；不含连接 context。"
    - "student_club.snapshot.json：复用 8.6a 的安全 Schema 快照导出；不含连接 context。"
    - "bird-four-tools.schema.json：来自真实四工具定义的稳定排序输入 Schema。"
    - "subset-20.target-map.json：20 行安全目标映射，仅含 ordinal/question_id/db_id/target_id/difficulty/evidence_present。"
    - "precheck.json：artifact-structure-only 作用域、输入/产物指纹、两目标结构计数和 PASS 检查。"
  verification:
    - "子集路径、大小、SHA-256、20 行、20 个唯一题号和两个 db_id 必须一致。"
    - "子集每一行的 target_id 必须与对应 Schema 快照一致。"
    - "两个目标必须具有不同 db_id、target_id 和 Schema hash。"
    - "表/列/外键/有描述字段数必须与显式目标预期一致。"
    - "五个产物重复导出必须字节一致，已存在同名文件必须拒绝覆盖。"
    - "产物不得包含连接细节、题目正文、evidence 正文或 gold 字段。"
    - "专项测试和清除 BIRD_EVAL_* 后的全量测试均须零失败。"
  boundaries:
    - "不连接 SSH/MySQL，不建端口转发，不读取只读密码文件，不操作 Docker。"
    - "不调用 LLM，不读取 gold/参考 SQL，不执行 SQL，不运行正式 BIRD 评分。"
    - "不修改业务入口、application.yml、DodoAgent、主 DataSource、EvaluationTargetRegistry、benchmark-bird.yaml 或 Docker 资源。"
    - "不生成正式 eval/datasets/bird/exports/、真实双库快照或正式预检查报告，不进入 Step 8.6b2。"
  stop_conditions:
    - "任何测试失败、导出结果不确定、连接细节/身份参数/题目或参考材料进入产物、或实际修改越过上述边界时停止并报告。"
    - "不把专项测试通过、全量回归通过或临时目录写出成功写成 Step 8.6b1 验收通过或真实双库接入通过。"

step_8_6b1_result:
  status: "ACCEPTED_2026-11-28"
  executed_at: "2026-11-28 Asia/Shanghai"
  approval: "用户明确回复「批准执行 Step 8.6b1」"
  accepted_at: "2026-11-28"
  report:
    path: "eval/reports/S2_STEP_8_6B1.md"
    size_bytes: 9795
    sha256: "ED1F45EE497C044BE0264F257B5F266174262373864E7D13F894F0AF84A59E0F"
    document_status: "ACCEPTED_2026-11-28"
  files:
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReader.java"
      size_bytes: 12100
      sha256: "A005373D80B87000B97169981801536C699D686DD9C547B701423E12AB9DD23C"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporter.java"
      size_bytes: 28664
      sha256: "9C44D74A73A40B5B1D64F0BE6434E32C2F0528C90222F52D6C7A77A7518E54B3"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationSubsetReaderTest.java"
      size_bytes: 7042
      sha256: "0C2DC56EC012A8F9E3377F320E42549300D26F333351671BC675FE3062A2E076"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleExporterTest.java"
      size_bytes: 14512
      sha256: "9570694CB8D79053A407039D37937DC43718CD3274C55720AF3EC1392106E260"
    - path: "target/s2-step-8.6b1-focused-test.log"
      size_bytes: 5425
      sha256: "7AE5510F977A37D146C991FFCA455801D7DC0B0A25972679281297B405E1C954"
    - path: "target/s2-step-8.6b1-full-test.log"
      size_bytes: 61823
      sha256: "A2F7058AA301B325296B7F3BDD659BA288890C3C6AB4AA5F1E68F622669CBF0E"
  test_results:
    environment: "JDK 21.0.7; Apache Maven 3.8.8; BIRD_EVAL_* 未设置"
    focused:
      command: "mvn \"-Dtest=BirdEvaluationSubsetReaderTest,BirdEvaluationArtifactBundleExporterTest\" test"
      tests_run: 8
      failures: 0
      errors: 0
      skipped: 0
      finished_at: "2026-11-28T23:13:58+08:00"
      build: "BUILD SUCCESS"
    full:
      command: "mvn test"
      tests_run: 243
      failures: 0
      errors: 0
      skipped: 16
      skipped_note: "均为既有环境门控的真实模型、MySQL/JDBC、Schema 对齐或 trace 集成测试；跳过项不计为通过。"
      finished_at: "2026-11-28T23:14:15+08:00"
      build: "BUILD SUCCESS"
  verification:
    frozen_subset_size_and_hash: "PASS"
    subset_twenty_rows_unique_ids_two_dbs: "PASS"
    subset_safe_projection_only: "PASS；只暴露 questionId/dbId/targetId/difficulty/evidencePresent"
    subset_rejects_wrong_size_hash_duplicate_wrong_target_sql_third_db: "PASS"
    complete_five_artifact_bundle: "PASS"
    schema_tool_and_target_map_repeatability: "PASS"
    precheck_structure_scope_and_fingerprints: "PASS"
    subset_snapshot_target_consistency: "PASS"
    distinct_targets_and_schema_hashes: "PASS"
    expectation_mismatch_fails_before_output: "PASS"
    existing_artifacts_not_overwritten: "PASS"
    no_database_opened: "PASS；数据源 opener 调用次数为 0"
    target_map_no_question_evidence_or_gold: "PASS"
    no_connection_details_in_bundle: "PASS"
    git_diff_check: "PASS（仅既有文件 LF/CRLF 规范化提示）"
    sensitive_literal_scan: "PASS；未发现真实凭据、私钥或服务器连接信息；连接标记仅用于禁止/否定断言"
  current_artifacts:
    real_schema_exports_created: false
    real_tool_schema_created: false
    real_target_map_created: false
    formal_precheck_report_created: false
    formal_export_directory_created: false
    note: "本步只在 JUnit 临时目录验证 Bundle 编排；真实双库产物必须在 Step 8.6b2 单独批准后生成和核验。"
  boundaries:
    - "未连接 SSH/MySQL，未读取密码，未操作 Docker，未调用 LLM，未执行 gold SQL。"
    - "未修改业务入口、application.yml、DodoAgent、主 DataSource、EvaluationTargetRegistry、benchmark-bird.yaml 或 Docker 资源。"
    - "未生成 eval/datasets/bird/exports/、真实双库 Schema、正式目标映射或正式预检查报告。"
  limitations:
    - "两个 Schema 快照和结构预期使用合成数据，只验证编排和安全边界，不验证真实表列/外键/描述/样例。"
    - "历史目标结构基线仅作为 8.6b2 的预期参考，本步没有重新连接数据库核验。"
    - "precheck 是 artifact-structure-only，不是官方 Schema 对齐或 BIRD 评分预检查。"
    - "全量日志含既有 Chart MCP 连接告警和 Mockito 动态 Agent 警告，但没有失败；本步未修改相关代码。"
  formal_acceptance: false
  acceptance: "ACCEPTED_2026-11-28；用户回复「下一步」，按既有惯例解释为验收 Step 8.6b1。该验收只覆盖无数据库导出编排、专项/全量测试、报告和交接记录，不覆盖 Step 8.6b2、真实双库导出、20 题预检查或正式 BIRD 评分。"
  next_action: "在对话中展示 Step 8.6b2 的具体方案并等待用户明确批准；未批准前不写代码、不建 SSH 隧道、不连接数据库、不生成正式导出。"

step_8_6b2a_plan:
  status: "ACCEPTED_2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.6b2a」"
  goal: "在真实双库导出前，建立对照锁定官方 Schema 的严格预检查，以及可重复、fail-closed 的真实导出运行入口；本步只做无数据库实现与测试。"
  allowed_changes:
    - "新增 src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheck.java。"
    - "新增 src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheckTest.java。"
    - "新增 src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java；未配置 BIRD_EVAL_* 时必须跳过。"
    - "新增 eval/scripts/export-bird-artifacts.ps1，只校验运行前提并调用环境门控测试。"
    - "新增 target/s2-step-8.6b2a-focused-test.log、target/s2-step-8.6b2a-full-test.log、eval/reports/S2_STEP_8_6B2A.md，并更新本交接记录。"
  precheck_contract:
    targets: "恰好 formula_1 和 student_club，两个不同 target_id、db_id 和 Schema hash。"
    subset: "锁定 20 题、题号唯一、每库 10 题，每行 target_id 与对应快照一致。"
    official_schema_parity: "表/字段集合、规范化列类型、主键、外键和字段描述必须与锁定 mysql.json 一致。"
    artifact_policy: "metadata-plus-official-descriptions-and-target-samples-v1。"
    engine_version: "mysql-8.4.0。"
    sample_budget: "每列最多 3 值、单值最多 30 code points、总计最多 120 值，并拒绝控制/格式字符。"
    connection_details: "预检查结果不得包含 JDBC URL、账号、密码文件路径或本机端口。"
  verification:
    - "预检查无数据库单测必须覆盖通过路径、类型、主键、外键、描述、样例预算和目标预期拒绝。"
    - "真实 JDBC 测试必须环境门控；前提不足时跳过，进入真实分支后任何 Schema 差异必须失败。"
    - "PowerShell 脚本必须校验只读账号、两个 loopback URL、两个密码文件、JDK 21、Maven 和产物覆盖冲突。"
    - "聚焦测试和清除 BIRD_EVAL_* 后的全量测试均须零失败；跳过项不得计为通过。"
  boundaries:
    - "不建立 SSH 隧道、不连接 MySQL、不读取密码文件、不操作 Docker。"
    - "不调用 LLM、不执行 SQL/gold SQL、不生成正式导出目录或 BIRD 分数。"
    - "不修改业务入口、application.yml、DodoAgent、主 DataSource、SchemaCatalogService、业务库或 Docker 资源。"
    - "不进入 Step 8.6b2b。"
  stop_conditions:
    - "测试失败、真实环境变量被意外触发、连接细节进入产物、或修改越过上述边界时停止并报告。"
    - "不把环境门控跳过、测试通过或脚本语法通过写成真实双库导出验收。"

step_8_6b2a_result:
  status: "ACCEPTED_2026-11-29"
  executed_at: "2026-11-29 Asia/Shanghai"
  accepted_at: "2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.6b2a」"
  report:
    path: "eval/reports/S2_STEP_8_6B2A.md"
    size_bytes: 10429
    sha256: "D08DA99730CA5C27FCFDE9BA63D0818B52EAEFFB6EB05D695A215F9FFE6B4CFD"
    document_status: "ACCEPTED_2026-11-29"
  files:
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheck.java"
      size_bytes: 26362
      sha256: "C2E838B7A3D88955B677A50590F54702006C2D21303C1EFF06085752DA3E1269"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundlePrecheckTest.java"
      size_bytes: 17563
      sha256: "2936954F6AAC930411B29123881D05892D710E90E7E58DCA5F1772F08AD8719E"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java"
      size_bytes: 16545
      sha256: "029901DCCB95BB57F8EFDAB1BC897C4AD587BF84F71D7CB95A273D59711930E2"
    - path: "eval/scripts/export-bird-artifacts.ps1"
      size_bytes: 3522
      sha256: "D4BFBEF394537C68D7FA6120C7796BA0B8CC306A426C065E5AA60395D9232E8B"
    - path: "target/s2-step-8.6b2a-focused-test.log"
      size_bytes: 4432
      sha256: "4E23D9338EF9F663F6054A81A4D28B801047464A523226E1DAF0BCF75682CF11"
    - path: "target/s2-step-8.6b2a-full-test.log"
      size_bytes: 62375
      sha256: "4B31B3849B4E7A6F53531010F8AE6B16368F2C911FFF2820E2CB61388A2A1F75"
  inputs:
    official_schema:
      path: "eval/datasets/bird/schema/mysql.json"
      size_bytes: 76862
      sha256: "5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE"
    subset:
      path: "eval/datasets/bird/subset-20.jsonl"
      size_bytes: 13979
      sha256: "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12"
      rows: 20
      by_db:
        formula_1: 10
        student_club: 10
  test_results:
    environment: "JDK 21.0.7; Apache Maven 3.8.8; BIRD_EVAL_* 未设置"
    initial_issue: "首次 Maven 运行使用环境默认 JDK 17，无法按 Java 21 release 编译；不是代码断言失败。切换到 JDK 21 后重跑。"
    focused:
      tests_run: 6
      failures: 0
      errors: 0
      skipped: 1
      passed: 5
      skipped_note: "BirdEvaluationArtifactBundleJdbcSmokeTest 因 BIRD_EVAL_* 未配置跳过；跳过项不计为通过。"
      finished_at: "2026-11-29T15:18:54+08:00"
      build: "BUILD SUCCESS"
    full:
      command: "mvn test"
      tests_run: 249
      failures: 0
      errors: 0
      skipped: 17
      skipped_note: "均为既有环境门控测试，加上本步新增且未配置的真实导出测试；跳过项不计为通过。"
      finished_at: "2026-11-29T15:19:14+08:00"
      build: "BUILD SUCCESS"
  verification:
    official_schema_parity_primitives: "PASS；无数据库测试覆盖表/字段、规范化类型、主键、外键、描述和样例预算。"
    formula_1_expected_counts: "PASS；合成快照测试得到 13 表/94 列/19 外键/93 个有描述字段。"
    student_club_expected_counts: "PASS；合成快照测试得到 8 表/48 列/8 外键/48 个有描述字段。"
    target_mismatch_rejected: "PASS"
    sample_budget_rejected: "PASS"
    no_connection_details_in_precheck_result: "PASS"
    jdbc_smoke_environment_gated: "PASS；未配置 BIRD_EVAL_* 时为 1 skipped，未执行真实连接。"
    powershell_ast: "PASS"
    git_diff_check: "PASS（仅既有文件 LF/CRLF 规范化提示）"
    exports_directory_absent: "PASS"
    formal_acceptance_false: "PASS"
  not_executed:
    real_dual_target_export: true
    formal_five_artifacts: true
    formal_precheck_report: true
    ssh_tunnel_or_mysql_connection: true
    password_file_read_or_docker_operation: true
    llm_or_gold_sql_execution: true
  limitations:
    - "预检查测试使用按官方 Schema 构造的合成快照，不证明当前数据库元数据与官方 Schema 一致。"
    - "环境门控 JDBC 测试未进入真实分支，未执行真实双库采集或导出。"
    - "PowerShell 脚本只做语法和静态检查，未在真实隧道、密码文件和目标上端到端运行。"
    - "未验证 BIRD 官方比较器、EX、执行准确率或正式分数。"
    - "benchmark-bird.yaml 的 JOIN、LIMIT、EXPLAIN 仍为 DRAFT_PENDING_STEP8。"
  formal_acceptance: false
  acceptance: "ACCEPTED_2026-11-29；用户明确回复「验收通过 Step 8.6b2a」。该验收覆盖无数据库预检查、运行入口、测试、报告和交接记录，不覆盖 Step 8.6b2b、真实双库导出或正式 BIRD 评分。"
  next_action: "Step 8.6b2a 已验收；已展示 Step 8.6b2b 真实双库导出方案并等待用户明确批准。未批准前不得连接数据库或生成正式导出。"

step_8_6b2b_plan:
  status: "ACCEPTED_2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.6b2b。请严格执行双库真实只读导出，确保 precheck 全绿且不遗漏任何 mismatch。跑完导出和清理后，展示最终产物结构并停下等验收。」"
  goal: "通过仅绑定本机的 SSH 双端口转发，真实只读连接 formula_1 与 student_club，执行官方 Schema 对齐预检查和五产物导出，并生成面向下游的最终说明书、可读预检查报告、Step 报告与交接记录。"
  prerequisites:
    environment:
      - "JDK 21；Maven 3.8.8；本机 OpenSSH。"
      - "BIRD_EVAL_* 当前为空；本机 13307/13308 无监听；eval/datasets/bird/exports/ 不存在。"
    locked_inputs:
      - "eval/datasets/bird/schema/mysql.json：76,862 bytes，SHA-256=5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE。"
      - "eval/datasets/bird/subset-20.jsonl：13,979 bytes，SHA-256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12。"
      - "eval/config/benchmark-bird.yaml：当前状态 DRAFT_PENDING_STEP8；不得把 JOIN/LIMIT/EXPLAIN 写成已验证。"
    server_resources:
      - "bird_formula1_eval_v2：running，仅 127.0.0.1:13307->3306。"
      - "bird_studentclub_eval_v2：running，仅 127.0.0.1:13308->3306。"
      - "管理 MySQL 13306 不访问、不修改；不创建、停止或删除 Docker 资源。"
  credentials:
    - "SSH 使用已有交互式登录凭据，密码仅输入到终端，不写入文件、命令参数、环境变量或日志。"
    - "formula_1 只读密码从服务器 /run/secrets/bird_ro_password 读取；student_club 从 /opt/dii-eval/student-club-v2/secrets/bird_ro_password 读取。"
    - "两端的临时密码文件只放在仓库外，权限收紧；只允许校验大小和 SHA-256，不输出内容。"
    - "运行结束后逐个删除明确的本地/服务器临时文件，并复查不存在；不使用批量或递归删除。"
  execution_sequence:
    - "1. 只读预检：确认宿主机、两个容器、端口绑定、管理 MySQL 状态、本机端口空闲、锁定输入 hash 和 exports 目录不存在。"
    - "2. 无凭据构建检查：运行 mvn test-compile 和预检查专项测试，确认 JDK 21 与当前代码基线。"
    - "3. 建立 SSH 双端口转发，仅绑定 127.0.0.1:13307 和 127.0.0.1:13308；记录隧道进程与监听证据。"
    - "4. 从服务器 secret 文件生成仓库外临时密码文件，验证 hash 一致和权限；设置 BIRD_EVAL_* 与 BIRD_EVAL_EXPORT_DIR。"
    - "5. 运行 eval/scripts/export-bird-artifacts.ps1 -ExportDirectory eval/datasets/bird/exports；只有预检查 PASS 才允许写出五个产物。"
    - "6. 解析 precheck.json，独立复算五产物 SHA-256，检查 20 题映射、两个不同 Schema hash、四个工具、MySQL 8.4.0、只读账号和无连接敏感信息。"
    - "7. 生成 exports/README.md（最终说明书）、exports/precheck-report.md（可读预检查报告）和 eval/reports/S2_STEP_8_6B2B.md（执行报告与证据指纹）。"
    - "8. 更新 eval/datasets/bird/manifest.json 的导出与预检查字段、更新本交接记录；保留 formal_acceptance=false，等待用户验收。"
    - "9. 关闭 SSH 隧道，逐个清理临时密码文件，复查端口、环境变量、容器状态和 Git diff。"
    - "10. 清除 BIRD_EVAL_* 后运行全量 mvn test，确认真实导出测试回到环境门控跳过，且其余测试无回归。"
  deliverables:
    machine_artifacts:
      - "eval/datasets/bird/exports/formula_1.snapshot.json"
      - "eval/datasets/bird/exports/student_club.snapshot.json"
      - "eval/datasets/bird/exports/bird-four-tools.schema.json"
      - "eval/datasets/bird/exports/subset-20.target-map.json"
      - "eval/datasets/bird/exports/precheck.json"
    human_documents:
      - "eval/datasets/bird/exports/README.md：产物用途、来源、目标布局、验证命令、适用边界和禁止事项；不含凭据。"
      - "eval/datasets/bird/exports/precheck-report.md：由 precheck.json 派生的逐项 PASS/FAIL、结构计数、样例预算和限制，不手改结果。"
      - "eval/reports/S2_STEP_8_6B2B.md：执行记录、实际命令、测试结果、产物指纹、清理与验收状态。"
    metadata_updates:
      - "eval/datasets/bird/manifest.json：新增本次导出目录、五产物大小/SHA-256、precheck 状态和步骤引用。"
      - "docs/evaluation/S2_HANDOFF.md：更新为 8.6b2b 已执行待验收或按实际结果记录失败。"
  verification:
    - "precheck.json 的 ok=true、mismatches=[]，所有 checks=PASS。"
    - "formula_1 与 student_club 的表/列/外键/描述计数与锁定官方 Schema 一致；实际值以本次真实结果为准，不使用历史值代替本次验证。"
    - "两个 Schema hash 不同；20 题映射为 formula_1=10、student_club=10，且无题目、evidence、gold 或 SQL 正文。"
    - "bird-four-tools.schema.json 恰好包含四个工具，不包含 userId/targetId/dbId/password/jdbcUrl 参数。"
    - "五产物和人类报告不含 JDBC URL、账号密码、密码文件路径、本机端口或服务器登录信息。"
    - "两个真实连接均为 bird_ro、MySQL 8.4.0、只读，SHOW DATABASES 不包含管理库或另一目标。"
    - "重复导出确定性由 Bundle 导出器的双次生成校验覆盖；最终记录五产物实际 SHA-256。"
    - "真实导出聚焦测试通过；清除 BIRD_EVAL_* 后的全量测试零失败，跳过项不计为通过。"
    - "清理后 13307/13308 无监听、BIRD_EVAL_* 为空、临时密码文件不存在、两个容器状态和 StartedAt 未因本步改变。"
  boundaries:
    - "不修改业务入口、application.yml、DodoAgent、主 DataSource、SchemaCatalogService、benchmark-bird.yaml 或 Docker 资源。"
    - "不调用 LLM、不运行 BIRD 题目、不读取或执行 gold SQL、不产生 EX 或正式 BIRD 分数。"
    - "不把 8.6b2b 当成 S2 全部完成；Step 8.7 的交替/并发最终隔离与交付验收仍需单独执行。"
    - "不覆盖已有五产物；如目标文件已存在则停止并等待明确处理方式。"
  failure_handling:
    - "任一预检查 mismatch、连接/Schema 采集失败、产物写出失败或敏感信息命中：停止后续步骤，保存已脱敏证据，不手改 precheck 结果。"
    - "隧道或密码文件处理失败：不降级为无数据库测试，不把跳过写成导出成功；关闭已建立资源并报告。"
    - "实际产物与锁定输入不一致：保留现场、记录 hash 和 mismatch，等待人工决定，不自动换库或换题。"
  approval_required: "用户明确回复「批准执行 Step 8.6b2b」后，才允许执行真实连接、密码文件处理和正式导出。"

step_8_6b2b_result:
  status: "ACCEPTED_2026-11-29"
  executed_at: "2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.6b2b。请严格执行双库真实只读导出，确保 precheck 全绿且不遗漏任何 mismatch。跑完导出和清理后，展示最终产物结构并停下等验收。」"
  goal: "通过只绑定本机的 SSH 双端口转发，对 formula_1 与 student_club 执行真实只读 Schema 采集、官方 Schema 对齐预检查和五产物导出，并完成独立复核、清理、全量回归和交接记录。"
  first_attempt:
    status: "FAILED_BEFORE_ARTIFACT_WRITE"
    mismatch_count: 29
    formula_1_mismatches: 16
    student_club_mismatches: 13
    root_cause: "常规 JDBC DatabaseMetaData 只返回 VARCHAR 等基础类型，而官方 Schema 记录 varchar(256)。"
    behavior: "预检查 fail-closed，未写五产物，未手改 precheck，未放宽比较。"
    diagnostic: "Formula1SchemaParityJdbcSmokeTest 直接读取真实 information_schema.COLUMNS.COLUMN_TYPE，通过并得到 types={date=2, double=6, int=53, text=17, varchar(256)=16}。"
  fix:
    added:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricher.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricherTest.java"
    modified:
      - "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java"
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java"
    scope: "只在评测产物导出入口读取 information_schema.COLUMNS.COLUMN_TYPE 并替换类型字段；保留描述、样例、可空性、主外键和表注释；缺失、额外、重复、空白类型或非只读连接均 fail-closed；未修改业务 MschemaIntrospector。"
    focused_tests: "BirdEvaluationArtifactBundlePrecheckTest 5/5 + EvaluationColumnTypeEnricherTest 4/4 = 9/9；BUILD SUCCESS。"
  real_export:
    status: "PASS"
    command_scope: "eval/scripts/export-bird-artifacts.ps1 -ExportDirectory eval/datasets/bird/exports"
    official_schema_alignment: "PASS"
    official_schema_alignment_checked_before_write: true
    formula_1:
      tables: 13
      columns: 94
      foreign_keys: 19
      described_fields: 93
      fields_with_examples: 28
      example_values: 80
      schema_hash: "84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded"
      column_types: "date=2, double=6, int=53, text=17, varchar(256)=16"
    student_club:
      tables: 8
      columns: 48
      foreign_keys: 8
      described_fields: 48
      fields_with_examples: 37
      example_values: 106
      schema_hash: "aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0"
      column_types: "double=3, int=4, text=28, varchar(256)=13"
    subset:
      rows: 20
      counts_by_db:
        formula_1: 10
        student_club: 10
      unique_question_ids: 20
      target_map_safe_fields_only: true
      contains_question_text: false
      contains_evidence_text: false
      contains_gold_sql: false
    tools:
      count: 4
      names:
        - "describeTables"
        - "executeSql"
        - "listTables"
        - "validateSql"
    precheck:
      path: "eval/datasets/bird/exports/precheck.json"
      ok: true
      scope: "artifact-structure-only; database metadata must be verified by the environment-gated export run"
      checks_total: 11
      checks_passed: 11
      mismatch_records: 0
      mismatches_field_present: false
      note: "无 mismatch 时机器 JSON 省略 mismatches 字段；本步未手写或改变检查结果。官方 Schema 逐列对齐是导出前独立检查，已在同一次真实运行中 PASS，不能解释为 precheck.json 内含逐列明细。"
    test_result: "Tests run: 1, Failures: 0, Errors: 0, Skipped: 0；BUILD SUCCESS；Finished at: 2026-11-29T15:31:26+08:00。"
  artifact_fingerprints:
    - path: "eval/datasets/bird/exports/formula_1.snapshot.json"
      size_bytes: 25585
      sha256: "393FC8FD06D6A1AC36CD73682E62A4A26157511DEB06C79AB31E444DF1DDBE16"
    - path: "eval/datasets/bird/exports/student_club.snapshot.json"
      size_bytes: 15614
      sha256: "D53778F41221AB82EEA8B4325A1326A7EBC5F615F8C9948081E53D2866374E22"
    - path: "eval/datasets/bird/exports/bird-four-tools.schema.json"
      size_bytes: 2397
      sha256: "FC9673B97DE82AA951165C176AB7DD9D119DAA2352E81CC7174BFA1A199CD31A"
    - path: "eval/datasets/bird/exports/subset-20.target-map.json"
      size_bytes: 4150
      sha256: "4FAF84E3D974D84B09DD0C8505DC8E4EB787DEE40F8C79B4A0561CD2881ACA49"
    - path: "eval/datasets/bird/exports/precheck.json"
      size_bytes: 3285
      sha256: "CA666696FFC3C85E43802D9DBD0445A4DBF3AC45D9CF398954B2CC01EB756477"
  human_documents:
    - path: "eval/datasets/bird/exports/README.md"
      size_bytes: 6616
      sha256: "08495C8148666EBC927A92801C443856A8FC454DDFC3BF54149FC5FBAD2CD3C5"
    - path: "eval/datasets/bird/exports/precheck-report.md"
      size_bytes: 3915
      sha256: "56989D77A096E46E70633F7B409ECF07CEC2BEDF43F9A0A6E52098EE1C7D3F82"
    - path: "eval/reports/S2_STEP_8_6B2B.md"
      size_bytes: 11578
      sha256: "535D0C0533FDABB88982BCAAF5451D4C8DEEBB95AF6B5C200407AAEFE165B4B6"
  code_fingerprints:
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricher.java"
      size_bytes: 6306
      sha256: "B5B04D4DFAFE8DE89EE01E2E1D9C95015A3F217E80C48BC9EE3A6E008316F342"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationColumnTypeEnricherTest.java"
      size_bytes: 6833
      sha256: "A806393E9DBBB199E32111EC6567117F957560C9E442C172B742A75000E29FAE"
    - path: "src/main/java/com/pangruixin/llm/mentor/agentx/eval/schema/EvaluationSchemaService.java"
      size_bytes: 8181
      sha256: "CD8BBF55FE36F5653F4FD66D89C3791F63144104DC00E2DF3E3DF123F0EA7E30"
    - path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/export/BirdEvaluationArtifactBundleJdbcSmokeTest.java"
      size_bytes: 16361
      sha256: "B8BD579C0B4C40B6E687F3C88F96295B74FAFF5770C99701281E3AC6FF1D22DD"
  evidence_logs:
    - path: "target/s2-step-8.6b2b-export.log"
      size_bytes: 13372
      sha256: "59766AE28C05D31B0F6B76EDF50B0A7040567F601C0BAC841F5BAA56BC5B3D0F"
    - path: "target/s2-step-8.6b2b-parity-diagnostic.log"
      size_bytes: 4204
      sha256: "6405221CF0505F18D30F6961ED620334FE3CF51B80622EB5CCFFDDBC11008DBB"
    - path: "target/s2-step-8.6b2b-unit-fix.log"
      size_bytes: 5310
      sha256: "458343CD246E9F50DCDFB5BFB9D63DF020F8F7AD511ACFB74EB6E527257C2AF0"
    - path: "target/s2-step-8.6b2b-export-r2.log"
      size_bytes: 4966
      sha256: "691489CD943D56588B293F7298A6B939C1758FD37950E295C4489B97866BEB73"
    - path: "target/s2-step-8.6b2b-artifact-recheck.log"
      size_bytes: 10065
      sha256: "847DE01DF34F1012B39E41D815EAC09B9799EA1E00E0DA3D86E2CC5D08CDDC77"
    - path: "target/s2-step-8.6b2b-full-test.log"
      size_bytes: 62634
      sha256: "C6A9E9E2CE303495205CF981C3CA97AD76F011987419EC0395D6386F3F78A501"
  independent_recheck:
    status: "PASS"
    artifacts: "五产物字节数与 SHA-256 全部匹配。"
    structure: "两库表/列/外键/描述/样例/精确类型和 schema hash 与导出日志一致。"
    mapping: "20 题映射 ordinals=1..20、20 个唯一 question_id、formula_1=10、student_club=10、无目标错配。"
    sensitive_scan: "五产物无连接、账号、密码或评测环境变量模式；20 道题面和 14 条非空 evidence 的完整文本未出现在产物中。"
  cleanup:
    ssh_tunnel_closed: true
    local_listener_count: 0
    local_temp_password_files_deleted: 2
    temp_directory_removed: true
    eval_environment_variable_count: 0
    docker_resources_modified: false
    management_database_accessed: false
    container_read_only_recheck: "两个评测容器 running、RestartCount=0，容器 ID/镜像/命名卷/网络/仅本机端口映射保持预期；管理 MySQL running、RestartCount=0，未通过数据库访问管理库。"
  full_test:
    command: "mvn test（JDK 21，评测专用环境变量为空，评测端口无监听）"
    result: "Tests run: 253, Failures: 0, Errors: 0, Skipped: 17；BUILD SUCCESS；Finished at: 2026-11-29T15:35:39+08:00。"
    gated_test: "BirdEvaluationArtifactBundleJdbcSmokeTest 1 skipped；跳过不计为通过。"
    delta: "相较 8.6b2a 的 249 个测试新增 4 个类型补全单测，实际全量 253。"
  static_checks:
    git_diff_check: "PASS；仅有既有文件的 LF/CRLF 规范化提示。"
    powershell_ast: "PASS。"
    json_parse: "PASS。"
    sensitive_report_scan: "PASS；三份人类文档未命中连接 URL、账号、密码、本机端口或服务器登录信息。"
  formal_acceptance: false
  accepted_by_user: true
  confirmed_steps_updated: true
  acceptance: "ACCEPTED_2026-11-29；用户明确回复「验收通过 Step 8.6b2b。真实双库导出非常成功，拦截并修复 JDBC 类型差异的操作极其专业。」该验收覆盖真实双库只读导出、预检查、五产物、复核、清理和测试，不覆盖 Step 8.7 或 S2 总验收。"
  next_action: "Step 8.6b2b 已验收；后续 8.7a、8.7b2、8.7c 均已验收，S2 已于 2026-11-29 正式结案。详见 step_8_7c_result。"

step_8_7_plan:
  status: "ACCEPTED_2026-11-29"
  goal: "完成 BIRD Mini-Dev 双目标 S2 的最终隔离验证、可重复安装校验和人工验收材料，证明 20 题工程子集、Schema、目标映射、只读连接与业务管理链路相互隔离。"
  why_three_substeps:
    - "8.7a 先证明交付包本身完整、可重复校验且篡改会 fail-closed，不依赖网络或数据库。"
    - "8.7b 再在真实双目标上做最终交替/并发和全链路隔离验证，避免把 8.4b 的低并发冒烟当成最终验收。"
    - "8.7c 最后把蓝图验收标准逐项映射到证据，生成 S2 总交付报告并等待用户明确验收。"
  known_bookkeeping_gap: "8.6b2b pending 文案已由 Step 8.7c 统一收口；manifest.json、三份人类文档和校验器预期 hash 已同步重算，当前无该 bookkeeping 缺口。"
  step_8_7a:
    status: "ACCEPTED_2026-11-29"
    name: "离线安装包与 20 题映射最终校验"
    purpose: "在不连库的前提下，独立、重复地验证 S2 交付包没有被替换、漏项或串库，并验证校验器对篡改 fail-closed。"
    files_to_add:
      - "eval/scripts/verify-bird-s2.ps1"
      - "eval/datasets/bird/verification/s2-install-check.json"
      - "eval/datasets/bird/verification/README.md"
      - "eval/reports/S2_STEP_8_7A.md"
      - "docs/evaluation/S2_HANDOFF.md（仅更新记录）"
    checks:
      - "锁定输入：mysql.json 76,862 bytes/SHA-256=5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE；subset-20.jsonl 13,979 bytes/SHA-256=D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12；annotations 474,422 bytes/SHA-256=4012F6AFBCBE12733E64AC563192FF80D87A2664D55F41FE55A3BC71E15CFDC6。"
      - "五份机器产物、三份人类文档的字节数和 SHA-256 与已验收记录一致；不修改这些文件。"
      - "precheck.json 的 ok=true、11/11 checks=PASS、20 行、formula_1=10、student_club=10、题号唯一。"
      - "两个 Schema 快照结构计数分别为 13/94/19/93 和 8/48/8/48，schema hash 不同且与 precheck 一致；表集合不相交。"
      - "bird-four-tools.schema.json 恰好四个工具，且不含 userId/targetId/dbId/password/jdbcUrl 参数。"
      - "subset-20.target-map.json 只含安全路由字段，不含题目、evidence、gold SQL、连接信息。"
      - "敏感扫描：五产物、三份文档和安装记录不含 JDBC URL、账号、密码、密码文件路径或 BIRD_EVAL_* 值。"
      - "确定性：连续运行两次，s2-install-check.json 字节一致。"
      - "篡改测试：在临时副本中改一个字节，校验器必须返回非零并明确报 hash mismatch；不触碰正式产物。"
    outputs:
      - "机器记录：s2-install-check.json（确定性、无敏感信息）"
      - "人类说明：verification/README.md（如何复验、如何解读 PASS/FAIL）"
      - "执行报告：S2_STEP_8_7A.md（命令、实际 hash、篡改测试结果、清理）"
    verification:
      - "正常包 PASS；篡改副本 FAIL；两次正常运行字节一致；git diff --check 通过。"
    boundaries:
      - "不连接 SSH/MySQL，不操作 Docker，不调用 LLM，不执行 BIRD 题目或 gold SQL。"
      - "不修改五份机器产物、三份人类文档、benchmark-bird.yaml 或生产代码。"
    approval_required: "用户明确回复「批准执行 Step 8.7a」后才执行。"
  step_8_7b:
    status: "ACCEPTED_2026-11-29"
    name: "真实双目标最终隔离验证"
    purpose: "在 8.4b 基础上补齐全链路、交替、确定性强并发和缓存/Provider/工具集隔离，作为 S2 的真实双目标最终验证。"
    substeps:
      step_8_7b1:
        status: "ACCEPTED_2026-11-29"
        name: "最终隔离测试类与无数据库门控校验"
        summary: "新增 S2FinalIsolationJdbcSmokeTest；JDK 21 无数据库编译通过；清空 BIRD_EVAL_* 后 6/6 skipped，未连接数据库。"
        detail: "见 step_8_7b1_result。"
      step_8_7b2:
        status: "ACCEPTED_2026-11-29"
        name: "真实双库连接与最终隔离压测"
        purpose: "在真实 formula_1 与 student_club 上运行 6 个最终隔离测试，验证全链路、只读、跨库/管理库拒绝、缓存/Provider/工具集隔离、40 任务 4 线程并发和业务 DataSource 零借用。"
        preflight:
          - "确认服务器两个目标容器 running、仅服务器 loopback 监听 13307/13308，管理库 13306 不被访问。"
          - "确认本机 13307/13308 空闲；无 BIRD_EVAL_*；JDK 21 和 Maven 可用。"
          - "确认仓库外临时密码目录可写，且没有旧临时密码文件。"
        credentials:
          - "仅从服务器读取 formula_1 容器和 student_club 宿主的 bird_ro 只读密码文件。"
          - "服务器临时文件权限 600；scp 到仓库外 %USERPROFILE%\\.dodo-eval\\；仅校验长度/hash，不打印内容。"
          - "密码不写入命令、脚本、环境变量、日志或报告；测试只通过密码文件路径注入。"
        tunnel:
          - "使用 Windows OpenSSH 建立仅绑定 127.0.0.1 的双端口转发：本地 13307->服务器 127.0.0.1:13307，本地 13308->服务器 127.0.0.1:13308。"
          - "SSH 登录密码只在交互式提示符输入；优先使用已有密钥。"
        env_vars:
          - "BIRD_EVAL_DB_USER=bird_ro"
          - "BIRD_EVAL_FORMULA1_JDBC_URL=jdbc:mysql://127.0.0.1:13307/formula_1?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useCursorFetch=true&useServerPrepStmts=true"
          - "BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE=<仓库外临时文件>"
          - "BIRD_EVAL_STUDENT_CLUB_JDBC_URL=jdbc:mysql://127.0.0.1:13308/student_club?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useCursorFetch=true&useServerPrepStmts=true"
          - "BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE=<仓库外临时文件>"
        run:
          - "JDK 21 下执行 mvn -Dtest=S2FinalIsolationJdbcSmokeTest test。"
          - "预期 Tests run: 6, Failures: 0, Errors: 0, Skipped: 0；实际以日志为准。"
        outputs:
          - "target/s2-step-8.7b2-focused.log（真实运行）"
          - "target/s2-step-8.7b2-preflight.log / cleanup.log（脱敏预检和清理证据）"
          - "docs/evaluation/S2_HANDOFF.md（仅记录实际结果）"
        verification:
          - "6 个测试全部真实通过，重点核对 formula_1 13 表/94 列/19 外键、student_club 8 表/48 列/8 外键、circuits=72、event=42。"
          - "两个目标的 Schema hash、表集合、Provider/缓存/工具集不串；40 任务/4 线程全部正确，maxActive=4。"
          - "写/跨库/管理库访问分别得到 S1009 或 1142；业务 DataSource 连接尝试为 0。"
        cleanup:
          - "立即关闭 SSH 隧道；逐个删除本机和服务器临时密码文件；清空 BIRD_EVAL_*。"
          - "复查本机 13307/13308 无监听、临时文件不存在、环境变量为 0；两个目标容器保持 running、端口和启动时间不变。"
          - "清理后在无凭据环境中执行全量 mvn test，预期 259 run / 0 failures / 0 errors / 23 skipped；跳过项不计为通过。"
        boundaries:
          - "不修改生产代码、主 DataSource、application.yml、DodoAgent、SchemaCatalogService、benchmark-bird.yaml 或 Docker 资源。"
          - "不调用 LLM、不运行 BIRD 20 题、不执行 gold SQL、不生成 EX 或正式分数。"
          - "若真实测试失败，先停下列出失败证据，不擅自放宽断言或修改生产代码。"
        approval_required: "已验收；8.7b3 的报告职责拟并入 8.7c，不单独执行。"
      step_8_7b3:
        status: "MERGED_INTO_8_7C_2026-11-29"
        name: "真实运行报告与收口"
        summary: "8.7b2 的报告职责已并入 8.7c 的 S2 最终交付报告，不单独生成 S2_STEP_8_7B.md。"
    files_to_add:
      - "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/S2FinalIsolationJdbcSmokeTest.java"
      - "eval/reports/S2_STEP_8_7.md（8.7b3 报告职责并入 8.7c）"
      - "docs/evaluation/S2_HANDOFF.md（仅更新记录）"
    test_coverage:
      - "两个目标仍为 MySQL 8.4.0、bird_ro、只读，DATABASE() 分别为 formula_1/student_club。"
      - "SHOW DATABASES 不出现 dodo_agentx 或另一目标；跨库查询、mysql.user、写入继续被 1142/客户端只读拒绝。"
      - "formula_1=13 表/94 列/19 外键，student_club=8 表/48 列/8 外键；表集合不相交，元数据 hash 不同。"
      - "EvaluationSchemaCache 同时保存两个目标，并发取回不碰撞；BirdSchemaProvider 只暴露本库表，拒绝另一库、agentx_*、sys_* 和未知表。"
      - "两个 BirdEvaluationToolset 各自绑定正确目标；四工具执行 formula_1 和 student_club 的探针查询分别返回正确库名和行数。"
      - "至少 40 个混合任务、4 线程并发，使用固定种子打乱顺序；全部结果正确，无串库、无超时、无借用主 DataSource。"
      - "主 DataSource 使用显式拒绝连接替身，证明评测链路没有借用业务库。"
    environment:
      - "仅建立 127.0.0.1:13307 和 127.0.0.1:13308 的 SSH 双端口转发。"
      - "只临时读取两个 bird_ro 密码文件；密码不进入命令、文件、日志或报告。"
      - "完成后关闭隧道、逐个删除临时密码文件、复查 BIRD_EVAL_* 为空和端口无监听。"
    outputs:
      - "聚焦测试日志和确定性结果；清除环境变量后的无凭据全量测试结果。"
      - "S2_STEP_8_7B.md：真实连接、隔离、并发、清理和限制。"
    verification:
      - "聚焦测试全部通过；无凭据全量测试 0 failures/0 errors；跳过项不计为通过。"
      - "隧道、临时密码、环境变量和端口清理复查通过。"
    boundaries:
      - "不修改 Docker 资源、业务入口、application.yml、DodoAgent、主 DataSource、SchemaCatalogService、benchmark-bird.yaml。"
      - "不调用 LLM、不运行 20 题、不执行 gold SQL、不产生 EX 或正式分数。"
    approval_required: "8.7b2 已验收；8.7b3 的报告职责已并入 8.7c，不单独执行。"
  step_8_7c:
    status: "ACCEPTED_2026-11-29"
    name: "S2 总交付与人工验收"
    purpose: "把蓝图验收标准逐项映射到实际证据，生成 S2 总交付报告，明确通过与未复验项，等待用户验收 S2。"
    result_ref: "见 step_8_7c_result。"
    files_to_add_or_update:
      - "eval/reports/S2_STEP_8_7.md"
      - "eval/datasets/bird/verification/s2-final-acceptance.json"
      - "eval/datasets/bird/manifest.json"
      - "eval/datasets/bird/exports/README.md"
      - "eval/datasets/bird/exports/precheck-report.md"
      - "eval/reports/S2_STEP_8_6B2B.md"
      - "eval/scripts/verify-bird-s2.ps1"
      - "eval/datasets/bird/verification/README.md"
      - "eval/datasets/bird/verification/s2-install-check.json"
      - "docs/evaluation/S2_HANDOFF.md"
    acceptance_matrix:
      - "20/20 稳定 question_id/db_id/target_id 映射和重复导出 hash 一致：由 8.5b2、8.6b2b、8.7a 证据覆盖。"
      - "至少两个 db_id 的结构逐项核对、交替/并发不串用：由 8.1、8.3b1、8.4b、8.6b2b、8.7b 证据覆盖。"
      - "公开目标不出现管理表、未知/越权目标被拒绝：由 8.4b、8.7b 证据覆盖；认证/会话/trace 写入管理库不在 S2 重跑，受 S1 agentx_session 已知问题限制，必须标记为未在 S2 复验。"
      - "缓存 key、Schema 快照和模型输入不含 gold/SQL/审核材料：由 6.1、6.3、7.1、8.6b2b、8.7a 证据覆盖。"
      - "公开目标写入被拒、业务权限/脱敏未全局失效：由 8.4b、8.7b 写入拒绝和未修改 application.yml/主 DataSource 的证据覆盖；业务回归不在 S2 重跑。"
    known_limitations:
      - "未运行 BIRD 20 题、未调用 LLM、未执行 gold SQL、未生成 EX 或正式分数；这些属于 S3/S4。"
      - "benchmark-bird.yaml 的 JOIN/LIMIT/EXPLAIN 仍为 DRAFT_PENDING_STEP8，必须由 S3 硬化，不能当作已验证能力。"
      - "S1 的 agentx_session 持久化已知问题未在 S2 修复；S2 不宣称认证/会话/trace 写入已重新验收。"
      - "官方比较器尚未运行；S2 只锁定候选 revision 和文件 hash。"
    formal_acceptance:
      - "用户已于 2026-11-29 明确回复「验收通过 S2。S2 正式结案。」；engineering_status=DONE、formal_acceptance=true、accepted_by_user=true，Step 8.7c 和 Step 8.7 已加入 confirmed_steps。"
    approval_required: "已批准、执行并完成 S2 最终人工验收。"
  current_request: "S2 已于 2026-11-29 正式验收结案；最终报告、验收 JSON、manifest、三份人类文档、校验器和 0.5 状态表已同步更新。"

step_8_7a_result:
  status: "ACCEPTED_2026-11-29"
  executed_at: "2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.7a」"
  goal: "在不连接数据库、不操作 Docker、不调用模型的前提下，验证 S2 交付包完整、可重复校验、篡改会 fail-closed，并确认 20 题映射和两个目标 Schema 没有串用。"
  scope: "仅离线校验锁定输入、五份机器产物、三份人类文档、20 题目标映射、四工具契约、敏感字段和题面/evidence 泄漏；仅对 target 下的临时副本做篡改测试和确定性双跑；未修改正式产物。"
  first_attempt:
    status: "FAIL_12_OF_14"
    failures:
      - "tool_schema.contract：listTables 的空 properties 在 PowerShell 参数绑定中变成 null，被 Get-StringArray 误判为一个空参数。"
      - "tamper_detection：临时目录只记录最深层，父级空目录未清理，cleanup_ok=False。"
    fixes:
      - "Get-StringArray 显式过滤 null 和空字符串，再还原字符串数组；不放宽四工具契约。"
      - "复制文件时逐层向上记录所有新建父目录，清理时从深到浅逐个删除；首次遗留空目录按明确路径逐层删除，未递归删除。"
    formal_output_note: "首次失败输出未作为正式交付记录保留；正式 s2-install-check.json 是修复后完整重跑的 PASS 结果。"
  formal_run:
    command: "pwsh -NoProfile -ExecutionPolicy Bypass -File eval/scripts/verify-bird-s2.ps1"
    result: "PASS (14/14 checks passed)"
    exit_code: 0
    checks_total: 14
    checks_passed: 14
    checks_failed: 0
    output: "eval/datasets/bird/verification/s2-install-check.json"
    output_size_bytes: 8051
    output_sha256: "D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875"
  deterministic_double_run:
    runs: 2
    exit_codes:
      - 0
      - 0
    size_bytes_each: 8051
    sha256_each: "D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875"
    byte_equal: true
    official_matches: true
    temporary_json_cleanup: "两个临时 JSON 已按明确路径逐个删除；运行日志保留在 target/ 作为本机证据。"
  tamper_test:
    status: "PASS"
    tampered_file: "eval/datasets/bird/exports/precheck.json"
    method: "append-one-space-byte"
    child_exit_code: 1
    child_status: "FAIL"
    failing_check: "machine_artifacts.integrity"
    cleanup_ok: true
    formal_artifacts_modified: false
  key_values:
    subset:
      row_count: 20
      formula_1: 10
      student_club: 10
      unique_question_ids: 20
      evidence_present: 14
      evidence_empty: 6
    formula_1:
      tables: 13
      columns: 94
      foreign_keys: 19
      described_fields: 93
      example_columns: 28
      example_values: 80
      schema_hash: "84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded"
    student_club:
      tables: 8
      columns: 48
      foreign_keys: 8
      described_fields: 48
      example_columns: 37
      example_values: 106
      schema_hash: "aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0"
    cross_target: "两个 Schema hash 不同，表集合完全不相交。"
  delivered_files:
    - path: "eval/scripts/verify-bird-s2.ps1"
      size_bytes: 39766
      sha256: "AA3CBF52923347785745A8DAB6E551167EB92CB1D305452A751E654284C1207C"
    - path: "eval/datasets/bird/verification/s2-install-check.json"
      size_bytes: 8051
      sha256: "D9ED9B121578690771012F57B84F3D3A39EB41CF19E35A2FBF4FD9184A7B4875"
    - path: "eval/datasets/bird/verification/README.md"
      size_bytes: 6256
      sha256: "905D2FCC339BF0EC84461F73D57EB342AECE7A3B25D0A5C1DFDA70A91901A291"
    - path: "eval/reports/S2_STEP_8_7A.md"
      size_bytes: 10953
      sha256: "08E9E24AA89E53180C297B85C1C8C845D63D9FB0AB8AACA41BCDEB12C0793C31"
    - path: "target/s2-step-8.7a-verify.log"
      size_bytes: 142
      sha256: "0053A409D32DCE68CD87670BAD9C23C581959EF04906C72386A190C896FA9D35"
    - path: "target/s2-step-8.7a-determinism-run1.log"
      size_bytes: 130
      sha256: "069E6DF53AC88F77D2D0CD30A1747085CB4623E671CABAD70A707CC79B673046"
    - path: "target/s2-step-8.7a-determinism-run2.log"
      size_bytes: 130
      sha256: "F0322E7177C4B4A065C83C0C2F86647AFF973580A68F14CDC530B98EC53C75DE"
    - path: "target/s2-step-8.7a-tamper.json"
      size_bytes: 347
      sha256: "402A38FDE47A77C470EF73A3AF8D15DD033D88CFF8A8BD5CB9CF487306DAEC6E"
  delivered_files_note: "target/s2-step-8.7a-tamper-child.log 内含随机临时目录路径，每次运行字节和 hash 会变化，不列为稳定交付物；稳定篡改结论以 s2-install-check.json 的 tamper_test 和 target/s2-step-8.7a-tamper.json 为准。"
  formal_acceptance: false
  accepted_by_user: true
  confirmed_steps_updated: true
  static_checks:
    powershell_ast: "PASS；0 个语法错误。"
    json_parse: "PASS；status=PASS、ok=true、14/14。"
    yaml_parse: "PASS；YAML 可解析，session=S2、engineering_status=IN_PROGRESS。"
    git_diff_check: "PASS；退出码 0，仅有既有文件 LF/CRLF 规范化提示。"
    sensitive_scan: "PASS；新增说明文档敏感模式命中 0。"
  cleanup:
    tamper_temp_dirs_remaining: 0
    temporary_determinism_jsons_remaining: 0
    ssh_tunnel_established: false
    database_connected: false
    docker_operated: false
    llm_called: false
    bird_questions_run: false
    gold_sql_executed: false
  not_done:
    - "8.7a 当时 8.7b 尚未执行；后续 8.7b2 已真实执行并验收。"
    - "8.7a 当时 8.7c 尚未执行；后续 8.7c 已执行，用户已于 2026-11-29 正式验收并结案 S2。"
    - "未运行 BIRD 20 题、未调用 LLM、未执行 gold SQL、未生成 EX 或正式分数。"
    - "manifest.json 与三份人类文档已在 8.7c 收口；本步历史记录只保留 8.7a 时的字节校验范围。"
  acceptance: "ACCEPTED_2026-11-29；用户明确回复「验收通过 Step 8.7a」，已加入 confirmed_steps。该验收覆盖离线安装校验、20 题映射、篡改测试、确定性双跑、说明文档和交接记录，不覆盖 Step 8.7b、Step 8.7c 或 S2 总验收。"
  next_action: "Step 8.7a 已验收；后续 8.7b2、8.7c 均已验收，S2 已于 2026-11-29 正式结案。详见 step_8_7c_result。"

step_8_7b1_result:
  status: "ACCEPTED_2026-11-29"
  executed_at: "2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.7b1」"
  goal: "新增真实双目标最终隔离测试类，并在不连接数据库的前提下完成编译和 6 个环境门控测试，证明无凭据时测试会安全跳过而不是误连库。"
  scope: "仅新增 S2FinalIsolationJdbcSmokeTest、在 JDK 21 下执行无数据库 test-compile、清空 BIRD_EVAL_* 后执行门控测试、做静态边界检查并更新本交接记录；未建立 SSH 隧道、未连接 MySQL、未读取密码文件、未操作 Docker、未调用 LLM、未运行 BIRD 题目或 gold SQL。"
  test_class:
    path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/S2FinalIsolationJdbcSmokeTest.java"
    size_bytes: 33626
    sha256: "1F0BA6E68DE9CEEA388B662F989973C847C1E29F6544664FC414187A77C746E3"
    test_count: 6
    environment_gate: "无 BIRD_EVAL_* 时 6/6 跳过；只有部分配置时 @BeforeAll 直接失败，不把不完整配置降级为跳过。"
    coverage:
      - "fullChainMatchesLockedSchemasAndBuildsIsolatedAgents：全链路 Schema/Provider/Cache/Agent 组装与锁定 hash。"
      - "cacheAndProvidersStayIsolatedUnderConcurrency：两个目标的缓存和 Provider 并发取回不串库。"
      - "toolsetsExecuteOnlyInsideTheirBoundTargets：两个 BirdEvaluationToolset 只在本目标执行四工具。"
      - "fortyMixedTasksAcrossFourThreadsStayOnTarget：固定种子 20261129L 的 40 个混合任务、4 线程并发、预期 maxActive=4。"
      - "bothTargetsRemainReadOnlyAndCannotCrossDatabases：只读、跨库、mysql.user、写入和系统表拒绝。"
      - "evaluationPathDoesNotBorrowBusinessDataSource：业务主 DataSource 使用记录并抛错的拒绝替身，连接尝试必须为 0。"
  compile:
    first_attempt:
      java_version: "17.0.12"
      result: "FAIL"
      error: "maven-compiler-plugin: Fatal error compiling: 不支持发行版本 21"
      interpretation: "本机默认 JDK 17 与项目 release 21 不匹配，属于执行环境问题，不计为代码通过证据；失败日志未保留为交付证据。"
    successful_attempt:
      java_home: "C:\\Program Files\\Java\\jdk-21"
      command: "$env:JAVA_HOME='C:\\Program Files\\Java\\jdk-21'; $env:PATH=\"$env:JAVA_HOME\\bin;$env:PATH\"; mvn -DskipTests test-compile"
      result: "BUILD SUCCESS"
      compiled_test_sources: 59
      release: 21
      total_time_seconds: 9.292
      finished_at: "2026-11-29T16:18:29+08:00"
      log: "target/s2-step-8.7b1-compile.log"
      log_size_bytes: 2545
      log_sha256: "CAB0F906A940CDF4AFBE016F8DCCFDE247ECD7316ED1FCDE66E9CBECC8CF5940"
  gated_run:
    precondition: "执行前按既有记录清空 BIRD_EVAL_*；执行后复查进程级、用户级、机器级均为 0。"
    command: "mvn -Dtest=S2FinalIsolationJdbcSmokeTest test"
    tests_run: 6
    failures: 0
    errors: 0
    skipped: 6
    build: "BUILD SUCCESS"
    exit_code: 0
    total_time_seconds: 3.545
    finished_at: "2026-11-29T16:18:42+08:00"
    interpretation: "只证明环境门控、编译和无数据库安全跳过；6 个 skipped 不计为真实隔离测试通过，也不证明双库只读、跨库拒绝、并发或 Agent 真实运行。"
    log: "target/s2-step-8.7b1-gated-test.log"
    log_size_bytes: 2270
    log_sha256: "13803701BB5FF2792A9F5584CB598A2A3E0D21C2112D31A120EAB5248AC6025E"
  static_checks:
    git_diff_check: "PASS；退出码 0，仅有既有文件 LF/CRLF 规范化提示。"
    bird_eval_env: "PASS；进程级=0、用户级=0、机器级=0。"
    loopback_ports: "PASS；13307 和 13308 均无监听。"
    temp_credentials: "PASS；%TEMP% 下 bird 密码/凭据命名命中 0；target 下 4 个名称模糊命中均为既有扫描日志、元数据或编译产物，不是本轮临时密码文件。"
    test_source_sensitive_scan: "PASS；未命中明文密码、服务器 IP、jdbc:mysql://、13307/13308 或私钥标记。"
  boundaries:
    ssh_tunnel_established: false
    database_connected: false
    password_files_read: false
    docker_operated: false
    llm_called: false
    bird_questions_run: false
    gold_sql_executed: false
    formal_artifacts_modified: false
  not_proven:
    - "未真实连接 formula_1/student_club，不能宣称 6 个最终隔离测试真实通过。"
    - "未验证真实 MySQL 8.4.0、bird_ro 只读、跨库/写入拒绝、并发不串库或业务 DataSource 零借用。"
    - "未生成 eval/reports/S2_STEP_8_7B.md，未做无凭据全量回归。"
    - "未运行 BIRD 20 题、未调用 LLM、未执行 gold SQL、未生成 EX 或正式分数。"
  formal_acceptance: false
  accepted_by_user: true
  confirmed_steps_updated: true
  acceptance: "ACCEPTED_2026-11-29；用户明确回复「验收通过 Step 8.7b1。环境门控和编译验证做得很到位。请展示 Step 8.7b2（真实双库连接并发压测）的具体方案，等待批准。」该验收只覆盖测试类、JDK 21 编译、门控测试、静态检查和交接记录，不覆盖真实双库隔离、8.7b2、8.7b3 或 8.7c。"
  next_action: "Step 8.7b1 已验收；后续 8.7b2、8.7c 均已执行并验收，S2 已于 2026-11-29 正式结案。当前状态见 step_8_7c_result。"

step_8_7b2_result:
  status: "ACCEPTED_2026-11-29"
  executed_at: "2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.7b2。多线程真实并发与业务库绝缘测试非常关键，请严格执行。跑完压测并完成彻底清理后，停下等验收。」"
  goal: "在真实 formula_1 与 student_club 上执行 6 个最终隔离测试，验证全链路、只读、跨库/管理库拒绝、缓存/Provider/工具集隔离、40 任务 4 线程并发和业务 DataSource 零借用，并完成彻底清理。"
  scope: "仅建立 127.0.0.1:13307/13308 SSH 双端口转发，临时读取两个 bird_ro 密码到仓库外文件，运行 S2FinalIsolationJdbcSmokeTest，清理隧道和凭据，随后执行无凭据全量回归；未修改生产代码、主 DataSource、application.yml、DodoAgent、SchemaCatalogService、benchmark-bird.yaml 或 Docker 资源。"
  preflight:
    local_listeners_13307_13308: 0
    local_bird_eval_env_process: 0
    server_hostname: "lavm-h22qo14fh5"
    formula_1_container: "/bird_formula1_eval_v2|running|2026-11-27T13:32:52.667748409Z|RestartCount=0"
    student_club_container: "/bird_studentclub_eval_v2|running|2026-11-28T08:23:20.137197699Z|RestartCount=0"
    server_ports: "127.0.0.1:13307->3306, 127.0.0.1:13308->3306"
    management_13306: "存在监听但未访问"
    server_temp_files_before: "两个临时密码文件均 ABSENT"
  tunnel:
    pid: 14420
    binds:
      - "127.0.0.1:13307 -> 服务器 127.0.0.1:13307"
      - "127.0.0.1:13308 -> 服务器 127.0.0.1:13308"
    auth: "使用一次性本地 askpass 完成 SSH 密码认证；密码未进入命令行、临时文件、日志或报告。"
    stopped: true
  credentials:
    formula_1_size_bytes: 49
    student_club_size_bytes: 64
    local_server_sha256_match: true
    server_temp_files_removed_before_test: true
    local_temp_files_removed_after_test: true
    askpass_helper_removed: true
    dodo_eval_directory_file_count_after: 0
  focused_test:
    command: "JDK 21: mvn -Dtest=S2FinalIsolationJdbcSmokeTest test"
    result: "Tests run: 6, Failures: 0, Errors: 0, Skipped: 0"
    tests_run: 6
    failures: 0
    errors: 0
    skipped: 0
    test_time_seconds: 40.30
    maven_total_seconds: 44.083
    exit_code: 0
    log: "target/s2-step-8.7b2-focused.log"
    log_size_bytes: 4115
    log_sha256: "53250687AABC400C772D55366ABEBC49BFDE6A451DE9A9B6F1917BE431DBF3A2"
    coverage:
      - "fullChainMatchesLockedSchemasAndBuildsIsolatedAgents"
      - "cacheAndProvidersStayIsolatedUnderConcurrency"
      - "toolsetsExecuteOnlyInsideTheirBoundTargets"
      - "fortyMixedTasksAcrossFourThreadsStayOnTarget"
      - "bothTargetsRemainReadOnlyAndCannotCrossDatabases"
      - "evaluationPathDoesNotBorrowBusinessDataSource"
    actual_assertions:
      - "formula_1=13 表/94 列/19 外键，student_club=8 表/48 列/8 外键。"
      - "两个锁定 Schema hash、描述/样例预算和表集合均匹配，未串库。"
      - "formula_1 探针 circuits=72，student_club 探针 event=42。"
      - "40 个混合任务、4 线程并发、固定种子 20261129L，全部结果正确，maxActive=4。"
      - "客户端写拒绝 S1009；服务端写/跨目标/mysql.user 拒绝 1142。"
      - "业务主 DataSource 连接尝试为 0；ChatModel 为 Mockito mock，未调用模型。"
    expected_negative_path_warnings:
      - "日志中两条 EXPLAIN 警告来自测试故意发起的跨目标负向探针（student_club.event 打到 formula_1、formula_1.circuits 打到 student_club），随后被 1142 拒绝；不是正向查询失败。"
      - "这也说明 ExplainPrecheckService 在权限拒绝路径上仍为 fail-open；真正跨库拦截由执行阶段的只读账号权限完成，本步未修改该策略。"
    surefire_note: "全量回归最后运行并覆盖了 surefire 报告，因此该报告当前显示 6 skipped；真实 6/6 通过以 focused 原始日志为准。"
  cleanup:
    tunnel_stopped: true
    local_listeners_after: 0
    local_temp_files_after: "两个均 ABSENT"
    server_temp_files_after: "两个均 ABSENT"
    env_after: "process=0 user=0 machine=0"
    containers_after:
      formula_1: "running, StartedAt 未变, RestartCount=0, 127.0.0.1:13307->3306"
      student_club: "running, StartedAt 未变, RestartCount=0, 127.0.0.1:13308->3306"
    cleanup_log: "target/s2-step-8.7b2-cleanup.log"
    cleanup_log_size_bytes: 698
    cleanup_log_sha256: "7A0FF77C48E0BCFC846676446657DA4DA8B1F2EE1A8BD5FD9D394C42A567CD27"
  full_regression:
    command: "JDK 21: mvn test（无 BIRD_EVAL_*）"
    result: "Tests run: 259, Failures: 0, Errors: 0, Skipped: 23"
    tests_run: 259
    failures: 0
    errors: 0
    skipped: 23
    maven_total_seconds: 15.008
    exit_code: 0
    log: "target/s2-step-8.7b2-full.log"
    log_size_bytes: 61988
    log_sha256: "1C5DD51C80E55A664F6AC7ECF1AC1F8E70DE5DD2747A9E5F04A5600C290A5E3D"
    interpretation: "23 个 skipped 为环境门控，不计为通过；无 failures/errors。"
  evidence:
    preflight_log: "target/s2-step-8.7b2-preflight.log"
    preflight_log_size_bytes: 647
    preflight_log_sha256: "8921A1F3D4CBB58E7E2B24BAC4E236DB34F835C26966E7901AC509BBA4756968"
    focused_log: "target/s2-step-8.7b2-focused.log"
    focused_log_sha256: "53250687AABC400C772D55366ABEBC49BFDE6A451DE9A9B6F1917BE431DBF3A2"
    full_log: "target/s2-step-8.7b2-full.log"
    full_log_sha256: "1C5DD51C80E55A664F6AC7ECF1AC1F8E70DE5DD2747A9E5F04A5600C290A5E3D"
    cleanup_log: "target/s2-step-8.7b2-cleanup.log"
    cleanup_log_sha256: "7A0FF77C48E0BCFC846676446657DA4DA8B1F2EE1A8BD5FD9D394C42A567CD27"
  static_checks:
    yaml_parse: "PASS；S2_HANDOFF 可解析，engineering_status=IN_PROGRESS。"
    git_diff_check: "PASS；退出码 0，仅有既有 LF/CRLF 规范化提示。"
    sensitive_scan: "PASS；工作区未命中已知密码、私钥标记或明文 JDBC 密码；%TEMP% 下 bird 凭据文件命中 0；.dodo-eval 文件数 0。"
    env_and_ports: "PASS；BIRD_EVAL_* 进程/用户/机器级均为 0，13307/13308 无监听，SSH 进程数 0。"
    log_hash_match: "PASS；focused/full/preflight/cleanup 四个日志的实际 SHA-256 与本记录一致。"
  test_class:
    path: "src/test/java/com/pangruixin/llm/mentor/agentx/eval/targets/S2FinalIsolationJdbcSmokeTest.java"
    size_bytes: 33626
    sha256: "1F0BA6E68DE9CEEA388B662F989973C847C1E29F6544664FC414187A77C746E3"
  boundaries:
    production_code_modified: false
    business_datasource_modified: false
    docker_resources_modified: false
    llm_called: false
    bird_questions_run: false
    gold_sql_executed: false
    formal_score_generated: false
  formal_acceptance: false
  accepted_by_user: true
  confirmed_steps_updated: true
  acceptance: "ACCEPTED_2026-11-29；用户明确回复「验收通过 Step 8.7b2。并发压测和业务库绝缘非常完美。请在接下来的 Step 8.7c 中，务必把这个 EXPLAIN fail-open 但被数据库权限兜底的逻辑，作为已知设计或待优化项（留给 S3）明确写进最终交付文档里，保持绝对的透明。请展示 Step 8.7c（S2 最终交付与封箱报告）的具体方案，等待批准」。该验收覆盖真实 6/6、清理和无凭据全量回归，不覆盖 8.7c 或 S2 总验收。"
  next_action: "Step 8.7b2 已验收；Step 8.7c 已执行并完成 14 项离线校验，S2 已于 2026-11-29 正式验收结案。详见 step_8_7c_result。"

step_8_7c_result:
  status: "ACCEPTED_2026-11-29"
  executed_at: "2026-11-29"
  approval: "用户明确回复「批准执行 Step 8.7c。报告口径非常透明，把 EXPLAIN 兜底逻辑和 S1 遗留问题明确列出是对交付质量负责。请严格执行并重新跑完 14 项离线校验，完成后展示最终文件清单，停下等我做 S2 最终宣判。」"
  goal: "把 S2 的锁定输入、双目标 Schema、20 题工程子集、真实双库隔离和离线安装校验逐项映射到蓝图验收标准，生成最终报告与机器可读验收记录，等待用户最终验收。"
  scope: "仅离线收口：更新最终报告、验收 JSON、manifest、三份人类文档、verification/README、校验器预期 hash、s2-install-check 和交接记录；允许在 target 下写证据日志。未连接数据库、未建立 SSH 隧道、未操作 Docker、未调用 LLM、未运行 BIRD 20 题、未执行 gold SQL、未生成 EX 或正式分数。"
  preflight:
    handoff_yaml_parse: "PASS"
    manifest_json_parse: "PASS"
    eight_c_artifacts_absent_before: true
    bird_eval_env_count: 0
    local_bird_listener_count: 0
    inputs_and_five_machine_artifacts_unchanged: true
    preflight_log: "target/s2-step-8.7c-preflight.log"
    preflight_log_size_bytes: 5684
    preflight_log_sha256: "4323839DCF4C489410AA79A202B747EED23F4F92DCA513B2CD26D182A29E2309"
  outputs:
    report:
      path: "eval/reports/S2_STEP_8_7.md"
      size_bytes: 17173
      sha256: "9299B470CD21C91D34DC1C05B2EA40725BC328B33C86C59A52ECCBE2EFFFE73D"
    machine_record:
      path: "eval/datasets/bird/verification/s2-final-acceptance.json"
      size_bytes: 12643
      sha256: "CB7D2B3A8CB2635D942824A1D3360EB52AA1119A578A503F80B16F1B0A3DD162"
    manifest:
      path: "eval/datasets/bird/manifest.json"
      size_bytes: 25922
      sha256: "F43B8416399E03F6CD0E336DBF1D535AF8BED6E606CB81C5C336F292F62AE8F7"
    install_check:
      path: "eval/datasets/bird/verification/s2-install-check.json"
      size_bytes: 8218
      sha256: "562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF"
    verifier:
      path: "eval/scripts/verify-bird-s2.ps1"
      size_bytes: 39936
      sha256: "BC25B277B29880CFDE4114B69C6C637D7F9FCA0A1B5CB397F7055583623C2A58"
    human_documents:
      - path: "eval/datasets/bird/exports/README.md"
        size_bytes: 7503
        sha256: "98CB98AC58EEFCEEEB4BDA4F03C118ADD6447E32DA4E2DDF9145AEE64F2F3935"
      - path: "eval/datasets/bird/exports/precheck-report.md"
        size_bytes: 4274
        sha256: "3C7F6B5991F26E7AA60784FD044C4DB77614EFC5FB1E5CC58B89E5A8AF2EEEE8"
      - path: "eval/reports/S2_STEP_8_6B2B.md"
        size_bytes: 12257
        sha256: "40DF362A8A8CDB2A45D27A933D25478D45E0C89E1822FEDCE18BD5C53A40D2D8"
  offline_verification:
    command: "$pwsh -NoProfile -ExecutionPolicy Bypass -File 'eval/scripts/verify-bird-s2.ps1'"
    run1:
      exit_code: 0
      output: "S2 install check: PASS (14/14 checks passed)"
      log: "target/s2-step-8.7c-close-verify-run1.log"
      log_size_bytes: 142
      log_sha256: "0053A409D32DCE68CD87670BAD9C23C581959EF04906C72386A190C896FA9D35"
    run2:
      exit_code: 0
      output: "S2 install check: PASS (14/14 checks passed)"
      log: "target/s2-step-8.7c-close-verify-run2.log"
      log_size_bytes: 142
      log_sha256: "0053A409D32DCE68CD87670BAD9C23C581959EF04906C72386A190C896FA9D35"
    output_size_bytes: 8218
    output_sha256: "562E180051D3722D384331FB6E8965F127815A4AF9A70E359111E10073D3BAEF"
    byte_identical: true
    checks_total: 14
    checks_passed: 14
    checks_failed: 0
    checks_skipped: 0
    tamper_test: "PASS；临时副本单字节篡改被拒绝，child_exit=1，失败检查=machine_artifacts.integrity。"
    human_documents_integrity: "PASS"
    sensitive_scan: "PASS；三份人类文档和五份机器产物命中 0。"
  final_acceptance_assertions:
    status: "PASS"
    checks_passed: 32
    checks_failed: 0
    covered:
      - "status=ACCEPTED_2026-11-29"
      - "engineering_status=DONE"
      - "formal_acceptance=true"
      - "accepted_by_user=true"
      - "Step 8.7c 和 Step 8.7 已加入 confirmed_steps"
      - "pending_confirmation=null"
      - "五项蓝图标准齐全且 S2-C3 为 PARTIAL"
      - "管理链路子项为 NOT_REVALIDATED_IN_S2"
      - "EXPLAIN_FAIL_OPEN_DB_BACKSTOP 风险项存在"
      - "全部证据路径存在且 hash 匹配"
      - "install_check 为 14/14"
      - "禁止模式未出现"
    log: "target/s2-step-8.7-final-acceptance.log"
    log_size_bytes: 1492
    log_sha256: "EE5B211EEB65270B8024253635A530F226D70DBF38E52EFB9B8F1B8FDC33E39B"
  acceptance_matrix:
    - "S2-C1-MAPPING: PASS"
    - "S2-C2-DUAL-SCHEMA: PASS"
    - "S2-C3-ISOLATION: PARTIAL；公开目标隔离 PASS，认证/会话/trace 写入管理库 NOT_REVALIDATED_IN_S2"
    - "S2-C4-NO-LEAKAGE: PASS"
    - "S2-C5-WRITE-REJECTION-BUSINESS-PERMISSIONS: PASS，范围限于公开目标和静态配置"
  known_design:
    explain_precheck_policy: "FAIL_OPEN_ON_NON_TIMEOUT_SQL_EXCEPTION; CROSS_TARGET_DENIAL_BACKSTOPPED_BY_EXECUTION_STAGE_READ_ONLY_GRANTS"
    explain_precheck_detail: "ExplainPrecheckService 仅把 SQLState=HY000 且错误码 3024 的超时判为 block；其他 SQLException/Exception 记录 WARN 后 allow。8.7b2 的跨目标探针在 EXPLAIN 阶段被权限拒绝后 fail-open，随后执行阶段被 1142 拒绝；真正边界是数据库只读授权，不是 EXPLAIN。"
    s3_action: "权限/授权类错误改为 fail-closed；仅对明确分类的元数据不可用保留 fail-open；补 1142、语法错误、超时、连接失败测试和 reason code。"
    locations:
      - "eval/reports/S2_STEP_8_7.md 第 7 节"
      - "eval/datasets/bird/manifest.json 的 s2_acceptance.known_risks / verification.explain_precheck_policy"
      - "eval/datasets/bird/exports/README.md"
      - "eval/datasets/bird/exports/precheck-report.md"
      - "eval/reports/S2_STEP_8_6B2B.md"
      - "eval/datasets/bird/verification/README.md"
  not_run:
    - "BIRD 20 题"
    - "LLM 推理"
    - "gold SQL"
    - "官方 comparator / EX"
    - "正式分数"
    - "业务回归"
    - "认证/会话/trace 写入管理库复验"
  boundaries:
    ssh_tunnel_created: false
    mysql_connected: false
    docker_operations: false
    llm_called: false
    bird_questions_run: false
    gold_sql_executed: false
    formal_score_generated: false
    five_machine_artifacts_modified: false
    benchmark_bird_yaml_modified: false
    production_code_modified: false
    main_datasource_modified: false
    files_deleted: false
    git_commit_created: false
  formal_acceptance: true
  accepted_by_user: true
  confirmed_steps_updated: true
  acceptance: "ACCEPTED_2026-11-29；用户明确回复「验收通过 S2。S2 正式结案。」；Step 8.7c 与 Step 8.7 已加入 confirmed_steps，0.5 状态表已更新为 DONE。该验收保留 S2-C3 PARTIAL、EXPLAIN fail-open、BIRD 20 题/LLM/gold SQL/官方 EX 未运行等边界。"
  next_action: "S2 已结案；下一步进入 S3。"
