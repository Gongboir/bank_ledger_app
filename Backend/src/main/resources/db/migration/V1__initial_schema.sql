-- Flyway Migration V1: Initial Schema
-- Creates tables for accounts and transactions with JOINED inheritance
-- Accounts table
CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
-- Base transactions table (for JOINED inheritance)
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_type VARCHAR(31) NOT NULL,
    date DATE NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    description VARCHAR(500),
    account_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);
-- Payments table (extends transactions)
CREATE TABLE payments (
    id BIGINT PRIMARY KEY,
    incoming_interest DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    outgoing_interest DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    CONSTRAINT fk_payments_transaction FOREIGN KEY (id) REFERENCES transactions(id) ON DELETE CASCADE
);
-- Transfers table (extends transactions)
CREATE TABLE transfers (
    id BIGINT PRIMARY KEY,
    sender VARCHAR(255),
    recipient VARCHAR(255),
    transfer_type VARCHAR(31),
    CONSTRAINT fk_transfers_transaction FOREIGN KEY (id) REFERENCES transactions(id) ON DELETE CASCADE
);
-- Indexes for performance
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_date ON transactions(date);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);
CREATE INDEX idx_accounts_name ON accounts(name);