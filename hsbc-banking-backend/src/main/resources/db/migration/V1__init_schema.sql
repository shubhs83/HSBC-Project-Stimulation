-- =============================================
-- HSBC China Internal Banking System
-- V1__init_schema.sql — Complete DB Schema
-- =============================================

-- ENUMS
CREATE TYPE employee_role AS ENUM ('BANK_EMPLOYEE', 'LOAN_OFFICER', 'SYSTEM_ADMIN');
CREATE TYPE customer_status AS ENUM ('ACTIVE', 'SUSPENDED', 'CLOSED');
CREATE TYPE account_type AS ENUM ('SAVINGS', 'CURRENT');
CREATE TYPE account_status AS ENUM ('ACTIVE', 'FROZEN', 'CLOSED');
CREATE TYPE transaction_status AS ENUM ('SUCCESS', 'FAILED', 'PENDING', 'REVERSED');
CREATE TYPE loan_status AS ENUM ('PENDING', 'APPROVED', 'REJECTED', 'DEFAULTED');

-- =============================================
-- TABLE 1: employees
-- =============================================
CREATE TABLE employees (
    employee_id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username          VARCHAR(50)  UNIQUE NOT NULL,
    password_hash     VARCHAR(255) NOT NULL,
    full_name         VARCHAR(100) NOT NULL,
    email             VARCHAR(100) UNIQUE NOT NULL,
    role              employee_role NOT NULL,
    failed_login_count INT DEFAULT 0,
    is_locked         BOOLEAN DEFAULT FALSE,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================
-- TABLE 2: customers
-- =============================================
CREATE TABLE customers (
    customer_id   VARCHAR(20)  PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) UNIQUE NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    date_of_birth DATE         NOT NULL,
    address       TEXT,
    status        customer_status NOT NULL DEFAULT 'ACTIVE',
    created_by    UUID REFERENCES employees(employee_id),
    created_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================
-- TABLE 3: accounts
-- =============================================
CREATE TABLE accounts (
    account_number     CHAR(16)    PRIMARY KEY,
    customer_id        VARCHAR(20) NOT NULL REFERENCES customers(customer_id),
    account_type       account_type NOT NULL,
    balance            DECIMAL(18,2) NOT NULL DEFAULT 0.00,
    currency           CHAR(3) DEFAULT 'CNY',
    status             account_status NOT NULL DEFAULT 'ACTIVE',
    daily_transfer_used DECIMAL(18,2) DEFAULT 0.00,
    daily_reset_date   DATE NOT NULL DEFAULT CURRENT_DATE,
    opened_by          UUID REFERENCES employees(employee_id),
    opened_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================
-- TABLE 4: transactions
-- =============================================
CREATE TABLE transactions (
    transaction_id     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_number   VARCHAR(50) UNIQUE NOT NULL,
    source_account     CHAR(16) REFERENCES accounts(account_number),
    destination_account CHAR(16) REFERENCES accounts(account_number),
    amount             DECIMAL(18,2) NOT NULL,
    currency           CHAR(3) DEFAULT 'CNY',
    status             transaction_status NOT NULL DEFAULT 'PENDING',
    fraud_flag         BOOLEAN DEFAULT FALSE,
    idempotency_key    VARCHAR(100) UNIQUE,
    remarks            TEXT,
    initiated_by       UUID REFERENCES employees(employee_id),
    created_at         TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================
-- TABLE 5: loan_applications
-- =============================================
CREATE TABLE loan_applications (
    loan_id            VARCHAR(30) PRIMARY KEY,
    customer_id        VARCHAR(20) NOT NULL REFERENCES customers(customer_id),
    requested_amount   DECIMAL(18,2) NOT NULL,
    approved_amount    DECIMAL(18,2),
    status             loan_status NOT NULL DEFAULT 'PENDING',
    rejection_reason   VARCHAR(100),
    officer_remarks    TEXT,
    reviewed_by        UUID REFERENCES employees(employee_id),
    reviewed_at        TIMESTAMP,
    created_at         TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================
-- TABLE 6: audit_log (Immutable — No Update/Delete)
-- =============================================
CREATE TABLE audit_log (
    log_id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type    VARCHAR(50) NOT NULL,
    entity_id     VARCHAR(50) NOT NULL,
    entity_type   VARCHAR(30) NOT NULL,
    performed_by  UUID REFERENCES employees(employee_id),
    ip_address    VARCHAR(45) NOT NULL,
    user_agent    TEXT,
    payload       JSONB,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- =============================================
-- INDEXES — Performance Optimization
-- =============================================
CREATE UNIQUE INDEX idx_emp_username   ON employees(username);
CREATE UNIQUE INDEX idx_cust_email     ON customers(email);
CREATE INDEX        idx_acc_customer   ON accounts(customer_id);
CREATE INDEX        idx_txn_source     ON transactions(source_account, created_at);
CREATE UNIQUE INDEX idx_txn_idem       ON transactions(idempotency_key);
CREATE INDEX        idx_txn_fraud      ON transactions(fraud_flag) WHERE fraud_flag = TRUE;
CREATE INDEX        idx_audit_entity   ON audit_log(entity_id, entity_type);
CREATE INDEX        idx_audit_actor    ON audit_log(performed_by);

-- =============================================
-- DEFAULT ADMIN USER (password: Admin@1234)
-- =============================================
INSERT INTO employees (
    employee_id, username, password_hash, full_name, email, role
) VALUES (
    gen_random_uuid(),
    'admin',
    '$2a$12$tQCqSFVBiGGFhDQjJaOiF.9k3Q2mVJ7KvX5ZsYpNuW1mR8hLdG3Ey',
    'System Administrator',
    'admin@hsbcchina.internal',
    'SYSTEM_ADMIN'
);