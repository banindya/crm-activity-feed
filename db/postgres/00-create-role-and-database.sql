-- =============================================================================
-- CRM Activity Feed — PostgreSQL: application role (run once as a superuser)
-- =============================================================================
--
-- Homebrew Postgres on macOS often uses your macOS login as the DB superuser.
-- Connect to the default maintenance DB, then run this file:
--
--   psql -d postgres -f 00-create-role-and-database.sql
--
-- Create the physical database (once). Pick ONE of:
--
--   ./01-create-database.sh
--
--   createdb -h localhost -p 5432 -O crm -E UTF8 crm
--
--   psql -d postgres -c "CREATE DATABASE crm OWNER crm ENCODING 'UTF8' TEMPLATE template0;"
--
-- Then apply schema + seed:
--
--   psql -h localhost -p 5432 -U crm -d crm -f 02-schema-and-seed.sql
--
-- =============================================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'crm') THEN
        CREATE ROLE crm WITH LOGIN PASSWORD 'crm';
    END IF;
END
$$;
