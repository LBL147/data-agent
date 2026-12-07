"""Replay the independently approved S9 v2 decision against its frozen evidence."""

import hashlib
import json
import subprocess
from pathlib import Path


DECISION = Path(__file__).with_name("decision.json")
REPO = DECISION.resolve().parents[3]
S5_REPORTS = "eval/reports/S5_PRE_S8_20261203"
APPROVED_PATHS = {f"{S5_REPORTS}/report.md", f"{S5_REPORTS}/summary.json"}
PLACEHOLDER = "<业务库地址>"
VERSION = "s9-acceptance-v2"


def require(condition, detail):
    if not condition:
        raise ValueError(detail)


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def read_relative(relative):
    path = (REPO / relative).resolve()
    require(path.is_relative_to(REPO), f"Evidence path is outside the repository: {relative}")
    return path.read_bytes()


def load_bound_inputs(inputs):
    bound = {}
    for name, entry in inputs.items():
        data = read_relative(entry["path"])
        require(sha256(data) == entry["sha256"], f"Pinned evidence differs: {entry['path']}")
        bound[name] = data
    return bound


def archived_address(original_summary, current_summary):
    original = json.loads(original_summary)["runtime"]["history"]["database"][0]
    redacted = json.loads(current_summary)["runtime"]["history"]["database"][0]
    prefix, separator, suffix = redacted.partition(PLACEHOLDER)
    require(separator and original.startswith(prefix) and original.endswith(suffix),
            "The archived runtime database entry does not align with the redaction")
    address = original[len(prefix):len(original) - len(suffix) if suffix else None]
    require(address and address != PLACEHOLDER, "The archived address is missing")
    return address.encode("utf-8")


def verify_redaction(exception, entry, source_binding, index_sha256, current, address):
    path = exception["path"]
    replacement = exception["replacement"]
    require(exception["provenance_proof"] == source_binding, f"Provenance reference differs: {path}")
    require(index_sha256 == exception["original_sha256"] == entry["original_bytes_from_snapshot_sha256"]
            == entry["historical_index_sha256"], f"Original SHA-256 differs: {path}")
    require(sha256(current) == exception["current_sha256"] == entry["current_file_sha256"]
            == entry["s8_commit_blob_sha256"], f"Redacted SHA-256 differs: {path}")
    require(entry["original_to_current_replacement_exact_bytes"]
            and entry["current_to_original_in_memory_exact_bytes"], f"The provenance proof is incomplete: {path}")
    placeholder = PLACEHOLDER.encode("utf-8")
    require(replacement["placeholder"] == PLACEHOLDER
            and replacement["count"] == entry["replacement_count"] == current.count(placeholder) == 3,
            f"The approved replacement count differs: {path}")

    restored = current.replace(placeholder, address)
    require(restored.count(address) == 3 and restored.replace(address, placeholder) == current
            and sha256(restored) == exception["normalized_sha256"] == entry["normalized_sha256_reversed_in_memory"]
            == index_sha256, f"Exact in-memory restoration differs: {path}")
    old_lines = restored.splitlines(keepends=True)
    new_lines = current.splitlines(keepends=True)
    changed_lines = [i for i, (old, new) in enumerate(zip(old_lines, new_lines), 1) if old != new]
    require(len(old_lines) == len(new_lines) and len(changed_lines) == 3
            and changed_lines == replacement["lines_1_based"] == entry["redacted_lines_1_based"],
            f"The approved replacement positions differ: {path}")
    published = subprocess.check_output(
        ["git", "cat-file", "blob", f"{exception['release_commit']}:{path}"], cwd=REPO
    )
    require(published == current, f"The release blob differs: {path}")


def verify(decision):
    require(decision["decision_version"] == VERSION, "Unexpected decision version")
    require(decision["approval"]["history_provenance_signed_off"], "The provenance review is not signed off")
    approved = {item["path"]: item for item in decision["approved_redactions"]}
    require(set(approved) == APPROVED_PATHS and len(decision["approved_redactions"]) == 2,
            "This decision allows exactly the two approved S5 paths")
    bindings = decision["inputs"]
    sources = load_bound_inputs(bindings)
    require(bindings["original_acceptance"]["path"] == f"{decision['batch']}/acceptance.json",
            "The decision is bound to a different matrix batch")

    original = json.loads(sources["original_acceptance"])
    plan = json.loads(sources["test_plan"])
    results = original["case_results"]
    require(original["accepted"] is False and original["selected_cases_passed"]
            and not original["history_changed_in_batch"], "Original acceptance evidence differs")
    require(len(results) == len(plan["cases"]) == 10 and {case["name"] for case in results} == set(plan["cases"])
            and all(case["passed"] and case["actual"] == case["expected"]
                    and not case["after_stop_starts"] and not case["after_deadline_starts"] for case in results),
            "The pinned batch does not show the complete passing matrix")
    f3_runs = json.loads(sources["f3_individual_verification"])
    matrix_f3 = json.loads(sources["f3_matrix_verification"])
    require(f3_runs["passed"] and len(f3_runs["verified_runs"]) == 3
            and all(run["checks_passed"] for run in f3_runs["verified_runs"])
            and matrix_f3["passed"], "The pinned F3 verification is incomplete")

    index_rows = [json.loads(row) for row in sources["history_index"].splitlines() if row.strip()]
    index = {row["path"]: row["sha256"].casefold() for row in index_rows}
    require(len(index) == len(index_rows) == 341, "Historical index entries differ")
    snapshots = [json.loads(sources[name]) for name in ("history_before", "history_after")]
    archived_hashes = {row["path"]: row["sha256"] for row in snapshots[0]["archive"]}
    require(snapshots[0]["s8_current"] == snapshots[1]["s8_current"]
            and not snapshots[1]["archived_bytes_changed_since_preflight"]
            and not snapshots[1]["s8_changed_since_preflight"], "Recorded history changed during the matrix")
    require(all(sha256(read_relative(path)) == recorded
                for path, recorded in snapshots[1]["s8_current"].items()), "Current S8 evidence differs")

    archive_now = {path: sha256(read_relative(path)) for path in index}
    raw_mismatches = [path for path in index if archive_now[path] != index[path]]
    require(set(raw_mismatches) == APPROVED_PATHS
            and raw_mismatches == original["history_preexisting_mismatches"],
            "There is a missing or unapproved raw SHA-256 mismatch")
    require(archive_now == archived_hashes == {row["path"]: row["sha256"] for row in snapshots[1]["archive"]},
            "Current historic artifact bytes differ from the pinned matrix")
    proof = json.loads(sources["provenance_proof"])
    require(proof["provenance_check"] == "verified_specific_redaction_for_both_files"
            and set(proof["checks"]) == APPROVED_PATHS, "The signed-off provenance scope differs")
    require(proof["history_index"]["sha256"] == bindings["history_index"]["sha256"],
            "The provenance proof refers to a different index")

    address = archived_address(sources["archived_original_summary"], read_relative(f"{S5_REPORTS}/summary.json"))
    for path, exception in approved.items():
        require(exception["release_commit"] == proof["s8_release_commit"], f"Release commit differs: {path}")
        if path.endswith(".json"):
            require(exception["replacement"]["json_pointers"] == proof["summary_changed_json_pointers"],
                    "The approved summary JSON fields differ")
        verify_redaction(exception, proof["checks"][path], bindings["provenance_proof"],
                         index[path], read_relative(path), address)

    status = decision["remote_and_resource_status"]
    require(status == {name: "unknown" for name in proof["remote_and_resource_unknown"]},
            "Remote and resource unknowns differ from the frozen evidence")
    raw = {"raw_byte_matches": len(index) - len(raw_mismatches), "history_entries": len(index),
           "raw_mismatch_paths": raw_mismatches}
    original_result = {"accepted": original["accepted"], **raw}
    versioned_result = {"accepted": True, "functional_cases_passed": len(results),
                        "functional_cases_total": len(plan["cases"]), "f3_individual_passed": len(f3_runs["verified_runs"]),
                        **raw, "approved_redaction_count": len(approved), "unexplained_mismatch_count": 0}
    require(original_result == decision["original_strict_result"] and versioned_result == decision["versioned_result"],
            "Recomputed results differ from the recorded decision")
    return {"decision_version": VERSION, "original_strict_result": original_result,
            "versioned_result": versioned_result, "remote_and_resource_status": status}


if __name__ == "__main__":
    try:
        print(json.dumps(verify(json.loads(DECISION.read_bytes())), ensure_ascii=False, indent=2))
    except (OSError, KeyError, ValueError, subprocess.CalledProcessError) as error:
        raise SystemExit(f"Verification failed: {error}") from None
