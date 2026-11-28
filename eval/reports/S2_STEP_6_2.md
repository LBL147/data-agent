# S2 Step 6.2：业务 MSchema 样例采集默认关闭与安全收口

- 日期：2026-11-28（Asia/Shanghai）
- 状态：`ACCEPTED_2026-11-28`
- 执行依据：用户明确回复「批准执行 Step 6.2」
- 边界：不连接数据库、不建 SSH 隧道、不读取密码、不操作 Docker、不调用 LLM、不读取 gold/参考 SQL、不接入 Runner/Prompt

## 目标

处理 Step 6.1 确认的活跃风险：`MschemaCacheService` 原本是无条件 `@Service`，其 `@PostConstruct` 会执行 `refresh()`；而 `provider=yml` 只控制 `MschemaProvider`，不能阻止缓存服务启动。与此同时，`MschemaIntrospector` 的样例采集 SQL 不带行级数据范围条件。

本步只做两件事：

1. 让 `MschemaCacheService` 仅在 `data-agent.schema.provider=mschema` 时装配。
2. 让业务缓存默认不采集样例值，并保留显式兼容开关，同时明确该开关不安全。

本步不实现行级授权，不改变 BIRD Provider/Runner/Prompt，也不把“默认关闭样例”写成“业务数据权限已解决”。

## 实际改动

### 1. 缓存服务条件装配

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaCacheService.java`

新增：

```java
@ConditionalOnProperty(
        name = "data-agent.schema.provider",
        havingValue = "mschema",
        matchIfMissing = true)
```

预期行为：当前配置 `data-agent.schema.provider=yml` 时，该服务不应创建，因此不应执行启动 `refresh()`。

`matchIfMissing = true` 是兼容既有部署的保守选择：配置缺失时仍按原行为装配。它不是安全默认值；部署必须显式提供 `provider=yml` 或 `provider=mschema`。

### 2. 样例采集默认关闭

同一文件构造器新增：

```java
@Value("${data-agent.schema.mschema.collect-examples:false}")
boolean collectExamples
```

`refresh()` 改为显式传递：

```java
Mschema schema = introspector.readSchema(
        null, null, excludeTables, collectExamples);
```

当 `collectExamples=true` 时输出警告：

```text
MSchema 样例采集已显式开启；当前不包含行级授权，不能用于受数据范围保护的业务表
```

### 3. 自省器显式策略重载

文件：`src/main/java/com/pangruixin/llm/mentor/agentx/service/MschemaIntrospector.java`

新增公开重载：

```java
public Mschema readSchema(String catalog, String schema,
                          List<String> excludeTables,
                          boolean collectExamples)
```

原有 `readSchema(String, String, List)` 保持样例采集 `true`，用于兼容；当前生产代码中的业务缓存和评测元数据路径都使用显式参数，不再走该默认重载。

### 4. 本地配置

文件：`src/main/resources/application.yml`

本地当前值：

```yaml
data-agent:
  schema:
    provider: yml
    mschema:
      collect-examples: false
```

该文件被 `.gitignore` 第 3 行忽略，不属于 Git 跟踪文件，也不会出现在本步的提交差异中。因此：

- 代码层默认值 `collectExamples=false` 仍生效。
- 条件装配的 `matchIfMissing=true` 意味着缺少外部配置时缓存服务仍会装配，部署时必须显式管理 `provider`。
- 不能把本地 `application.yml` 当成已提交的生产配置证据。

## 实际测试

执行环境：

```text
BIRD_EVAL_ENV_ABSENT
LOCAL_13307_LISTENING=False
JDK 21.0.7
Maven 3.8.8
```

### 聚焦测试

命令：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn '-Dtest=MschemaCacheSamplePolicyTest,MschemaIntrospectorDataSourceTest' test
```

结果：

```text
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

覆盖内容：

- `MschemaCacheService` 的 `@ConditionalOnProperty` 名称为 `data-agent.schema.provider`、值为 `mschema`、缺失时匹配。
- 默认 `collectExamples=false` 被传入自省器。
- 固定 Redis key `data-agent:mschema:schema` 仍以 7 天 TTL 写入。
- 显式 `true` 的兼容路径仍可调用。
- `MschemaIntrospector` 的 metadata-only 路径不执行样例查询，字段 examples 为空。

### 全量测试

命令：

```powershell
mvn test
```

结果：

```text
Tests run: 174, Failures: 0, Errors: 0, Skipped: 11
BUILD SUCCESS
```

11 个跳过项：

- `Formula1SchemaParityJdbcSmokeTest`：1
- `Formula1TargetSamplesJdbcSmokeTest`：1
- `Formula1PipelineSmokeTest`：3
- `EvaluationTargetJdbcSmokeTest`：2
- `TraceMigrationIntegrationTest`：2
- `TraceWriteHealthProbeIntegrationTest`：2

跳过项未计为通过。

全量日志中的 MCP 图表连接警告是既有测试噪声，不是本步失败。

## 测试覆盖限制

本步测试不能证明以下事项：

1. `MschemaCacheSamplePolicyTest` 对 `@ConditionalOnProperty` 的断言是注解元数据测试，没有启动完整 Spring 容器。
2. 因此尚未用容器级证据证明 `provider=yml` 时 `MschemaCacheService` Bean 实际不存在；只能证明注解条件和调用参数符合预期。
3. 没有连接真实数据库，也没有验证真实样例 SQL 在数据库审计日志中的执行次数。
4. 显式 `collect-examples=true` 仍会把不带行级授权的样例写入全用户共享的固定 Redis key；该兼容路径不能用于生产安全结论。
5. 本步没有接入 BIRD Provider/Runner/Prompt，也没有完成任何正式题目评测。

## 审计结论

- Step 6.1 的更正成立：原实现下 `provider=yml` 不会阻止缓存服务启动。
- 本步已把业务缓存的默认样例采集关闭，并通过构造器参数测试证明 `refresh()` 会传 `false`。
- 本步只关闭默认路径，不等于已经解决业务 MSchema 的行级授权、缓存隔离或所有样例泄露风险。
- `matchIfMissing=true` 与 Git 忽略的 `application.yml` 共同意味着部署配置仍需人工保证；不能只看代码就声称所有环境都不会装配缓存服务。
- 静态依赖核对：主代码中只有 `MschemaProvider` 注入 `MschemaCacheService`，两者使用同一 `provider=mschema` 条件；`@EnableScheduling` 也存在于 `DodoAgentxApplication`，排除缓存服务预期不会单独关闭全局调度。该核对是静态的，不替代完整 Spring 上下文测试。

## 证据

| 证据 | 位置 | 大小 | SHA-256 |
|---|---|---:|---|
| 聚焦测试日志 | `target/step-6.2-focused.log` | 6,338 bytes | `B5C5803A8FB6279402333806B40E1B889DFFF43E4B19F0AE3C74A6FF6051C913` |
| 全量测试日志 | `target/step-6.2-full.log` | 58,783 bytes | `387D1262EEF9232BAE8CBE0897CEFFC4D81BD16051F8649F090CA0AB0082D043` |
| 缓存采样策略测试 | `src/test/java/com/pangruixin/llm/mentor/agentx/service/MschemaCacheSamplePolicyTest.java` | 3,393 bytes | `CCC9F3BC3D6AA2DCF4C1A0D8FF48638FD67140520A439F82BEAD0B7B50B27D82` |

`target/` 已被 Git 忽略，日志作为本机执行证据保留，不进入提交。

`git diff --check`：通过（exit 0）；仅有 Git 对 LF→CRLF 的换行提示，没有行尾空白错误。

## 未完成与风险

- 行级授权尚未实现。
- 共享固定 Redis key 尚未按用户/部门/数据范围分区。
- 显式 `collect-examples=true` 仍不安全。
- 完整 Spring 上下文条件装配测试尚未补做。
- BIRD Provider/Runner/Prompt 尚未接入。
- 第二个 `db_id`、正式 20 题和 Step 7 尚未开始。

## 验收状态

`ACCEPTED_2026-11-28`

用户于 2026-11-28 明确回复「验收通过 Step 6.2」。

本次验收仅覆盖：

- `MschemaCacheService` 的 provider 条件装配和默认关闭样例采集策略。
- `MschemaIntrospector` 的显式 `collectExamples` 重载。
- 无数据库聚焦测试 6/6、全量测试 174 run / 0 failures / 0 errors / 11 skipped。
- 相关报告、交接记录和风险说明。

本次验收不表示行级授权、共享缓存隔离、完整 Spring 上下文条件装配验证、BIRD Provider/Runner/Prompt 接入、第二个 `db_id` 或正式 20 题已经完成。
