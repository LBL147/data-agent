# S7 统一评分报告

输入为已保存的 S4 逐题结果、S5 业务评分和 S6 校准记录。使用 `python eval/scripts/score-run.py` 可离线生成本报告和 [summary.json](summary.json)。

## 公开 SQL 结果

$public_sql

公开 SQL 数字只描述固定 20 题学习子集。业务权限和回答质量使用各自的证据。

## 实际执行

$actual_execution

原始产物没有可核对的账单金额，货币成本标为缺测。工具返回事件和 trace span 使用各自的采集口径。

## 业务约束

$business_constraints

## 回答质量

$answer_quality
