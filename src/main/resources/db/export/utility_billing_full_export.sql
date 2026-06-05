--
-- PostgreSQL database dump
--

\restrict 2lnzVtaXV6bIO4pjo4MJwM9RljDbaONufYhuN50WydjBEhceS1wU1uFEs9oRdD3

-- Dumped from database version 18.0
-- Dumped by pg_dump version 18.0

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: audit_template_item_changes(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.audit_template_item_changes() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
begin
    if tg_op = 'INSERT' then
        insert into template_item_audit_logs (item_id, action, old_title, new_title)
        values (new.id, 'CREATED', null, new.title);
        return new;
    end if;

    if tg_op = 'UPDATE' then
        insert into template_item_audit_logs (item_id, action, old_title, new_title)
        values (new.id, 'UPDATED', old.title, new.title);
        return new;
    end if;

    if tg_op = 'DELETE' then
        insert into template_item_audit_logs (item_id, action, old_title, new_title)
        values (old.id, 'DELETED', old.title, null);
        return old;
    end if;

    return null;
end;
$$;


ALTER FUNCTION public.audit_template_item_changes() OWNER TO postgres;

--
-- Name: fn_notify_bill_generated(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_notify_bill_generated() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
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

    v_subject := 'Bill Generated: '
        || COALESCE(NEW.bill_reference, 'BILL-' || NEW.id::TEXT);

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
$$;


ALTER FUNCTION public.fn_notify_bill_generated() OWNER TO postgres;

--
-- Name: fn_process_full_payment(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.fn_process_full_payment() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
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

        v_subject := 'Payment Confirmed – ' || NEW.bill_reference;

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
$$;


ALTER FUNCTION public.fn_process_full_payment() OWNER TO postgres;

--
-- Name: sp_customer_bill_summary(bigint); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.sp_customer_bill_summary(p_customer_id bigint) RETURNS TABLE(bill_id bigint, bill_reference character varying, billing_period text, total_amount numeric, amount_paid numeric, outstanding_balance numeric, bill_status text, due_date date)
    LANGUAGE plpgsql
    AS $$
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
$$;


ALTER FUNCTION public.sp_customer_bill_summary(p_customer_id bigint) OWNER TO postgres;

--
-- Name: sp_mark_overdue_bills(); Type: PROCEDURE; Schema: public; Owner: postgres
--

CREATE PROCEDURE public.sp_mark_overdue_bills()
    LANGUAGE plpgsql
    AS $$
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
$$;


ALTER PROCEDURE public.sp_mark_overdue_bills() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: audit_logs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.audit_logs (
    id bigint NOT NULL,
    action character varying(255) NOT NULL,
    details character varying(255) NOT NULL,
    email character varying(255) NOT NULL,
    performed_at timestamp(6) with time zone NOT NULL,
    user_id bigint
);


ALTER TABLE public.audit_logs OWNER TO postgres;

--
-- Name: audit_logs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.audit_logs ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.audit_logs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: bills; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.bills (
    id bigint NOT NULL,
    amount_paid numeric(14,2) NOT NULL,
    bill_reference character varying(255),
    billing_month integer NOT NULL,
    billing_year integer NOT NULL,
    consumption_charge numeric(14,2) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    due_date date NOT NULL,
    outstanding_balance numeric(14,2) NOT NULL,
    service_charges_total numeric(14,2) NOT NULL,
    status character varying(255) NOT NULL,
    tax_total numeric(14,2) NOT NULL,
    total_amount numeric(14,2) NOT NULL,
    customer_id bigint NOT NULL,
    generated_by bigint NOT NULL,
    meter_id bigint NOT NULL,
    meter_reading_id bigint NOT NULL,
    tariff_version_id bigint NOT NULL
);


ALTER TABLE public.bills OWNER TO postgres;

--
-- Name: bills_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.bills ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.bills_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: customers; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.customers (
    id bigint NOT NULL,
    address character varying(255) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    email character varying(255) NOT NULL,
    full_names character varying(255) NOT NULL,
    national_id character varying(255) NOT NULL,
    phone_number character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL
);


ALTER TABLE public.customers OWNER TO postgres;

--
-- Name: customers_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.customers ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.customers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: meter_readings; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.meter_readings (
    id bigint NOT NULL,
    billing_month integer NOT NULL,
    billing_year integer NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    current_reading numeric(12,2) NOT NULL,
    previous_reading numeric(12,2) NOT NULL,
    reading_date date NOT NULL,
    units_consumed numeric(12,2) NOT NULL,
    captured_by bigint NOT NULL,
    meter_id bigint NOT NULL
);


ALTER TABLE public.meter_readings OWNER TO postgres;

--
-- Name: meter_readings_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.meter_readings ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.meter_readings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: meters; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.meters (
    id bigint NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    installation_date date NOT NULL,
    meter_number character varying(255) NOT NULL,
    meter_type character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    customer_id bigint NOT NULL
);


ALTER TABLE public.meters OWNER TO postgres;

--
-- Name: meters_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.meters ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.meters_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: notifications; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.notifications (
    id bigint NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    email_sent boolean NOT NULL,
    message text NOT NULL,
    notification_type character varying(255) NOT NULL,
    recipient_email character varying(255) NOT NULL,
    recipient_name character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    subject character varying(255) NOT NULL,
    user_id bigint
);


ALTER TABLE public.notifications OWNER TO postgres;

--
-- Name: notifications_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.notifications ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.notifications_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: payments; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.payments (
    id bigint NOT NULL,
    amount_paid numeric(14,2) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    payment_date date NOT NULL,
    payment_method character varying(255) NOT NULL,
    bill_id bigint NOT NULL,
    recorded_by bigint NOT NULL
);


ALTER TABLE public.payments OWNER TO postgres;

--
-- Name: payments_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.payments ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.payments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: penalty_configs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.penalty_configs (
    id bigint NOT NULL,
    grace_days integer NOT NULL,
    penalty_name character varying(255) NOT NULL,
    penalty_rate_percent numeric(6,2) NOT NULL,
    tariff_version_id bigint NOT NULL
);


ALTER TABLE public.penalty_configs OWNER TO postgres;

--
-- Name: penalty_configs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.penalty_configs ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.penalty_configs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: service_charges; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.service_charges (
    id bigint NOT NULL,
    amount numeric(10,2) NOT NULL,
    charge_name character varying(255) NOT NULL,
    tariff_version_id bigint NOT NULL
);


ALTER TABLE public.service_charges OWNER TO postgres;

--
-- Name: service_charges_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.service_charges ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.service_charges_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: tariff_tiers; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.tariff_tiers (
    id bigint NOT NULL,
    max_units numeric(10,2),
    min_units numeric(10,2) NOT NULL,
    rate_per_unit numeric(10,4) NOT NULL,
    tariff_version_id bigint NOT NULL
);


ALTER TABLE public.tariff_tiers OWNER TO postgres;

--
-- Name: tariff_tiers_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.tariff_tiers ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.tariff_tiers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: tariff_versions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.tariff_versions (
    id bigint NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    effective_from date NOT NULL,
    effective_to date,
    flat_rate_per_unit numeric(10,4),
    meter_type character varying(255) NOT NULL,
    pricing_model character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    version_number integer NOT NULL,
    created_by bigint NOT NULL
);


ALTER TABLE public.tariff_versions OWNER TO postgres;

--
-- Name: tariff_versions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.tariff_versions ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.tariff_versions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: tax_configs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.tax_configs (
    id bigint NOT NULL,
    tax_name character varying(255) NOT NULL,
    tax_rate_percent numeric(6,2) NOT NULL,
    tariff_version_id bigint NOT NULL
);


ALTER TABLE public.tax_configs OWNER TO postgres;

--
-- Name: tax_configs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.tax_configs ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.tax_configs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    email character varying(255) NOT NULL,
    full_names character varying(255) NOT NULL,
    otp_code character varying(255),
    otp_expires_at timestamp(6) with time zone,
    password character varying(255) NOT NULL,
    phone_number character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    status character varying(255) NOT NULL,
    updated_at timestamp(6) with time zone NOT NULL
);


ALTER TABLE public.users OWNER TO postgres;

--
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

ALTER TABLE public.users ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Data for Name: audit_logs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.audit_logs (id, action, details, email, performed_at, user_id) FROM stdin;
1	LOGIN	User logged in successfully	admin@example.com	2026-06-05 09:35:16.706989+01	1
2	USER_REGISTRATION	User registered and OTP notification sent	furahacelia33@gmail.com	2026-06-05 09:37:35.180811+01	2
3	USER_REGISTRATION	User registered and OTP notification sent	furahaniyongiracelia@gmail.com	2026-06-05 11:09:33.614909+01	3
4	OTP_VERIFICATION	OTP verified and account activated	furahaniyongiracelia@gmail.com	2026-06-05 11:11:53.107659+01	3
5	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:16:55.399449+01	1
6	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:30:36.900925+01	1
7	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:42:25.67107+01	1
8	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:42:50.1014+01	1
9	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:45:36.266909+01	1
10	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:46:03.371423+01	1
11	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:49:14.758758+01	1
12	LOGIN	User logged in successfully	admin@example.com	2026-06-05 11:49:50.211592+01	1
\.


--
-- Data for Name: bills; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.bills (id, amount_paid, bill_reference, billing_month, billing_year, consumption_charge, created_at, due_date, outstanding_balance, service_charges_total, status, tax_total, total_amount, customer_id, generated_by, meter_id, meter_reading_id, tariff_version_id) FROM stdin;
\.


--
-- Data for Name: customers; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.customers (id, address, created_at, email, full_names, national_id, phone_number, status, updated_at) FROM stdin;
9	KN 5 Ave, Kigali	2026-06-05 11:49:50.272985+01	grace.m@example.com	Grace Mukamana	1199870012348765	+250788654321	ACTIVE	2026-06-05 11:49:50.272985+01
\.


--
-- Data for Name: meter_readings; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.meter_readings (id, billing_month, billing_year, created_at, current_reading, previous_reading, reading_date, units_consumed, captured_by, meter_id) FROM stdin;
\.


--
-- Data for Name: meters; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.meters (id, created_at, installation_date, meter_number, meter_type, status, customer_id) FROM stdin;
\.


--
-- Data for Name: notifications; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.notifications (id, created_at, email_sent, message, notification_type, recipient_email, recipient_name, status, subject, user_id) FROM stdin;
1	2026-06-05 09:35:12.768684+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
2	2026-06-05 09:37:31.324309+01	t	Your account verification OTP is: 419507. It expires in 10 minutes.	ACCOUNT_OTP	furahacelia33@gmail.com	FURAHA Celia	UNREAD	Verify Your Utility Billing Account	2
3	2026-06-05 11:09:28.385237+01	t	Your account verification OTP is: 418054. It expires in 10 minutes.	ACCOUNT_OTP	furahaniyongiracelia@gmail.com	ihirwe benie	UNREAD	Verify Your Utility Billing Account	3
4	2026-06-05 11:11:48.348732+01	t	Your Utility Billing account has been successfully activated. You can now log in.	ACCOUNT_ACTIVATED	furahaniyongiracelia@gmail.com	ihirwe benie	UNREAD	Account Activated	3
5	2026-06-05 11:16:51.173639+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
7	2026-06-05 11:30:33.434168+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
13	2026-06-05 11:42:22.180965+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
14	2026-06-05 11:42:47.084592+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
16	2026-06-05 11:45:32.731767+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
17	2026-06-05 11:46:00.357516+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
19	2026-06-05 11:49:11.056414+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
20	2026-06-05 11:49:46.927683+01	t	You have successfully logged in to the Utility Billing System.	LOGIN_ALERT	admin@example.com	System Administrator	UNREAD	New Login Detected	1
21	2026-06-05 11:49:50.278662+01	t	Dear Grace Mukamana, your customer account has been successfully registered. You will receive utility bills at this email address.	CUSTOMER_REGISTERED	grace.m@example.com	Grace Mukamana	UNREAD	Welcome to Utility Billing System	\N
\.


--
-- Data for Name: payments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.payments (id, amount_paid, created_at, payment_date, payment_method, bill_id, recorded_by) FROM stdin;
\.


--
-- Data for Name: penalty_configs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.penalty_configs (id, grace_days, penalty_name, penalty_rate_percent, tariff_version_id) FROM stdin;
\.


--
-- Data for Name: service_charges; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.service_charges (id, amount, charge_name, tariff_version_id) FROM stdin;
\.


--
-- Data for Name: tariff_tiers; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.tariff_tiers (id, max_units, min_units, rate_per_unit, tariff_version_id) FROM stdin;
\.


--
-- Data for Name: tariff_versions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.tariff_versions (id, created_at, effective_from, effective_to, flat_rate_per_unit, meter_type, pricing_model, status, version_number, created_by) FROM stdin;
\.


--
-- Data for Name: tax_configs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.tax_configs (id, tax_name, tax_rate_percent, tariff_version_id) FROM stdin;
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, created_at, email, full_names, otp_code, otp_expires_at, password, phone_number, role, status, updated_at) FROM stdin;
1	2026-06-05 09:16:17.684917+01	admin@example.com	System Administrator	\N	\N	$2a$10$ftp9LM/pGxqA2plpC/s13ebVaan.OAOgpfYDCK8UQUQO.OVtxdOn.	+250788000000	ROLE_ADMIN	ACTIVE	2026-06-05 09:16:17.684917+01
2	2026-06-05 09:37:31.324309+01	furahacelia33@gmail.com	FURAHA Celia	419507	2026-06-05 09:47:31.324309+01	$2a$10$soUTlGcX9bEskD73IrnmQeN7twZHdCwHepFbNrZHHGakFb6DUP1J.	0788123456	ROLE_CUSTOMER	INACTIVE	2026-06-05 09:37:31.324309+01
3	2026-06-05 11:09:28.348011+01	furahaniyongiracelia@gmail.com	ihirwe benie	\N	\N	$2a$10$PsSHfJ3EKQ.nLtZIDQ/RnOrAOplo24gEiL2YIkfR9mOgTN/lgAJDW	0780386222	ROLE_CUSTOMER	ACTIVE	2026-06-05 11:11:53.115567+01
\.


--
-- Name: audit_logs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.audit_logs_id_seq', 12, true);


--
-- Name: bills_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.bills_id_seq', 1, false);


--
-- Name: customers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.customers_id_seq', 9, true);


--
-- Name: meter_readings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.meter_readings_id_seq', 1, false);


--
-- Name: meters_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.meters_id_seq', 1, false);


--
-- Name: notifications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.notifications_id_seq', 21, true);


--
-- Name: payments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.payments_id_seq', 1, false);


--
-- Name: penalty_configs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.penalty_configs_id_seq', 1, false);


--
-- Name: service_charges_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.service_charges_id_seq', 1, false);


--
-- Name: tariff_tiers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.tariff_tiers_id_seq', 1, false);


--
-- Name: tariff_versions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.tariff_versions_id_seq', 1, false);


--
-- Name: tax_configs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.tax_configs_id_seq', 1, false);


--
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 3, true);


--
-- Name: audit_logs audit_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_pkey PRIMARY KEY (id);


--
-- Name: bills bills_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT bills_pkey PRIMARY KEY (id);


--
-- Name: customers customers_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT customers_pkey PRIMARY KEY (id);


--
-- Name: meter_readings meter_readings_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT meter_readings_pkey PRIMARY KEY (id);


--
-- Name: meters meters_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meters
    ADD CONSTRAINT meters_pkey PRIMARY KEY (id);


--
-- Name: notifications notifications_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT notifications_pkey PRIMARY KEY (id);


--
-- Name: payments payments_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT payments_pkey PRIMARY KEY (id);


--
-- Name: penalty_configs penalty_configs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.penalty_configs
    ADD CONSTRAINT penalty_configs_pkey PRIMARY KEY (id);


--
-- Name: service_charges service_charges_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_charges
    ADD CONSTRAINT service_charges_pkey PRIMARY KEY (id);


--
-- Name: tariff_tiers tariff_tiers_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tariff_tiers
    ADD CONSTRAINT tariff_tiers_pkey PRIMARY KEY (id);


--
-- Name: tariff_versions tariff_versions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tariff_versions
    ADD CONSTRAINT tariff_versions_pkey PRIMARY KEY (id);


--
-- Name: tax_configs tax_configs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tax_configs
    ADD CONSTRAINT tax_configs_pkey PRIMARY KEY (id);


--
-- Name: bills uk2dw0v70ntv7lky5j1a93q4j5s; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT uk2dw0v70ntv7lky5j1a93q4j5s UNIQUE (bill_reference);


--
-- Name: users uk6dotkott2kjsp8vw4d0m25fb7; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk6dotkott2kjsp8vw4d0m25fb7 UNIQUE (email);


--
-- Name: customers uk6v6x92wb400iwh6unf5rwiim4; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT uk6v6x92wb400iwh6unf5rwiim4 UNIQUE (phone_number);


--
-- Name: users uk9q63snka3mdh91as4io72espi; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk9q63snka3mdh91as4io72espi UNIQUE (phone_number);


--
-- Name: customers uke9mc7sqi5m0vi278e2h2tmioe; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT uke9mc7sqi5m0vi278e2h2tmioe UNIQUE (national_id);


--
-- Name: meters ukk56j5m520o5me94hml3y3u772; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meters
    ADD CONSTRAINT ukk56j5m520o5me94hml3y3u772 UNIQUE (meter_number);


--
-- Name: customers ukrfbvkrffamfql7cjmen8v976v; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.customers
    ADD CONSTRAINT ukrfbvkrffamfql7cjmen8v976v UNIQUE (email);


--
-- Name: bills uq_bill_reading; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT uq_bill_reading UNIQUE (meter_reading_id);


--
-- Name: meter_readings uq_meter_reading_month_year; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT uq_meter_reading_month_year UNIQUE (meter_id, billing_month, billing_year);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: bills trg_after_bill_insert; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_after_bill_insert AFTER INSERT ON public.bills FOR EACH ROW EXECUTE FUNCTION public.fn_notify_bill_generated();


--
-- Name: bills trg_before_bill_payment_update; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_before_bill_payment_update BEFORE UPDATE ON public.bills FOR EACH ROW EXECUTE FUNCTION public.fn_process_full_payment();


--
-- Name: tariff_versions fk4mrswsmioashkpfo4vymd35ou; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tariff_versions
    ADD CONSTRAINT fk4mrswsmioashkpfo4vymd35ou FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- Name: payments fk9565r6579khpdjxnyla0l2ycd; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT fk9565r6579khpdjxnyla0l2ycd FOREIGN KEY (bill_id) REFERENCES public.bills(id);


--
-- Name: payments fka6nye1mj985yt9mg3umq45fnq; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payments
    ADD CONSTRAINT fka6nye1mj985yt9mg3umq45fnq FOREIGN KEY (recorded_by) REFERENCES public.users(id);


--
-- Name: meter_readings fkbvqyhi6ytu4npiu57a4k4ammf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT fkbvqyhi6ytu4npiu57a4k4ammf FOREIGN KEY (captured_by) REFERENCES public.users(id);


--
-- Name: meters fkdgg79dhtsr0eumbce7ipw58lj; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meters
    ADD CONSTRAINT fkdgg79dhtsr0eumbce7ipw58lj FOREIGN KEY (customer_id) REFERENCES public.customers(id);


--
-- Name: bills fkfes5685l6y4urtsc0cq3cobo1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkfes5685l6y4urtsc0cq3cobo1 FOREIGN KEY (meter_id) REFERENCES public.meters(id);


--
-- Name: bills fkft95715rc4rh9cyxlqpydvrqk; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkft95715rc4rh9cyxlqpydvrqk FOREIGN KEY (generated_by) REFERENCES public.users(id);


--
-- Name: service_charges fki2wayi9nfed26cbh774ylvotx; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.service_charges
    ADD CONSTRAINT fki2wayi9nfed26cbh774ylvotx FOREIGN KEY (tariff_version_id) REFERENCES public.tariff_versions(id);


--
-- Name: bills fkj2n7rynce24bwefpwn5b4k4ks; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkj2n7rynce24bwefpwn5b4k4ks FOREIGN KEY (tariff_version_id) REFERENCES public.tariff_versions(id);


--
-- Name: bills fkjktiv3utpgao93xx3homxrhuf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkjktiv3utpgao93xx3homxrhuf FOREIGN KEY (meter_reading_id) REFERENCES public.meter_readings(id);


--
-- Name: meter_readings fknalaulqjlf29g1dlukdeyg0g4; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.meter_readings
    ADD CONSTRAINT fknalaulqjlf29g1dlukdeyg0g4 FOREIGN KEY (meter_id) REFERENCES public.meters(id);


--
-- Name: tariff_tiers fkot1yfhcx3k46gt82d4xu2xf9f; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tariff_tiers
    ADD CONSTRAINT fkot1yfhcx3k46gt82d4xu2xf9f FOREIGN KEY (tariff_version_id) REFERENCES public.tariff_versions(id);


--
-- Name: bills fkoy9sc2dmxj2qwjeiiilf3yuxp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.bills
    ADD CONSTRAINT fkoy9sc2dmxj2qwjeiiilf3yuxp FOREIGN KEY (customer_id) REFERENCES public.customers(id);


--
-- Name: penalty_configs fkoypu4kdvkvk3qj8tac0qy8jb1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.penalty_configs
    ADD CONSTRAINT fkoypu4kdvkvk3qj8tac0qy8jb1 FOREIGN KEY (tariff_version_id) REFERENCES public.tariff_versions(id);


--
-- Name: tax_configs fktkjiasdeh1ctn0h1y40hdv8di; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.tax_configs
    ADD CONSTRAINT fktkjiasdeh1ctn0h1y40hdv8di FOREIGN KEY (tariff_version_id) REFERENCES public.tariff_versions(id);


--
-- PostgreSQL database dump complete
--

\unrestrict 2lnzVtaXV6bIO4pjo4MJwM9RljDbaONufYhuN50WydjBEhceS1wU1uFEs9oRdD3

