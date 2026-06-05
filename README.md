# Utility Billing System

A Spring Boot backend for managing water and electricity billing for a national utility company (WASAC/REG Rwanda).
Covers customer management, meter readings, versioned tariffs, bill generation, payment processing,
JWT authentication, role-based access control, email notifications, and PostgreSQL database routines.

---

## Table of Contents

1. [Prerequisites](#1-prerequisites)
2. [First-Time Setup on Any Computer](#2-first-time-setup-on-any-computer)
3. [Running the Application](#3-running-the-application)
4. [Swagger UI and Authentication](#4-swagger-ui-and-authentication)
5. [Task 1 – User Management and Security (JWT)](#5-task-1--user-management-and-security-jwt)
6. [Task 2 – Customer and Meter Management](#6-task-2--customer-and-meter-management)
7. [Task 3 – Meter Reading Management](#7-task-3--meter-reading-management)
8. [Task 4 – Tariff, Tax, and Penalty Configuration](#8-task-4--tariff-tax-and-penalty-configuration)
9. [Task 5 – Bill Generation and Payment Processing](#9-task-5--bill-generation-and-payment-processing)
10. [Task 6 – Database Routines and Messaging](#10-task-6--database-routines-and-messaging)
11. [Project Structure](#11-project-structure)
12. [Database Export](#12-database-export)

---

## 1. Prerequisites

Install all of the following before running the project on any computer.

| Tool | Version | Download |
|---|---|---|
| Java JDK | 21 or higher | https://adoptium.net |
| PostgreSQL | 14 or higher | https://www.postgresql.org/download |
| Git | Latest | https://git-scm.com |
| Postman (optional) | Latest | https://www.postman.com |

> Maven is **not required** separately. The project includes a Maven Wrapper (`mvnw.cmd` on Windows, `./mvnw` on Linux/Mac) that downloads Maven automatically.

---

## 2. First-Time Setup on Any Computer

### Step 1 — Clone the project

```powershell
git clone <your-repo-url>
cd java-springboot-template
```

### Step 2 — Create your environment file

```powershell
copy .env.example .env
```

On Linux/Mac:
```bash
cp .env.example .env
```

### Step 3 — Edit `.env` with your local values

Open `.env` and fill in every value:

```properties
# --- Database ---
DB_URL=jdbc:postgresql://localhost:5432/ne
DB_USERNAME=postgres
DB_PASSWORD=YOUR_POSTGRES_PASSWORD
DB_DDL_AUTO=update
DB_SHOW_SQL=true

# --- JWT Security ---
APP_JWT_SECRET=change-this-to-a-long-random-secret-with-at-least-32-characters
APP_JWT_EXPIRATION_MS=86400000

# --- OTP ---
OTP_EXPIRATION_MINUTES=10

# --- Default Admin Account (seeded on first startup) ---
ADMIN_FULL_NAMES=System Administrator
ADMIN_PHONE_NUMBER=+250788000000
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=Admin123!

# --- SMTP Email (Gmail example) ---
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your-email@gmail.com
SMTP_PASSWORD=your-gmail-app-password
SMTP_AUTH=true
SMTP_STARTTLS=true
MAIL_FROM=your-email@gmail.com
```

> **Gmail tip**: Go to Google Account → Security → 2-Step Verification → App Passwords.
> Generate an App Password for "Mail" and use it as `SMTP_PASSWORD`.

### Step 4 — Create the PostgreSQL database

Open a terminal and run:

```powershell
createdb -U postgres ne
```

If `createdb` is not on your PATH, use the full path:

```powershell
# Windows (PostgreSQL 18 example)
& "C:\Program Files\PostgreSQL\18\bin\createdb.exe" -U postgres ne
```

Or open pgAdmin and manually create a database named **`ne`**.

---

## 3. Running the Application

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / Mac:**
```bash
./mvnw spring-boot:run
```

**Build a JAR and run it:**
```powershell
.\mvnw.cmd clean package -DskipTests
java -jar target\utility-billing-0.0.1-SNAPSHOT.jar
```

The application starts on **http://localhost:8080**

On first startup, the system automatically:
- Creates all database tables (Hibernate DDL)
- Seeds the default admin account from `.env`
- Applies all PostgreSQL triggers and stored procedures

---

## 4. Swagger UI and Authentication

Open Swagger in your browser:

```
http://localhost:8080/swagger-ui/index.html
```

### How to authenticate in Swagger

1. Log in using `POST /api/auth/login` (see Task 1 below) — copy the `token` value from the response
2. Click the **Authorize** button (top right of Swagger UI)
3. Paste the token in the format: `Bearer YOUR_TOKEN_HERE`
4. Click **Authorize** — all secured endpoints are now accessible

---

## 5. Task 1 — User Management and Security (JWT)

### Register a new user

```
POST /api/auth/register
```
```json
{
  "fullNames": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+250788123456",
  "password": "Password1!"
}
```

Expected response: `201 Created` with your email and a message to check your inbox for the OTP.

### Verify OTP (activate account)

Check your email for the 6-digit OTP, then call:

```
POST /api/auth/verify-otp
```
```json
{
  "email": "john@example.com",
  "otp": "847261"
}
```

Expected response: `200 OK` — account is now ACTIVE.

### Login

```
POST /api/auth/login
```
```json
{
  "email": "admin@example.com",
  "password": "Admin123!"
}
```

Expected response: `200 OK` with a JWT token. Copy the token and authorize in Swagger.

### View all users (ADMIN only)

```
GET /api/users
Authorization: Bearer <admin-token>
```

### Activate or deactivate a user (ADMIN only)

```
PATCH /api/users/{id}/status
Authorization: Bearer <admin-token>
```
```json
{
  "status": "INACTIVE"
}
```

### View your notifications

```
GET /api/notifications/me
Authorization: Bearer <your-token>
```

---

## 6. Task 2 — Customer and Meter Management

> Authorize as admin first.

### Register a customer

```
POST /api/customers
```
```json
{
  "fullNames": "Alice Uwimana",
  "nationalId": "1199880012345678",
  "email": "alice@example.com",
  "phoneNumber": "+250788000001",
  "address": "KG 123 St, Kigali"
}
```

### List all customers

```
GET /api/customers
```

### Update customer status

```
PATCH /api/customers/{id}/status
```
```json
{
  "status": "INACTIVE"
}
```

### Install a meter for a customer

```
POST /api/meters
```
```json
{
  "customerId": 1,
  "meterNumber": "MTR-2026-001",
  "meterType": "WATER",
  "installationDate": "2024-01-15"
}
```

> `meterType` is either `WATER` or `ELECTRICITY`.

### List meters for a customer

```
GET /api/meters/customer/{customerId}
```

### Change meter status

```
PATCH /api/meters/{id}/status
```
```json
{
  "status": "INACTIVE"
}
```

---

## 7. Task 3 — Meter Reading Management

> Authorize as OPERATOR or ADMIN.

### Capture a meter reading

```
POST /api/readings
```
```json
{
  "meterId": 1,
  "previousReading": 0.00,
  "currentReading": 25.00,
  "readingDate": "2026-06-05"
}
```

Business rules enforced:
- Meter must be ACTIVE
- `currentReading` must be greater than `previousReading`
- Only one reading per meter per month/year

### View all readings

```
GET /api/readings
```

### View readings for a specific meter

```
GET /api/readings/meter/{meterId}
```

### View readings by billing period

```
GET /api/readings/month?month=6&year=2026
```

---

## 8. Task 4 — Tariff, Tax, and Penalty Configuration

> Authorize as ADMIN.

### Create a FLAT tariff (single rate per unit)

```
POST /api/tariffs
```
```json
{
  "meterType": "WATER",
  "effectiveFrom": "2026-07-01",
  "pricingModel": "FLAT",
  "flatRatePerUnit": 250.00,
  "serviceCharges": [
    { "chargeName": "Meter Rental Fee", "amount": 500.00 }
  ],
  "taxConfigs": [
    { "taxName": "VAT", "taxRatePercent": 18.00 }
  ],
  "penaltyConfigs": [
    { "penaltyName": "Late Payment Penalty", "penaltyRatePercent": 5.00, "graceDays": 30 }
  ]
}
```

### Create a TIERED tariff (band-based rates)

```
POST /api/tariffs
```
```json
{
  "meterType": "ELECTRICITY",
  "effectiveFrom": "2026-07-01",
  "pricingModel": "TIERED",
  "tiers": [
    { "minUnits": 0, "maxUnits": 10, "ratePerUnit": 100.00 },
    { "minUnits": 10, "maxUnits": 50, "ratePerUnit": 150.00 },
    { "minUnits": 50, "maxUnits": null, "ratePerUnit": 200.00 }
  ],
  "serviceCharges": [
    { "chargeName": "Infrastructure Levy", "amount": 1000.00 }
  ],
  "taxConfigs": [
    { "taxName": "VAT", "taxRatePercent": 18.00 }
  ],
  "penaltyConfigs": [
    { "penaltyName": "Late Payment Penalty", "penaltyRatePercent": 5.00, "graceDays": 30 }
  ]
}
```

> Creating a new tariff automatically **archives** the previous active tariff for the same meter type.
> The last tier must have `maxUnits: null` (unbounded top band).

### View the active tariff for a meter type

```
GET /api/tariffs/active?meterType=WATER
```

### List all versions

```
GET /api/tariffs/by-type?meterType=WATER
```

---

## 9. Task 5 — Bill Generation and Payment Processing

> Authorize as ADMIN or FINANCE.

### Generate a bill from a meter reading

```
POST /api/bills/generate
```
```json
{
  "meterReadingId": 1
}
```

The system automatically:
- Looks up the active tariff for the meter's type
- Calculates consumption charge (FLAT or TIERED)
- Adds fixed service charges
- Applies tax percentages
- Sets due date to 30 days from today
- Generates a unique bill reference (e.g. `BILL-202606-000001`)
- Sends a `BILL_GENERATED` email to the customer

### View all bills

```
GET /api/bills
```

### View bills for a customer

```
GET /api/bills/customer/{customerId}
```

### Filter bills by status

```
GET /api/bills/status?status=PENDING
GET /api/bills/status?status=PARTIAL
GET /api/bills/status?status=PAID
GET /api/bills/status?status=OVERDUE
```

### Record a payment (partial or full)

```
POST /api/payments
```
```json
{
  "billId": 1,
  "amountPaid": 3000.00,
  "paymentMethod": "MOBILE_MONEY",
  "paymentDate": "2026-06-05"
}
```

`paymentMethod` options: `CASH`, `BANK_TRANSFER`, `MOBILE_MONEY`

Rules enforced:
- Amount must be > 0
- Amount must not exceed outstanding balance (no overpayments)
- Cannot pay an already PAID bill
- Bill status auto-updates: `PENDING → PARTIAL → PAID`
- When fully paid, a `PAYMENT_COMPLETED` email is sent to the customer

### View payment history for a bill

```
GET /api/payments/bill/{billId}
```

---

## 10. Task 6 — Database Routines and Messaging

Database routines are automatically applied every time the application starts.
They are located in `src/main/resources/db/routines/`.

| File | Type | When it fires |
|---|---|---|
| `01_fn_notify_bill_generated.sql` | PL/pgSQL Function | Called by trigger on every bill INSERT |
| `02_fn_process_full_payment.sql` | PL/pgSQL Function | Called by trigger on every bill UPDATE |
| `03_trg_after_bill_insert.sql` | Trigger | AFTER INSERT on `bills` |
| `04_trg_before_bill_payment_update.sql` | Trigger | BEFORE UPDATE on `bills` |
| `05_sp_mark_overdue_bills.sql` | Stored Procedure | Callable manually |
| `06_sp_customer_bill_summary.sql` | Cursor-like Function | Callable manually |

### Verify triggers are installed

Open pgAdmin or psql and run:

```sql
SELECT tgname, tgtype
FROM   pg_trigger
WHERE  tgrelid = 'bills'::regclass;
```

Expected: `trg_after_bill_insert` and `trg_before_bill_payment_update`

### Verify notifications after bill generation

After calling `POST /api/bills/generate`, run:

```sql
SELECT id, subject, message, notification_type, created_at
FROM   notifications
ORDER  BY created_at DESC
LIMIT  5;
```

You will see a `BILL_GENERATED` row inserted by the database trigger.

### Verify notifications after full payment

After paying off the full outstanding balance:

```sql
SELECT id, subject, message, notification_type
FROM   notifications
WHERE  notification_type = 'PAYMENT_COMPLETED'
ORDER  BY created_at DESC
LIMIT  5;
```

The message follows the required format:
> *"Dear Alice Uwimana, Your 06/2026 utility bill of 7,375.00 FRW has been successfully processed."*

### Call the overdue bills procedure manually

In pgAdmin or psql:

```sql
CALL sp_mark_overdue_bills();
```

### Get a customer's bill summary (cursor-style function)

```sql
SELECT * FROM sp_customer_bill_summary(1);
```

Returns: bill ID, reference, billing period, total, paid, balance, status, due date.

---

## 11. Project Structure

```
src/main/java/com/utility/billing/
│
├── auth/               # Registration, OTP verification, login
├── user/               # User entity, roles, status, user management
├── audit/              # Audit log entity and service
├── security/           # JWT filter, JWT service, Spring Security config
│
├── customer/           # Customer entity, CRUD, status management
├── meter/              # Meter entity, CRUD, meter types
├── reading/            # Meter reading capture and validation
│
├── tariff/             # Tariff versioning, tiers, service charges, taxes, penalties
├── bill/               # Bill generation from readings + tariffs
├── payment/            # Payment recording, partial/full, auto-status
│
├── notification/       # In-app notifications + email delivery
├── mail/               # SMTP email service and HTML template builder
│
├── common/
│   ├── exception/      # GlobalExceptionHandler, custom exceptions, ApiError
│   └── validation/     # Centralized regex patterns (phone, national ID, password, etc.)
│
└── config/             # OpenAPI, admin seeder, DB routine initializer

src/main/resources/
├── application.properties
├── db/
│   ├── export/         # Schema and full DB exports
│   └── routines/       # PostgreSQL triggers and stored procedures (01–06)
└── templates/email/    # HTML email templates (OTP, notifications)
```

### Role permissions summary

| Endpoint area | ADMIN | OPERATOR | FINANCE | CUSTOMER |
|---|---|---|---|---|
| User management | Full | — | — | View own |
| Customer management | Full | View | View | — |
| Meter management | Full | View | View | — |
| Meter readings | Full | Capture + View | View | — |
| Tariff configuration | Full | View | View | — |
| Bill generation | Generate + View | — | Generate + View | View own |
| Payment recording | Record + View | — | Record + View | View own |
| Notifications | All | Own | Own | Own |

---

## 12. Database Export

Schema-only and full exports are saved automatically at:

```
src/main/resources/db/export/utility_billing_schema.sql
src/main/resources/db/export/utility_billing_full_export.sql
```

To export manually (Windows):

```powershell
$env:PGPASSWORD='YOUR_PASSWORD'
& "C:\Program Files\PostgreSQL\18\bin\pg_dump.exe" -U postgres -d ne --schema-only -f "src\main\resources\db\export\utility_billing_schema.sql"
& "C:\Program Files\PostgreSQL\18\bin\pg_dump.exe" -U postgres -d ne -f "src\main\resources\db\export\utility_billing_full_export.sql"
```

To restore the database on a new computer:

```powershell
$env:PGPASSWORD='YOUR_PASSWORD'
& "C:\Program Files\PostgreSQL\18\bin\createdb.exe" -U postgres ne
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d ne -f "src\main\resources\db\export\utility_billing_full_export.sql"
```

---

> Built with Spring Boot 4.0, Spring Security, JWT, Spring Data JPA, PostgreSQL, Jakarta Validation, Swagger/OpenAPI, and JavaMail.
