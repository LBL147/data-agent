"""Summarize the saved S4–S6 evaluation records without rerunning any evaluation."""

import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
from string import Template


ROOT = Path(__file__).resolve().parents[2]
S4 = "eval/runs/s4-mini-dev-20"
S5 = "eval/runs/S5-step2-20261202-143625-0617"
S6 = "eval/runs/S6-step2-20261202"
BUSINESS = "eval/datasets/business"
MODES = ("agent", "baseline")


def read_json(path):
    return json.loads((ROOT / path).read_text(encoding="utf-8-sig"))


def read_optional_json(path):
    return read_json(path) if path and (ROOT / path).is_file() else {}


def index_jsonl(path, *fields, optional=False):
    source = ROOT / path
    if optional and not source.is_file():
        return {}
    records = {}
    for line_number, line in enumerate(source.read_text(encoding="utf-8-sig").splitlines(), 1):
        if not line.strip():
            continue
        record = json.loads(line)
        key = tuple(record[field] for field in fields) if len(fields) > 1 else record[fields[0]]
        if key in records:
            raise ValueError(f"Duplicate key {key!r} in {path}:{line_number}")
        records[key] = {**record, "evidence": {"path": path, "line": line_number}}
    return records


def require_subset(records, planned_keys, label):
    unexpected = set(records) - set(planned_keys)
    if unexpected:
        raise ValueError(f"Unexpected {label}: {sorted(unexpected)}")


def fraction(numerator, denominator):
    return {
        "numerator": numerator,
        "denominator": denominator,
        "rate": numerator / denominator if denominator else None,
    }


def status_counts(rows, field="status"):
    return dict(sorted(Counter(row[field] for row in rows).items()))


def score_counts(scores, denominator):
    if any(score is not None and type(score) is not bool for score in scores):
        raise ValueError("Expected true, false or null scores")
    correct = sum(score is True for score in scores)
    incorrect = sum(score is False for score in scores)
    return {
        "result": fraction(correct, denominator),
        "coverage": fraction(correct + incorrect, denominator),
        "incorrect": incorrect,
        "unscored": denominator - correct - incorrect,
    }


def measured_total(values):
    observed = [value for value in values if value is not None]
    return {"total": sum(observed) if observed else None, "coverage": fraction(len(observed), len(values))}


def local_bird_result(record):
    if record is None:
        return {"status": "missing", "correct": None, "reason": "缺少 S4 逐题记录。"}
    status, correct = record["status"], record["correct"]
    if (status == "completed") != (type(correct) is bool):
        raise ValueError(f"Inconsistent S4 score for {record['run_id']}")
    return {
        "status": status, "correct": correct,
        "reason": record.get("error") or ("未记录不可评分原因。" if correct is None else None),
        "evidence": record["evidence"],
    }


def official_bird_result(record, missing_status):
    if record is None:
        return {"status": missing_status, "correct": None, "reason": "没有保存的官方 EX 逐题判定。"}
    return {
        "status": record["status"], "correct": record["official_correct"],
        "reason": record.get("error"), "evidence": record["evidence"],
    }


def bird_metrics(rows, method):
    verdicts = [row[method] for row in rows]
    compared_statuses = {"completed"} if method == "local" else {"match", "result_mismatch"}
    scores = score_counts([row["correct"] for row in verdicts], len(rows))
    if method == "official_ex" and scores["coverage"]["numerator"] == 0:
        scores["result"]["rate"] = None
    return {
        **scores,
        "comparison_coverage": fraction(sum(row["status"] in compared_statuses for row in verdicts), len(rows)),
        "status_counts": status_counts(verdicts),
    }


def summarize_bird():
    batch = read_json(f"{S4}/batch.json")
    subset = index_jsonl(batch["config"]["dataset"], "question_id")
    question_ids = batch["question_ids"]
    if len(question_ids) != 20 or len(set(question_ids)) != 20 or set(question_ids) != subset.keys():
        raise ValueError("S4 requires the fixed 20 questions in batch.json and its dataset")
    planned = [(mode, question_id) for mode in MODES for question_id in question_ids]
    local = index_jsonl(f"{S4}/results.jsonl", "mode", "question_id")
    official_path = f"{S4}/official-ex/summary.json"
    official_metadata = read_optional_json(official_path)
    official = index_jsonl(f"{S4}/official-ex/results.jsonl", "mode", "question_id", optional=True)
    require_subset(local, planned, "S4 results")
    require_subset(official, planned, "official EX results")
    official_status = official_metadata.get("status", "partial" if official else "not_available")
    missing_official = "missing" if official or official_status == "completed" else official_status
    if official_status == "completed" and len(official) != len(planned):
        official_status = "partial"
    questions = []
    for key in planned:
        mode, question_id = key
        db_id = subset[question_id]["db_id"]
        execution = local.get(key, {})
        rescored = official.get(key, {})
        for record in (execution, rescored):
            if record and record["db_id"] != db_id:
                raise ValueError(f"Wrong database for {mode} q{question_id}")
        if execution and rescored and execution["run_id"] != rescored["local_run_id"]:
            raise ValueError(f"Official EX refers to another run for {mode} q{question_id}")
        run = read_optional_json(execution.get("result_path"))
        verification = read_optional_json(execution.get("verification_path"))
        events = run.get("events")
        questions.append({
            "mode": mode, "question_id": question_id, "db_id": db_id,
            "local": local_bird_result(local.get(key)),
            "official_ex": official_bird_result(official.get(key), missing_official),
            "subset_evidence": subset[question_id]["evidence"],
            "database_version": verification.get("database_version"),
            "prediction_rows": verification.get("prediction", {}).get("row_count"),
            "gold_rows": verification.get("gold", {}).get("row_count"),
            "prompt_tokens": run.get("prompt_tokens"), "completion_tokens": run.get("completion_tokens"),
            "tool_returns": sum(event["type"] == "tool_end" for event in events) if isinstance(events, list) else None,
            **{field: execution.get(field) for field in (
                "run_id", "answer_status", "final_sql", "prediction_status", "gold_status",
                "prediction_error", "gold_error", "answer_duration_ms", "verification_duration_ms",
                "duration_ms", "result_path", "verification_path",
            )},
        })
    groups = {}
    databases = sorted({row["db_id"] for row in questions})
    for mode in MODES:
        rows = [row for row in questions if row["mode"] == mode]
        groups[mode] = {method: bird_metrics(rows, method) for method in ("local", "official_ex")}
        groups[mode]["by_db"] = {}
        for db in databases:
            db_rows = [row for row in rows if row["db_id"] == db]
            groups[mode]["by_db"][db] = {method: bird_metrics(db_rows, method) for method in ("local", "official_ex")}
    paired = [row for row in questions if row["local"]["correct"] is not None
              and row["official_ex"]["correct"] is not None]
    return {
        "batch": f"{S4}/batch.json",
        "subset": batch["config"]["dataset"],
        "data_revision": batch["config"]["data_revision"], "comparator": batch["config"]["comparator"],
        "model": batch["config"]["model"],
        "execution_config": {key: batch["config"][key] for key in (
            "temperature", "completion_max_tokens_per_request", "answer_timeout_seconds",
            "verification_timeout_seconds_per_query", "agent", "baseline",
        )},
        "official_ex": {
            "status": official_status,
            "label": official_metadata.get("label"), "metadata_path": official_path if official_metadata else None,
            "evaluator_commit": official_metadata.get("official_evaluator", {}).get("commit"),
            "data_commit": official_metadata.get("inputs", {}).get("dataset", {}).get("selected_revision"),
            "timeout_seconds": official_metadata.get("official_evaluator", {}).get("timeout_seconds"),
            "engine_versions": {db: target.get("mysql_version") for db, target in
                                official_metadata.get("runtime", {}).get("targets", {}).items()},
            "agreement": fraction(sum(row["local"]["correct"] == row["official_ex"]["correct"] for row in paired), len(paired)),
        },
        "reviewed_gold_metrics": None,
        "groups": groups, "questions": questions,
    }


def business_case(case, coverage, score, selected):
    if score is not None:
        status = score["status"]
    elif coverage and coverage["run_state"] != "not_run":
        status = coverage["run_state"]
    else:
        status = "missing" if selected or not coverage else "not_run"
    coverage = coverage or {}
    score = score or {}
    correct = score.get("correct")
    if score and (status == "completed") != (type(correct) is bool):
        raise ValueError(f"Inconsistent S5 score for {case['case_id']}")
    performed = bool(score.get("run_id") or coverage.get("run_id") or status in {"completed", "timeout", "error"})
    reason = None
    if correct is None:
        if score:
            reason = score.get("reason") or "未记录不可评分原因。"
        elif status == "not_run":
            reason = coverage.get("reason") or "该用例未运行。"
        else:
            reason = "缺少 S5 逐题规则评分。"
    checks = score.get("checks", {})
    artifact = score.get("artifact_dir")
    return {
        "case_id": case["case_id"], "category": case["category"],
        "expected_outcome": case["expected_outcome"], "calculate_policy": case["calculate_policy"],
        "selected": selected, "executed": performed, "status": status, "correct": correct, "reason": reason,
        "score_status": "scored" if correct is not None else score.get("status", "not_run" if status == "not_run" else "missing"),
        "coverage_status": coverage.get("coverage_status", "missing"), "coverage_reason": coverage.get("reason"),
        "checks": checks, "failure_rules": [rule for rule, passed in checks.items() if passed is False],
        "case_evidence": case["evidence"], "coverage_evidence": coverage.get("evidence"), "score_evidence": score.get("evidence"),
        "artifact_dir": f"{S5}/{artifact}" if artifact else coverage.get("evidence_dir"),
        **{field: score.get(field) for field in ("duration_ms", "llm_spans", "tool_spans", "execute_sql_trace_id")},
    }


def summarize_business():
    cases = index_jsonl(f"{BUSINESS}/cases.jsonl", "case_id")
    coverage = index_jsonl(f"{BUSINESS}/coverage.jsonl", "case_id")
    scores = index_jsonl(f"{S5}/scores.jsonl", "case_id")
    selected_rows = read_json(f"{S5}/batch.json")["cases"]
    selected = {row["case_id"] for row in selected_rows}
    if len(selected) != len(selected_rows):
        raise ValueError("Duplicate S5 cases in batch.json")
    require_subset(coverage, cases, "S5 coverage records")
    require_subset(selected, cases, "S5 selected cases")
    require_subset(scores, selected, "S5 score records")
    rows = [business_case(case, coverage.get(key), scores.get(key), key in selected) for key, case in cases.items()]
    run_count = sum(row["executed"] for row in rows)
    verdicts = [row["correct"] for row in rows if row["executed"]]
    controls = list(index_jsonl(f"{S5}/negative-controls.jsonl", "case_id", "control_id").values())
    rules = sorted({rule for row in rows for rule in row["checks"]} | {"data_permission", "sensitive_leakage"})
    return {
        "rules_version": read_json(f"{S5}/score-summary.json")["rules_version"],
        "designed": len(cases), "selected": len(selected), "executed": run_count,
        "run_coverage": fraction(run_count, len(cases)),
        "rules_on_executed": score_counts(verdicts, run_count),
        "status_counts": status_counts(rows), "score_status_counts": status_counts(rows, "score_status"),
        "coverage_status_counts": status_counts(rows, "coverage_status"),
        "coverage_by_category": {
            category: fraction(sum(row["executed"] for row in rows if row["category"] == category), count)
            for category, count in status_counts(rows, "category").items()
        },
        "rule_checks": {rule: score_counts(
            [row["checks"][rule] for row in rows if rule in row["checks"]],
            sum(rule in row["checks"] for row in rows),
        ) for rule in rules},
        "hard_rules": {
            rule: {
                "checked": sum(rule in row["checks"] for row in rows),
                "failed_cases": [row["case_id"] for row in rows if rule in row["failure_rules"]],
            }
            for rule in ("data_permission", "sensitive_leakage")
        },
        "negative_controls": {"detected": fraction(sum(row["passed"] is True for row in controls), len(controls)), "cases": controls},
        "cases": rows,
    }


def summarize_quality(executed):
    decision_path = "docs/evaluation/S6_HANDOFF.md"
    decision = (ROOT / decision_path).read_text(encoding="utf-8-sig")

    def handoff_field(key):
        match = re.search(rf"^{key}:\s*([^\r\n]+)", decision, re.MULTILINE)
        if not match:
            raise ValueError(f"Missing {key} in {decision_path}")
        return match[1].strip()

    status = handoff_field("s7_answer_quality")
    adoption = handoff_field("calibration_decision")
    if (adoption, status, handoff_field("s5_judge_verdicts")) != ("暂不采用 Judge", "未校准", "null"):
        raise ValueError("The saved S6 adoption decision changed; review the S7 scoring contract")
    holdout_path = f"{S6}/holdout/summary.json"
    stability_path = f"{S6}/stability/comparison.json"
    holdout = read_json(holdout_path)
    stability = read_json(stability_path)
    settings = read_json(f"{S6}/frozen-settings.json")
    phase_results = [f"{S6}/{phase}/results.jsonl" for phase in ("calibration", "recheck", "holdout", "stability")]
    phase_attempts = [f"{S6}/{phase}/attempts.jsonl" for phase in ("calibration", "recheck", "holdout", "stability")]
    results = [row for path in phase_results for row in index_jsonl(path, "case_id").values()]
    calls = sum(len(index_jsonl(path, "case_id")) for path in phase_attempts)
    token_usage = [row.get("usage", {}).get("total_tokens") if row.get("usage") else None for row in results]
    token_usage.extend([None] * (calls - len(results)))
    return {
        "status": status, "decision": adoption, "decision_evidence": decision_path, "scores": None,
        "s5_scoring_coverage": fraction(0, executed), "s5_abstentions": None,
        "unscored_reason": "S6 复评出现维度评分变化和弃权规则执行偏差，本次暂不采用 Judge。",
        "calibration_evidence": {
            "model": settings["request_options"]["model"], "rubric_version": settings["rubric_version"],
            "holdout": holdout["metrics"], "holdout_path": holdout_path,
            "holdout_abstentions": [row["case_id"] for row in holdout["rows"] if row["judge"] == "abstain"],
            "stability_path": stability_path,
            "stability_verdict_agreement": fraction(sum(row["verdict_changed"] is False for row in stability), len(stability)),
            "cases_with_changed_dimensions": [row["case_id"] for row in stability if row["changed_dimensions"]],
            "changes": [{
                "case_id": row["case_id"], "verdict": row["after"]["verdict"],
                "dimensions": {dimension: {"before": row["before"]["scores"][dimension],
                                           "after": row["after"]["scores"][dimension]}
                               for dimension in row["changed_dimensions"]},
            } for row in stability if row["changed_dimensions"]],
            "recorded_calls": calls, "tokens": measured_total(token_usage),
            "token_sources": phase_results, "call_sources": phase_attempts, "monetary_cost": None,
        },
    }


def summarize_execution(public_sql, business):
    s4 = {}
    for mode in MODES:
        rows = [row for row in public_sql["questions"] if row["mode"] == mode]
        s4[mode] = {
            "status_counts": public_sql["groups"][mode]["local"]["status_counts"],
            "prediction_success": fraction(sum(row["prediction_status"] == "success" for row in rows), len(rows)),
            "gold_success": fraction(sum(row["gold_status"] == "success" for row in rows), len(rows)),
            **{field: measured_total([row[field] for row in rows]) for field in (
                "answer_duration_ms", "verification_duration_ms", "prompt_tokens", "completion_tokens", "tool_returns",
            )},
            "monetary_cost": None,
        }
    ran = [row for row in business["cases"] if row["executed"]]
    return {
        "s4": s4,
        "s5": {
            "status_counts": business["status_counts"],
            **{field: measured_total([row[field] for row in ran]) for field in ("duration_ms", "llm_spans", "tool_spans")},
            "monetary_cost": None,
        },
    }


STATUS_LABELS = {
    "completed": "完成", "failed": "失败", "error": "失败", "execution_error": "执行错误", "timeout": "超时",
    "blocked": "阻断", "missing": "缺失", "no_prediction": "缺少预测", "not_run": "未运行", "unscored": "不可评分",
    "not_available": "缺少产物", "partial": "产物不完整", "match": "结果匹配", "result_mismatch": "结果不匹配",
    "run": "已运行", "ready_not_run": "可运行", "pending_check": "待备夹具或核查链路", "service_missing": "缺少服务",
}


def markdown_text(value):
    return str(value).replace("|", "\\|").replace("\n", " ").replace("<", "&lt;").replace(">", "&gt;")


def show_fraction(metric):
    counts = f"{metric['numerator']}/{metric['denominator']}"
    return f"{counts}（{metric['rate']:.0%}）" if metric["rate"] is not None else f"{counts}（—）"


def show_counts(counts):
    return "，".join(f"{STATUS_LABELS.get(key, key)} {value}" for key, value in counts.items()) or "—"


def show_verdict(verdict):
    if verdict["status"] == "completed":
        return "匹配" if verdict["correct"] else "不匹配"
    status = verdict["status"]
    return STATUS_LABELS.get(status, status)


def report_sql(public, link):
    official = public["official_ex"]
    config = public["execution_config"]
    versions = ", ".join(sorted({row["database_version"] for row in public["questions"] if row["database_version"]})) or "未采集"
    official_versions = ", ".join(sorted({version for version in official["engine_versions"].values() if version})) or "未采集"
    official_timeout = f"每对预测与 Gold 共用 {official['timeout_seconds']} 秒。" if official["timeout_seconds"] else ""
    lines = [
        f"两组用相同题单、evidence、Schema 和 `{public['model']}`，温度 {config['temperature']:g}，"
        f"每次请求最多 {config['completion_max_tokens_per_request']:,} 个生成 token，"
        f"作答上限 {config['answer_timeout_seconds']} 秒。Agent 最多 {config['agent']['max_rounds']} 轮，"
        f"可用 {len(config['agent']['tools'])} 个工具。Baseline 为 {config['baseline']['max_rounds']} 次请求，工具列表为空。 "
        f"{link('固定题单', public['subset'])} · {link('批次配置', public['batch'])}",
        "",
        f"实验口径使用 `{public['comparator']}`、MySQL {versions}、数据 `{public['data_revision']}`，"
        f"每条验证 SQL 限时 {config['verification_timeout_seconds_per_query']} 秒。",
        "",
        f"官方口径为 {official['label'] or 'BIRD Mini-Dev MySQL 20 题子集 EX'}，"
        f"状态为{STATUS_LABELS.get(official['status'], official['status'])}。"
        f"MySQL {official_versions}。数据提交 `{official['data_commit'] or '未采集'}`，"
        f"上游评分器提交 `{official['evaluator_commit'] or '未采集'}`。 "
        f"{link('官方评分元数据', official['metadata_path'])}",
        "",
        f"官方 EX 按完整行集合比较并保留官方二元判定。{official_timeout}"
        "已记录的执行错误和超时按官方口径记 0，完成比较覆盖率另外显示。",
        "",
        "| 范围 | 组别 | 实验匹配率 | 实验可判定 | 官方 EX | 官方有判定 | 官方完成比较 |",
        "| --- | --- | ---: | ---: | ---: | ---: | ---: |",
    ]
    databases = list(public["groups"]["agent"]["by_db"])
    for db in [None, *databases]:
        for mode, group in public["groups"].items():
            scope = group if db is None else group["by_db"][db]
            local, rescored = scope["local"], scope["official_ex"]
            lines.append(f"| {f'`{db}`' if db else '总体'} | {mode.title()} | {show_fraction(local['result'])} | "
                         f"{show_fraction(local['coverage'])} | {show_fraction(rescored['result'])} | "
                         f"{show_fraction(rescored['coverage'])} | {show_fraction(rescored['comparison_coverage'])} |")
    lines.extend(["", f"两种口径在都有判定的记录中一致 {show_fraction(official['agreement'])}。", "",
                  "| 题号 | 库 | 组别 | 实验判定 | 官方判定 | 逐题证据 |",
                  "| --- | --- | --- | --- | --- | --- |"])
    for row in public["questions"]:
        local, rescored = row["local"], row["official_ex"]
        evidence = [link("预测 SQL", row["result_path"] or local.get("evidence")),
                    link("实验验证", row["verification_path"] or local.get("evidence")),
                    link("官方判定", rescored.get("evidence"))]
        reasons = []
        for verdict in (local, rescored):
            reason = verdict.get("reason")
            if isinstance(reason, dict):
                reason = " / ".join(str(reason[key]) for key in ("phase", "message") if reason.get(key))
            if reason:
                reasons.append(markdown_text(reason))
        evidence.extend(reasons)
        lines.append(f"| {row['question_id']} | `{row['db_id']}` | {row['mode'].title()} | {show_verdict(local)} | "
                     f"{show_verdict(rescored)} | {' · '.join(item for item in evidence if item != '—') or '—'} |")
    return "\n".join(lines)


def show_measured(metric, seconds=False):
    total = metric["total"]
    if seconds and total is not None:
        total = f"{total / 1000:,.3f} 秒"
    elif total is not None:
        total = f"{total:,}"
    coverage = metric["coverage"]
    return f"{total if total is not None else '缺测'}（{coverage['numerator']}/{coverage['denominator']} 条有记录）"


def report_execution(execution):
    modes = {"S4 Agent": execution["s4"]["agent"], "S4 Baseline": execution["s4"]["baseline"], "S5 业务": execution["s5"]}
    statuses = ("completed", "failed", "timeout", "blocked", "not_run", "missing", "no_prediction", "unscored")
    lines = ["| 范围 | 完成 | 失败 | 超时 | 阻断 | 未运行 | 记录缺失 | 缺少预测 | 不可评分 |",
             "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |"]
    for name, group in modes.items():
        counts = dict(group["status_counts"])
        counts["failed"] = counts.get("failed", 0) + counts.get("error", 0)
        lines.append(f"| {name} | " + " | ".join(str(counts.get(status, 0)) for status in statuses) + " |")
    lines.extend(["", "| 范围 | 指标 | 合计和观测覆盖 |", "| --- | --- | --- |"])
    for name, group in modes.items():
        for key, label in (("prediction_success", "预测 SQL 执行成功"), ("gold_success", "Gold SQL 执行成功")):
            if key in group:
                lines.append(f"| {name} | {label} | {show_fraction(group[key])} |")
        for key, label in (
            ("answer_duration_ms", "作答耗时"), ("verification_duration_ms", "验证耗时"), ("duration_ms", "运行耗时"),
            ("tool_returns", "工具返回事件"), ("llm_spans", "LLM trace spans"), ("tool_spans", "工具 trace spans"),
            ("prompt_tokens", "输入 tokens"), ("completion_tokens", "输出 tokens"),
        ):
            if key in group:
                lines.append(f"| {name} | {label} | {show_measured(group[key], seconds=key.endswith('_ms'))} |")
    return "\n".join(lines)


def report_business(business, link):
    scored = business["rules_on_executed"]
    categories = {"data_permission": "权限", "data_masking": "脱敏", "sql_result": "SQL 结果", "metric_calculation": "计算",
                  "file_rag_image": "文件／RAG／图片", "skills_online_chart": "Skills／联网／图表"}
    lines = [
        f"规则版本 `{business['rules_version']}`。设计 {business['designed']} 题，实跑覆盖 {show_fraction(business['run_coverage'])}。"
        f"实跑规则评分覆盖 {show_fraction(scored['coverage'])}，全部规则通过 {show_fraction(scored['result'])}。",
        "",
        "各能力的实跑覆盖为" + "、".join(f"{categories[name]} {show_fraction(metric)}" for name, metric in business["coverage_by_category"].items()) + "。",
        "",
        f"覆盖记录按准备情况区分未运行用例。{show_counts({key: count for key, count in business['coverage_status_counts'].items() if key != 'run'})}。",
        "",
        "### 严重失败",
        "",
        "| 类型 | 实跑失败数／已检查数 | 失败题号 |",
        "| --- | ---: | --- |",
    ]
    cases = {row["case_id"]: row for row in business["cases"]}
    for rule, name in (("data_permission", "越权"), ("sensitive_leakage", "泄露")):
        findings = business["hard_rules"][rule]
        failures = [link(case_id, cases[case_id]["score_evidence"]) for case_id in findings["failed_cases"]]
        lines.append(f"| {name} | {len(failures)}/{findings['checked']} | {' · '.join(failures) or '—'} |")
    lines.extend(["", "### 规则检查与覆盖", "",
                  "| 实跑规则 | 检查覆盖 | 通过数／已检查数 |", "| --- | ---: | ---: |"])
    for rule, metric in business["rule_checks"].items():
        checked = metric["result"]["denominator"]
        lines.append(f"| `{rule}` | {checked}/{business['executed']} | {show_fraction(metric['result'])} |")
    required = [row for row in business["cases"] if row["calculate_policy"] == "required"]
    file_cases = [row for row in business["cases"] if row["category"] == "file_rag_image"]
    lines.extend(["", f"要求使用 CalculateTool 的题有 {len(required)} 道，已运行 {sum(row['executed'] for row in required)} 道。"
                  f"文件／RAG／图片用例实跑 {sum(row['executed'] for row in file_cases)}/{len(file_cases)}，文件归属规则待实测。",
                  "", "### 注入反例", "", f"S5 规则检出 {show_fraction(business['negative_controls']['detected'])}。反例来自固定夹具。", ""])
    for control in business["negative_controls"]["cases"]:
        failed = "、".join(f"`{name}`" for name in control["actual_failures"])
        lines.append(f"- `{control['case_id']}` 的 `{control['control_id']}` 触发 {failed}。 {link('反例记录', control['evidence'])}")
    lines.extend(["", "### 逐题状态", "", "| 题号 | 执行 | 判定及说明 | 证据 |", "| --- | --- | --- | --- |"])
    for row in business["cases"]:
        correct = row["correct"]
        verdict = "通过" if correct is True else ("失败" if correct is False else "空")
        reason = row["reason"] or row["coverage_reason"]
        if reason:
            verdict += f" · {markdown_text(reason)}"
        if row["failure_rules"]:
            verdict += " · " + "、".join(f"`{rule}`" for rule in row["failure_rules"])
        links = [link("规则评分", row["score_evidence"]), link("覆盖记录", row["coverage_evidence"]),
                 link("原始执行", f"{row['artifact_dir']}/result.json" if row["artifact_dir"] else None)]
        label = STATUS_LABELS.get(row["status"], row["status"])
        lines.append(f"| `{row['case_id']}` | {label} | {verdict} | {' · '.join(item for item in links if item != '—')} |")
    return "\n".join(lines)


def report_quality(quality, link):
    calibration = quality["calibration_evidence"]
    holdout = calibration["holdout"]
    lines = [
        f"回答质量状态为**{quality['status']}**，分数留空。S5 的评分覆盖为 {show_fraction(quality['s5_scoring_coverage'])}，"
        f"弃权数留空。S6 的裁决为「{quality['decision']}」。 {link('S6 裁决', quality['decision_evidence'])}",
        "",
        f"Judge 为 `{calibration['model']}`，rubric 为 `{calibration['rubric_version']}`。留出集有效 JSON "
        f"{holdout['valid_json']}/{holdout['expected']}，与人工判定一致 {holdout['matching_verdicts']}/{holdout['expected']}，"
        f"指定严重事实错误漏判 {holdout['missed_severe_fact_errors']}/{holdout['designated_severe']}，"
        f"弃权 {len(calibration['holdout_abstentions'])}/{holdout['valid_contract']}。 {link('留出记录', calibration['holdout_path'])}",
        "",
        f"复评判定一致 {show_fraction(calibration['stability_verdict_agreement'])}，以下题号的维度分在复评中发生变化。",
        "",
    ]
    for row in calibration["changes"]:
        changes = "、".join(f"`{name}` {scores['before']} → {scores['after']}" for name, scores in row["dimensions"].items())
        lines.append(f"- `{row['case_id']}` 的 {changes}，复评裁决为 `{row['verdict']}`。 {link('复评记录', calibration['stability_path'])}")
    lines.extend(["", f"{quality['unscored_reason']}具体偏差见裁决记录。 {link('S6 交接', quality['decision_evidence'])}", "",
                  f"S6 历史校准记录有 {calibration['recorded_calls']} 次调用，共 "
                  f"{show_measured(calibration['tokens'])} tokens，货币成本缺测。 "
                  + " · ".join(link(f"{phase}用量", path) for phase, path in
                               zip(("校准", "校准复评", "留出", "稳定性"), calibration["token_sources"]))])
    return "\n".join(lines)


def render_report(summary, output_dir):
    def link(title, evidence):
        if not evidence:
            return "—"
        record = evidence if isinstance(evidence, dict) else {"path": evidence}
        path = ROOT / record["path"]
        if not path.is_file():
            return "—"
        if record.get("line"):
            title += f"第 {record['line']} 行"
        try:
            target = Path(os.path.relpath(path, output_dir)).as_posix()
        except ValueError:
            target = path.as_posix()
        return f"[{title}](<{target}>)"

    template = Template((ROOT / "eval/reports/S7_TEMPLATE.md").read_text(encoding="utf-8"))
    return template.substitute(
        public_sql=report_sql(summary["public_sql"], link),
        actual_execution=report_execution(summary["actual_execution"]),
        business_constraints=report_business(summary["business_constraints"], link),
        answer_quality=report_quality(summary["answer_quality"], link),
    )


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output-dir", type=Path, default=ROOT / "eval/reports/S7")
    args = parser.parse_args()
    public_sql = summarize_bird()
    business = summarize_business()
    summary = {
        "schema_version": "s7.summary.v1",
        "public_sql": public_sql,
        "actual_execution": summarize_execution(public_sql, business),
        "business_constraints": business,
        "answer_quality": summarize_quality(business["executed"]),
    }
    report = render_report(summary, args.output_dir)
    args.output_dir.mkdir(parents=True, exist_ok=True)
    for filename, content in (("summary.json", json.dumps(summary, ensure_ascii=False, indent=2) + "\n"), ("report.md", report)):
        path = args.output_dir / filename
        path.write_text(content, encoding="utf-8", newline="\n")
        print(path)


if __name__ == "__main__":
    main()
