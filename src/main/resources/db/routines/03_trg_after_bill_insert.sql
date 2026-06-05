-- =============================================================================
-- TRIGGER: trg_after_bill_insert
-- Fires AFTER every INSERT on the bills table.
-- Calls fn_notify_bill_generated to record a BILL_GENERATED notification.
-- =============================================================================
DROP TRIGGER IF EXISTS trg_after_bill_insert ON bills;

CREATE TRIGGER trg_after_bill_insert
    AFTER INSERT ON bills
    FOR EACH ROW
    EXECUTE FUNCTION fn_notify_bill_generated()
