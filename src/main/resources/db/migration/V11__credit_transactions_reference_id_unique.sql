-- Prevent duplicate processing of the same Stripe checkout session.
-- NULL reference_id (USAGE transactions) is exempt from uniqueness in PostgreSQL.
CREATE UNIQUE INDEX IF NOT EXISTS uq_credit_transactions_reference_id
    ON credit_transactions (reference_id)
    WHERE reference_id IS NOT NULL;
