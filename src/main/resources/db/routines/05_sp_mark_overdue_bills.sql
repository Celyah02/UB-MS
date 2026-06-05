-- =============================================================================
-- STORED PROCEDURE: sp_mark_overdue_bills
-- Scans all PENDING and PARTIAL bills and marks them OVERDUE when
-- their due_date has passed (due_date < CURRENT_DATE).
-- Can be called manually from a DB client or scheduled via pg_cron.
-- Usage: CALL sp_mark_overdue_bills();
-- =============================================================================
CREATE OR REPLACE PROCEDURE sp_mark_overdue_bills()
LANGUAGE plpgsql AS $$
DECLARE
    v_count INT;
BEGIN
    UPDATE bills
    SET    status = 'OVERDUE'
    WHERE  status IN ('PENDING', 'PARTIAL')
      AND  due_date < CURRENT_DATE;

    GET DIAGNOSTICS v_count = ROW_COUNT;

    RAISE NOTICE 'sp_mark_overdue_bills: % bill(s) marked as OVERDUE.', v_count;
END;
$$
