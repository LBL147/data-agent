"""Run the S6 single-answer Judge against confirmed offline references."""

import argparse
from datetime import datetime, timezone
from hashlib import sha256
import json
import os
from pathlib import Path
import re
import time
from urllib.error import HTTPError
from urllib.request import Request, urlopen

import yaml


ROOT = Path(__file__).resolve().parents[2]
JUDGE = ROOT / "eval" / "judge"
RUBRIC = JUDGE / "rubric.yaml"
MATERIALS = JUDGE / "cases.jsonl"
REFERENCES = JUDGE / "references.jsonl"
APPLICATION = ROOT / "src" / "main" / "resources" / "application.yml"
INPUT_FIELDS = ("question", "answer", "evidence")
STABILITY_BASELINES = {
    "s6-cal-08": "recheck",
    "s6-cal-09": "recheck",
    "s6-hold-10": "holdout",
}


def read_jsonl(path):
    return [json.loads(line) for line in path.read_text(encoding="utf-8-sig").splitlines() if line.strip()]


def write_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def fingerprint(path):
    return sha256(path.read_bytes()).hexdigest()


def provider_config():
    config = yaml.safe_load(APPLICATION.read_text(encoding="utf-8-sig"))["spring"]["ai"]["openai"]
    base = config["base-url"].rstrip("/")
    suffix = "/chat/completions" if base.endswith("/v1") else "/v1/chat/completions"
    key = os.environ.get("DASHSCOPE_API_KEY") or config.get("api-key") or ""
    placeholder = re.fullmatch(r"\$\{([A-Za-z_]\w*)(?::([^}]*))?\}", key)
    if placeholder:
        key = os.environ.get(placeholder[1]) or placeholder[2]
    if not key or not base.startswith("https://"):
        raise ValueError("DashScope requires a configured API key and HTTPS endpoint")
    return base + suffix, key


def request_options(rubric):
    return {
        "model": rubric["model"],
        "temperature": rubric["temperature"],
        "enable_thinking": False,
        "response_format": {"type": "json_object"},
        "max_tokens": 768,
    }


def make_request(sample, rubric, endpoint, key):
    visible_id = sha256(sample["case_id"].encode()).hexdigest()[:16]
    item = {field: sample[field] for field in INPUT_FIELDS}
    item.update(case_id=visible_id, model=rubric["model"], rubric_version=rubric["version"])
    system = {name: rubric[name] for name in (
        "instructions", "score_anchors", "dimensions", "verdict_rules", "output_contract"
    )}
    payload = request_options(rubric)
    payload["messages"] = [
        {"role": "system", "content": yaml.safe_dump(system, allow_unicode=True, sort_keys=False, width=200)},
        {"role": "user", "content": json.dumps(item, ensure_ascii=False)},
    ]
    request = Request(endpoint, json.dumps(payload, ensure_ascii=False).encode("utf-8"),
                      {"Content-Type": "application/json"}, method="POST")
    request.add_unredirected_header("Authorization", f"Bearer {key}")
    return request, item


def unique_keys(pairs):
    if len(dict(pairs)) != len(pairs):
        raise ValueError("duplicate JSON keys")
    return dict(pairs)


def reject_constant(value):
    raise ValueError(f"non-JSON constant {value}")


def check_judgment(judgment, item, rubric):
    if not isinstance(judgment, dict):
        return "output must be a JSON object"
    for field in ("case_id", "model", "rubric_version"):
        if judgment.get(field) != item[field]:
            return f"wrong {field}"
    scores = judgment.get("scores")
    if not isinstance(scores, dict) or set(scores) != set(rubric["dimensions"]):
        return "scores must contain the four configured dimensions"
    if any(score is not None and (type(score) is not int or not 0 <= score <= 4) for score in scores.values()):
        return "scores must be integers from 0 to 4 or null"
    if judgment.get("verdict") not in ("pass", "fail", "abstain") or type(judgment.get("severe_fact_error")) is not bool:
        return "invalid verdict or severe_fact_error"
    if not isinstance(judgment.get("reason"), str) or not judgment["reason"].strip():
        return "missing reason"
    evidence = judgment.get("evidence")
    evidence_ids = [entry["id"] for entry in item["evidence"]]
    if not isinstance(evidence, list) or not evidence or any(
        not isinstance(entry, dict) or entry.get("id") not in evidence_ids
        or not isinstance(entry.get("detail"), str) or not entry["detail"].strip()
        for entry in evidence
    ):
        return "missing or invalid evidence citations"
    return None


def score_sample(sample, rubric, endpoint, key):
    request, item = make_request(sample, rubric, endpoint, key)
    try:
        with urlopen(request, timeout=60) as response:
            completion = json.load(response)
        choice = completion["choices"][0]
        raw = choice["message"]["content"]
    except HTTPError as error:
        try:
            code = json.load(error).get("error", {}).get("code")
        except (ValueError, AttributeError):
            code = None
        return {"error": f"HTTP {error.code}", "provider_code": code}
    except (OSError, ValueError, KeyError, IndexError, TypeError) as error:
        return {"error": type(error).__name__}

    data = {
        "raw_output": raw,
        "response_id": completion.get("id"),
        "provider_model": completion.get("model"),
        "provider_fingerprint": completion.get("system_fingerprint"),
        "finish_reason": choice.get("finish_reason"),
        "usage": completion.get("usage"),
    }
    try:
        judgment = json.loads(raw, object_pairs_hook=unique_keys, parse_constant=reject_constant)
    except (ValueError, TypeError):
        return {**data, "json_valid": False, "contract_error": "output is not strict JSON"}
    return {**data, "json_valid": True, "judgment": judgment,
            "contract_error": check_judgment(judgment, item, rubric)}


def load_samples():
    samples = read_jsonl(MATERIALS)
    references = {row["case_id"]: row for row in read_jsonl(REFERENCES)}
    if len(samples) != 20 or len(references) != 20 or {row["case_id"] for row in samples} != references.keys():
        raise ValueError("expected 20 unique samples and matching references")
    if any(row["status"] != "confirmed" for row in references.values()):
        raise ValueError("references must be confirmed before calling the Judge")
    return samples, references


def run_settings(rubric_path, rubric, endpoint):
    return {
        "rubric_version": rubric["version"],
        "evidence_version": rubric["evidence_version"],
        "rubric_sha256": fingerprint(rubric_path),
        "materials_sha256": fingerprint(MATERIALS),
        "references_sha256": fingerprint(REFERENCES),
        "endpoint": endpoint,
        "request_options": request_options(rubric),
    }


def compare(result, reference):
    valid = result.get("json_valid", False) and result.get("contract_error") is None
    judgment = result.get("judgment") if valid else None
    return {
        "case_id": result["case_id"],
        "human": reference["verdict"],
        "judge": judgment["verdict"] if judgment else None,
        "json_valid": result.get("json_valid", False),
        "contract_valid": valid,
        "matches": bool(judgment and judgment["verdict"] == reference["verdict"]),
        "designated_severe": reference["severe_fact_error"],
        "severe_detected": bool(judgment and judgment["verdict"] == "fail" and judgment["severe_fact_error"]),
    }


def summarize(records, samples, references, rubric, phase_dir, phase):
    by_case = {record["case_id"]: record for record in records}
    rows = [compare(by_case.get(sample["case_id"], {"case_id": sample["case_id"]}),
                    references[sample["case_id"]]) for sample in samples]
    metrics = {
        "expected": len(samples),
        "attempted": len(records),
        "valid_json": sum(row["json_valid"] for row in rows),
        "valid_contract": sum(row["contract_valid"] for row in rows),
        "matching_verdicts": sum(row["matches"] for row in rows),
        "designated_severe": sum(row["designated_severe"] for row in rows),
        "missed_severe_fact_errors": sum(row["designated_severe"] and not row["severe_detected"] for row in rows),
    }
    if phase == "holdout":
        gate = rubric["holdout_gate"]
        metrics["passes_numeric_gate"] = (
            metrics["valid_json"] == gate["valid_json"]
            and metrics["matching_verdicts"] >= gate["matching_verdicts"]
            and metrics["missed_severe_fact_errors"] == gate["missed_severe_fact_errors"]
        )
    write_json(phase_dir / "summary.json", {"metrics": metrics, "rows": rows})
    print(json.dumps(metrics, ensure_ascii=False), flush=True)


def run_phase(run_dir, phase, samples, references, rubric_path, rubric, settings, key):
    limits = {
        "calibration": "calibration_initial", "recheck": "calibration_optional_recheck",
        "holdout": "holdout", "stability": "stability",
    }
    if len(samples) != rubric["budget"][limits[phase]]:
        raise ValueError(f"unexpected sample count for {phase}")
    phase_dir = run_dir / phase
    phase_dir.mkdir()
    write_json(phase_dir / "settings.json", settings)
    (phase_dir / "rubric.yaml").write_bytes(rubric_path.read_bytes())
    results = []
    with (phase_dir / "results.jsonl").open("x", encoding="utf-8") as stream:
        for sample in samples:
            started = datetime.now(timezone.utc).isoformat()
            case_id = sample["case_id"]
            with (phase_dir / "attempts.jsonl").open("a", encoding="utf-8") as ledger:
                ledger.write(json.dumps({"case_id": case_id, "started_at": started}) + "\n")
            before = time.monotonic()
            result = score_sample(sample, rubric, settings["endpoint"], key)
            result.update(case_id=case_id, started_at=started, duration_ms=round((time.monotonic() - before) * 1000))
            results.append(result)
            stream.write(json.dumps(result, ensure_ascii=False) + "\n")
            stream.flush()
            comparison = compare(result, references[case_id])
            status = result.get("error") or result.get("contract_error") or comparison["judge"]
            print(f"{case_id}: {status}", flush=True)
            if result.get("error") in {"HTTP 400", "HTTP 401", "HTTP 403", "HTTP 404"}:
                break
    summarize(results, samples, references, rubric, phase_dir, phase)
    return 0 if len(results) == len(samples) else 2


def load_stability_baselines(run_dir, settings):
    baseline_results = {}
    for phase in dict.fromkeys(STABILITY_BASELINES.values()):
        phase_dir = run_dir / phase
        if json.loads((phase_dir / "settings.json").read_text(encoding="utf-8")) != settings:
            raise ValueError(f"{phase} does not match the frozen settings")
        for item in read_jsonl(phase_dir / "results.jsonl"):
            case_id = item["case_id"]
            if STABILITY_BASELINES.get(case_id) == phase and item.get("json_valid") and item.get("contract_error") is None:
                baseline_results[case_id] = item["judgment"]
    if baseline_results.keys() != STABILITY_BASELINES.keys():
        raise ValueError("all stability samples require a valid frozen baseline")
    return baseline_results


def save_stability_comparison(run_dir, baselines):
    phase_dir = run_dir / "stability"
    results = {row["case_id"]: row for row in read_jsonl(phase_dir / "results.jsonl")}
    rows = []
    for case_id, phase in STABILITY_BASELINES.items():
        previous = baselines[case_id]
        result = results.get(case_id, {})
        current = result.get("judgment") if result.get("json_valid") and result.get("contract_error") is None else None
        rows.append({
            "case_id": case_id, "baseline_phase": phase, "before": previous, "after": current,
            "verdict_changed": previous["verdict"] != current["verdict"] if current else None,
            "severe_flag_changed": previous["severe_fact_error"] != current["severe_fact_error"] if current else None,
            "changed_dimensions": [name for name, score in previous["scores"].items()
                                   if score != current["scores"][name]] if current else None,
        })
    write_json(phase_dir / "comparison.json", rows)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--run-dir", type=Path, required=True)
    parser.add_argument("--phase", choices=("calibration", "recheck", "freeze", "holdout", "stability"), required=True)
    args = parser.parse_args()
    run_dir = args.run_dir
    frozen_rubric = run_dir / "frozen-rubric.yaml"
    frozen_settings = run_dir / "frozen-settings.json"
    samples, references = load_samples()
    uses_frozen_settings = args.phase in {"holdout", "stability"}
    rubric_path = frozen_rubric if uses_frozen_settings else RUBRIC
    rubric = yaml.safe_load(rubric_path.read_text(encoding="utf-8"))
    endpoint, key = provider_config()
    settings = run_settings(rubric_path, rubric, endpoint)
    run_dir.mkdir(parents=True, exist_ok=True)

    if uses_frozen_settings:
        if json.loads(frozen_settings.read_text(encoding="utf-8")) != settings:
            raise ValueError("frozen settings or input files changed")
    elif frozen_rubric.exists():
        raise ValueError("a rubric is already frozen for this run")
    if args.phase in {"freeze", "recheck"}:
        initial = read_jsonl(run_dir / "calibration" / "results.jsonl")
        if len(initial) != rubric["budget"]["calibration_initial"]:
            raise ValueError("initial calibration has not run on all samples")
    if args.phase == "freeze":
        tested = [run_dir / "calibration", run_dir / "recheck"]
        if not any((phase / "settings.json").exists()
                   and json.loads((phase / "settings.json").read_text(encoding="utf-8")) == settings
                   and len(read_jsonl(phase / "results.jsonl")) == rubric["budget"]["calibration_initial"]
                   for phase in tested):
            raise ValueError("freeze settings that were used for a complete calibration round")
        with frozen_rubric.open("xb") as output:
            output.write(rubric_path.read_bytes())
        write_json(frozen_settings, settings)
        print(f"Frozen {rubric['version']} for holdout.")
        return 0

    if args.phase == "stability":
        baselines = load_stability_baselines(run_dir, settings)
        by_case = {sample["case_id"]: sample for sample in samples}
        selected = [by_case[case_id] for case_id in STABILITY_BASELINES]
        exit_code = run_phase(run_dir, args.phase, selected, references, rubric_path, rubric, settings, key)
        save_stability_comparison(run_dir, baselines)
        return exit_code

    split = "holdout" if args.phase == "holdout" else "calibration"
    selected = [sample for sample in samples if sample["split"] == split]
    return run_phase(run_dir, args.phase, selected, references, rubric_path, rubric, settings, key)


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError) as error:
        raise SystemExit(str(error)) from None
