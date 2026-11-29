#!/usr/bin/env bash
set -euo pipefail

DB="student_club"
DUMP="/opt/bird/dumps/student_club.sql.gz"
EXPECTED_SHA256="e01d879b2bebe69e6111eb7f02c1dc50567b49c95024b48a076a5f4d76774c5b"
EXPECTED_TABLES=(
  attendance
  budget
  event
  expense
  income
  major
  member
  zip_code
)
MYSQL=(mysql --no-defaults --host=localhost --socket=/var/run/mysqld/mysqld.sock -uroot)

log() {
  printf '[bird-student-club-init] %s\n' "$*"
}

[ -r "$DUMP" ] || {
  log "seed is not readable: $DUMP"
  exit 1
}

actual_sha256="$(sha256sum "$DUMP" | awk '{print $1}')"
if [ "$actual_sha256" != "$EXPECTED_SHA256" ]; then
  log "seed hash mismatch: expected=$EXPECTED_SHA256 actual=$actual_sha256"
  exit 1
fi
gzip -t "$DUMP"
log "seed hash and gzip integrity OK: $actual_sha256"

password_file="${BIRD_RO_PASSWORD_FILE:-/run/secrets/bird_ro_password}"
[ -r "$password_file" ] || {
  log "read-only password file is not readable: $password_file"
  exit 1
}
read_only_password="$(tr -d '\r\n' < "$password_file")"
if ! [[ "$read_only_password" =~ ^[0-9a-fA-F]{32,128}$ ]]; then
  log "read-only password file must contain 32-128 hex characters"
  exit 1
fi

if [ -z "${MYSQL_ROOT_PASSWORD:-}" ] && [ -r /run/secrets/root_password ]; then
  MYSQL_ROOT_PASSWORD="$(tr -d '\r\n' < /run/secrets/root_password)"
fi
export MYSQL_PWD="${MYSQL_ROOT_PASSWORD:?MYSQL_ROOT_PASSWORD is required}"

log "creating database $DB"
"${MYSQL[@]}" -e "CREATE DATABASE IF NOT EXISTS \`$DB\` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci"

log "importing $DUMP"
gzip -dc "$DUMP" | "${MYSQL[@]}" --binary-mode "$DB"

mapfile -t tables < <(
  "${MYSQL[@]}" -N -B -e \
    "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='$DB' AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME"
)

expected_table_list="$(printf '%s\n' "${EXPECTED_TABLES[@]}")"
actual_table_list="$(printf '%s\n' "${tables[@]}")"
if [ "$actual_table_list" != "$expected_table_list" ]; then
  log "imported table set mismatch"
  log "expected: ${EXPECTED_TABLES[*]}"
  log "actual: ${tables[*]}"
  exit 1
fi
log "table set OK: ${#tables[@]} tables"

log "analyzing imported tables"
for table in "${tables[@]}"; do
  "${MYSQL[@]}" "$DB" -e "ANALYZE TABLE \`$table\`" >/dev/null
done
log "analyzed ${#tables[@]} tables"

log "creating or rotating read-only account"
"${MYSQL[@]}" <<SQL
CREATE USER IF NOT EXISTS 'bird_ro'@'localhost' IDENTIFIED WITH caching_sha2_password BY '${read_only_password}';
ALTER USER 'bird_ro'@'localhost' IDENTIFIED WITH caching_sha2_password BY '${read_only_password}';
CREATE USER IF NOT EXISTS 'bird_ro'@'%' IDENTIFIED WITH caching_sha2_password BY '${read_only_password}';
ALTER USER 'bird_ro'@'%' IDENTIFIED WITH caching_sha2_password BY '${read_only_password}';
GRANT SELECT ON \`${DB}\`.* TO 'bird_ro'@'localhost';
GRANT SELECT ON \`${DB}\`.* TO 'bird_ro'@'%';
SQL

log "runtime metadata"
"${MYSQL[@]}" -N -B -e \
  "SELECT CONCAT('version=', VERSION(), ' sql_mode=', @@GLOBAL.sql_mode, ' global_time_zone=', @@GLOBAL.time_zone, ' system_time_zone=', @@GLOBAL.system_time_zone, ' collation_server=', @@GLOBAL.collation_server)"

log "init complete"
