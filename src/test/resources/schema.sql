-- Test schema for BankingApp integration tests
-- This script runs before each test class to set up the database schema

-- Customer table
CREATE TABLE IF NOT EXISTS customer_records (
    nik VARCHAR(50) NOT NULL PRIMARY KEY,
    full_name VARCHAR(255),
    place_of_birth VARCHAR(255),
    date_of_birth DATE,
    phone_number VARCHAR(50),
    gender VARCHAR(50),
    identity_address VARCHAR(500),
    current_address VARCHAR(500),
    email_address VARCHAR(255),
    nationality VARCHAR(100),
    marital_status VARCHAR(50),
    mother_maiden_name VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Employee table
CREATE TABLE IF NOT EXISTS employee (
    employee_id VARCHAR(50) NOT NULL PRIMARY KEY,
    nik VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(255),
    gender VARCHAR(50),
    place_of_birth VARCHAR(255),
    date_of_birth DATE,
    address VARCHAR(500),
    phone_number VARCHAR(50),
    position VARCHAR(100),
    bank_names VARCHAR(255),
    account_number VARCHAR(100),
    npwp VARCHAR(100),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Employee accounts table
CREATE TABLE IF NOT EXISTS employee_accounts (
    employee_id VARCHAR(50) NOT NULL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role_id VARCHAR(3) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Role table
CREATE TABLE IF NOT EXISTS role (
    role_id VARCHAR(3) NOT NULL PRIMARY KEY,
    description VARCHAR(100)
);

-- Bank accounts table
CREATE TABLE IF NOT EXISTS bank_accounts (
    account_number VARCHAR(50) NOT NULL PRIMARY KEY,
    balance DECIMAL(19,2),
    account_type VARCHAR(50),
    nik VARCHAR(50)
);

-- Bank code table
CREATE TABLE IF NOT EXISTS bank_code (
    code_bank VARCHAR(20) NOT NULL PRIMARY KEY,
    bank_name VARCHAR(100),
    swift_code VARCHAR(50)
);

-- Transaction history table
CREATE TABLE IF NOT EXISTS transaction_history (
    transaction_id VARCHAR(39) NOT NULL PRIMARY KEY,
    sender_account_number VARCHAR(50),
    sender_bank VARCHAR(100),
    receiver_account_number VARCHAR(50),
    receiver_bank VARCHAR(100),
    amount DECIMAL(19,2),
    transaction_type VARCHAR(50),
    status VARCHAR(50),
    created_at TIMESTAMP
);

-- Cash deposit table
CREATE TABLE IF NOT EXISTS cash_deposit (
    deposit_id VARCHAR(36) NOT NULL PRIMARY KEY,
    transaction_id VARCHAR(39) NOT NULL UNIQUE,
    depositor_identity_number VARCHAR(35) NOT NULL,
    depositor_name VARCHAR(255) NOT NULL,
    deposit_slip_number VARCHAR(50) NOT NULL,
    branch_name VARCHAR(100) NOT NULL,
    teller_id VARCHAR(36) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (transaction_id) REFERENCES transaction_history(transaction_id)
);

-- Country code phone table
CREATE TABLE IF NOT EXISTS countrycodesphone (
    isocode VARCHAR(3) NOT NULL PRIMARY KEY,
    country VARCHAR(100),
    countrytelephonecodes VARCHAR(20)
);

-- Region table
CREATE TABLE IF NOT EXISTS region (
    regioncode VARCHAR(20) NOT NULL PRIMARY KEY,
    country VARCHAR(100),
    state VARCHAR(100),
    city VARCHAR(100),
    district VARCHAR(100),
    subdistrict VARCHAR(100)
);

-- User credential table
CREATE TABLE IF NOT EXISTS user_credential (
    credential_id VARCHAR(50) NOT NULL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nik VARCHAR(50),
    service_type VARCHAR(50),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);