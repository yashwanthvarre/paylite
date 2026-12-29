CREATE TABLE payments (
    id               UUID          PRIMARY KEY,
    merchant_id      UUID          NOT NULL REFERENCES merchants (id),
    amount_minor     BIGINT        NOT NULL CHECK (amount_minor > 0),
    refunded_minor   BIGINT        NOT NULL DEFAULT 0 CHECK (refunded_minor >= 0),
    currency         VARCHAR(3)    NOT NULL,
    status           VARCHAR(30)   NOT NULL,
    card_token       VARCHAR(100)  NOT NULL,
    description      VARCHAR(500),
    bank_reference   VARCHAR(100),
    failure_code     VARCHAR(50),
    version          BIGINT        NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ   NOT NULL,
    updated_at       TIMESTAMPTZ   NOT NULL,
    CONSTRAINT chk_refund_not_more_than_amount CHECK (refunded_minor <= amount_minor)
);

CREATE INDEX idx_payments_merchant_created ON payments (merchant_id, created_at DESC);

CREATE TABLE refunds (
    id             UUID         PRIMARY KEY,
    payment_id     UUID         NOT NULL REFERENCES payments (id),
    amount_minor   BIGINT       NOT NULL CHECK (amount_minor > 0),
    currency       VARCHAR(3)   NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_refunds_payment ON refunds (payment_id);
