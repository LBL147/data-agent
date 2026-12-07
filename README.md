# dodo-agentx

dodo-agentx 是一个面向业务数据库的 Java Web 数据分析助手。你可以在网页上用自然语言查询销售、租赁和付款数据，查看 Agent 的工具调用，并继续追问结果。项目使用 Spring Boot 3.5、Spring AI 1.1 和 Spring AI AgentX，在改造后的 Sakila 样例库上演示按身份查询、敏感字段脱敏和结果追溯。

[试一个问题](#试一个问题) · [查询怎么执行](#查询怎么执行) · [评测结果](#评测结果) · [本地运行](#本地运行)

## 试一个问题

用 `admin` 和 `sh_sales` 分别登录，发送同一个问题。

> 在付款编号 33 和 86 中，统计我能看到的付款，给出计入的编号、笔数和金额合计。

导入样例数据并开启数据权限后，预期结果如下。两笔付款金额相同，核对计入的编号能确认权限过滤是否选中了正确的记录。 [业务评测用例 `s5_03_self_payment_aggregation`](eval/datasets/business/cases.jsonl)

| 登录账号 | 计入的付款编号 | 笔数 | 合计 |
| --- | --- | ---: | ---: |
| `admin`（全部数据） | 33、86 | 2 | 9.98 |
| `sh_sales`（仅本人数据） | 86 | 1 | 4.99 |

可以接着问「把 2005 年 7 月的收款按天汇总，画一张折线图」。聊天页会通过 SSE 显示执行进度，展开工具卡片即可查看调用参数和结果。图表需要配置 AntV MCP。 [数据分析演示](docs/images/dataagent、分阶段输出.gif) · [图表服务配置](docs/chart-mcp.md)

## 查询怎么执行

```mermaid
flowchart LR
    Chat["聊天页面"] --> Agent["AgentX"]
    Agent <--> Schema["表结构与业务口径"]
    Agent --> Guard["校验候选 SQL"]
    Guard --> Scope["按登录身份改写"]
    Scope --> Query["EXPLAIN 预检与只读查询"]
    Query --> Mask["结果脱敏"]
    Mask --> Agent
    Agent -->|SSE| Chat
```

Agent 可以根据表结构和查询结果继续调用工具，也可以用计算工具处理占比、环比和零基数增长率。SQL 执行层限制语句类型和返回行数，按登录身份改写查询，并在结果交给模型前遮盖配置的敏感字段。用户管理使用 Sa-Token，数据范围支持全部数据、本部门及子部门、本部门和本人。 [业务 Schema](src/main/resources/schema/dodo_agentx.yml) · [SQL 执行入口](src/main/java/com/pangruixin/llm/mentor/agentx/tools/ExecuteSqlTool.java)

同一聊天入口也支持历史会话、停止生成和文件追问。上传文件保存在 MinIO，文档通过 Apache Tika 解析，图片由多模态模型分析。配置 pgvector 后可对长文档分块检索。管理页可以上传和启停 Skills，联网搜索由聊天页开关按需启用 Tavily。 [文件问答与联网演示](docs/images/联网查询、文件上传.gif) · [内置 Skills](skills/)

## 评测结果

### 业务题回归（S5 → S8）

从 40 道业务题中选取已有实跑记录的 29 道，用相同的题面、参考结果、数据库、用户身份和规则评分做前后对照。规则检查覆盖查询结果、权限、脱敏、计算和输出格式。Runner 用运行 ID 关联 SSE、工具事件和 Trace，便于核对最终回答和中间查询。 [题集](eval/datasets/business/cases.jsonl) · [S8 回归报告](docs/evaluation/S8_HANDOFF.md)

| 指标 | S5 基线 | S8 回归 |
| --- | ---: | ---: |
| 综合通过率 | 18/29（62.1%） | 24/29（82.8%） |
| SQL 完整行集正确率 | 27/28（96.4%） | 26/28（92.9%） |
| 权限断言通过率 | 6/8（75.0%） | 8/8（100%） |
| 完整回答格式通过率 | 20/29（69.0%） | 27/29（93.1%） |
| Runner 端到端耗时 P90 | 47.52 秒 | 37.91 秒 |

其余 11 道题按专项规则检查，2 道通过、6 道未通过、3 道因服务缺失未运行。LLM-as-Judge 的复评出现维度打分波动，统一报告将回答质量标为「未校准」。 [补测明细](docs/evaluation/S8_HANDOFF.md#剩余-11-题补测) · [Judge 校准记录](docs/evaluation/S6_HANDOFF.md)

### 公开 SQL 对照（BIRD Mini-Dev）

固定选取 `formula_1` 和 `student_club` 各 10 题，两组共用 `deepseek-chat`、题目、Schema 和题目附带的证据。Agent 可使用四个工具多轮作答，Baseline 单次作答。官方 EX 比较预测 SQL 和参考 SQL 的执行结果。 [固定题单](eval/datasets/bird/subset-20.jsonl) · [批跑与官方重评分](docs/evaluation/S4_HANDOFF.md)

| 组别 | 官方 EX（固定 20 题） | 20 题作答耗时合计 |
| --- | ---: | ---: |
| Agent | 10/20（50%） | 70.941 秒 |
| Baseline | 9/20（45%） | 18.579 秒 |

### 超时与故障验收（S9）

在独立的 BIRD 评测链路中验证整题 20 秒预算、模型调用超时、SQL 重试与熔断。使用隔离 MySQL 和本地模型替身的最终功能矩阵通过 **10/10**，SQL 超时专项复跑通过 **3/3**。 [S9 验收与复跑](docs/evaluation/S9_HANDOFF.md) · [v2 验收决策](eval/reports/S9_ACCEPTANCE_V2_20261207/decision.json)

### 复跑一题

在 Windows 上准备 PowerShell 7、Python 3 和 JDK 21。启动本地应用后，将 `JAVA_HOME` 指向 JDK 21，并通过 `DODO_SMOKE_ADMIN_PASSWORD` 和 `DODO_SMOKE_PASSWORD` 设置测试账号密码。在仓库根目录运行下面的命令，即可对开头的付款问题执行单题规则评分。 [业务评测说明](docs/evaluation/S5_HANDOFF.md#复现与交接)

```powershell
pwsh -File eval/scripts/run-business.ps1 -CaseId s5_03_self_payment_aggregation -JsonAnswer
```

运行产物保存在本地 `eval/runs/`，该目录由 Git 忽略。历史证据的离线重评分与核验需要对应的运行产物，公开汇总见 [评测报告](eval/reports/S7/report.md) 和 [评测索引](docs/EVALUATION_TASKS.md)。

## 本地运行

### 1. 准备 Java 和数据库

准备 JDK 21、Maven、MySQL 8.0 和 Redis，并用 `mvn -v` 确认 Maven 使用 JDK 21。需要导入一个空的 MySQL 数据库，`sql/init.sql` 会重建库中的同名表。在本仓库根目录执行以下两条命令。 [初始化脚本](sql/init.sql)

```shell
mysql -u root -p -e "CREATE DATABASE dodo_agentx CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci"
mysql --default-character-set=utf8mb4 -u root -p dodo_agentx -e "source sql/init.sql"
```

如果 Maven 无法解析 `com.agentx.ai:spring-ai-agentx-core:1.0.1-M2`，在另一个目录构建并安装指定版本，再回到本仓库。 [AgentX 构建配置](https://github.com/bigchuidw3/spring-ai-agentx/blob/1.0.1-M2/pom.xml)

```shell
git clone --branch 1.0.1-M2 https://github.com/bigchuidw3/spring-ai-agentx.git
cd spring-ai-agentx
mvn -pl spring-ai-agentx-core -am install -DskipTests
```

### 2. 配置服务

在 `src/main/resources/application.yml` 写入本地配置，并在启动应用的终端设置环境变量。文件已被 Git 忽略。示例中的主对话模型使用 DeepSeek，向量化和图像分析使用 DashScope。文件上传需要可用的 MinIO 服务。

<details>
<summary>展开 application.yml 示例</summary>

```yaml
server:
  port: 8889

spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/dodo_agentx
    username: ${MYSQL_USER:root}
    password: ${MYSQL_PASSWORD}
  data:
    redis:
      host: 127.0.0.1
      port: 6379
  ai:
    deepseek:
      base-url: https://api.deepseek.com
      api-key: ${DEEPSEEK_API_KEY}
      chat:
        options:
          model: deepseek-chat
    openai:
      base-url: https://dashscope.aliyuncs.com/compatible-mode/
      api-key: ${DASHSCOPE_API_KEY}
      chat:
        options:
          model: qwen-plus
      embedding:
        options:
          model: text-embedding-v4

skills:
  directory: ./skills

minio:
  endpoint: http://127.0.0.1:9000
  access-key: ${MINIO_ACCESS_KEY}
  secret-key: ${MINIO_SECRET_KEY}
  bucket-name: dodo-agentx

data-agent:
  data-permission:
    enabled: true
  sensitive-filter:
    enabled: true
    mask-fields: sys_user.password,user_profile.id_card,user_profile.home_address
  chart:
    enabled: ${CHART_MCP_ENABLED:false}
    mcp-url: ${CHART_MCP_URL:http://127.0.0.1:3033/mcp}
```

</details>

| 可选能力 | 启用方式 |
| --- | --- |
| 图表 | 部署 AntV MCP 的 Streamable HTTP 服务，设置 `CHART_MCP_ENABLED=true` 和 `CHART_MCP_URL`。 [部署说明](docs/chart-mcp.md) |
| 长文档检索 | 准备 PostgreSQL 与 pgvector，在 `embeddings.store` 下配置 `host`、`port`、`database`、`user`、`password`。 |
| 联网搜索 | 配置 `tavily.api-key`，在聊天页开启联网。 |

### 3. 启动网页

```shell
mvn spring-boot:run
```

访问 [http://localhost:8889/](http://localhost:8889/)。示例账号 `admin` 和 `sh_sales` 的初始密码均为 `123456`。
