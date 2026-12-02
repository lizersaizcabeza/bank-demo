CREATE SCHEMA IF NOT EXISTS banking;

CREATE TABLE banking.customers (
    id UUID PRIMARY KEY,
    document_type VARCHAR(32) NOT NULL
);

CREATE TABLE banking.accounts (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES banking.customers (id),
    account_type VARCHAR(32) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),
    status VARCHAR(32) NOT NULL,
    balance_amount NUMERIC(19, 4) NOT NULL CHECK (balance_amount >= 0),
    balance_currency VARCHAR(3) NOT NULL,
    CONSTRAINT accounts_status_check CHECK (status IN ('ACTIVE', 'BLOCKED', 'CLOSED'))
);

CREATE INDEX accounts_customer_id_idx ON banking.accounts (customer_id);

CREATE TABLE banking.payments (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL,
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    merchant_id VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(32) NOT NULL,
    captured_amount NUMERIC(19, 4) NOT NULL CHECK (captured_amount >= 0 AND captured_amount <= amount),
    captured_currency VARCHAR(3) NOT NULL,
    rejection_reason VARCHAR(500),
    captured_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT payments_status_check CHECK (status IN ('AUTHORIZED', 'CAPTURED', 'REJECTED')),
    CONSTRAINT payments_currency_check CHECK (currency = captured_currency),
    CONSTRAINT payments_outcome_check CHECK (
        (status = 'AUTHORIZED' AND captured_amount = 0 AND rejection_reason IS NULL AND captured_at IS NULL)
        OR (status = 'CAPTURED' AND captured_amount > 0 AND rejection_reason IS NULL AND captured_at IS NOT NULL)
        OR (
            status = 'REJECTED'
            AND captured_amount = 0
            AND rejection_reason IS NOT NULL
            AND length(trim(rejection_reason)) > 0
            AND captured_at IS NULL
        )
    )
);

CREATE INDEX payments_account_id_idx ON banking.payments (account_id);

CREATE TABLE banking.transfers (
    id UUID PRIMARY KEY,
    source_account_id UUID NOT NULL,
    target_account_id UUID NOT NULL,
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(32) NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    rejection_reason VARCHAR(500),
    CONSTRAINT transfers_accounts_check CHECK (source_account_id <> target_account_id),
    CONSTRAINT transfers_status_check CHECK (status IN ('REQUESTED', 'COMPLETED', 'REJECTED')),
    CONSTRAINT transfers_outcome_check CHECK (
        (status = 'REQUESTED' AND completed_at IS NULL AND rejection_reason IS NULL)
        OR (status = 'COMPLETED' AND completed_at >= requested_at AND rejection_reason IS NULL)
        OR (
            status = 'REJECTED'
            AND completed_at IS NULL
            AND rejection_reason IS NOT NULL
            AND length(trim(rejection_reason)) > 0
        )
    )
);

CREATE INDEX transfers_source_account_id_idx ON banking.transfers (source_account_id);
CREATE INDEX transfers_target_account_id_idx ON banking.transfers (target_account_id);

CREATE TABLE banking.ledger_entries (
    id UUID PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES banking.accounts (id),
    operation_id UUID NOT NULL,
    operation_type VARCHAR(32) NOT NULL,
    direction VARCHAR(16) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT ledger_operation_type_check CHECK (operation_type IN ('PAYMENT', 'TRANSFER')),
    CONSTRAINT ledger_direction_check CHECK (direction IN ('DEBIT', 'CREDIT')),
    CONSTRAINT ledger_operation_account_unique UNIQUE (operation_id, operation_type, direction, account_id)
);

CREATE INDEX ledger_entries_account_id_idx ON banking.ledger_entries (account_id);
CREATE INDEX ledger_entries_operation_id_idx ON banking.ledger_entries (operation_id);
