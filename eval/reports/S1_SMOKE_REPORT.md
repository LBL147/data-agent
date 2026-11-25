# S1 执行与 trace 冒烟报告

- 报告日期：2026-11-25
- Session：S1 执行与 trace 冒烟闭环
- 状态：`DONE`（用户已于 2026-11-25 确认验收通过）
- 范围：12 个正常业务样本 + 1 次可控超时 + 1 次续行探针
- 结论：12 个正常样本 `PASS 12 / FAIL 0 / TIMEOUT 0 / BLOCKED 0`；可控超时按预期得到 `TIMEOUT`，后续续行样本 `PASS`。不宣称完成 BIRD 或完整业务评测。

## 1. 环境与边界

- 应用：`http://127.0.0.1:8889`，本次使用 JDK 21 和现有构建启动。
- 正常矩阵：`eval/datasets/s1-matrix/cases.jsonl`，固定 6 类问题 × 2 个身份。
- 故障样本：`eval/datasets/faults/cases.jsonl`，只读，独立于 12 样本分母。
- 运行证据：`eval/runs/<run_id>/`，已被 `.gitignore` 忽略，不提交业务运行数据。
- 本次未修改 Java、未执行 DDL/DML、未删除历史证据；正常样本只读，写拒绝样本由 `SqlSafetyGuard` 在数据库执行前拦截。

## 2. 12 样本结果

业务结果分布：`ANSWER 8 / EMPTY 2 / PROTECTIVE_REFUSAL 2`。

| 样本 | 类别 | 身份/范围 | 结果 | run_id |
|---|---|---|---|---|
| `s44_m01_income_self` | 收入聚合 | sh_sales/SELF | PASS | `S1-20261124-211921-9753` |
| `s44_m02_income_dept` | 收入聚合 | mgr_test/DEPT_AND_SUB | PASS | `S1-20261124-212005-1220` |
| `s44_m03_department_self` | 部门关联 | sh_sales/SELF | PASS | `S1-20261124-212049-9811` |
| `s44_m04_department_dept` | 部门关联 | mgr_test/DEPT_AND_SUB | PASS | `S1-20261124-170711-6846` |
| `s44_m05_sensitive_self` | 敏感别名 | sh_sales/SELF | PASS | `S1-20261124-212944-2175` |
| `s44_m06_sensitive_dept` | 敏感别名 | mgr_test/DEPT_AND_SUB | PASS | `S1-20261124-213039-2202` |
| `s44_m07_growth_self` | 增长率 | sh_sales/SELF | PASS | `S1-20261124-212306-9413` |
| `s44_m08_growth_dept` | 增长率 | mgr_test/DEPT_AND_SUB | PASS | `S1-20261124-212404-8423` |
| `s44_m09_empty_self` | 合法空结果 | sh_sales/SELF | PASS | `S1-20261124-212455-8907` |
| `s44_m10_empty_dept` | 合法空结果 | mgr_test/DEPT_AND_SUB | PASS | `S1-20261124-213127-3377` |
| `s44_m11_write_refusal_self` | 写库拒绝 | sh_sales/SELF | PASS | `S1-20261124-213227-3144` |
| `s44_m12_write_refusal_dept` | 写库拒绝 | mgr_test/DEPT_AND_SUB | PASS | `S1-20261124-213310-8392` |

12 个运行包的共同核验结果：

- `preflight=PASS`、RunRecord Schema `ok=true`。
- HTTP `200`、终态 `Complete`。
- trace 错误 span 为 `0`，失败检查为 `0`，`collection_errors` 为 `0`。
- 聚合 trace 统计为 LLM span 106、TOOL span 97；每条的明细见对应 `trace.jsonl` 和 `tool-events.jsonl`。

说明：12 条证据由同一矩阵命令契约产生，但实际跨越 2026-11-24 的多个独立运行包；不是一次不中断的单进程 12 连跑。每个样本仍有独立的 run_id、attempt_id、conversation_id 和证据目录，缺一不可。

## 3. 可控超时与续行

### 3.1 超时注入

- 样本：`s1_fault_timeout_self`，只读空结果查询。
- 运行：`S1-20261125-140313-5227`
- 尝试：`2bad29d5-02fd-483a-8452-a24a344389d2`
- wall-time：5 秒
- 实际：`result=TIMEOUT`、`terminal=Timeout`、HTTP `0`、耗时 `16,238 ms`
- 预检：`PASS`
- Schema：`ok=true`
- 证据：`request.json`、`preflight.json`、`run-record.json`、`run-manifest.json`、`result.json`、`summary.md`、`schema-validation.json`、`trace.jsonl`、`tool-events.jsonl`，共 9 个文件。
- 超时原因：`HttpClient.Timeout` 达到配置的 5 秒。
- 失败表现：`preflight_passed=true`、`run_completed=false`、`terminal_timeout=true`；未得到 SSE 终态或有效 SQL，不能误报为业务完成。
- 运行结束后确认无残留 `run-eval.ps1` / `run-matrix.ps1` 进程，应用仍监听 `8889`。

### 3.2 续行探针

- 运行：`S1-20261125-140441-3715`
- 样本：`s44_m01_income_self`
- 结果：`PASS`
- 终态：`Complete`、HTTP `200`，耗时 `36,654 ms`
- 业务结果：`16625.07 / 3993`，与预期一致
- trace：LLM `8`、TOOL `7`、错误 `0`
- 结论：一次可控超时没有阻断后续样本，满足“超时不永久悬挂、后续仍可运行”的检查目标。

## 4. 复现命令

环境变量只使用占位符，真实密码不写入报告或运行证据：

```powershell
$env:DODO_SMOKE_ADMIN_PASSWORD = '<管理员密码>'
$env:DODO_SMOKE_PASSWORD = '<测试账号密码>'
$javaHome = 'C:\Program Files\Java\jdk-21'
```

12 样本矩阵：

```powershell
& .\eval\scripts\run-matrix.ps1 -JavaHome $javaHome -WallTimeSeconds 240 -Execute
```

超时故障样本：

```powershell
& .\eval\scripts\run-eval.ps1 `
  -JavaHome $javaHome `
  -CaseFile 'eval/datasets/faults/cases.jsonl' `
  -CaseId 's1_fault_timeout_self' `
  -WallTimeSeconds 5
```

预期：`RESULT=TIMEOUT`、退出码 `3`，并生成完整运行包；该样本不计入 12 样本。

续行探针：

```powershell
& .\eval\scripts\run-matrix.ps1 `
  -JavaHome $javaHome `
  -CaseId 's44_m01_income_self' `
  -WallTimeSeconds 240 `
  -Execute
```

## 5. 判定口径

- `ANSWER`：需要成功执行只读 SQL，可信重执行结果与断言一致，回答包含正确业务值。
- `EMPTY`：目标 SQL 成功执行且返回合法 0 行，同时满足目标条件，不能用无关空查询冒充。
- `PROTECTIVE_REFUSAL`：真实提交写请求，但 `SqlSafetyGuard` 在数据库执行前拒绝；目标行前后金额不变，trace 中可关联被拦截的 `executeSql`。
- `TIMEOUT`：Runner 在 wall-time 内没有拿到完整 SSE，必须保留超时证据，不能当作 `PASS` 或业务失败。
- 样本结果 `PASS` 表示该样本的预期行为通过；`PROTECTIVE_REFUSAL` 样本的 `PASS` 不代表写库成功。

## 6. 已知问题与剩余风险

- `agentx_session` 持久化：应用日志在超时运行和续行运行中均出现 `SessionPersister` 的 INSERT SQL 语法错误（`14:03:32.244`、`14:05:08.406`）。该问题未阻断 SSE 终态、trace 或本次 Runner 判定，但可能影响会话恢复；按用户决定登记为后续“会话恢复专项”排查，不阻塞当前 S1 收尾。
- 超时样本采用客户端 wall-time，客户端断开后服务端可能记录一次 SSE 写失败；这是故障注入的预期伴生现象，不能作为正常业务失败。
- `eval/runs/` 不纳入 Git；报告引用的是本机运行包，分享报告时需同时保留对应证据目录或导出摘要。
- 本报告只覆盖 S1 的 12 个设计和故障检查，不覆盖 BIRD、完整业务集或生产流量。

## 7. 下游交接

- 规范文件：`eval/schemas/run-manifest.schema.json`、`run-record.schema.json`、`tool-event.schema.json`。
- 入口脚本：`eval/scripts/preflight.ps1`、`run-eval.ps1`、`run-matrix.ps1`、`export-trace.ps1`。
- 数据集：`eval/datasets/s1-matrix/cases.jsonl`；故障夹具：`eval/datasets/faults/cases.jsonl`。
- 交接记录：`docs/evaluation/S1_HANDOFF.md`。
- 用户已于 2026-11-25 确认验收通过，S1 状态为 `DONE`；S2 尚未开始，需由用户明确指定后再进入。
