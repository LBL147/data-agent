#!/usr/bin/env python3
"""Read-only acceptance probe for locked BIRD Mini-Dev targets."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import string
import sys
from dataclasses import dataclass
from typing import Any, Callable

PASSWORD_FILE = os.environ.get(
    "BIRD_RO_PASSWORD_FILE", "/run/secrets/bird_ro_password"
)
MANAGEMENT_DB = "dodo_agentx"
BUSINESS_TABLES = {
    "customer",
    "payment",
    "rental",
    "sys_user",
    "user_profile",
}


@dataclass(frozen=True)
class TargetProfile:
    db_id: str
    expected_mysql_version: str
    expected_tables: frozenset[str]
    expected_column_count: int
    expected_fk_count: int
    expected_pk_constraint_count: int
    expected_pk_column_count: int
    absent_peer_databases: tuple[str, ...]
    read_only_user: str = "bird_ro"

    def document(self) -> dict[str, Any]:
        return {
            "db_id": self.db_id,
            "expected_mysql_version": self.expected_mysql_version,
            "expected_table_count": len(self.expected_tables),
            "expected_tables": sorted(self.expected_tables),
            "expected_column_count": self.expected_column_count,
            "expected_foreign_key_count": self.expected_fk_count,
            "expected_primary_key_constraint_count": (
                self.expected_pk_constraint_count
            ),
            "expected_primary_key_column_count": self.expected_pk_column_count,
            "absent_peer_databases": list(self.absent_peer_databases),
            "read_only_user": self.read_only_user,
        }

    def sha256(self) -> str:
        canonical = json.dumps(
            self.document(),
            ensure_ascii=True,
            separators=(",", ":"),
            sort_keys=True,
        )
        return hashlib.sha256(canonical.encode("ascii")).hexdigest()


PROFILES = {
    "formula_1": TargetProfile(
        db_id="formula_1",
        expected_mysql_version="8.4.0",
        expected_tables=frozenset(
            {
                "circuits",
                "constructorResults",
                "constructorStandings",
                "constructors",
                "driverStandings",
                "drivers",
                "lapTimes",
                "pitStops",
                "qualifying",
                "races",
                "results",
                "seasons",
                "status",
            }
        ),
        expected_column_count=94,
        expected_fk_count=19,
        expected_pk_constraint_count=13,
        expected_pk_column_count=17,
        absent_peer_databases=("student_club",),
    ),
    "student_club": TargetProfile(
        db_id="student_club",
        expected_mysql_version="8.4.0",
        expected_tables=frozenset(
            {
                "attendance",
                "budget",
                "event",
                "expense",
                "income",
                "major",
                "member",
                "zip_code",
            }
        ),
        expected_column_count=48,
        expected_fk_count=8,
        expected_pk_constraint_count=8,
        expected_pk_column_count=9,
        absent_peer_databases=("formula_1",),
    ),
}


def require_pymysql() -> Any:
    try:
        import pymysql
    except ImportError as exc:
        raise SystemExit(
            "pymysql is required for a runtime smoke; "
            "--profile-check does not need it"
        ) from exc
    return pymysql


def validate_profiles() -> list[str]:
    errors: list[str] = []
    table_sets: dict[str, frozenset[str]] = {}
    for db_id, profile in PROFILES.items():
        if db_id != profile.db_id:
            errors.append(f"profile key mismatch: {db_id}")
        if not profile.expected_tables:
            errors.append(f"{db_id}: empty table set")
        if profile.expected_column_count < len(profile.expected_tables):
            errors.append(f"{db_id}: impossible column count")
        if profile.expected_fk_count < 0:
            errors.append(f"{db_id}: negative foreign key count")
        if profile.expected_pk_constraint_count < 1:
            errors.append(
                f"{db_id}: primary key constraint count must be positive"
            )
        if profile.expected_pk_constraint_count > len(profile.expected_tables):
            errors.append(f"{db_id}: too many primary key constraints")
        if profile.expected_pk_column_count < profile.expected_pk_constraint_count:
            errors.append(f"{db_id}: too few primary key columns")
        if profile.db_id in profile.absent_peer_databases:
            errors.append(f"{db_id}: profile lists itself as absent peer")
        if MANAGEMENT_DB in profile.absent_peer_databases:
            errors.append(
                f"{db_id}: management database belongs in its own check"
            )
        table_sets[db_id] = profile.expected_tables

    db_ids = sorted(table_sets)
    for index, left in enumerate(db_ids):
        for right in db_ids[index + 1 :]:
            overlap = table_sets[left] & table_sets[right]
            if overlap:
                errors.append(
                    f"{left}/{right}: overlapping tables={sorted(overlap)}"
                )
    return errors


def profile_check() -> int:
    errors = validate_profiles()
    result = {
        "status": "PASS" if not errors else "FAIL",
        "profiles": [
            {
                "profile_sha256": profile.sha256(),
                **profile.document(),
            }
            for _, profile in sorted(PROFILES.items())
        ],
        "management_db": MANAGEMENT_DB,
        "business_tables": sorted(BUSINESS_TABLES),
        "errors": errors,
    }
    print(json.dumps(result, ensure_ascii=False, indent=2, sort_keys=True))
    return 0 if not errors else 2


def read_password() -> str:
    try:
        with open(PASSWORD_FILE, "r", encoding="utf-8") as handle:
            password = handle.read().strip()
    except OSError as exc:
        raise SystemExit(
            f"read-only password file is not readable: {PASSWORD_FILE}"
        ) from exc
    if not 32 <= len(password) <= 128 or any(
        char not in string.hexdigits for char in password
    ):
        raise SystemExit(
            "read-only password file must contain 32-128 hex characters"
        )
    return password


def connect(profile: TargetProfile) -> Any:
    pymysql = require_pymysql()
    return pymysql.connect(
        host="127.0.0.1",
        port=3306,
        user=profile.read_only_user,
        password=read_password(),
        database=profile.db_id,
        charset="utf8mb4",
        autocommit=True,
        connect_timeout=10,
        read_timeout=60,
        write_timeout=60,
    )


def scalar(cur: Any, sql: str, args: Any = None) -> Any:
    cur.execute(sql, args)
    row = cur.fetchone()
    return row[0] if row else None


def fetch_all(cur: Any, sql: str, args: Any = None) -> list[tuple]:
    cur.execute(sql, args)
    return list(cur.fetchall())


def denied(operation: Callable[[], None]) -> dict[str, Any]:
    pymysql = require_pymysql()
    try:
        operation()
    except pymysql.MySQLError as exc:
        code = exc.args[0] if exc.args else None
        message = exc.args[1] if len(exc.args) > 1 else str(exc)
        return {
            "denied": True,
            "error_code": code,
            "message": str(message)[:300],
        }
    return {"denied": False, "error_code": None, "message": None}


def run_smoke(profile: TargetProfile) -> int:
    failures: list[str] = []
    conn = connect(profile)
    try:
        with conn.cursor() as cur:
            database = scalar(cur, "SELECT DATABASE()")
            current_user = scalar(cur, "SELECT CURRENT_USER()")
            version = scalar(cur, "SELECT VERSION()")
            server = {
                "sql_mode": scalar(cur, "SELECT @@GLOBAL.sql_mode"),
                "time_zone": scalar(cur, "SELECT @@GLOBAL.time_zone"),
                "system_time_zone": scalar(cur, "SELECT @@GLOBAL.system_time_zone"),
                "collation_server": scalar(cur, "SELECT @@GLOBAL.collation_server"),
                "character_set_server": scalar(
                    cur, "SELECT @@GLOBAL.character_set_server"
                ),
                "innodb_buffer_pool_size": scalar(
                    cur, "SELECT @@GLOBAL.innodb_buffer_pool_size"
                ),
                "max_connections": scalar(
                    cur, "SELECT @@GLOBAL.max_connections"
                ),
                "log_bin": scalar(cur, "SELECT @@GLOBAL.log_bin"),
                "performance_schema": scalar(
                    cur, "SELECT @@GLOBAL.performance_schema"
                ),
            }
            table_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.TABLES "
                "WHERE TABLE_SCHEMA=%s AND TABLE_TYPE='BASE TABLE'",
                (profile.db_id,),
            )
            column_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                "WHERE TABLE_SCHEMA=%s",
                (profile.db_id,),
            )
            fk_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS "
                "WHERE CONSTRAINT_SCHEMA=%s",
                (profile.db_id,),
            )
            fk_column_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE "
                "WHERE TABLE_SCHEMA=%s AND REFERENCED_TABLE_NAME IS NOT NULL",
                (profile.db_id,),
            )
            pk_constraint_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS "
                "WHERE TABLE_SCHEMA=%s AND CONSTRAINT_TYPE='PRIMARY KEY'",
                (profile.db_id,),
            )
            pk_column_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE "
                "WHERE TABLE_SCHEMA=%s AND CONSTRAINT_NAME='PRIMARY'",
                (profile.db_id,),
            )
            tables = [
                row[0]
                for row in fetch_all(
                    cur,
                    "SELECT TABLE_NAME FROM information_schema.TABLES "
                    "WHERE TABLE_SCHEMA=%s AND TABLE_TYPE='BASE TABLE' "
                    "ORDER BY TABLE_NAME",
                    (profile.db_id,),
                )
            ]
            grants = [row[0] for row in fetch_all(cur, "SHOW GRANTS")]
            databases = [row[0] for row in fetch_all(cur, "SHOW DATABASES")]
            row_counts: dict[str, int] = {}
            checksums: dict[str, Any] = {}
            for table in tables:
                row_counts[table] = int(
                    scalar(
                        cur,
                        f"SELECT COUNT(*) FROM `{profile.db_id}`.`{table}`",
                    )
                )
                cur.execute(
                    f"CHECKSUM TABLE `{profile.db_id}`.`{table}`"
                )
                checksum_row = cur.fetchone()
                checksums[table] = checksum_row[1] if checksum_row else None
            business_tables_absent = (
                scalar(
                    cur,
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                    "WHERE TABLE_SCHEMA=%s AND TABLE_NAME IN "
                    f"({','.join(['%s'] * len(BUSINESS_TABLES))})",
                    (profile.db_id, *sorted(BUSINESS_TABLES)),
                )
                == 0
            )
    finally:
        conn.close()

    def attempt_write() -> None:
        write_conn = connect(profile)
        try:
            with write_conn.cursor() as cur:
                cur.execute("CREATE TABLE `__bird_write_probe` (`id` INT)")
        finally:
            write_conn.close()

    write_probe = denied(attempt_write)
    if not write_probe["denied"]:
        cleanup = connect(profile)
        try:
            with cleanup.cursor() as cur:
                cur.execute("DROP TABLE IF EXISTS `__bird_write_probe`")
        finally:
            cleanup.close()

    def attempt_cross_db() -> None:
        cross_conn = connect(profile)
        try:
            with cross_conn.cursor() as cur:
                cur.execute("SELECT COUNT(*) FROM `mysql`.`user`")
        finally:
            cross_conn.close()

    cross_db_probe = denied(attempt_cross_db)

    select_grants = [
        grant for grant in grants if grant.startswith("GRANT SELECT ON")
    ]
    target_grant = f"`{profile.db_id}`.*"
    grants_select_only = (
        bool(select_grants)
        and all(
            grant.startswith("GRANT SELECT ON")
            or grant.startswith("GRANT USAGE ON *.*")
            for grant in grants
        )
        and all(target_grant in grant for grant in select_grants)
    )
    read_only_account = (
        isinstance(current_user, str)
        and current_user.startswith(f"{profile.read_only_user}@")
    )
    absent_peer_databases = all(
        peer_db not in databases
        for peer_db in profile.absent_peer_databases
    )

    table_count = int(table_count)
    column_count = int(column_count)
    fk_count = int(fk_count)
    fk_column_count = int(fk_column_count)
    pk_constraint_count = int(pk_constraint_count)
    pk_column_count = int(pk_column_count)
    expected_table_count = len(profile.expected_tables)

    checks = {
        f"database_is_{profile.db_id}": database == profile.db_id,
        "mysql_version_matches": version == profile.expected_mysql_version,
        "read_only_account": read_only_account,
        f"table_count_{expected_table_count}": (
            table_count == expected_table_count
        ),
        f"column_count_{profile.expected_column_count}": (
            column_count == profile.expected_column_count
        ),
        f"foreign_key_count_{profile.expected_fk_count}": (
            fk_count == profile.expected_fk_count
        ),
        (
            "primary_key_constraint_count_"
            f"{profile.expected_pk_constraint_count}"
        ): pk_constraint_count == profile.expected_pk_constraint_count,
        f"primary_key_column_count_{profile.expected_pk_column_count}": (
            pk_column_count == profile.expected_pk_column_count
        ),
        "tables_exact": set(tables) == profile.expected_tables,
        "grants_select_only": grants_select_only,
        "write_denied": bool(write_probe["denied"]),
        "cross_db_denied": bool(cross_db_probe["denied"]),
        "management_db_absent": MANAGEMENT_DB not in databases,
        "peer_databases_absent": absent_peer_databases,
        "business_tables_absent": bool(business_tables_absent),
    }
    for name, passed in checks.items():
        if not passed:
            failures.append(name)

    result = {
        "status": "PASS" if not failures else "FAIL",
        "profile": profile.document(),
        "profile_sha256": profile.sha256(),
        "database": database,
        "current_user": current_user,
        "version": version,
        "server": server,
        "table_count": table_count,
        "column_count": column_count,
        "foreign_key_constraint_count": fk_count,
        "foreign_key_column_count": fk_column_count,
        "primary_key_constraint_count": pk_constraint_count,
        "primary_key_column_count": pk_column_count,
        "tables": tables,
        "row_counts": row_counts,
        "checksums": checksums,
        "grants": grants,
        "databases": databases,
        "write_probe": write_probe,
        "cross_db_probe": cross_db_probe,
        "checks": checks,
        "failures": failures,
    }
    print(json.dumps(result, ensure_ascii=False, indent=2, sort_keys=True))
    return 0 if not failures else 2


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Read-only BIRD Mini-Dev target smoke"
    )
    parser.add_argument("--db-id", choices=sorted(PROFILES))
    parser.add_argument(
        "--profile-check",
        action="store_true",
        help="validate locked profiles without importing pymysql or connecting",
    )
    args = parser.parse_args()
    if args.profile_check:
        if args.db_id:
            parser.error("--profile-check cannot be combined with --db-id")
        return profile_check()

    profile = PROFILES[args.db_id or "formula_1"]
    try:
        return run_smoke(profile)
    except SystemExit:
        raise
    except Exception as exc:
        result = {
            "status": "ERROR",
            "database": profile.db_id,
            "error_type": type(exc).__name__,
            "message": str(exc)[:500],
        }
        print(json.dumps(result, ensure_ascii=False, indent=2, sort_keys=True))
        return 3


if __name__ == "__main__":
    sys.exit(main())
