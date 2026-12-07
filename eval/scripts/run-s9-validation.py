"""Run the S9 acceptance fixtures with the existing BIRD Runner and fixed limits."""

import argparse
import hashlib
import json
import os
import secrets
import select
import shutil
import socket
import socketserver
import subprocess
import sys
import threading
import time
from contextlib import ExitStack, contextmanager
from datetime import datetime, timedelta, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

import pymysql


REPO = Path(__file__).resolve().parents[2]
RUNS = REPO / "eval/runs"
BIRD_PORTS = {"formula_1": 13307, "student_club": 13308}
HOST = "127.0.0.1"
MYSQL = Path("C:/Program Files/MySQL/MySQL Server 8.0")
JDK = Path("C:/Program Files/Java/jdk-21")
MAVEN_PROFILE = "-Ps9-eval"
WINDOWS_NO_WINDOW = getattr(subprocess, "CREATE_NO_WINDOW", 0)
LOCAL_TIME = timezone(timedelta(hours=8))
ARCHIVE_INDEX = RUNS / "S8-full-regression-20261205-4217f79/history-fingerprints.jsonl"

DIRECT_SQL = """SELECT ROUND(AVG(CASE WHEN t.positionOrder = 1 THEN 0 ELSE 100 END),2)
FROM results t
WHERE t.driverId IN (SELECT driverId FROM drivers WHERE forename='Lewis' AND surname='Hamilton')
AND t.raceId IN (SELECT raceId FROM races WHERE year>=2010)"""
MULTI_SQL = """SELECT e.event_name,e.location,
(SELECT COUNT(a.link_to_member) FROM attendance a WHERE a.link_to_event=e.event_id) AS attended
FROM event e WHERE e.type='Budget'"""
BAD_COLUMN = "SELECT s9_missing_column FROM event"
BAD_TABLE = "SELECT event_id FROM s9_missing_table"
VALID_SQL = "SELECT event_id FROM event WHERE type='Budget'"

# The aggregate consumes a single worker on a small synthetic table. It uses a regular
# read-only expression and produces one result row. The lab alone has a 25 s fallback.
SLOW_SELECT = (
    "SELECT SUM(CRC32(SHA2(REPEAT(CONCAT('s9-timeout-row-', probe_id), 65536),512))) "
    "AS {marker} FROM s9_timeout_probe"
)

SEED = """
CREATE DATABASE formula_1;
CREATE DATABASE student_club;
CREATE TABLE formula_1.drivers (driverId INT PRIMARY KEY, forename VARCHAR(40), surname VARCHAR(40));
CREATE TABLE formula_1.races (raceId INT PRIMARY KEY, year INT NOT NULL);
CREATE TABLE formula_1.results (resultId INT PRIMARY KEY, driverId INT, raceId INT, positionOrder INT NOT NULL);
INSERT INTO formula_1.drivers VALUES (1,'Lewis','Hamilton'),(2,'Fixture','Driver');
INSERT INTO formula_1.races VALUES (1,2009),(2,2010),(3,2014),(4,2020);
INSERT INTO formula_1.results VALUES (1,1,1,2),(2,1,2,1),(3,1,3,3),(4,1,4,2),(5,2,3,1);
CREATE TABLE student_club.event (event_id VARCHAR(10) PRIMARY KEY, event_name VARCHAR(80), location VARCHAR(80), type VARCHAR(30));
CREATE TABLE student_club.attendance (attendance_id INT PRIMARY KEY, link_to_event VARCHAR(10), link_to_member VARCHAR(10));
INSERT INTO student_club.event VALUES ('e1','Fall Budget Review','Hall A','Budget'),
 ('e2','Spring Budget Review','Hall B','Budget'),('e3','Other Event','Hall C','Social');
INSERT INTO student_club.attendance VALUES (1,'e1','m1'),(2,'e1','m2'),(3,'e1','m2'),(4,'e1',NULL),(5,'e3','m1');
CREATE TABLE formula_1.s9_digit (n INT PRIMARY KEY);
INSERT INTO formula_1.s9_digit VALUES (0),(1),(2),(3),(4),(5),(6),(7),(8),(9);
CREATE TABLE formula_1.s9_timeout_probe (probe_id INT PRIMARY KEY);
INSERT INTO formula_1.s9_timeout_probe
 SELECT 1+a.n+10*b.n+100*c.n+1000*d.n+10000*e.n FROM formula_1.s9_digit a
 CROSS JOIN formula_1.s9_digit b CROSS JOIN formula_1.s9_digit c
 CROSS JOIN formula_1.s9_digit d CROSS JOIN formula_1.s9_digit e;
"""

# Model counts are logical / HTTP sends / peer receipts, before any observed facts.
CASES = {
    "f1-repeat": dict(question=310, db="student_club", group="sample", terminal="repeated_sql_error",
                      rounds=3, requests=3, tools=3, attempts=3, retries=0),
    "n2-after-fuse": dict(question=310, db="student_club", group="sample", terminal="submitted",
                         rounds=3, requests=3, tools=2, attempts=1, retries=0, score=True),
    "f2-force-count": dict(question=241, db="formula_1", group="sample", terminal="model_calls_exhausted",
                          rounds=8, requests=9, tools=7, attempts=0, retries=0, force="rejected", observe=11_500),
    "f3-sql-timeout": dict(question=241, db="formula_1", group="sample", terminal="sql_timeout",
                          rounds=1, requests=1, tools=1, attempts=3, retries=2,
                          marker="s9_timeout_f3", interrupt="twice"),
    "n1-direct": dict(question=241, db="formula_1", group="sample", terminal="submitted",
                      rounds=1, requests=1, tools=0, attempts=0, retries=0, score=True),
    "force-allowed": dict(question=241, db="formula_1", group="contrast", terminal="submitted",
                          rounds=8, requests=9, tools=7, attempts=0, retries=0, force="sent"),
    "force-deadline": dict(question=241, db="formula_1", group="contrast", terminal="question_timeout",
                           rounds=8, requests=8, tools=7, attempts=0, retries=0, force="rejected", queue=True),
    "reset-contrast": dict(question=310, db="student_club", group="control", terminal="submitted",
                           rounds=7, requests=7, tools=6, attempts=6, retries=0,
                           pattern=[1, 2, 1, 1, 0, 1]),
    "model-absolute": dict(question=241, db="formula_1", group="control", terminal="model_timeout",
                           rounds=1, requests=1, tools=0, attempts=0, retries=0, observe=2_400),
    "jdbc-retry-low-slack": dict(question=241, db="formula_1", group="control", terminal="jdbc_time_insufficient",
                                rounds=1, requests=1, tools=1, attempts=1, retries=0,
                                marker="s9_timeout_low_slack", interrupt="late"),
}
PRIMARY_CASES = tuple(CASES)
CASES.update({
    "sql-timeout-direct": dict(question=241, db="formula_1", group="supplement", terminal="sql_timeout",
                               rounds=1, requests=1, tools=1, attempts=1, retries=0,
                               marker="s9_timeout_direct", interrupt="observe"),
    "sql-signal-retries": dict(question=241, db="formula_1", group="supplement", terminal="sql_timeout",
                               rounds=1, requests=1, tools=1, attempts=3, retries=2,
                               marker="s9_timeout_signal", interrupt="release_after_two_signals"),
    "sql-signal-low-slack": dict(question=241, db="formula_1", group="supplement", terminal="jdbc_time_insufficient",
                                 rounds=2, requests=2, tools=2, attempts=1, retries=0,
                                 marker="s9_low_slack_signal", interrupt="observe", signal=True),
})
SIGNAL_FUNCTION = """
CREATE FUNCTION formula_1.s9_fixture_gate(row_id INT) RETURNS INT
NOT DETERMINISTIC READS SQL DATA SQL SECURITY INVOKER
BEGIN
    DECLARE active_fault INT;
    SELECT enabled INTO active_fault FROM formula_1.s9_fault_state WHERE fixture_id = 1;
    IF active_fault = 1 THEN
        SIGNAL SQLSTATE '40001' SET MYSQL_ERRNO = 1213, MESSAGE_TEXT = 'S9 fixture transient error';
    END IF;
    RETURN row_id IS NOT NULL;
END
"""


def stamp():
    return {"at": datetime.now(LOCAL_TIME).isoformat(), "wall_ms": time.time_ns() // 1_000_000,
            "monotonic_ns": time.monotonic_ns()}


def save(path, value):
    with path.open("x", encoding="utf-8") as file:
        json.dump(value, file, ensure_ascii=False, indent=2)
        file.write("\n")


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def rows(path):
    if not path.is_file():
        return []
    return [json.loads(line) for line in path.read_text(encoding="utf-8-sig").splitlines() if line.strip()]


class Journal:
    def __init__(self, path):
        self.path = path
        self.path.touch(exist_ok=False)
        self.lock = threading.Lock()
        self.sequence = 0

    def log(self, event, **data):
        with self.lock, self.path.open("a", encoding="utf-8") as file:
            self.sequence += 1
            row = {"sequence": self.sequence, "event": event, **stamp(), **data}
            file.write(json.dumps(row, ensure_ascii=False, default=str) + "\n")
            return row


def check_history(output, before=None):
    verified = []
    for row in rows(ARCHIVE_INDEX):
        path = (REPO / row["path"]).resolve()
        if not path.is_relative_to(REPO):
            raise RuntimeError("Archive fingerprint index points outside the repository")
        actual = hashlib.sha256(path.read_bytes()).hexdigest()
        verified.append({"path": row["path"], "sha256": actual, "expected_sha256": row["sha256"],
                         "matches_archive": actual.casefold() == row["sha256"].casefold()})
    # The original comparison index covers earlier evidence. Also fingerprint the
    # selected 29-question S8 results, traces and scoring artifacts before and after.
    protected = RUNS / "S8-full-regression-20261205-4217f79"
    s8 = [protected / item for item in ("comparison.csv", "comparison.json", "report.md", "supplement-summary-final.json")]
    for item in ("result.json", "trace.jsonl", "tool-events.jsonl", "scores.jsonl"):
        s8.extend(sorted((protected / "comparable").rglob(item)))
    s8.extend(sorted((RUNS / "S8-final-handoff-20261205").glob("*.*")))
    captured = {p.relative_to(REPO).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest() for p in s8 if p.is_file()}
    mismatch = [item["path"] for item in verified if not item["matches_archive"]]
    changed = [] if before is None else sorted(
        key for key in set(captured) | set(before["s8_current"]) if captured.get(key) != before["s8_current"].get(key))
    previous = {} if before is None else {item["path"]: item["sha256"] for item in before["archive"]}
    archived_changes = [] if before is None else sorted(
        item["path"] for item in verified if previous.get(item["path"]) != item["sha256"])
    report = {"archived_index_entries": len(verified), "archive_mismatches": mismatch, "archive": verified,
              "s8_current": captured, "s8_changed_since_preflight": changed,
              "archived_bytes_changed_since_preflight": archived_changes}
    save(output, report)
    if not verified or archived_changes or changed:
        raise RuntimeError("Historical evidence changed during this experiment. See " + str(output))
    return report


def expect_free(port):
    with socket.socket() as sock:
        if hasattr(socket, "SO_EXCLUSIVEADDRUSE"):
            sock.setsockopt(socket.SOL_SOCKET, socket.SO_EXCLUSIVEADDRUSE, 1)
        sock.bind((HOST, port))


class DatabaseRelay(socketserver.BaseRequestHandler):
    def handle(self):
        with socket.create_connection((HOST, BIRD_PORTS["formula_1"]), timeout=2) as upstream:
            upstream.settimeout(None)
            peers = {self.request: upstream, upstream: self.request}
            while True:
                ready, _, _ = select.select(list(peers), [], [], 5)
                for conn in ready:
                    data = conn.recv(64 * 1024)
                    if not data:
                        return
                    peers[conn].sendall(data)


class LocalRelay(socketserver.ThreadingTCPServer):
    daemon_threads = True

    def server_bind(self):
        if hasattr(socket, "SO_EXCLUSIVEADDRUSE"):
            self.socket.setsockopt(socket.SOL_SOCKET, socket.SO_EXCLUSIVEADDRUSE, 1)
        super().server_bind()


def connect(port, user, password, db=None):
    return pymysql.connect(host=HOST, port=port, user=user, password=password, database=db,
                           connect_timeout=2, read_timeout=5, write_timeout=3, autocommit=True)


def verify_instance(conn, datadir):
    with conn.cursor() as cursor:
        cursor.execute("SELECT @@port, @@bind_address, @@datadir, VERSION(), @@performance_schema, @@max_execution_time")
        port, address, directory, version, schema, fallback = cursor.fetchone()
        if (port, address, Path(directory).resolve(), schema, fallback) != (
                BIRD_PORTS["formula_1"], HOST, datadir.resolve(), 1, 25_000):
            raise RuntimeError("Database identity or isolation settings do not match the new fixture")
        return {"port": port, "bind_address": address, "datadir": str(Path(directory).resolve()),
                "version": version, "performance_schema": bool(schema), "server_safety_timeout_ms": fallback}


@contextmanager
def lab(root, use_signal=False):
    fixture = root / "fixture"
    fixture.mkdir()
    for port in BIRD_PORTS.values():
        expect_free(port)
    datadir = fixture / "mysql-data"
    binary = MYSQL / "bin/mysqld.exe"
    if not binary.is_file():
        raise RuntimeError("MySQL 8.0 executable is missing")
    common = [str(binary), "--no-defaults", f"--basedir={MYSQL}", f"--datadir={datadir}"]
    with (fixture / "mysql-init.log").open("xb") as output:
        subprocess.run(common + ["--initialize-insecure", "--innodb-buffer-pool-size=64M"],
                       stdout=output, stderr=subprocess.STDOUT, creationflags=WINDOWS_NO_WINDOW,
                       timeout=75, check=True)
    password = secrets.token_hex(24)
    reader_secret = secrets.token_hex(24)
    reader_file = fixture / "bird-ro.password"
    reader_file.write_text(reader_secret + "\n", encoding="ascii")
    seed = fixture / "seed.sql"
    seed.write_text(SEED, encoding="utf-8")
    if use_signal:
        (fixture / "signal-function.sql").write_text(SIGNAL_FUNCTION, encoding="utf-8")
    relay = None
    identity_verified = False
    root_changed = False
    with (fixture / "mysql-process.log").open("xb") as output:
        server = subprocess.Popen(common + [
            f"--port={BIRD_PORTS['formula_1']}", f"--bind-address={HOST}", "--mysqlx=0", "--skip-log-bin",
            "--innodb-buffer-pool-size=64M", "--max-execution-time=25000",
            "--performance-schema=ON", "--performance-schema-consumer-events-statements-history-long=ON",
            "--performance-schema-events-statements-history-long-size=10000",
            f"--log-error={fixture / 'mysql-error.log'}",
            f"--general-log-file={fixture / 'mysql-general.log'}",
        ], stdout=output, stderr=subprocess.STDOUT, creationflags=WINDOWS_NO_WINDOW)
        try:
            for _ in range(45):
                if server.poll() is not None:
                    raise RuntimeError("Isolated mysqld exited during startup")
                try:
                    admin = connect(BIRD_PORTS["formula_1"], "root", "")
                    break
                except pymysql.OperationalError:
                    time.sleep(0.5)
            else:
                raise RuntimeError("Isolated mysqld did not become ready")
            with admin:
                identity = verify_instance(admin, datadir)
                identity_verified = True
                with admin.cursor() as cursor:
                    cursor.execute("ALTER USER 'root'@'localhost' IDENTIFIED BY %s", (password,))
                    root_changed = True
                    for query in SEED.split(";"):
                        if query.strip():
                            cursor.execute(query)
                    cursor.execute("CREATE USER 'bird_ro'@'127.0.0.1' IDENTIFIED BY %s", (reader_secret,))
                    for db in BIRD_PORTS:
                        cursor.execute(f"GRANT SELECT ON {db}.* TO 'bird_ro'@'127.0.0.1'")
                    if use_signal:
                        cursor.execute("CREATE TABLE formula_1.s9_fault_state (fixture_id INT PRIMARY KEY, enabled INT NOT NULL)")
                        cursor.execute("INSERT INTO formula_1.s9_fault_state VALUES (1,1)")
                        cursor.execute(SIGNAL_FUNCTION)
                        cursor.execute("GRANT EXECUTE ON FUNCTION formula_1.s9_fixture_gate TO 'bird_ro'@'127.0.0.1'")
                        cursor.execute("""SELECT SQL_DATA_ACCESS, SECURITY_TYPE FROM information_schema.ROUTINES
                                          WHERE ROUTINE_SCHEMA='formula_1' AND ROUTINE_NAME='s9_fixture_gate'""")
                        if cursor.fetchone() != ("READS SQL DATA", "INVOKER"):
                            raise RuntimeError("The fixture signal routine is not read-only")
                    cursor.execute("SHOW GRANTS FOR 'bird_ro'@'127.0.0.1'")
                    grants = [row[0] for row in cursor.fetchall()]
                    if any(not entry.startswith(("GRANT SELECT ON ", "GRANT USAGE ON "))
                           and not (use_signal and entry.startswith("GRANT EXECUTE ON FUNCTION ")
                                    and "s9_fixture_gate" in entry) for entry in grants):
                        raise RuntimeError("The fixture evaluation account has unexpected grants")
                    if use_signal:
                        cursor.execute("SET GLOBAL general_log = ON")
            relay = LocalRelay((HOST, BIRD_PORTS["student_club"]), DatabaseRelay)
            threading.Thread(target=relay.serve_forever, daemon=True).start()
            for db, port in BIRD_PORTS.items():
                with connect(port, "bird_ro", reader_secret, db) as reader, reader.cursor() as cursor:
                    cursor.execute("SELECT DATABASE(), SUBSTRING_INDEX(CURRENT_USER(),'@',1)")
                    if cursor.fetchone() != (db, "bird_ro"):
                        raise RuntimeError("The read-only target failed its identity check")
                    if db == "formula_1":
                        cursor.execute("EXPLAIN " + SLOW_SELECT.format(marker="s9_ready_explain"))
                        cursor.fetchall()
            save(fixture / "environment.json", {**identity, "mysql_pid": server.pid, "target_ports": BIRD_PORTS,
                 "loopback_relay": {"port": BIRD_PORTS["student_club"], "target_port": BIRD_PORTS["formula_1"]},
                 "read_only_grants": grants, "fixture_data": "synthetic", "provider": "loopback fixture",
                 "read_only_signal_routine": use_signal, "general_log_enabled_after_seeding": use_signal})
            yield datadir, password, reader_file
        finally:
            if relay is not None:
                relay.shutdown()
                relay.server_close()
            if identity_verified and server.poll() is None:
                try:
                    with connect(BIRD_PORTS["formula_1"], "root", password if root_changed else "") as admin:
                        verify_instance(admin, datadir)
                        with admin.cursor() as cursor:
                            cursor.execute("SHUTDOWN")
                except (pymysql.Error, OSError) as error:
                    print("Fixture shutdown via SQL:", type(error).__name__, flush=True)
            if server.poll() is None:
                try:
                    server.wait(timeout=10)
                except subprocess.TimeoutExpired:
                    # This is the Popen child we just created, not a name- or port-based termination.
                    server.terminate()
                    server.wait(timeout=10)
            save(fixture / "shutdown.json", {"mysql_pid": server.pid, "exit_code": server.returncode, **stamp()})


def tool(name, sql=None):
    return {"tool": name, "arguments": {} if sql is None else {"sql": sql}}


def final(sql):
    return {"content": json.dumps({"final_sql": sql}, ensure_ascii=False)}


def action(case, index):
    if case == "f1-repeat" and index <= 3:
        return tool("executeSql", BAD_COLUMN)
    if case == "n2-after-fuse":
        if index == 1:
            return tool("listTables")
        if index == 2:
            return tool("executeSql", MULTI_SQL)
        return final(MULTI_SQL)
    if case == "n1-direct":
        return final(DIRECT_SQL)
    if case in ("f2-force-count", "force-allowed", "force-deadline"):
        if case == "f2-force-count" and index == 1:
            return {"status": 503}
        regular = 9 if case == "f2-force-count" else 8
        return tool("listTables") if index <= regular else final(DIRECT_SQL)
    if case == "model-absolute":
        return {"stream": True}
    if case == "reset-contrast":
        reset_queries = [BAD_COLUMN, BAD_COLUMN, BAD_TABLE, BAD_COLUMN, VALID_SQL, BAD_COLUMN]
        return tool("executeSql", reset_queries[index - 1]) if index <= len(reset_queries) else final(MULTI_SQL)
    if case == "f3-sql-timeout" and index == 1:
        return tool("executeSql", "SELECT SUM(a.probe_id * b.probe_id) AS s9_timeout_f3 "
                    "FROM s9_timeout_probe a JOIN s9_timeout_probe b ON b.probe_id >= a.probe_id")
    if case == "jdbc-retry-low-slack" and index == 1:
        return tool("executeSql", SLOW_SELECT.format(marker=CASES[case]["marker"]))
    if case == "sql-timeout-direct" and index == 1:
        return tool("executeSql", SLOW_SELECT.format(marker=CASES[case]["marker"]))
    if case == "sql-signal-retries" and index == 1:
        return tool("executeSql", "SELECT SUM(a.probe_id * b.probe_id) AS s9_timeout_signal "
                    "FROM (SELECT s9_fixture_gate(1) AS ready LIMIT 1) gate "
                    "JOIN s9_timeout_probe a ON gate.ready = 1 "
                    "JOIN s9_timeout_probe b ON b.probe_id >= a.probe_id")
    if case == "sql-signal-low-slack":
        if index == 1:
            return {**tool("listTables"), "reply_at_ms": 8_000}
        if index == 2:
            return {**tool("executeSql", "SELECT s9_fixture_gate(probe_id) AS s9_low_slack_signal "
                           "FROM s9_timeout_probe WHERE probe_id = 1"), "reply_at_ms": 18_690}
    return {"status": 422, "unexpected": True}


def sse_chunk(index, delta, finish=None):
    value = {"id": f"s9-peer-{index}", "object": "chat.completion.chunk", "model": "deepseek-chat",
             "created": int(time.time()), "choices": [{"index": 0, "delta": delta, "finish_reason": finish}]}
    if finish:
        value["usage"] = {"prompt_tokens": 42, "completion_tokens": 7, "total_tokens": 49}
    return ("data: " + json.dumps(value, ensure_ascii=False) + "\n\n").encode()


class ModelPeer(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def log_message(self, *_):
        return

    def do_POST(self):
        raw = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        with self.server.request_lock:
            self.server.request_count += 1
            index = self.server.request_count
        log = self.server.journal
        with (self.server.output / f"request-{index:03}.json").open("xb") as file:
            file.write(raw)
        forced = b"Agent maximum rounds reached. Tool execution skipped." in raw
        log.log("received", request=index, path=self.path, forced_prompt=forced,
                peer_address=list(self.client_address), bytes=len(raw))
        step = action(self.server.case, index)
        try:
            if "reply_at_ms" in step:
                run_wall = entry_time(self.server.output.parent / "runner.log")
                if run_wall is not None:
                    remaining = (run_wall + step["reply_at_ms"] - time.time_ns() // 1_000_000) / 1000
                    if remaining > 0:
                        time.sleep(remaining)
                    log.log("fixture_reply_released", request=index, target_elapsed_ms=step["reply_at_ms"])
            if "status" in step or self.path != "/chat/completions":
                code = step.get("status", 404)
                body = json.dumps({"error": {"message": "S9 fixture response", "type": "fixture_error"}}).encode()
                self.respond(code, "application/json", body)
                log.log("response_flushed", request=index, status=code, unexpected=step.get("unexpected", False))
            elif step.get("stream"):
                self.sustained(index)
            else:
                delta = {"role": "assistant"}
                if "tool" in step:
                    delta["tool_calls"] = [{"index": 0, "id": f"s9-tool-{index}", "type": "function",
                                           "function": {"name": step["tool"],
                                                        "arguments": json.dumps(step["arguments"])}}]
                    reason = "tool_calls"
                else:
                    delta["content"] = step["content"]
                    reason = "stop"
                body = sse_chunk(index, delta, reason) + b"data: [DONE]\n\n"
                self.respond(200, "text/event-stream", body)
                log.log("response_flushed", request=index, status=200, tool=step.get("tool"), finish=reason)
        except (BrokenPipeError, ConnectionResetError, ConnectionAbortedError) as error:
            log.log("peer_socket_interrupted", request=index, exception=type(error).__name__)
        finally:
            log.log("work_ended", request=index)

    def respond(self, status, mime, body):
        self.send_response(status)
        self.send_header("Content-Type", mime)
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)
        self.wfile.flush()

    def sustained(self, index):
        self.send_response(200)
        self.send_header("Content-Type", "text/event-stream")
        self.send_header("Transfer-Encoding", "chunked")
        self.end_headers()
        deadline = time.monotonic() + 16.5
        index_of_chunk = 0
        while time.monotonic() < deadline:
            try:
                chunk = sse_chunk(index, {"role": "assistant", "content": "."})
                self.wfile.write(f"{len(chunk):x}\r\n".encode() + chunk + b"\r\n")
                self.wfile.flush()
                index_of_chunk += 1
                self.server.journal.log("stream_chunk_flushed", request=index, chunk=index_of_chunk)
            except (BrokenPipeError, ConnectionResetError, ConnectionAbortedError):
                self.server.journal.log("peer_socket_interrupted", request=index, chunks_flushed=index_of_chunk)
                time.sleep(max(0, deadline - time.monotonic()))
                return
            time.sleep(0.20)
        self.wfile.write(b"0\r\n\r\n")
        self.wfile.flush()


class ModelPeerServer(ThreadingHTTPServer):
    def handle_error(self, request, client_address):
        error = sys.exception()
        if isinstance(error, (BrokenPipeError, ConnectionResetError, ConnectionAbortedError)):
            self.journal.log("peer_connection_closed", peer_address=list(client_address),
                             exception=type(error).__name__)
        else:
            super().handle_error(request, client_address)


@contextmanager
def model_peer(case, folder):
    peer_dir = folder / "peer"
    peer_dir.mkdir()
    with ModelPeerServer((HOST, 0), ModelPeer) as server:
        server.case = case
        server.output = peer_dir
        server.journal = Journal(peer_dir / "events.jsonl")
        server.request_lock = threading.Lock()
        server.request_count = 0
        threading.Thread(target=server.serve_forever, daemon=True).start()
        try:
            yield f"http://{HOST}:{server.server_port}"
        finally:
            server.shutdown()


def entry_time(runner_log):
    if runner_log.is_file():
        for line in runner_log.read_text(encoding="utf-8", errors="replace").splitlines():
            if line.startswith("S9_FIXTURE_RUN_ENTERED_MS="):
                return int(line.rsplit("=", 1)[-1])
    return None


def observe_sql(attempt_dir, plan, password, datadir, stop):
    journal = Journal(attempt_dir / "mysql-observer.jsonl")
    marker = plan["marker"].lower()
    interruption = plan["interrupt"]
    active = set()
    observed_threads = set()
    completed = set()
    real_signals = set()
    signal_released = False
    killed = set()
    try:
        with connect(BIRD_PORTS["formula_1"], "root", password) as connection:
            verify_instance(connection, datadir)
            with connection.cursor() as cursor, ExitStack() as restore_settings:
                if interruption == "twice":
                    cursor.execute("SELECT @@GLOBAL.general_log")
                    if not cursor.fetchone()[0]:
                        cursor.execute("SET GLOBAL general_log = ON")
                        restore_settings.callback(cursor.execute, "SET GLOBAL general_log = OFF")
                cursor.execute("SELECT THREAD_ID FROM performance_schema.threads WHERE PROCESSLIST_ID=CONNECTION_ID()")
                observer_id = cursor.fetchone()[0]
                limit = time.monotonic() + 55
                while time.monotonic() < limit:
                    cursor.execute("""SELECT THREAD_ID, PROCESSLIST_ID, PROCESSLIST_INFO
                                      FROM performance_schema.threads
                                      WHERE PROCESSLIST_USER='bird_ro' AND PROCESSLIST_DB='formula_1'
                                        AND PROCESSLIST_COMMAND='Query'""")
                    current = set()
                    for thread, process, sql in cursor.fetchall():
                        if not sql or marker not in sql.lower() or not sql.lstrip().upper().startswith("SELECT "):
                            continue
                        current.add(thread)
                        if thread not in observed_threads:
                            observed_threads.add(thread)
                            journal.log("statement_seen", thread_id=thread, connection_id=process, sql=sql)
                        started = entry_time(attempt_dir / "runner.log") if interruption in ("twice", "late") else None
                        elapsed_ms = None if started is None else time.time_ns() // 1_000_000 - started
                        if interruption == "twice":
                            # Schedule the second F3 disconnect shortly after a whole second. The real
                            # one-second backoff then leaves the driver time to report its rounded timeout.
                            second_due = elapsed_ms is not None and 50 <= elapsed_ms % 1_000 <= 225
                            quota = 2 if second_due else 1
                        else:
                            quota = int(interruption == "late" and elapsed_ms is not None and elapsed_ms >= 18_740)
                        if len(killed) < quota and thread not in killed:
                            # Verify ownership and the marker immediately before acting on this lab connection.
                            cursor.execute("""SELECT PROCESSLIST_USER, PROCESSLIST_DB, PROCESSLIST_INFO
                                              FROM performance_schema.threads WHERE THREAD_ID=%s AND PROCESSLIST_ID=%s""",
                                           (thread, process))
                            identity = cursor.fetchone()
                            if (identity and identity[0:2] == ("bird_ro", "formula_1") and identity[2]
                                    and marker in identity[2].lower() and identity[2].lstrip().upper().startswith("SELECT ")):
                                cursor.execute(f"KILL CONNECTION {int(process)}")
                                killed.add(thread)
                                journal.log("fixture_kill_connection", thread_id=thread, connection_id=process,
                                            runner_started_wall_ms=started)
                    cursor.execute("""SELECT t.THREAD_ID, t.PROCESSLIST_ID, e.EVENT_ID, e.SQL_TEXT
                                      FROM performance_schema.events_statements_current e
                                      JOIN performance_schema.threads t ON e.THREAD_ID=t.THREAD_ID
                                      WHERE t.PROCESSLIST_USER='bird_ro' AND e.END_EVENT_ID IS NULL""")
                    for thread, process, event, sql in cursor.fetchall():
                        if not sql or marker not in sql.lower() or not sql.lstrip().upper().startswith("SELECT "):
                            continue
                        current.add(thread)
                        if thread not in observed_threads:
                            observed_threads.add(thread)
                            journal.log("statement_seen", thread_id=thread, connection_id=process,
                                        event_id=event, source="performance_schema.events_statements_current", sql=sql)
                    for thread in active - current:
                        journal.log("statement_no_longer_active", thread_id=thread)
                    active = current
                    cursor.execute("""SELECT THREAD_ID, EVENT_ID, END_EVENT_ID, SQL_TEXT, MYSQL_ERRNO, RETURNED_SQLSTATE,
                                             TIMER_WAIT, MESSAGE_TEXT
                                      FROM performance_schema.events_statements_history_long
                                      WHERE THREAD_ID<>%s AND END_EVENT_ID IS NOT NULL AND SQL_TEXT LIKE %s""",
                                   (observer_id, f"%{marker}%"))
                    for thread, event, end, sql, errno, state, ticks, message in cursor.fetchall():
                        identity = (thread, event)
                        if (identity not in completed and sql and marker in sql.lower()
                                and sql.lstrip().upper().startswith("SELECT ")):
                            completed.add(identity)
                            journal.log("server_statement_terminal", thread_id=thread, event_id=event,
                                        end_event_id=end, mysql_errno=errno, sql_state=state,
                                        duration_ms=ticks / 1_000_000_000 if ticks is not None else None,
                                        message=message)
                            if state == "40001" and errno == 1213:
                                real_signals.add(identity)
                    if interruption == "release_after_two_signals" and len(real_signals) == 2 and not signal_released:
                        cursor.execute("UPDATE formula_1.s9_fault_state SET enabled=0 WHERE fixture_id=1")
                        signal_released = True
                        journal.log("fixture_stopped_injecting_40001", observed_errors=len(real_signals))
                    if stop.wait(0.06):
                        if not active:
                            break
                        time.sleep(0.04)
    except (pymysql.Error, OSError) as error:
        journal.log("observer_failure", exception=type(error).__name__, detail=str(error))
    finally:
        journal.log("observation_ended", observed_threads=sorted(observed_threads),
                    active_threads_at_end=sorted(active), terminal_events=len(completed))


def maven(env, args, output, seconds=75):
    executable = shutil.which("mvn.cmd") or shutil.which("mvn")
    if not executable or not (JDK / "bin/java.exe").is_file():
        raise RuntimeError("Maven and JDK 21 are required")
    with output.open("xb") as file:
        try:
            result = subprocess.run([executable, "-o", "-B", *args], cwd=REPO, env=env, stdout=file,
                                    stderr=subprocess.STDOUT, timeout=seconds, creationflags=WINDOWS_NO_WINDOW)
            return result.returncode
        except subprocess.TimeoutExpired:
            file.write(b"\nS9 harness timed out waiting for Maven\n")
            return 124


def run_case(root, name, plan, database, previous):
    folder = root / name
    folder.mkdir()
    run_dir = folder / f"s9-q{plan['question']}-{name}-{secrets.token_hex(6)}"
    datadir, db_password, password_file = database
    db = plan["db"]
    observer_stop = threading.Event()
    observer = None
    print("START", name, flush=True)
    if plan.get("signal") or plan.get("interrupt") == "release_after_two_signals":
        with connect(BIRD_PORTS["formula_1"], "root", db_password) as admin:
            verify_instance(admin, datadir)
            with admin.cursor() as cursor:
                cursor.execute("UPDATE formula_1.s9_fault_state SET enabled=1 WHERE fixture_id=1")
    with model_peer(name, folder) as base_url:
        env = os.environ.copy()
        env.pop("DEEPSEEK_API_KEY", None)
        env.update({
            "JAVA_HOME": str(JDK), "PATH": str(JDK / "bin") + os.pathsep + env.get("PATH", ""),
            "BIRD_EVAL_TARGET_ID": "bird-mini-dev/" + db,
            "BIRD_EVAL_JDBC_URL": f"jdbc:mysql://{HOST}:{BIRD_PORTS[db]}/{db}?useSSL=false&allowPublicKeyRetrieval=true",
            "BIRD_EVAL_DB_USER": "bird_ro", "BIRD_EVAL_DB_PASSWORD_FILE": str(password_file),
            "BIRD_EVAL_LLM_API_KEY": "s9-private-fixture", "BIRD_EVAL_LLM_BASE_URL": base_url,
            "BIRD_EVAL_LLM_MODEL": "deepseek-chat",
        })
        args = [MAVEN_PROFILE, "-Dtest=BirdS9ValidationIT", f"-Dbird.question={plan['question']}", f"-Dbird.s9.output={run_dir}",
                f"-Dlogback.configurationFile={root / 'logback.xml'}"]
        if previous is not None and (previous / "result.json").is_file():
            args.append(f"-Dbird.resumeFrom={previous / 'result.json'}")
        if plan.get("queue"):
            args.append("-Dbird.s9.queueForceFinal=true")
        if plan.get("observe"):
            args.append(f"-Dbird.s9.observeMillis={plan['observe']}")
        if name == "f3-sql-timeout":
            args.append("-Dbird.s9.assertDisconnect=true")
        if "marker" in plan:
            observer = threading.Thread(target=observe_sql,
                                        args=(folder, plan, db_password, datadir, observer_stop), daemon=True)
            observer.start()
        args.append("surefire:test")
        save(folder / "launch.json", {"command_args": args, "cwd": str(REPO), "jdbc_url": env["BIRD_EVAL_JDBC_URL"],
                                      "model_base_url": base_url, "run_dir": str(run_dir)})
        try:
            exit_code = maven(env, args, folder / "runner.log")
        finally:
            if observer:
                # Give the independent service-side observer a final poll before ending it.
                time.sleep(0.25)
                observer_stop.set()
                observer.join(timeout=6)
    result_path = run_dir / "result.json"
    grade_exit = None
    if plan.get("score") and result_path.is_file():
        grade_exit = maven(env, [MAVEN_PROFILE, "-Dtest=BirdVerifySqlIT", f"-Dbird.run={result_path}", "surefire:test"],
                           folder / "verification.log")
    result = read_json(result_path) if result_path.is_file() else {}
    print("END", name, "maven", exit_code, result.get("status"), result.get("stop_reason"),
          result.get("counts"), flush=True)
    return {"name": name, "attempt": str(run_dir), "runner_exit_code": exit_code, "verification_exit_code": grade_exit}


STARTS = {
    "model_call_start", "http_send_start", "tool_start", "jdbc_connection_start", "jdbc_attempt_start",
    "jdbc_explain_start", "jdbc_statement_start", "jdbc_result_read_start", "jdbc_retry_wait_start",
}


def inspect_case(root, run):
    name = run["name"]
    plan = CASES[name]
    folder = root / name
    attempt = Path(run["attempt"])
    trace = rows(attempt / "trace.jsonl")
    peer = rows(folder / "peer/events.jsonl")
    mysql = rows(folder / "mysql-observer.jsonl")
    result_path = attempt / "result.json"
    result = read_json(result_path) if result_path.is_file() else {}
    verifications = sorted(attempt.glob("verification-*.json"))
    score = read_json(verifications[0]) if len(verifications) == 1 else None
    terminal = next((item for item in trace if item["event"] == "stop"), None)
    selects = [item for item in mysql if item["event"] == "statement_seen"]
    server_ends = [item for item in mysql if item["event"] == "server_statement_terminal"]
    received = [item for item in peer if item["event"] == "received"]
    forced = [item for item in trace if item.get("purpose") == "forceFinalStream"
              and item["event"] in ("model_call_start", "model_call_rejected")]
    starts = [item for item in trace if item["event"] in STARTS]
    after_stop = [] if terminal is None else [item for item in starts if item["sequence"] > terminal["sequence"]]
    after_deadline = [item for item in starts if item["elapsed_ns"] >= 20_000_000_000]
    actual = {
        "rounds": sum(item["event"] == "framework_round" for item in trace),
        "model": sum(item["event"] == "model_call_start" for item in trace),
        "http_sent": sum(item["event"] == "http_sent" for item in trace),
        "peer_received": len(received),
        "tools": sum(item["event"] == "tool_start" for item in trace),
        "jdbc_attempts": sum(item["event"] == "jdbc_attempt_start" for item in trace),
        "jdbc_retries": sum(item["event"] == "jdbc_attempt_start" and item["attempt"] > 1 for item in trace),
    }
    expected = {"rounds": plan["rounds"], "model": plan["requests"], "http_sent": plan["requests"],
                "peer_received": plan["requests"], "tools": plan["tools"], "jdbc_attempts": plan["attempts"],
                "jdbc_retries": plan["retries"]}
    reason = result.get("stop_reason") or result.get("status")
    problems = []
    if not result or not trace:
        problems.append("缺少正式 result.json 或 Trace")
    if actual != expected:
        problems.append("调用计数与预期不一致")
    if reason != plan["terminal"]:
        problems.append(f"预期终态 {plan['terminal']}，实际 {reason or '未知'}")
    if after_stop or after_deadline:
        problems.append("停止或截止后出现新调用开始")
    if run["runner_exit_code"] != 0:
        problems.append("Runner 进程失败")
    if actual["http_sent"] != len(received):
        problems.append("客户端实发与替身收件计数不一致")
    if result and result.get("budget") != {
            "question_seconds": 20, "framework_rounds": 8, "model_calls": 9,
            "model_request_seconds": 15, "consecutive_sql_errors": 3}:
        problems.append("作答记录中的预算参数与基线不一致")
    if plan.get("score") and (score is None or score.get("correct") is not True):
        problems.append("没有独立评分通过证据")
    if name == "n2-after-fuse":
        first = next(iter(sorted((root / "f1-repeat").glob("s9-*/result.json"))), None)
        if first is None or result.get("resumed_from_run_id") != read_json(first).get("run_id"):
            problems.append("缺少故障后新试次与首个 Run ID 的关联")
    if name == "f1-repeat":
        pattern = [item.get("consecutive_errors") for item in trace if item["event"] == "sql_result"]
        failure = [item for item in trace if item["event"] == "sql_result" and item.get("outcome") == "failure"]
        if pattern != [1, 2, 3] or terminal is None or not failure or terminal["call_id"] != failure[-1]["call_id"]:
            problems.append("未观察到第 3 个同组 SQL 失败关联首个停止")
    if "pattern" in plan:
        pattern = [item.get("consecutive_errors") for item in trace if item["event"] == "sql_result"]
        if pattern != plan["pattern"]:
            problems.append("连续错误重置序列不符")
    if plan.get("force") == "sent":
        if not any(item["event"] == "model_call_start" and item.get("call_number") == 9 for item in forced):
            problems.append("未观察到第 9 次实际模型开始为强制收尾")
        if len([item for item in received if item["forced_prompt"]]) != 1:
            problems.append("替身没有恰好收到一次收尾请求")
    if plan.get("force") == "rejected":
        if not (any(item["event"] == "model_call_rejected" and item.get("reason") == plan["terminal"]
                    for item in forced) and not any(item["forced_prompt"] for item in received)):
            problems.append("未证明收尾到达实际入口并以预期原因拒绝")
    if name in ("f3-sql-timeout", "sql-timeout-direct", "sql-signal-retries"):
        timeout_events = [item for item in trace if item["event"] == "jdbc_failure" and not item.get("will_retry")
                          and item.get("phase") == "jdbc_statement"]
        if not timeout_events or not selects:
            problems.append("缺少真实 Statement 超时或服务端执行证据")
        if name == "f3-sql-timeout" and len([item for item in mysql if item["event"] == "fixture_kill_connection"]) != 2:
            problems.append("没有观察到两次隔离数据库瞬态故障注入")
        if name == "sql-signal-retries" and len([item for item in server_ends if item.get("sql_state") == "40001"]) != 2:
            problems.append("缺少两次真实服务端 40001 终态")
    if name in ("jdbc-retry-low-slack", "sql-signal-low-slack"):
        if not any(item["event"] == "jdbc_retry_wait_rejected" for item in trace):
            problems.append("缺少退避余量不足的拒绝事件")
    if name == "model-absolute":
        if len([item for item in peer if item["event"] == "stream_chunk_flushed"]) < 2:
            problems.append("未证明持续读取期间生效的单请求绝对超时")

    log = (folder / "runner.log").read_text(encoding="utf-8", errors="replace") if (folder / "runner.log").is_file() else ""
    http_ends = [item for item in trace if item["event"] == "http_send_end"]
    log_lines = log.splitlines()
    def pool_events(phrase):
        matches = []
        for item in http_ends:
            request_id = item["call_id"]
            channel_id = request_id.split("-", 1)[0]
            ids = {request_id}
            if sum(str(other["call_id"]).split("-", 1)[0] == channel_id for other in http_ends) == 1:
                ids.add(channel_id)
            for index, line in enumerate(log_lines, 1):
                if phrase in line and any(f"[{key}," in line or f"[{key}]" in line for key in ids):
                    matches.append({"request_id": request_id, "line_number": index, "log": line.strip()})
                    break
        return matches
    returned = pool_events("Channel cleaned")
    closed = pool_events("Channel closed")
    paired_server_ends = []
    for query in selects:
        same_thread = [item for item in server_ends if item["thread_id"] == query["thread_id"]]
        if query.get("event_id") is not None:
            paired_server_ends.extend(item for item in same_thread if item["event_id"] == query["event_id"])
        elif len(same_thread) == 1 and actual["jdbc_attempts"] == 1:
            paired_server_ends.extend(same_thread)
    state = {
        "cancel_signals_sent": [item for item in trace if item["event"] == "cancel_result" and item.get("status") == "signal_sent"],
        "signal_results": [item for item in trace if item["event"] in ("cancel_result", "runner_stop_signal", "jdbc_connection_cancel_signal")],
        "http_local_ends": http_ends,
        "http_pool_returns_correlated": returned,
        "http_channel_closes_correlated": closed,
        "http_pool_return": "observed" if http_ends and len(returned) == len(http_ends) else "unknown",
        "jdbc_resources": [item for item in trace if item["event"] in ("jdbc_resource", "jdbc_pool_cleanup")],
        "mysql_statement_starts": selects,
        "mysql_terminal_events": server_ends,
        "mysql_terminal_events_paired": paired_server_ends,
        "mysql_statements_no_longer_active": [item for item in mysql if item["event"] == "statement_no_longer_active"],
        "server_query_termination": "observed" if selects and len(paired_server_ends) == len(selects) else "unknown",
        "fixture_peer_work_ends": [item for item in peer if item["event"] == "work_ended"],
        "production_provider_work_end": "unknown",
    }
    duration = result.get("duration_ns")
    return {**run, "actual": actual if trace else None, "expected": expected, "terminal": reason,
            "problems": problems, "passed": not problems, "run_id": result.get("run_id"), "stop": terminal,
            "duration_ms": duration / 1_000_000 if duration is not None else None,
            "remaining_ms": max(0, 20_000_000_000 - duration) / 1_000_000 if duration is not None else None,
            "terminal_lag_ms": max(0, duration - 20_000_000_000) / 1_000_000 if duration is not None else None,
            "verification_path": str(verifications[0]) if verifications else None, "verified_correct": None if score is None else score.get("correct"),
            "verification_ms": None if score is None else score.get("duration_ms"),
            "cleanup_observed_ms": result.get("cleanup_observed_ms"),
            "last_start": starts[-1] if starts else None, "after_stop_starts": after_stop,
            "after_deadline_starts": after_deadline, "force_events": forced,
            "mysql_states": state, "artifacts_ms": [item for item in trace if item["event"] == "artifact_write"]}


LOGGING = """<configuration>
<appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
  <encoder><pattern>%date [%thread] %-5level %logger - %msg%n</pattern></encoder>
</appender>
<logger name="reactor.netty.resources.PooledConnectionProvider" level="DEBUG"/>
<logger name="reactor.netty.resources.DefaultPooledConnectionProvider" level="DEBUG"/>
<root level="INFO"><appender-ref ref="CONSOLE"/></root>
</configuration>
"""


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, required=True, help="New directory inside eval/runs")
    parser.add_argument("--cases", nargs="+", choices=CASES, default=list(PRIMARY_CASES),
                        help="Defaults to the five samples and their contrasts")
    parser.add_argument("--previous-batch", type=Path, help="Link rerun cases to their saved S9 results")
    args = parser.parse_args()
    root = args.output.resolve()
    if root == RUNS or not root.is_relative_to(RUNS):
        raise RuntimeError("The experiment directory must be a new directory inside eval/runs")
    previous_cases = {}
    if args.previous_batch is not None:
        previous_batch = args.previous_batch.resolve()
        if not previous_batch.is_relative_to(RUNS):
            raise RuntimeError("The previous batch must be an S9 evidence directory")
        previous_cases = {case["name"]: Path(case["attempt"])
                          for case in read_json(previous_batch / "acceptance.json")["case_results"]}
    root.mkdir()
    save(root / "test-plan.json", {"budget": {"question_seconds": 20, "max_framework_rounds": 8,
         "max_model_calls": 9, "model_request_seconds": 15, "http_read_seconds": 90, "pool_wait_seconds": 5,
         "explain_statement_seconds": 5, "statement_seconds": 30, "jdbc_max_retries": 2,
         "jdbc_retry_states": ["08xxx", "40001"], "jdbc_retry_backoff_ms": [500, 1000],
         "minimum_statement_seconds": 1, "same_sql_errors": 3},
         "cases": {name: CASES[name] for name in args.cases}, "data": "synthetic",
         "model": "loopback HTTP", "ordering": args.cases})
    (root / "logback.xml").write_text(LOGGING, encoding="utf-8")
    before = check_history(root / "history-before.json")
    env = os.environ.copy()
    env.update({"JAVA_HOME": str(JDK), "PATH": str(JDK / "bin") + os.pathsep + env.get("PATH", "")})
    if maven(env, [MAVEN_PROFILE, "-DskipTests", "test-compile"], root / "compile.log") != 0:
        raise RuntimeError("Could not compile Step 3 fixture")
    runs = []
    prior = None
    try:
        with lab(root, use_signal=any(case.startswith("sql-signal") for case in args.cases)) as database:
            print("READY", root, "history entries", before["archived_index_entries"], flush=True)
            for name in args.cases:
                try:
                    run = run_case(root, name, CASES[name], database,
                                   prior if name == "n2-after-fuse" else previous_cases.get(name))
                    runs.append(run)
                    if name == "f1-repeat":
                        prior = Path(run["attempt"])
                except (OSError, RuntimeError, pymysql.Error) as error:
                    save(root / name / "harness-error.json", {"exception": type(error).__name__, "detail": str(error)})
                    print("FAILED", name, error, flush=True)
    finally:
        after = check_history(root / "history-after.json", before)
        result = [inspect_case(root, run) for run in runs]
        passed = (set(args.cases) == set(PRIMARY_CASES) and len(result) == len(PRIMARY_CASES)
                  and all(item["passed"] for item in result) and not after["archive_mismatches"])
        save(root / "acceptance.json", {"accepted": passed, "case_results": result,
                                       "selected_cases_passed": len(result) == len(args.cases) and all(item["passed"] for item in result),
                                       "history_archived_entries_verified": after["archived_index_entries"],
                                       "s8_artifacts_compared": len(after["s8_current"]),
                                       "history_preexisting_mismatches": before["archive_mismatches"],
                                       "history_changed_in_batch": after["archived_bytes_changed_since_preflight"]
                                       + after["s8_changed_since_preflight"]})
        print("ACCEPTANCE", passed, root / "acceptance.json", flush=True)


if __name__ == "__main__":
    main()
