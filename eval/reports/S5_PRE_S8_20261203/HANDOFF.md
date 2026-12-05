# S5 补充测试交接

本次新增实际运行 21 题，其中 ready 用例 20 题，原生拒绝 1 题。新增可评分 21 题，规则通过 14，失败 7。

合并运行覆盖 **29/40（72.5%）**，可评分覆盖 **29/29（100.0%）**，规则通过 **18/29（62.1%）**。

下一轮可以针对已覆盖能力选择失败题和相关通过题，逐项验证修改。文件、RAG、图片和外部工具等未运行范围见逐题记录。

## 复现

从仓库根目录启动原 S5 的 JDK 21 和 Agent JAR，沿用同一业务数据库、测试账号及应用配置。将测试账号凭据放入 `DODO_SMOKE_ADMIN_PASSWORD` 和 `DODO_SMOKE_PASSWORD` 后，选择一个新的批次目录。

```powershell
pwsh -File eval/scripts/run-business-supplement.ps1 -OutputRoot eval/runs/S5-pre-s8-repeat -JavaHome 'C:/Program Files/Java/jdk-21' -RunNativeRefusal
python eval/scripts/report-business-supplement.py --batch eval/runs/S5-pre-s8-repeat --output eval/reports/S5_PRE_S8_REPEAT
```

基于保存的记录重算时，使用 `--batch eval/runs/S5-pre-s8-20261203` 并选新的报告目录。`eval/runs/` 包含运行日志、trace 和独立只读核对。

S8 查阅 [报告及建议](report.md)、[40 题覆盖](coverage.jsonl) 和 [失败证据索引](failures.jsonl)。原 S7 继续作为历史报告。
