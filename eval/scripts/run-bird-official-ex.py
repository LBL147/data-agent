"""Rescore the frozen S4 predictions with the pinned BIRD Mini-Dev EX evaluator."""

import argparse
import importlib
import importlib.metadata
import json
import os
import re
import sys
import time
from collections import Counter
from hashlib import sha256
from pathlib import Path
from urllib.request import urlopen

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "eval/datasets/bird"
RUN = ROOT / "eval/runs/s4-mini-dev-20"
TARGETS = {"formula_1": ("FORMULA1", 13307), "student_club": ("STUDENT_CLUB", 13308)}
MODES = ("agent", "baseline")
PILOT = {"formula_1": (292, False), "student_club": (310, True)}
LABEL = "BIRD Mini-Dev MySQL 20 题子集 EX"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def json_lines(content):
    return [json.loads(line) for line in content.decode("utf-8-sig").splitlines()]


def write_json(path, record):
    path.write_text(json.dumps(record, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def locked_bytes(path, expected):
    content = path.read_bytes()
    require(sha256(content).hexdigest() == expected.lower(), f"SHA-256 mismatch: {path}")
    return content


def official_sources(manifest):
    comparator = manifest["comparator"]
    commit = comparator["commit"]
    directory = ROOT / "target/bird-mini-dev-official" / commit
    directory.mkdir(parents=True, exist_ok=True)
    source_base = comparator["repository"].replace("github.com", "raw.githubusercontent.com")
    files = {}
    for entry in comparator["files"]:
        name = entry["path"]
        url = f"{source_base}/{commit}/evaluation/{name}"
        path = directory / name
        if not path.exists():
            with urlopen(url, timeout=20) as response:
                content = response.read()
            require(sha256(content).hexdigest() == entry["sha256"].lower(), f"SHA-256 mismatch: {url}")
            path.write_bytes(content)
        locked_bytes(path, entry["sha256"])
        files[name] = {"url": url, "sha256": entry["sha256"].lower()}
    return directory, {**comparator, "files": files}


def align_inputs(manifest):
    dataset = manifest["dataset"]
    require(dataset["dialect"] == "mysql", "Expected a locked MySQL dataset")
    annotation = next(entry for entry in manifest["files"] if entry["role"] == "mysql_annotations")
    gold_rows = json_lines(locked_bytes(ROOT / annotation["local_path"], annotation["sha256"]))
    gold_by_id = {row["question_id"]: row for row in gold_rows}
    require(len(gold_rows) == len(gold_by_id) == annotation["rows"], "Unexpected Gold coverage")

    policy = manifest["subset_policy"]
    subset_entry = policy["subset"]
    subset = json_lines(locked_bytes(ROOT / subset_entry["path"], subset_entry["sha256"]))
    frozen_keys = {(row["db_id"], row["question_id"]) for row in subset}
    expected_keys = {
        (db_id, question_id)
        for db_id, question_ids in policy["question_ids_by_db"].items()
        for question_id in question_ids
    }
    require(
        len(subset) == len(frozen_keys) == 20 and frozen_keys == expected_keys
        and Counter(db_id for db_id, _ in frozen_keys) == dict.fromkeys(TARGETS, 10),
        "Unexpected frozen subset coverage",
    )
    for row in subset:
        gold = gold_by_id[row["question_id"]]
        require(
            all(row[field] == gold[field] for field in ("db_id", "question", "evidence", "difficulty")),
            f"Frozen subset differs from the locked annotation at question {row['question_id']}",
        )

    predictions = (RUN / "results.jsonl").read_bytes()
    aligned = {}
    for row in json_lines(predictions):
        mode, db_id, question_id = row["mode"], row["db_id"], row["question_id"]
        key = (mode, db_id, question_id)
        require(mode in MODES and (db_id, question_id) in frozen_keys and key not in aligned,
                f"Unexpected or duplicate prediction: {key}")
        gold = gold_by_id[question_id]["SQL"]
        for sql in (row["final_sql"], gold):
            require(isinstance(sql, str) and re.match(r"\s*(SELECT|WITH)\b", sql, re.I),
                    f"Expected saved SELECT or WITH SQL: {key}")
        local = read_json(ROOT / row["verification_path"])
        saved = read_json(ROOT / row["result_path"])
        for artifact in (local, saved):
            require(
                all(artifact[field] == row[field] for field in ("run_id", "db_id", "question_id", "final_sql")),
                f"Saved S4 artifacts disagree on prediction: {key}",
            )
        require(local["gold_sql"] == gold and local["correct"] is row["correct"]
                and local["comparator"] == "bird-jdbc-row-set-v1",
                f"Saved local verification disagrees with the batch or locked Gold: {key}")
        aligned[key] = (row, gold)
    require(len(aligned) == 40, "Expected exactly 40 aligned predictions")
    ordered = [
        aligned[(mode, row["db_id"], row["question_id"])]
        for mode in MODES for row in subset
    ]
    return ordered, {
        "dataset": dataset,
        "annotation_sha256": annotation["sha256"].lower(),
        "predictions_sha256": sha256(predictions).hexdigest(),
        "subset_sha256": subset_entry["sha256"].lower(),
        "question_ids_by_db": policy["question_ids_by_db"],
        "predictions": len(aligned),
    }


def read_targets(pymysql):
    connections = {}
    metadata = {}
    for db_id, (prefix, port) in TARGETS.items():
        env_key = f"BIRD_EVAL_{prefix}_DB_PASSWORD_FILE"
        require(os.environ.get(env_key), f"Set {env_key} to the existing bird_ro password file")
        password = Path(os.environ[env_key]).read_text(encoding="utf-8-sig").rstrip("\r\n")
        require(password, f"Empty password file: {env_key}")
        settings = dict(host="127.0.0.1", port=port, user="bird_ro", password=password,
                        database=db_id, connect_timeout=8, read_timeout=40, write_timeout=10)
        with pymysql.connect(**settings) as connection, connection.cursor() as cursor:
            cursor.execute("SELECT DATABASE(), CURRENT_USER(), VERSION(), @@session.sql_mode")
            name, user, version, sql_mode = cursor.fetchone()
            cursor.execute("SHOW GRANTS FOR CURRENT_USER")
            grants = [grant for (grant,) in cursor.fetchall()]
        require(name == db_id and user == "bird_ro@%" and set(grants) == {
            "GRANT USAGE ON *.* TO `bird_ro`@`%`",
            f"GRANT SELECT ON `{db_id}`.* TO `bird_ro`@`%`",
        }, f"Unexpected database identity or privileges at {db_id}")
        metadata[db_id] = dict(host=settings["host"], port=port, current_user=user,
                               mysql_version=version, sql_mode=sql_mode, grants=grants)
        connections[db_id] = settings
    return connections, metadata


class OfficialEx:
    def __init__(self, pymysql, upstream, utils, targets):
        self.pymysql = pymysql
        self.upstream = upstream
        self.utils = utils
        self.targets = targets

    def score(self, db_id, prediction, gold, index, timeout):
        phase = "connection"
        connection = None
        fetched = {}
        error = None
        upstream_timeout = self.upstream.func_timeout
        upstream_connect = self.utils.connect_db

        class ObservedCursor(self.pymysql.cursors.Cursor):
            def execute(self, sql, args=None):
                nonlocal phase
                phase = "gold" if "prediction" in fetched else "prediction"
                return super().execute(sql, args)

            def fetchall(self):
                rows = super().fetchall()
                fetched[phase] = rows
                return rows

        def connect(dialect, target):
            nonlocal connection
            require(dialect == "MySQL" and target == db_id, "Unexpected evaluator target")
            connection = self.pymysql.connect(**self.targets[target], cursorclass=ObservedCursor)
            return connection

        def observe_timeout(seconds, fn, args):
            nonlocal error
            try:
                return upstream_timeout(seconds, fn, args=args)
            except self.upstream.FunctionTimedOut:
                error = {"kind": "timeout", "phase": phase, "message": f"EX pair exceeded {seconds:g}s"}
                raise
            except Exception as exc:
                kind = "comparison_error" if len(fetched) == 2 else "execution_error"
                error = {"kind": kind, "phase": "comparison" if len(fetched) == 2 else phase,
                         "type": type(exc).__name__, "message": str(exc)}
                if isinstance(exc, self.pymysql.MySQLError) and exc.args and isinstance(exc.args[0], int):
                    error["mysql_code"] = exc.args[0]
                raise

        self.utils.connect_db = connect
        self.upstream.func_timeout = observe_timeout
        start = time.monotonic()
        try:
            verdict = self.upstream.execute_model(prediction, gold, db_id, index, timeout, "MySQL")
        finally:
            self.utils.connect_db = upstream_connect
            self.upstream.func_timeout = upstream_timeout
            if connection is not None and connection.open:
                connection.close()
        require(verdict["sql_idx"] == index and verdict["res"] in (0, 1), "Invalid upstream verdict")
        correct = bool(verdict["res"])
        status = error["kind"] if error else ("match" if correct else "result_mismatch")
        require(not (error and correct), "Upstream EX returned success after failure")
        return {
            "official_correct": correct,
            "official_res": verdict["res"],
            "status": status,
            "error": error,
            "duration_ms": round((time.monotonic() - start) * 1000),
            "row_counts": {key: len(rows) for key, rows in fetched.items()},
        }, fetched


def score_saved(scorer, row, gold, index, timeout):
    result, fetched = scorer.score(row["db_id"], row["final_sql"], gold, index, timeout)
    same = result["official_correct"] == row["correct"]
    result.update(
        mode=row["mode"], db_id=row["db_id"], question_id=row["question_id"],
        local_correct=row["correct"], agreement=same,
        local_run_id=row["run_id"], local_verification_path=row["verification_path"],
    )
    if result["status"] == "result_mismatch":
        pred, gold_rows = set(fetched["prediction"]), set(fetched["gold"])
        result["difference_evidence"] = {
            "only_prediction_count": len(pred - gold_rows),
            "only_gold_count": len(gold_rows - pred),
            "only_prediction_examples": sorted(map(repr, pred - gold_rows))[:3],
            "only_gold_examples": sorted(map(repr, gold_rows - pred))[:3],
        }
    return result


def pilot(scorer, aligned, timeout, output):
    real = []
    for db_id, (question_id, _) in PILOT.items():
        row, gold = next(
            (row, gold) for row, gold in aligned
            if (row["mode"], row["db_id"], row["question_id"]) == ("agent", db_id, question_id)
        )
        real.append(score_saved(scorer, row, gold, len(real), timeout))
    controls = []
    for name, prediction, gold, seconds, expected, phase, code in (
        ("prediction_error", "SELECT __s4_ex_missing_column__", "SELECT 1",
         timeout, "execution_error", "prediction", 1054),
        ("gold_error", "SELECT 1", "SELECT __s4_ex_missing_column__",
         timeout, "execution_error", "gold", 1054),
        ("pair_timeout", "SELECT 1", "SELECT SLEEP(8)", 4, "timeout", "gold", None),
        ("recovery", "SELECT 1 UNION ALL SELECT 1", "SELECT 1",
         timeout, "match", None, None),
    ):
        result, _ = scorer.score("formula_1", prediction, gold, len(controls), seconds)
        error = result["error"] or {}
        controls.append({
            **result, "case": name, "db_id": "formula_1", "prediction": prediction, "gold": gold,
            "timeout_seconds": seconds, "passed": (
                result["status"] == expected and result["official_res"] == int(expected == "match")
                and error.get("phase") == phase and error.get("mysql_code") == code
            ),
        })
    passed = all(
        result["status"] in ("match", "result_mismatch")
        and result["official_correct"] == PILOT[result["db_id"]][1]
        for result in real
    ) and all(result["passed"] for result in controls)
    write_json(output / "pilot.json", {
        "status": "passed" if passed else "failed",
        "real_trials": real,
        "real_trial_counts": {"correct": sum(row["official_res"] for row in real), "total": len(real)},
        "controls": controls,
    })
    require(passed, "EX pilot failed; inspect pilot.json")


def counts(rows):
    correct = sum(row["official_res"] for row in rows)
    return {"correct": correct, "total": len(rows), "ex": correct / len(rows),
            "local_correct": sum(row["local_correct"] is True for row in rows),
            "local_agreement": sum(row["agreement"] for row in rows),
            "status_counts": dict(Counter(row["status"] for row in rows))}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check-inputs", action="store_true", help="Verify pinned code and input alignment only")
    parser.add_argument("--output-dir", type=Path, default=RUN / "official-ex")
    args = parser.parse_args()
    manifest = read_json(DATA / "manifest.json")
    aligned, audit = align_inputs(manifest)
    sources, comparator = official_sources(manifest)
    print(f"Aligned {audit['predictions']} predictions, 20 per mode and 10 per database per mode.", flush=True)
    if args.check_inputs:
        print(json.dumps({**audit, "official_evaluator": comparator}, indent=2, ensure_ascii=False))
        return

    sys.path.insert(0, str(sources))
    pymysql = importlib.import_module("pymysql")
    upstream = importlib.import_module("evaluation_ex")
    utils = importlib.import_module("evaluation_utils")
    connections, targets = read_targets(pymysql)
    scorer = OfficialEx(pymysql, upstream, utils, connections)
    timeout = comparator["timeout_seconds"]
    output = args.output_dir
    output.mkdir(parents=True, exist_ok=True)
    pilot(scorer, aligned, timeout, output)
    print("Pilot passed: two locked questions and four MySQL controls.", flush=True)
    results = [
        score_saved(scorer, row, gold, index, timeout)
        for index, (row, gold) in enumerate(aligned)
    ]
    connection_failed = any(
        row["error"] and (row["error"]["phase"] == "connection"
                          or row["error"].get("mysql_code") in (2003, 2006, 2013))
        for row in results
    )
    result_file = output / ("failed-results.jsonl" if connection_failed else "results.jsonl")
    result_file.write_text(
        "".join(json.dumps(row, ensure_ascii=False) + "\n" for row in results), encoding="utf-8",
    )
    require(not connection_failed, "MySQL connection failure; see failed-results.jsonl")
    summary = {
        "schema_version": "s4.bird-official-ex.v1",
        "status": "completed",
        "label": LABEL,
        "run_id": RUN.name,
        "inputs": audit,
        "official_evaluator": {key: value for key, value in comparator.items() if key != "status"},
        "runtime": {"python": sys.version.split()[0], "targets": targets, "dependencies": {
            package: importlib.metadata.version(package)
            for package in ("PyMySQL", "func-timeout", "psycopg2-binary")
        }},
        "groups": {},
        "comparison": {
            "local_comparator": "bird-jdbc-row-set-v1",
            "agree": sum(row["agreement"] for row in results),
            "total": len(results),
            "differences": [row for row in results if not row["agreement"]],
        },
        "results_file": result_file.name,
        "pilot_file": "pilot.json",
        "reproduce_command": "python eval/scripts/run-bird-official-ex.py",
    }
    for mode in MODES:
        group = [row for row in results if row["mode"] == mode]
        summary["groups"][mode] = {**counts(group), "by_db": {
            db_id: counts([row for row in group if row["db_id"] == db_id]) for db_id in TARGETS
        }}
        print(f"{mode}: {summary['groups'][mode]['correct']}/20", flush=True)
    write_json(output / "summary.json", summary)
    print(f"Agreement: {summary['comparison']['agree']}/40", flush=True)


if __name__ == "__main__":
    main()
