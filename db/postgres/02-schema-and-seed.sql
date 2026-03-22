-- =============================================================================
-- CRM Activity Feed — schema + demo seed data
-- =============================================================================
-- Keep in sync with: src/main/resources/schema.sql (Spring Boot classpath init)
--
-- Apply as user `crm` on database `crm`:
--
--   psql -h localhost -p 5432 -U crm -d crm -f 02-schema-and-seed.sql
--
-- If you run this as a superuser other than `crm`, grant access at the end.
-- =============================================================================

-- CRM core: one row per customer/account you track activities for.
CREATE TABLE IF NOT EXISTS client (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Append-only style activity stream per client; filter and sort by occurred_at.
CREATE TABLE IF NOT EXISTS client_activity (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL REFERENCES client (id) ON DELETE CASCADE,
    activity_type VARCHAR(32) NOT NULL,
    title VARCHAR(512) NOT NULL,
    detail TEXT,
    metadata JSONB,
    occurred_at TIMESTAMPTZ NOT NULL,
    actor_id UUID
);

-- Feed query: latest N for a client (all types).
CREATE INDEX IF NOT EXISTS idx_client_activity_client_occurred
    ON client_activity (client_id, occurred_at DESC);

-- Feed query: latest N for a client filtered by type.
CREATE INDEX IF NOT EXISTS idx_client_activity_client_type_occurred
    ON client_activity (client_id, activity_type, occurred_at DESC);

-- Demo data (fixed client id for local testing).
INSERT INTO client (id, name)
VALUES ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Acme Corp')
ON CONFLICT (id) DO NOTHING;

INSERT INTO client_activity (id, client_id, activity_type, title, detail, metadata, occurred_at, actor_id)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'CALL',
     'Discovery call', 'Discussed scope', NULL, now() - interval '2 days', NULL),
    ('22222222-2222-2222-2222-222222222222', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'EMAIL',
     'Proposal sent', NULL, '{"template":"proposal_v3"}', now() - interval '1 day', NULL),
    ('33333333-3333-3333-3333-333333333333', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'MEETING',
     'Quarterly review', 'Attendees: 4', NULL, now() - interval '3 hours', NULL),
    ('44444444-4444-4444-4444-444444444444', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'NOTE',
     'Follow-up', 'Send contract Monday', NULL, now() - interval '30 minutes', NULL)
ON CONFLICT (id) DO NOTHING;

-- If objects were created by a superuser other than `crm`, uncomment:
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO crm;
-- GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO crm;
-- ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO crm;
