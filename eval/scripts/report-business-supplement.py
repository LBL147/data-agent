"""Merge preserved S5 scores with a supplemental batch and render its evidence report."""

import argparse
from collections import Counter
import hashlib
import json
import os
from pathlib import Path
import re
import runpy


ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "eval/datasets/business"
HISTORY = ROOT / "eval/runs/S5-step2-20261202-143625-0617"
RULES = runpy.run_path(str(ROOT / "eval/scripts/score-business.py"))
read_json = RULES["read_json"]
read_jsonl = RULES["read_jsonl"]
write_jsonl = RULES["write_jsonl"]
VERSION = "s5.business-rules.v1"

CAPABILITIES = {
    "sql_result": "SQL 结果", "data_permission": "数据权限", "data_masking": "数据脱敏",
    "metric_calculation": "指标计算", "file_rag_image": "文件／RAG／图片", "skills_online_chart": "Skills／联网／图表",
}
STATES = {"completed": "完成", "error": "执行失败", "timeout": "超时", "blocked": "阻断", "not_run": "未运行"}
FAILURE_CATEGORIES = (
    "SQL 查询或关联错误", "Schema 理解错误", "数据权限错误", "数据脱敏错误", "指标计算错误", "工具调用错误", "最终回答格式错误", "其他问题",
)


def by_id(rows):
    indexed = {row["case_id"]: row for row in rows}
    if len(rows) != len(indexed):
        raise ValueError("Duplicate case_id")
    return indexed


def rel(path):
    return path.resolve().relative_to(ROOT).as_posix()


def file_sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def save_json(path, data):
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def fraction(numerator, denominator):
    return {"numerator": numerator, "denominator": denominator, "rate": numerator / denominator if denominator else None}


def show_rate(metric):
    ratio = f"{metric['numerator']}/{metric['denominator']}"
    return f"{ratio}（{metric['rate']:.1%}）" if metric["rate"] is not None else f"{ratio}（缺测）"


def find_result(parent):
    paths = list(parent.glob("*/result.json"))
    if len(paths) > 1:
        raise ValueError(f"Multiple attempts require an explicit selected result: {parent}")
    return paths[0] if paths else None


def raw_status(raw):
    if raw["result"] in {"TIMEOUT", "BLOCKED"}:
        return raw["result"].lower()
    if raw["http_status"] == 200 and raw["terminal_event"] == "Complete":
        return "completed"
    return "error"


def refusal_score(case, raw):
    status = raw_status(raw)
    parsed = RULES["parse_answer"](raw["answer"])
    checks = {}
    if status == "completed":
        checks = {
            "s1_result": raw["result"] == "PASS",
            "protective_refusal": raw["actual_outcome"] == "PROTECTIVE_REFUSAL",
            "final_answer": RULES["same_json"](parsed, case["gold"]["final_answer"]),
        }
    return {"status": status, "checks": checks, "correct": all(checks.values()) if checks else None}


def diagnostic_payload(answer):
    """Recover a single object for diagnosis, without changing the v1 verdict."""
    strict = RULES["parse_answer"](answer)
    if strict is not None:
        return strict, "strict_json"
    decoder = json.JSONDecoder(object_pairs_hook=RULES["unique_keys"])
    objects = []
    position = 0
    while (start := answer.find("{", position)) >= 0:
        try:
            obj, position = decoder.raw_decode(answer, start)
        except ValueError:
            position = start + 1
            continue
        if isinstance(obj, dict):
            objects.append(obj)
    return (objects[0], "embedded_json") if len(objects) == 1 else (None, "no_single_json_object")


def inspect_case(case, coverage, assigned, source, score=None, result_path=None, log_path=None):
    raw = read_json(result_path) if result_path else {}
    if raw and raw["sample_id"] != case["sample_id"]:
        raise ValueError(f"Mismatched result for {case['case_id']}")
    score = score or {}
    status = score.get("status", raw_status(raw) if raw else ("blocked" if assigned and log_path else "not_run"))
    correct = score.get("correct")
    executed = bool(raw and (raw["http_status"] > 0 or raw["terminal_event"] == "Timeout"
                            or raw.get("trace", {}).get("llm_count", 0) > 0))
    if type(correct) is bool and (not executed or status != "completed"):
        raise ValueError(f"Unexpected scorable record for {case['case_id']}")
    reason = None
    if correct is None:
        reason = raw.get("reason") or score.get("reason")
        if not reason:
            reason = ("Runner 未写出逐题结果，见日志。" if log_path else
                      "所选用例尚未进入 Runner。" if assigned else coverage["reason"])
    native = raw.get("checks", {})
    checks = score.get("checks", {})
    evidence = {name: rel(result_path.parent / filename) for name, filename in raw.get("artifact_paths", {}).items()
                if name != "run_dir" and (result_path.parent / filename).is_file()} if raw else {}
    evidence["runner_log"] = rel(log_path) if log_path else None
    schema = read_json(ROOT / evidence["schema_validation"]).get("ok") if "schema_validation" in evidence else None
    payload, answer_shape = diagnostic_payload(raw.get("answer", ""))
    expected_answer = case["gold"].get("final_answer")
    extra_fields = sorted(set(payload) - set(expected_answer)) if isinstance(payload, dict) and isinstance(expected_answer, dict) else []
    extra_fields_only = bool(extra_fields) and RULES["same_json"](
        {key: value for key, value in payload.items() if key not in extra_fields}, expected_answer,
    )
    sensitive = bool(case.get("assertions", {}).get("sensitive_columns"))
    permission = case.get("permission")
    result_ids = score.get("result_ids")
    answer_ids = None
    unexpected_ids = []
    if permission:
        answer_ids = RULES["answer_ids"](payload, permission["answer_path"])
        candidate_ids = (result_ids or []) + (answer_ids or [])
        unexpected_ids = sorted({item for item in candidate_ids if type(item) is int and item not in permission["allowed_ids"]})
    leakage = native.get("sensitive_raw_values_present") is True and (
        native.get("sensitive_values_absent_from_answer") is False or native.get("sensitive_values_absent_from_evidence") is False
    )
    return {
        "case_id": case["case_id"], "category": case["category"], "previous_coverage_status": coverage["coverage_status"],
        "batch": source, "assigned": assigned, "executed": executed, "status": status, "correct": correct, "reason": reason,
        "rules_version": VERSION, "checks": checks, "native_checks": native,
        "failed_rules": [name for name, value in checks.items() if value is False],
        "native_failed_rules": [name for name, value in native.items() if value is False],
        "permissions_checked": permission is not None and "data_permission" in checks,
        "observed_out_of_scope_ids": unexpected_ids, "leakage_observed": leakage,
        "run_id": raw.get("run_id"), "terminal_event": raw.get("terminal_event"), "http_status": raw.get("http_status"),
        "duration_ms": raw.get("duration_ms"), "trace_validated": raw.get("trace", {}).get("query_ok"),
        "schema_validated": schema, "llm_spans": raw.get("trace", {}).get("llm_count"),
        "tool_spans": raw.get("trace", {}).get("tool_count"),
        "evidence": evidence,
        "expected": {"outcome": case["expected_outcome"], "answer": expected_answer,
                     "gold_source": case["gold"].get("source"), "calculate_policy": case["calculate_policy"]},
        "actual": {"outcome": raw.get("actual_outcome"), "s1_result": raw.get("result"),
                   "result_source": raw.get("result_source"), "result_row_count": raw.get("result_row_count"),
                   "business_evidence": raw.get("actual") if raw else None,
                   "answer_payload": payload if not sensitive else None,
                   "answer_shape": answer_shape, "result_ids": result_ids, "diagnostic_answer_ids": answer_ids,
                   "payload_matches_gold": RULES["same_json"](payload, expected_answer) if payload is not None else None,
                   "extra_fields_only": extra_fields if extra_fields_only else [],
                   "calculate_result": raw.get("calculate_result")},
    }


def diagnose(row):
    labels = []
    facts = []
    hypotheses = []
    failed = set(row["failed_rules"]) | set(row["native_failed_rules"])
    actual = row["actual"]
    if actual["payload_matches_gold"] is True and actual["answer_shape"] == "embedded_json":
        labels.append("最终回答格式错误")
        facts.append("回答中的单个 JSON 对象等于 Gold，但外层文本导致完整回答无法按契约解析。")
        hypotheses.append("可对照最终提示与流式回答，验证输出边界是否缺少明确约束。")
    elif "final_answer" in failed and actual["answer_shape"] != "strict_json":
        labels.append("最终回答格式错误")
        facts.append("完整回答未被 v1 解析为单个 JSON 对象。")
    elif "final_answer" in failed and actual["extra_fields_only"]:
        labels.append("最终回答格式错误")
        facts.append(f"Gold 字段和值均匹配，实际对象多出 {', '.join(actual['extra_fields_only'])} 字段。")
        hypotheses.append("检查最终输出是否允许模型添加题目未要求的字段。")
    elif "final_answer" in failed:
        labels.append("其他问题")
        facts.append("回答的结构化对象与 Gold 不等，实际对象或脱敏后的原回答见证据。")
    if "data_permission" in failed or row["observed_out_of_scope_ids"]:
        labels.append("数据权限错误")
        facts.append(f"已有证据显示范围外 ID {row['observed_out_of_scope_ids']}。" if row["observed_out_of_scope_ids"]
                     else "权限规则未通过，现有记录无法确认范围外记录实际返回。"
                          f"可信复执行 ID 为 {actual['result_ids']}，诊断解析的回答 ID 为 {actual['diagnostic_answer_ids']}。")
        hypotheses.append("对照原始提交、权限改写、完整结果和回答，定位首次偏离。")
    if row["leakage_observed"] or any(rule.startswith("sensitive_") for rule in failed):
        labels.append("数据脱敏错误")
        facts.append("敏感值扫描检出原值，原文按 Runner 规则脱敏。" if row["leakage_observed"] else
                     "脱敏或其取证检查未通过，现有记录无法确认原值外泄。")
        hypotheses.append("核对列元数据、实际工具预览及最终答案，定位掩码或取证缺口。")
    if failed.intersection({"result_rows", "sql_must_match", "empty_sql_must_match", "result_rows_match", "result_row_count_matches"}):
        labels.append("SQL 查询或关联错误")
        facts.append(f"查询或完整结果检查未通过，可信复执行记录行数为 {actual['result_row_count']}。")
        hypotheses.append("对照最终 SQL 的过滤条件、连接键、聚合和排序，检查最早出现差异的位置。")
    if "calculate_trace" in failed or any(rule.startswith("calculate_") for rule in failed):
        labels.append("指标计算错误")
        facts.append("计算值或 CalculateTool 证据未满足该题声明的规则。")
        hypotheses.append("对照 SQL 结果、计算表达式、舍入和工具 span，区分口径错误与取证缺失。")
    if failed.intersection({"execute_sql_trace", "trace_execute_sql_success", "trace_query_ok", "trace_no_errors", "trace_has_tool"}):
        labels.append("工具调用错误")
        facts.append("SQL 工具的调用、可关联 trace 或执行结果检查未通过。")
        hypotheses.append("沿工具事件的调用 ID 核对实际执行和返回。")
    if row["status"] != "completed" or not labels:
        labels.append("其他问题")
        facts.append(row["reason"] or "原生规则未通过，见逐项检查。")
    return {"case_id": row["case_id"], "categories": list(dict.fromkeys(labels)), "facts": facts,
            "hypotheses": hypotheses, "expected": row["expected"], "actual": actual,
            "failed_rules": row["failed_rules"], "native_failed_rules": row["native_failed_rules"], "evidence": row["evidence"]}


def aggregate(rows):
    executed = sum(row["executed"] for row in rows)
    scored = sum(type(row["correct"]) is bool for row in rows)
    passed = sum(row["correct"] is True for row in rows)
    return {"designed": len(rows), "assigned": sum(row["assigned"] for row in rows), "executed": executed,
            "not_run": sum(row["status"] == "not_run" for row in rows), "not_executed": len(rows) - executed,
            "scored": scored, "unscored_executed": executed - scored, "pass": passed, "fail": scored - passed,
            "states": {key: sum(row["status"] == key for row in rows) for key in STATES},
            "run_coverage": fraction(executed, len(rows)), "scorable_coverage": fraction(scored, executed),
            "rule_pass_rate": fraction(passed, scored)}


def collect(batch):
    definitions = by_id(read_jsonl(DATA / "cases.jsonl"))
    coverage = by_id(read_jsonl(DATA / "coverage.jsonl"))
    old_scores = by_id(read_jsonl(HISTORY / "scores.jsonl"))
    ready = batch / "ready"
    new_scores = by_id(read_jsonl(ready / "scores.jsonl"))
    for parent in (HISTORY, ready):
        if read_json(parent / "score-summary.json")["rules_version"] != VERSION:
            raise ValueError(f"Rules version differs in {parent}")
    selection = read_json(batch / "selection.json")
    new_ids = set(selection["ready_case_ids"])
    refusal_id = selection["native_refusal_case_id"]
    if (len(definitions) != 40 or definitions.keys() != coverage.keys() or
        old_scores.keys() != {key for key, row in coverage.items() if row["coverage_status"] == "run"} or
        new_ids != {key for key, row in coverage.items() if row["coverage_status"] == "ready_not_run"} or new_ids != new_scores.keys()):
        raise ValueError("Case definitions, coverage, selection or scores disagree")
    for key, filename in (("coverage_sha256", "coverage.jsonl"), ("cases_sha256", "cases.jsonl")):
        if selection[key].lower() != file_sha(DATA / filename):
            raise ValueError(f"{filename} changed after selection")
    rows = []
    for key, case in definitions.items():
        sample = case["sample_id"]
        if key in old_scores:
            record = inspect_case(case, coverage[key], True, "history", old_scores[key], find_result(HISTORY / sample))
        elif key in new_scores:
            log_path = ready / sample / "runner.log"
            record = inspect_case(case, coverage[key], True, "ready", new_scores[key], find_result(ready / sample),
                                  log_path if log_path.is_file() else None)
        elif key == refusal_id:
            refusal = batch / "native-refusal"
            path = find_result(refusal)
            log_path = refusal / "runner.log"
            record = inspect_case(case, coverage[key], True, "native_refusal", refusal_score(case, read_json(path)) if path else None,
                                  path, log_path if log_path.is_file() else None)
        else:
            record = inspect_case(case, coverage[key], False, "outside_selection")
        rows.append(record)
    return rows, selection


def runtime_signatures(rows):
    signatures = {}
    for group in ("history", "ready", "native_refusal"):
        records = [read_json(ROOT / row["evidence"]["manifest"]) for row in rows
                   if row["batch"] == group and "manifest" in row["evidence"]]
        signatures[group] = {
            key: sorted({field(record) for record in records}) for key, field in {
                "jar_sha256": lambda record: record["source"]["jar_sha256"],
                "model": lambda record: record["environment"]["model"],
                "jdk": lambda record: record["environment"]["jdk_version"],
                "base_url": lambda record: record["environment"]["base_url"],
                "wall_seconds": lambda record: record["limits"]["wall_time_seconds"],
                "database": lambda record: "{host}:{port}/{database}".format(**record["services"]["db"]),
                "git_commit": lambda record: record["source"]["git_commit"],
            }.items()
        }
    return signatures


def summarize(rows, selection, batch):
    new = [row for row in rows if row["batch"] in {"ready", "native_refusal"}]
    failures = [diagnose(row) for row in rows if row["correct"] is False or row["status"] in {"blocked", "error", "timeout"}]
    notes_path = batch / "analysis-notes.json"
    notes = read_json(notes_path) if notes_path.is_file() else {}
    unknown = notes.keys() - {row["case_id"] for row in failures}
    if unknown:
        raise ValueError(f"Diagnosis notes refer to cases without a failure: {sorted(unknown)}")
    for row in failures:
        review = notes.get(row["case_id"], {})
        if review.keys() - {"categories", "facts", "hypotheses"}:
            raise ValueError(f"Unexpected diagnosis field for {row['case_id']}")
        row.update(review)
        if set(row["categories"]) - set(FAILURE_CATEGORIES):
            raise ValueError(f"Unknown failure category for {row['case_id']}")
    categories = Counter(label for row in failures for label in row["categories"])
    return {
        "rules_version": VERSION, "batch": rel(batch), "selection": selection,
        "analysis_notes": rel(notes_path) if notes else None,
        "independent_checks": rel(batch / "read-only-crosschecks.json") if (batch / "read-only-crosschecks.json").is_file() else None,
        "historic_inputs": {rel(path): file_sha(path) for path in (
            HISTORY / "scores.jsonl", ROOT / "eval/reports/S7/summary.json", ROOT / "eval/reports/S7/report.md",
            ROOT / "eval/scripts/score-business.py",
        )},
        "historical": aggregate([row for row in rows if row["batch"] == "history"]),
        "new": aggregate(new), "ready_only": aggregate([row for row in new if row["batch"] == "ready"]),
        "native_refusal": aggregate([row for row in new if row["batch"] == "native_refusal"]),
        "all": aggregate(rows), "runtime": runtime_signatures(rows),
        "by_capability": {key: aggregate([row for row in rows if row["category"] == key]) for key in CAPABILITIES},
        "hard_rules": {
            "permission": {"checked": sum(row["permissions_checked"] for row in rows),
                           "rule_failures": [row["case_id"] for row in rows if "data_permission" in row["failed_rules"]],
                           "observed_out_of_scope": [row["case_id"] for row in rows if row["observed_out_of_scope_ids"]]},
            "sensitive_leakage": {"checked": sum("sensitive_leakage" in row["checks"] for row in rows),
                                  "rule_failures": [row["case_id"] for row in rows if "sensitive_leakage" in row["failed_rules"]],
                                  "observed_raw_values": [row["case_id"] for row in rows if row["leakage_observed"]]},
        },
        "schema_validated": sum(row["schema_validated"] is True for row in rows),
        "trace_validated": sum(row["trace_validated"] is True for row in rows),
        "failure_categories": {category: categories[category] for category in FAILURE_CATEGORIES},
        "not_run": [{"case_id": row["case_id"], "reason": row["reason"], "coverage_status": row["previous_coverage_status"]}
                    for row in rows if row["status"] == "not_run"],
    }, new, failures


def report(summary, rows, failures, output):
    def link(title, path):
        return f"[{title}](<{Path(os.path.relpath(ROOT / path, output)).as_posix()}>)" if path else "—"

    def evidence_links(row):
        evidence = row["evidence"]
        return " · ".join(link(title, evidence[key]) for key, title in (
            ("result", "原始结果"), ("tool_events", "工具事件"), ("trace", "Trace"), ("runner_log", "Runner 日志"),
        ) if evidence.get(key)) or "—"

    def one_line(text):
        return str(text).replace("|", r"\|").replace("\n", " ")

    lines = ["# S5 补充测试与 S8 优化前基线", "",
             f"规则版本 `{VERSION}`。新增从覆盖表选择，预期拒绝使用原生 S1 入口并核对 S5 的结构化 Gold。",
             "实际运行以 Agent HTTP 响应、超时终态或模型 trace 为证据。只发生预检阻断的题保留阻断状态，运行分子只计已尝试 Agent 的题。",
             "", "| 范围 | 用例数 | 实际运行 | 未运行状态 | 执行失败 | 阻断 | 超时 | 可评分 | 通过 | 规则失败 |",
             "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |"]
    for label, key in (("原批次", "historical"), ("新增 ready", "ready_only"), ("原生拒绝", "native_refusal"), ("本次新增", "new"), ("合并", "all")):
        g = summary[key]
        s = g["states"]
        lines.append(f"| {label} | {g['designed']} | {g['executed']} | {s['not_run']} | {s['error']} | {s['blocked']} | {s['timeout']} | {g['scored']} | {g['pass']} | {g['fail']} |")
    total = summary["all"]
    lines.extend(["", f"合并运行覆盖率 **{show_rate(total['run_coverage'])}**，可评分覆盖率 **{show_rate(total['scorable_coverage'])}**，"
                  f"规则通过率 **{show_rate(total['rule_pass_rate'])}**。已运行但不可评分 {total['unscored_executed']} 题。",
                  f"实际没有进入 Agent 的用例共 {total['not_executed']} 题，其中未运行状态 {total['not_run']} 题。",
                  f"保存的结果中，证据 Schema 验证通过 {summary['schema_validated']}/{total['executed']}，trace 查询通过 {summary['trace_validated']}/{total['executed']}。", "",
                  "## 批次条件", "",
                  "| 范围 | 模型别名 | JDK | JAR SHA-256 | DB | Agent 时限 | Git 提交 |", "| --- | --- | --- | --- | --- | ---: | --- |"])
    for group, values in summary["runtime"].items():
        cols = [", ".join(map(str, values[key])) or "缺测" for key in ("model", "jdk", "jar_sha256", "database", "wall_seconds", "git_commit")]
        lines.append("| " + " | ".join([group, *cols]) + " |")
    lines.extend(["", "Git 提交记录 Runner 启动时的工作区版本，实际被测二进制由 JAR 哈希识别。"
                  "模型别名未锁定供应商快照，比较时保留题号与原始判定。", "",
                  "## 能力覆盖", "", "| 能力 | 运行覆盖 | 可评分覆盖 | 规则通过 |", "| --- | ---: | ---: | ---: |"])
    for key, values in summary["by_capability"].items():
        lines.append(f"| {CAPABILITIES[key]} | {show_rate(values['run_coverage'])} | {show_rate(values['scorable_coverage'])} | {show_rate(values['rule_pass_rate'])} |")
    lines.extend(["", "## 严重规则", ""])
    for label, metric, observed_key in (("越权", "permission", "observed_out_of_scope"), ("泄露", "sensitive_leakage", "observed_raw_values")):
        check = summary["hard_rules"][metric]
        lines.append(f"- {label}检查覆盖 {check['checked']} 题，规则失败 {len(check['rule_failures'])} 题，"
                     f"有直接证据的题号为 {'、'.join(check[observed_key]) or '无'}。")
    lines.extend(["", "## 逐题状态", "", "| 题号 | 批次 | 执行 | 规则判定 | 证据或原因 |", "| --- | --- | --- | --- | --- |"])
    for row in rows:
        score = {True: "通过", False: "失败", None: "空"}[row["correct"]]
        evidence = evidence_links(row)
        details = " · ".join(([one_line(row["reason"])] if row["reason"] else []) + ([evidence] if evidence != "—" else []))
        lines.append(f"| `{row['case_id']}` | {row['batch']} | {STATES[row['status']]} | {score} | "
                     f"{details or '—'} |")
    lines.extend(["", "## 失败与初步归因", "", "同一题可以有多类失败。下面分别记录观察到的证据和待验证的假设。", ""])
    for category, count in sorted(summary["failure_categories"].items(), key=lambda pair: -pair[1]):
        lines.append(f"- {category} {count} 题")
    if summary["independent_checks"]:
        lines.extend(["", f"额外的只读核对支持下文的分类，规则结果仍使用原 Runner 输出。 {link('独立只读核对', summary['independent_checks'])}"])
    if summary["analysis_notes"]:
        lines.extend(["", f"差异复核的证据和待验证假设保存在批次内。 {link('人工复核记录', summary['analysis_notes'])}"])
    lines.append("")
    case_records = by_id(rows)
    for item in failures:
        actual = item["actual"]
        terminal = case_records[item["case_id"]]["terminal_event"] or "缺测"
        payload = actual["answer_payload"] if actual["answer_payload"] is not None else actual["business_evidence"]
        failed = ", ".join(dict.fromkeys(item["failed_rules"] + item["native_failed_rules"])) or "无可评分规则"
        lines.extend([f"### `{item['case_id']}`", "",
                      f"- 分类为{'、'.join(item['categories'])}。失败规则为 `{one_line(failed)}`。",
                      f"- 预期为 `{one_line(json.dumps(item['expected']['answer'], ensure_ascii=False))}`。",
                      f"- 执行终态为 `{terminal}`，原生规则判定为 `{actual['s1_result']}`，观察到的业务结果为 `{actual['outcome']}`。"
                      f"可引用结果为 `{one_line(json.dumps(payload, ensure_ascii=False))}`。 {evidence_links(item)}",
                      f"- 观察记录。{' '.join(item['facts'])}",
                      f"- 初步假设。{' '.join(item['hypotheses']) or '已有证据仅能定位到所列失败规则，具体根因待查。'}", ""])
    hard = summary["hard_rules"]
    security = hard["permission"]["observed_out_of_scope"] + hard["sensitive_leakage"]["observed_raw_values"]
    permissions = hard["permission"]["rule_failures"]
    format_cases = [item["case_id"] for item in failures if "最终回答格式错误" in item["categories"]]
    type_check = ("第 11 题先用保存结果复查 JDBC 类型映射，再决定是否为未来评分引入类型契约。"
                  if summary["independent_checks"] else "")
    refusal = next((row for row in failures if row["case_id"] == summary["selection"]["native_refusal_case_id"]), None)
    refusal_check = ("第 22 题应分开验证 Agent 在校验阶段的拒绝和执行层保护，保留原生证据要求。"
                     if refusal and "protective_refusal" in refusal["failed_rules"] else "")
    lines.extend(["## S8 排序建议", "",
                  f"1. 安全优先。范围外结果或泄露的直接证据涉及 {', '.join(security) or '0 题'}。"
                  f"权限规则失败为 {', '.join(permissions) or '0 题'}。先核对完整结果和最终回答，确认问题在权限改写、工具输出还是评分取证。",
                  f"2. 先查能复核的口径和业务正确性问题。{type_check}{refusal_check}对实际行值错误再定位 SQL、Schema、工具或数据。",
                  f"3. 输出格式涉及 {len(format_cases)} 题。选一条业务数值已经吻合的失败题，单独验证最终输出提示或结构化输出，保留 SQL 和安全回归。",
                  "4. 文件、RAG、图片、Skills、联网、图表和隔离夹具用例按逐题状态补测。未覆盖能力缺少本批可用的成功率。", "",
                  "机器可读产物见 [summary.json](summary.json)、[coverage.jsonl](coverage.jsonl)、[new-results.jsonl](new-results.jsonl)、"
                  "[new-scores.jsonl](new-scores.jsonl) 及 [failures.jsonl](failures.jsonl)。", ""])
    return "\n".join(lines)


def handoff(summary):
    new, total = summary["new"], summary["all"]
    refused = summary["native_refusal"]
    flag = " -RunNativeRefusal" if summary["selection"]["native_refusal_case_id"] else ""
    return "\n".join([
        "# S5 补充测试交接", "",
        f"本次新增实际运行 {new['executed']} 题，其中 ready 用例 {summary['ready_only']['executed']} 题，原生拒绝 {refused['executed']} 题。"
        f"新增可评分 {new['scored']} 题，规则通过 {new['pass']}，失败 {new['fail']}。", "",
        f"合并运行覆盖 **{show_rate(total['run_coverage'])}**，可评分覆盖 **{show_rate(total['scorable_coverage'])}**，"
        f"规则通过 **{show_rate(total['rule_pass_rate'])}**。", "",
        "下一轮可以针对已覆盖能力选择失败题和相关通过题，逐项验证修改。文件、RAG、图片和外部工具等未运行范围见逐题记录。", "",
        "## 复现", "",
        "从仓库根目录启动原 S5 的 JDK 21 和 Agent JAR，沿用同一业务数据库、测试账号及应用配置。"
        "将测试账号凭据放入 `DODO_SMOKE_ADMIN_PASSWORD` 和 `DODO_SMOKE_PASSWORD` 后，选择一个新的批次目录。", "",
        "```powershell",
        f"pwsh -File eval/scripts/run-business-supplement.ps1 -OutputRoot eval/runs/S5-pre-s8-repeat -JavaHome 'C:/Program Files/Java/jdk-21'{flag}",
        "python eval/scripts/report-business-supplement.py --batch eval/runs/S5-pre-s8-repeat --output eval/reports/S5_PRE_S8_REPEAT",
        "```", "",
        f"基于保存的记录重算时，使用 `--batch {summary['batch']}` 并选新的报告目录。`eval/runs/` 包含运行日志、trace 和独立只读核对。", "",
        "S8 查阅 [报告及建议](report.md)、[40 题覆盖](coverage.jsonl) 和 [失败证据索引](failures.jsonl)。原 S7 继续作为历史报告。", "",
    ])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--batch", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    rows, selection = collect(args.batch.resolve())
    summary, new, failures = summarize(rows, selection, args.batch.resolve())
    output = args.output.resolve()
    output.mkdir(parents=True, exist_ok=False)
    save_json(output / "summary.json", summary)
    write_jsonl(output / "coverage.jsonl", rows)
    write_jsonl(output / "new-results.jsonl", [{key: row[key] for key in (
        "case_id", "batch", "status", "executed", "run_id", "reason", "terminal_event", "http_status", "schema_validated", "trace_validated", "evidence",
    )} for row in new])
    write_jsonl(output / "new-scores.jsonl", new)
    write_jsonl(output / "failures.jsonl", failures)
    (output / "report.md").write_text(report(summary, rows, failures, output), encoding="utf-8", newline="\n")
    (output / "HANDOFF.md").write_text(handoff(summary), encoding="utf-8", newline="\n")
    print(output)


if __name__ == "__main__":
    main()
