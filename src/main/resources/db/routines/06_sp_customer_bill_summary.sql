-- =============================================================================
-- FUNCTION: sp_customer_bill_summary (set-returning / cursor-like)
-- Returns a tabular summary of all bills for a given customer.
-- Demonstrates a PostgreSQL function used as a cursor/result-set source.
-- Usage: SELECT * FROM sp_customer_bill_summary(1);
-- =============================================================================
CREATE OR REPLACE FUNCTION sp_customer_bill_summary(p_customer_id BIGINT)
RETURNS TABLE (
    bill_id             BIGINT,
    bill_reference      VARCHAR,
    billing_period      TEXT,
    total_amount        NUMERIC,
    amount_paid         NUMERIC,
    outstanding_balance NUMERIC,
    bill_status         TEXT,
    due_date            DATE
)
LANGUAGE plpgsql AS $$
BEGIN
    RETURN QUERY
    SELECT
        b.id                                                        AS bill_id,
        b.bill_reference,
        (LPAD(b.billing_month::TEXT, 2, '0') || '/' || b.billing_year::TEXT) AS billing_period,
        b.total_amount,
        b.amount_paid,
        b.outstanding_balance,
        b.status::TEXT                                              AS bill_status,
        b.due_date
    FROM  bills b
    WHERE b.customer_id = p_customer_id
    ORDER BY b.created_at DESC;
END;
$$
