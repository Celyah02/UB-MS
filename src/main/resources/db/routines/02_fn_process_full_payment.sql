-- =============================================================================
-- FUNCTION: fn_process_full_payment
-- Trigger function called BEFORE UPDATE on bills.
-- When outstanding_balance transitions to zero:
--   1. Enforces status = 'PAID' at DB level (safety net).
--   2. Inserts a PAYMENT_COMPLETED notification.
-- Message format (as required): Dear <CustomerName>, Your MM/YYYY utility
--   bill of <Amount> FRW has been successfully processed.
-- =============================================================================
CREATE OR REPLACE FUNCTION fn_process_full_payment()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name  VARCHAR;
    v_customer_email VARCHAR;
    v_subject        TEXT;
    v_message        TEXT;
BEGIN
    -- Only act when the outstanding balance transitions to zero (full settlement)
    IF NEW.outstanding_balance <= 0 AND OLD.outstanding_balance > 0 THEN

        -- DB-level enforcement: guarantee the bill is marked PAID
        NEW.status := 'PAID';

        SELECT full_names, email
        INTO   v_customer_name, v_customer_email
        FROM   customers
        WHERE  id = NEW.customer_id;

        v_subject := 'Payment Confirmed – '
            || COALESCE(
                   NEW.bill_reference,
                   'BILL-' || NEW.billing_year::TEXT
                       || LPAD(NEW.billing_month::TEXT, 2, '0')
                       || '-' || LPAD(NEW.id::TEXT, 6, '0'));

        -- Project-required message format
        v_message := 'Dear ' || v_customer_name
            || ', Your '
            || LPAD(NEW.billing_month::TEXT, 2, '0') || '/' || NEW.billing_year::TEXT
            || ' utility bill of '
            || TO_CHAR(NEW.total_amount, 'FM999,999,999.00')
            || ' FRW has been successfully processed.';

        INSERT INTO notifications (
            user_id, recipient_email, recipient_name,
            subject, message, notification_type,
            status, email_sent, created_at
        ) VALUES (
            NEW.customer_id, v_customer_email, v_customer_name,
            v_subject, v_message, 'PAYMENT_COMPLETED',
            'UNREAD', TRUE, NOW()
        );

    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql
