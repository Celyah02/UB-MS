-- =============================================================================
-- FUNCTION: fn_notify_bill_generated
-- Trigger function called AFTER INSERT on bills.
-- Inserts a BILL_GENERATED notification record into the notifications table.
-- Message format: Dear <CustomerName>, your MM/YYYY bill of <Amount> FRW
--                 has been generated. Due date: <Date>.
-- =============================================================================
CREATE OR REPLACE FUNCTION fn_notify_bill_generated()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name  VARCHAR;
    v_customer_email VARCHAR;
    v_subject        TEXT;
    v_message        TEXT;
BEGIN
    SELECT full_names, email
    INTO   v_customer_name, v_customer_email
    FROM   customers
    WHERE  id = NEW.customer_id;

    -- Mirrors the Java reference format BILL-YYYYMM-NNNNNN when the application
    -- has not yet written bill_reference (the AFTER INSERT trigger runs before
    -- the reference is set on the follow-up update).
    v_subject := 'Bill Generated: '
        || COALESCE(
               NEW.bill_reference,
               'BILL-' || NEW.billing_year::TEXT
                   || LPAD(NEW.billing_month::TEXT, 2, '0')
                   || '-' || LPAD(NEW.id::TEXT, 6, '0'));

    v_message := 'Dear ' || v_customer_name
        || ', your '
        || LPAD(NEW.billing_month::TEXT, 2, '0') || '/' || NEW.billing_year::TEXT
        || ' utility bill of '
        || TO_CHAR(NEW.total_amount, 'FM999,999,999.00')
        || ' FRW has been generated.'
        || ' Outstanding balance: '
        || TO_CHAR(NEW.outstanding_balance, 'FM999,999,999.00')
        || ' FRW. Due date: '
        || TO_CHAR(NEW.due_date, 'DD Mon YYYY') || '.';

    INSERT INTO notifications (
        user_id, recipient_email, recipient_name,
        subject, message, notification_type,
        status, email_sent, created_at
    ) VALUES (
        NEW.customer_id, v_customer_email, v_customer_name,
        v_subject, v_message, 'BILL_GENERATED',
        'UNREAD', TRUE, NOW()
    );

    RETURN NEW;
END;
$$ LANGUAGE plpgsql
