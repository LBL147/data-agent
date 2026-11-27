#!/usr/bin/env python3
"""Read-only acceptance probe for the persistent BIRD Mini-Dev target."""

from __future__ import annotations

import json
import os
import sys
from typing import Any

import pymysql

DB = "formula_1"
EXPECTED_TABLES = {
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
EXPECTED_TABLE_COUNT = 13
EXPECTED_COLUMN_COUNT = 94
EXPECTED_FK_COUNT = 19
PASSWORD_FILE = os.environ.get(
    "BIRD_RO_PASSWORD_FILE", "/run/secrets/bird_ro_password"
)


def read_password() -> str:
    with open(PASSWORD_FILE, "r", encoding="utf-8") as handle:
        return handle.read().strip()


def connect() -> pymysql.connections.Connection:
    return pymysql.connect(
        host="127.0.0.1",
        port=3306,
        user="bird_ro",
        password=read_password(),
        database=DB,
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


def denied(operation: Any) -> dict[str, Any]:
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


def main() -> int:
    failures: list[str] = []
    conn = connect()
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
                (DB,),
            )
            column_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                "WHERE TABLE_SCHEMA=%s",
                (DB,),
            )
            fk_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS "
                "WHERE CONSTRAINT_SCHEMA=%s",
                (DB,),
            )
            fk_column_count = scalar(
                cur,
                "SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE "
                "WHERE TABLE_SCHEMA=%s AND REFERENCED_TABLE_NAME IS NOT NULL",
                (DB,),
            )
            tables = [
                row[0]
                for row in fetch_all(
                    cur,
                    "SELECT TABLE_NAME FROM information_schema.TABLES "
                    "WHERE TABLE_SCHEMA=%s AND TABLE_TYPE='BASE TABLE' "
                    "ORDER BY TABLE_NAME",
                    (DB,),
                )
            ]
            grants = [row[0] for row in fetch_all(cur, "SHOW GRANTS")]
            databases = [row[0] for row in fetch_all(cur, "SHOW DATABASES")]
            row_counts: dict[str, int] = {}
            checksums: dict[str, Any] = {}
            for table in tables:
                row_counts[table] = int(
                    scalar(cur, f"SELECT COUNT(*) FROM `{DB}`.`{table}`")
                )
                cur.execute(f"CHECKSUM TABLE `{DB}`.`{table}`")
                checksum_row = cur.fetchone()
                checksums[table] = checksum_row[1] if checksum_row else None
            business_tables_absent = (
                scalar(
                    cur,
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                    "WHERE TABLE_SCHEMA=%s AND TABLE_NAME IN "
                    "('customer','payment','rental','sys_user','user_profile')",
                    (DB,),
                )
                == 0
            )
    finally:
        conn.close()

    def attempt_write() -> None:
        write_conn = connect()
        try:
            with write_conn.cursor() as cur:
                cur.execute("CREATE TABLE `__bird_write_probe` (`id` INT)")
        finally:
            write_conn.close()

    write_probe = denied(attempt_write)
    if not write_probe["denied"]:
        cleanup = connect()
        try:
            with cleanup.cursor() as cur:
                cur.execute("DROP TABLE IF EXISTS `__bird_write_probe`")
        finally:
            cleanup.close()

    def attempt_cross_db() -> None:
        cross_conn = connect()
        try:
            with cross_conn.cursor() as cur:
                cur.execute("SELECT COUNT(*) FROM `mysql`.`user`")
        finally:
            cross_conn.close()

    cross_db_probe = denied(attempt_cross_db)

    select_grants = [g for g in grants if g.startswith("GRANT SELECT ON")]
    grants_select_only = (
        bool(select_grants)
        and all(
            g.startswith("GRANT SELECT ON") or g.startswith("GRANT USAGE ON *.*")
            for g in grants
        )
        and all("`formula_1`" in g for g in select_grants)
    )

    checks = {
        "database_is_formula_1": database == DB,
        "table_count_13": table_count == EXPECTED_TABLE_COUNT,
        "column_count_94": column_count == EXPECTED_COLUMN_COUNT,
        "foreign_key_count_19": fk_count == EXPECTED_FK_COUNT,
        "tables_exact": set(tables) == EXPECTED_TABLES,
        "grants_select_only": grants_select_only,
        "write_denied": bool(write_probe["denied"]),
        "cross_db_denied": bool(cross_db_probe["denied"]),
        "management_db_absent": "dodo_agentx" not in databases,
        "student_club_absent": "student_club" not in databases,
        "business_tables_absent": bool(business_tables_absent),
    }
    for name, passed in checks.items():
        if not passed:
            failures.append(name)

    result = {
        "database": database,
        "current_user": current_user,
        "version": version,
        "server": server,
        "table_count": table_count,
        "column_count": column_count,
        "foreign_key_constraint_count": fk_count,
        "foreign_key_column_count": fk_column_count,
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


if __name__ == "__main__":
    sys.exit(main())
