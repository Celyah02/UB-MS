-- =============================================================================
-- TRIGGER: trg_before_bill_payment_update
-- Fires BEFORE every UPDATE on the bills table.
-- Calls fn_process_full_payment to enforce PAID status and insert a
-- PAYMENT_COMPLETED notification when outstanding_balance reaches zero.
-- BEFORE trigger is used (not AFTER) so the function can modify NEW.status.
-- =============================================================================
DROP TRIGGER IF EXISTS trg_before_bill_payment_update ON bills;

CREATE TRIGGER trg_before_bill_payment_update
    BEFORE UPDATE ON bills
    FOR EACH ROW
    EXECUTE FUNCTION fn_process_full_payment()
