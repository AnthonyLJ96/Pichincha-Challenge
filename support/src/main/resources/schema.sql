CREATE TABLE IF NOT EXISTS exchange_rate (
    id              BIGSERIAL PRIMARY KEY,
    source_currency VARCHAR(3)    NOT NULL,
    target_currency VARCHAR(3)    NOT NULL,
    rate            DECIMAL(10,4) NOT NULL,
    active          BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_exchange_rate_distinct CHECK (source_currency <> target_currency),
    CONSTRAINT ck_exchange_rate_positive CHECK (rate > 0)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_exchange_rate_pair
    ON exchange_rate (
        LEAST(source_currency, target_currency),
        GREATEST(source_currency, target_currency)
    );

CREATE TABLE IF NOT EXISTS exchange_audit (
    id               BIGSERIAL    PRIMARY KEY,
    user_name        VARCHAR(100) NOT NULL,
    original_amount  DECIMAL(15,2) NOT NULL,
    converted_amount DECIMAL(15,2) NOT NULL,
    rate             DECIMAL(10,4) NOT NULL,
    source_currency  VARCHAR(3)   NOT NULL,
    target_currency  VARCHAR(3)   NOT NULL,
    processed_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);