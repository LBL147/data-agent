#!/usr/bin/env bash
set -euo pipefail

DB="formula_1"
DUMP="/opt/bird/dumps/formula_1.sql.gz"
EXPECTED_SHA256="2eac45f5eda92f867e544053d04e0d476a633e5635b3501ea3fd95f85ec31022"
MYSQL=(mysql --no-defaults --host=localhost --socket=/var/run/mysqld/mysqld.sock -uroot)

log() {
  printf '[bird-init] %s\n' "$*"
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
log "seed hash OK: $actual_sha256"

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

log "analyzing imported tables"
mapfile -t tables < <(
  "${MYSQL[@]}" -N -B -e \
    "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='$DB' AND TABLE_TYPE='BASE TABLE' ORDER BY TABLE_NAME"
)
for table in "${tables[@]}"; do
  "${MYSQL[@]}" "$DB" -e "ANALYZE TABLE \`$table\`" >/dev/null
done
log "analyzed ${#tables[@]} tables"

log "creating read-only account"
"${MYSQL[@]}" <<SQL
CREATE USER IF NOT EXISTS 'bird_ro'@'localhost' IDENTIFIED WITH caching_sha2_password BY '${read_only_password}';
CREATE USER IF NOT EXISTS 'bird_ro'@'%' IDENTIFIED WITH caching_sha2_password BY '${read_only_password}';
GRANT SELECT ON \`${DB}\`.* TO 'bird_ro'@'localhost';
GRANT SELECT ON \`${DB}\`.* TO 'bird_ro'@'%';
SQL

log "runtime metadata"
"${MYSQL[@]}" -N -B -e \
  "SELECT CONCAT('version=', VERSION(), ' sql_mode=', @@GLOBAL.sql_mode, ' global_time_zone=', @@GLOBAL.time_zone, ' system_time_zone=', @@GLOBAL.system_time_zone, ' collation_server=', @@GLOBAL.collation_server)"

log "init complete"
