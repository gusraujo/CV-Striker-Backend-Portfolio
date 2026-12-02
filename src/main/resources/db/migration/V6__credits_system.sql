-- V2: Migrate from subscription model to credits model

-- Add credits to users (default 3 — existing users get 3 credits)
ALTER TABLE users ADD COLUMN IF NOT EXISTS credits INTEGER NOT NULL DEFAULT 3;

-- Remove subscription-specific columns
ALTER TABLE users DROP COLUMN IF EXISTS subscription_tier;
ALTER TABLE users DROP COLUMN IF EXISTS subscription_status;
ALTER TABLE users DROP COLUMN IF EXISTS subscription_start;
ALTER TABLE users DROP COLUMN IF EXISTS subscription_end;
ALTER TABLE users DROP COLUMN IF EXISTS stripe_subscription_id;
ALTER TABLE users DROP COLUMN IF EXISTS analysis_count_this_month;
ALTER TABLE users DROP COLUMN IF EXISTS analysis_reset_date;

-- Credit packages (available for purchase)
CREATE TABLE IF NOT EXISTS credit_packages (
    id              VARCHAR(36)     PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(255)    NOT NULL,
    credits_amount  INTEGER         NOT NULL,
    price           NUMERIC(10,2)   NOT NULL,
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    highlighted     BOOLEAN         NOT NULL DEFAULT FALSE
);

-- Credit transactions (audit trail)
CREATE TABLE IF NOT EXISTS credit_transactions (
    id              VARCHAR(36)     PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         VARCHAR(36)     NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    amount          INTEGER         NOT NULL,
    type            VARCHAR(30)     NOT NULL,
    reference_id    VARCHAR(255),
    description     VARCHAR(500),
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_credit_transactions_user ON credit_transactions(user_id);

-- Drop unused pricing plans table
DROP TABLE IF EXISTS pricing_plans;

-- Seed default credit packages
INSERT INTO credit_packages (id, name, credits_amount, price, active, highlighted)
VALUES
    (gen_random_uuid(), 'Starter',  10,  19.90, TRUE,  FALSE),
    (gen_random_uuid(), 'Popular',  30,  49.90, TRUE,  TRUE),
    (gen_random_uuid(), 'Pro',     100, 149.90, TRUE,  FALSE);
