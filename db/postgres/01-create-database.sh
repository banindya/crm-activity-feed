#!/usr/bin/env bash
# Create database `crm` owned by role `crm` if it does not exist.
# Run after 00-create-role-and-database.sql (as a PostgreSQL superuser).
set -euo pipefail

PGHOST="${PGHOST:-localhost}"
PGPORT="${PGPORT:-5432}"
MAINT_DB="${PGMAINTDB:-postgres}"

if psql -h "$PGHOST" -p "$PGPORT" -d "$MAINT_DB" -tAc "SELECT 1 FROM pg_database WHERE datname='crm'" | grep -q 1; then
  echo "Database 'crm' already exists."
  exit 0
fi

psql -h "$PGHOST" -p "$PGPORT" -d "$MAINT_DB" -v ON_ERROR_STOP=1 <<'SQL'
CREATE DATABASE crm OWNER crm ENCODING 'UTF8' TEMPLATE template0;
SQL

echo "Database 'crm' created (owner: crm)."
