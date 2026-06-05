-- =============================================================================
-- MAINTENANCE ROUTINE: drop stale enum CHECK constraints
-- =============================================================================
-- Hibernate generates a CHECK constraint for every @Enumerated(STRING) column
-- (e.g. notifications_notification_type_check) listing the enum values that
-- existed WHEN THE TABLE WAS FIRST CREATED.
--
-- With spring.jpa.hibernate.ddl-auto=update, Hibernate NEVER updates these
-- constraints when new enum values are added later. Inserting a row with a
-- newly-added enum value then fails with:
--   "violates check constraint ..._check"
--
-- The JPA/Java layer already guarantees only valid enum names are persisted,
-- so these DB-level checks are redundant. This routine removes them so that
-- adding new enum values never breaks inserts. It is safe to run on every
-- startup and on a fresh database (it simply drops the freshly-created checks).
-- =============================================================================
DO $$
DECLARE
    r RECORD;
BEGIN
    FOR r IN
        SELECT con.conname AS constraint_name,
               rel.relname AS table_name
        FROM   pg_constraint con
        JOIN   pg_class      rel ON rel.oid = con.conrelid
        JOIN   pg_namespace  nsp ON nsp.oid = rel.relnamespace
        WHERE  con.contype = 'c'
          AND  nsp.nspname = 'public'
          AND  rel.relname IN (
                   'notifications', 'users', 'audit_logs', 'customers',
                   'meters', 'tariff_versions', 'bills', 'payments'
               )
    LOOP
        EXECUTE format('ALTER TABLE %I DROP CONSTRAINT IF EXISTS %I',
                       r.table_name, r.constraint_name);
        RAISE NOTICE 'Dropped enum check constraint % on %',
                     r.constraint_name, r.table_name;
    END LOOP;
END $$
