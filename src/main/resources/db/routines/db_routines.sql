-- =============================================================================
-- UTILITY BILLING SYSTEM – DATABASE ROUTINES
-- Task 6: Triggers, Stored Procedures, and Messaging
-- Database: PostgreSQL
-- =============================================================================
-- These routines run at the database level as a safety net.
-- They ensure notifications are recorded and bill status is enforced
-- even if the application layer is bypassed (e.g. direct SQL inserts).
-- =============================================================================


-- =============================================================================
-- STORED PROCEDURE 1: sp_notify_bill_generated
-- Inserts a DB-level notification record when a new bill is generated.
-- Called by trigger trg_after_bill_insert.
-- =============================================================================
CREATE OR REPLACE FUNCTION sp_notify_bill_generated()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name  VARCHAR;
    v_customer_email VARCHAR;
    v_subject        TEXT;
    v_message        TEXT;
BEGIN
    -- Retrieve customer details from the customers table
    SELECT full_names, email
    INTO v_customer_name, v_customer_email
    FROM customers
    WHERE id = NEW.customer_id;

    v_subject := 'Bill Generated: ' || COALESCE(NEW.bill_reference, 'PENDING-' || NEW.id::TEXT);

    v_message := 'Dear ' || v_customer_name || ', your '
        || LPAD(NEW.billing_month::TEXT, 2, '0') || '/' || NEW.billing_year::TEXT
        || ' utility bill of ' || TO_CHAR(NEW.total_amount, 'FM999,999,999.00')
        || ' FRW has been generated. Outstanding balance: '
        || TO_CHAR(NEW.outstanding_balance, 'FM999,999,999.00')
        || ' FRW. Due date: ' || TO_CHAR(NEW.due_date, 'DD Mon YYYY') || '.';

    -- Insert the notification record (email_sent = TRUE because the
    -- application layer already handles the actual email delivery)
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
$$ LANGUAGE plpgsql;


-- =============================================================================
-- STORED PROCEDURE 2: sp_process_full_payment
-- Fires after a bill is updated.
-- If outstanding_balance reaches zero: ensures status = 'PAID' and
-- inserts a PAYMENT_COMPLETED notification with the required message format.
-- =============================================================================
CREATE OR REPLACE FUNCTION sp_process_full_payment()
RETURNS TRIGGER AS $$
DECLARE
    v_customer_name  VARCHAR;
    v_customer_email VARCHAR;
    v_subject        TEXT;
    v_message        TEXT;
BEGIN
    -- Only act when outstanding_balance transitions to zero (full payment)
    IF NEW.outstanding_balance <= 0 AND OLD.outstanding_balance > 0 THEN

        -- Enforce PAID status at DB level as a safety net
        IF NEW.status <> 'PAID' THEN
            NEW.status := 'PAID';
        END IF;

        -- Retrieve customer details
        SELECT full_names, email
        INTO v_customer_name, v_customer_email
        FROM customers
        WHERE id = NEW.customer_id;

        v_subject := 'Payment Confirmed – ' || NEW.bill_reference;

        -- Message format as specified in project requirements
        v_message := 'Dear ' || v_customer_name || ', Your '
            || LPAD(NEW.billing_month::TEXT, 2, '0') || '/' || NEW.billing_year::TEXT
            || ' utility bill of '
            || TO_CHAR(NEW.total_amount, 'FM999,999,999.00')
            || ' FRW has been successfully processed.';

        -- Insert PAYMENT_COMPLETED notification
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
$$ LANGUAGE plpgsql;


-- =============================================================================
-- TRIGGER 1: trg_after_bill_insert
-- Fires AFTER a new bill is inserted into the bills table.
-- Calls sp_notify_bill_generated to record the notification.
-- =============================================================================
DROP TRIGGER IF EXISTS trg_after_bill_insert ON bills;

CREATE TRIGGER trg_after_bill_insert
    AFTER INSERT ON bills
    FOR EACH ROW
    EXECUTE FUNCTION sp_notify_bill_generated();


-- =============================================================================
-- TRIGGER 2: trg_before_bill_payment_update
-- Fires BEFORE a bill is updated (allows modifying NEW.status).
-- When outstanding_balance drops to zero, ensures status = 'PAID'
-- and inserts a PAYMENT_COMPLETED notification.
-- =============================================================================
DROP TRIGGER IF EXISTS trg_before_bill_payment_update ON bills;

CREATE TRIGGER trg_before_bill_payment_update
    BEFORE UPDATE ON bills
    FOR EACH ROW
    EXECUTE FUNCTION sp_process_full_payment();


-- =============================================================================
-- STORED PROCEDURE 3: sp_mark_overdue_bills (callable, not a trigger)
-- Marks all PENDING/PARTIAL bills past their due date as OVERDUE.
-- Can be called manually or scheduled via pg_cron in production.
-- Usage: CALL sp_mark_overdue_bills();
-- =============================================================================
CREATE OR REPLACE PROCEDURE sp_mark_overdue_bills()
LANGUAGE plpgsql AS $$
DECLARE
    v_count INT;
BEGIN
    UPDATE bills
    SET status = 'OVERDUE'
    WHERE status IN ('PENDING', 'PARTIAL')
      AND due_date < CURRENT_DATE;

    GET DIAGNOSTICS v_count = ROW_COUNT;

    RAISE NOTICE 'sp_mark_overdue_bills: % bill(s) marked as OVERDUE.', v_count;
END;
$$;


-- =============================================================================
-- STORED PROCEDURE 4: sp_customer_bill_summary (callable, not a trigger)
-- Returns a summary of outstanding bills for a given customer.
-- Usage: SELECT * FROM sp_customer_bill_summary(customer_id);
-- =============================================================================
CREATE OR REPLACE FUNCTION sp_customer_bill_summary(p_customer_id BIGINT)
RETURNS TABLE (
    bill_id            BIGINT,
    bill_reference     VARCHAR,
    billing_period     TEXT,
    total_amount       NUMERIC,
    amount_paid        NUMERIC,
    outstanding_balance NUMERIC,
    bill_status        TEXT,
    due_date           DATE
) LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT
        b.id,
        b.bill_reference,
        (LPAD(b.billing_month::TEXT, 2, '0') || '/' || b.billing_year::TEXT) AS billing_period,
        b.total_amount,
        b.amount_paid,
        b.outstanding_balance,
        b.status::TEXT,
        b.due_date
    FROM bills b
    WHERE b.customer_id = p_customer_id
    ORDER BY b.created_at DESC;
END;
$$;
