#!/usr/bin/env bash
set -e

PGDATA="/var/lib/postgresql/data"
POSTGRES_USER="${POSTGRES_USER:-asset_user}"
POSTGRES_PASSWORD="${POSTGRES_PASSWORD:-asset_password}"
POSTGRES_DB="${POSTGRES_DB:-asset_fixed}"
POSTGRES_INITDB_ARGS="${POSTGRES_INITDB_ARGS:---encoding=UTF8 --locale=C}"

mkdir -p "$PGDATA"
chown -R postgres:postgres "$PGDATA"

if [ ! -s "$PGDATA/PG_VERSION" ]; then
  su - postgres -c "initdb -D '$PGDATA' ${POSTGRES_INITDB_ARGS}"
  su - postgres -c "pg_ctl -D '$PGDATA' -o \"-c listen_addresses='127.0.0.1'\" -w start"
  su - postgres -c "psql -tc \"SELECT 1 FROM pg_roles WHERE rolname='${POSTGRES_USER}'\" | grep -q 1 || psql -c \"CREATE USER ${POSTGRES_USER} WITH PASSWORD '${POSTGRES_PASSWORD}';\""
  su - postgres -c "psql -tc \"SELECT 1 FROM pg_database WHERE datname='${POSTGRES_DB}'\" | grep -q 1 || psql -c \"CREATE DATABASE ${POSTGRES_DB} OWNER ${POSTGRES_USER};\""
  su - postgres -c "pg_ctl -D '$PGDATA' -m fast stop"
fi

exec /usr/bin/supervisord -c /etc/supervisor/supervisord.conf
