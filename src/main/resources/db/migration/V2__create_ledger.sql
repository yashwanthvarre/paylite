CREATE TABLE ledger_accounts (
    id           		UUID         				PRIMARY KEY,
    type         	VARCHAR(40)  		NOT NULL,
    merchant_id  UUID         REFERENCES merchants (id),
    currency     VARCHAR(3)   NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_ledger_account UNIQUE NULLS NOT DISTINCT (type, merchant_id, currency)
);

CREATE TABLE journal_entries (
    id            UUID          PRIMARY KEY,
    type          VARCHAR(40)   NOT NULL,
    reference_id  UUID          NOT NULL,
    description   VARCHAR(500)  NOT NULL,
    created_at    TIMESTAMPTZ   NOT NULL
);

CREATE TABLE ledger_entries (
    id                UUID         PRIMARY KEY,
    journal_entry_id  UUID         NOT NULL REFERENCES journal_entries (id),
    account_id        UUID         NOT NULL REFERENCES ledger_accounts (id),
    direction         VARCHAR(6)   NOT NULL CHECK (direction IN ('DEBIT', 'CREDIT')),
    amount_minor      BIGINT       NOT NULL CHECK (amount_minor > 0),
    currency          VARCHAR(3)   NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_ledger_entries_account ON ledger_entries (account_id);