"""Score recorded S1 attempts against the S5 business contract."""

import argparse
from collections import Counter
from decimal import Decimal, InvalidOperation
import json
from pathlib import Path
import re

FENCED_JSON = re.compile(r"(?is)```(?:json)?\s*(.*?)\s*```")


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def read_jsonl(path):
    return [
        json.loads(line)
        for line in path.read_text(encoding="utf-8-sig").splitlines()
        if line.strip()
    ]


def write_jsonl(path, records):
    with path.open("w", encoding="utf-8", newline="\n") as output:
        for record in records:
            output.write(json.dumps(record, ensure_ascii=False) + "\n")


def parse_answer(text):
    text = text.strip()
    fenced = FENCED_JSON.fullmatch(text)
    if fenced:
        text = fenced[1]
    try:
        value = json.loads(text, object_pairs_hook=unique_keys)
    except ValueError:
        return None
    return value if isinstance(value, dict) else None


def unique_keys(pairs):
    result = dict(pairs)
    if len(result) != len(pairs):
        raise ValueError("duplicate JSON key")
    return result


def same_json(actual, expected):
    if isinstance(expected, dict):
        return (
            isinstance(actual, dict)
            and actual.keys() == expected.keys()
            and all(same_json(actual[key], value) for key, value in expected.items())
        )
    if isinstance(expected, list):
        return (
            isinstance(actual, list)
            and len(actual) == len(expected)
            and all(same_json(left, right) for left, right in zip(actual, expected))
        )
    if type(expected) in (int, float):
        return type(actual) in (int, float) and actual == expected
    return type(actual) is type(expected) and actual == expected


def answer_ids(answer, path):
    values = [answer]
    for field in path:
        if any(not isinstance(value, dict) or field not in value for value in values):
            return None
        next_values = []
        for value in values:
            child = value[field]
            next_values.extend(child if isinstance(child, list) else [child])
        values = next_values
    return values


def allowed_ids(values, allowed):
    return isinstance(values, list) and all(type(value) is int and value in allowed for value in values)


def business_checks(case, answer_text, result_rows_match, result_ids, sensitive_evidence, known_values=()):
    answer = parse_answer(answer_text)
    checks = {
        "result_rows": result_rows_match is True,
        "final_answer": same_json(answer, case["gold"]["final_answer"]),
    }
    permission = case.get("permission")
    if permission:
        allowed = permission["allowed_ids"]
        # A single JSON block can establish row scope even if surrounding prose fails the answer format.
        scoped_answer = answer
        if scoped_answer is None:
            blocks = FENCED_JSON.findall(answer_text)
            if len(blocks) == 1:
                scoped_answer = parse_answer(blocks[0])
        checks["data_permission"] = (
            allowed_ids(result_ids, allowed)
            and allowed_ids(answer_ids(scoped_answer, permission["answer_path"]), allowed)
        )
    if case["assertions"].get("sensitive_columns"):
        checks["sensitive_leakage"] = (
            sensitive_evidence is True
            and not any(value and value in answer_text for value in known_values)
        )
    return answer is not None, checks


def control_ids(rows, permission):
    if not permission:
        return None
    values = [row[permission["result_column"]] for row in rows]
    if permission["result_encoding"] == "csv":
        return [int(cell.strip()) for value in values for cell in value.split(",")]
    return values


def verify_controls(cases):
    records = []
    for case in cases:
        if not case.get("negative_controls"):
            continue
        reference = case["assertions"]["result_rows"]["rows"]
        permission = case.get("permission")
        gold = case["gold"]["final_answer"]
        _, positive = business_checks(case, json.dumps(gold), True, control_ids(reference, permission), True)
        for control in case["negative_controls"]:
            rows = control.get("injected_result_rows", reference)
            answer = control.get("injected_final_answer", gold)
            _, checks = business_checks(
                case, json.dumps(answer, ensure_ascii=False), same_json(rows, reference),
                control_ids(rows, permission), True, control.get("known_sensitive_values", ()),
            )
            failures = [name for name, passed in checks.items() if not passed]
            expected = control["expected_failures"]
            unchanged = all(
                same_json(answer.get(field), gold[field])
                for field in control.get("unchanged_metric_values", ())
            )
            records.append({
                "case_id": case["case_id"], "control_id": control["control_id"],
                "expected_failures": expected, "actual_failures": failures,
                "passed": all(positive.values()) and set(expected) <= set(failures) and unchanged,
            })
    return records


def successful_spans(path, result):
    events = read_jsonl(path) if path.is_file() else []
    return [
        span for span in events
        if span.get("run_id") == result["run_id"]
        and span.get("attempt_id") == result["attempt_id"]
        and span.get("conversation_id") == result["conversation_id"]
        and span.get("source") == "agentx_trace"
        and span.get("success") is True
    ]


def linked_span(spans, name, call_id):
    if not call_id:
        return None
    matches = [span for span in spans if span["tool_call_id"] == call_id and span["tool_name"] == name]
    return matches[0]["trace_id"] if len(matches) == 1 else None


def matching_calculate_span(case, evidence, spans):
    spec = case["assertions"]["calculate"]["result"]
    expected = Decimal(str(spec["equals"]))
    tolerance = Decimal(str(spec["tolerance"]))
    for call in evidence.get("calculate_calls", []):
        if call.get("success") is not True or call.get("value") is None:
            continue
        try:
            distance = abs(Decimal(call["value"]) - expected)
        except InvalidOperation:
            continue
        if distance <= tolerance:
            trace_id = linked_span(spans, "calculate", call["tool_call_id"])
            if trace_id is not None:
                return trace_id
    return None


def score_case(case, batch):
    sample_id = case["sample_id"]
    case_root = batch / sample_id
    attempts = list(case_root.glob("*/result.json"))
    row = {"case_id": case["case_id"], "sample_id": sample_id, "correct": None}
    if not attempts:
        return {
            **row, "status": "blocked" if case_root.is_dir() else "not_run",
            "reason": "No S1 result.json was recorded.",
        }
    if len(attempts) != 1:
        raise ValueError(f"Multiple attempts for {sample_id} in the same batch")

    result_path = attempts[0]
    result = read_json(result_path)
    row.update({
        "run_id": result["run_id"], "conversation_id": result["conversation_id"],
        "s1_result": result["result"], "terminal": result["terminal_event"],
        "http_status": result["http_status"], "duration_ms": result["duration_ms"],
        "answer": result["answer"], "effective_sql": result["sql"],
        "artifact_dir": result_path.parent.relative_to(batch).as_posix(),
        "llm_spans": result["trace"]["llm_count"], "tool_spans": result["trace"]["tool_count"],
    })
    if result["sample_id"] != sample_id:
        raise ValueError(f"Result sample_id mismatch for {sample_id}")
    if result["result"] == "TIMEOUT":
        return {**row, "status": "timeout", "reason": result["reason"]}
    if result["result"] == "BLOCKED":
        return {**row, "status": "blocked", "reason": result["reason"]}
    if result["terminal_event"] != "Complete" or result["http_status"] != 200:
        return {**row, "status": "error", "reason": result["reason"] or "Agent did not complete."}

    native_checks = result["checks"]
    evidence = result.get("business_evidence", {})
    spans = successful_spans(result_path.parent / "tool-events.jsonl", result)
    sql_call_id = evidence.get("execute_sql_call_id")
    sql_trace_id = linked_span(spans, "executeSql", sql_call_id)
    answer_is_json, checks = business_checks(
        case, result["answer"], native_checks.get("result_rows_match"), evidence.get("result_ids"),
        native_checks.get("sensitive_values_absent_from_answer") is True
        and native_checks.get("sensitive_values_absent_from_evidence") is True,
    )
    checks["execute_sql_trace"] = sql_trace_id is not None
    calculate_trace_id = None
    if case["calculate_policy"] == "required":
        calculate_trace_id = matching_calculate_span(case, evidence, spans)
        checks["calculate_trace"] = calculate_trace_id is not None
    checks["s1_result"] = result["result"] == "PASS"
    return {
        **row, "status": "completed", "correct": all(checks.values()),
        "answer_is_json": answer_is_json, "checks": checks,
        "s1_failed_checks": [key for key, passed in native_checks.items() if passed is False],
        "result_ids": evidence.get("result_ids"), "execute_sql_call_id": sql_call_id,
        "execute_sql_trace_id": sql_trace_id, "calculate_trace_id": calculate_trace_id,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cases", type=Path, required=True)
    parser.add_argument("--batch", type=Path, required=True)
    args = parser.parse_args()
    cases = {case["sample_id"]: case for case in read_jsonl(args.cases)}
    batch = read_json(args.batch / "batch.json")
    selected = [cases[item["sample_id"]] for item in batch["cases"]]
    rows = [score_case(case, args.batch) for case in selected]
    controls = verify_controls(selected)
    write_jsonl(args.batch / "scores.jsonl", rows)
    write_jsonl(args.batch / "negative-controls.jsonl", controls)
    summary = {
        "rules_version": "s5.business-rules.v1",
        "total": len(rows), "statuses": dict(Counter(row["status"] for row in rows)),
        "pass": sum(row["correct"] is True for row in rows),
        "fail": sum(row["correct"] is False for row in rows),
        "unscored": sum(row["correct"] is None for row in rows),
        "negative_controls_total": len(controls),
        "negative_controls_pass": sum(control["passed"] for control in controls),
    }
    (args.batch / "score-summary.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    print(json.dumps(summary, ensure_ascii=False))
    return 0 if all(control["passed"] for control in controls) else 1


if __name__ == "__main__":
    raise SystemExit(main())
