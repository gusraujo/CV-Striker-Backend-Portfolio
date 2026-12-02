ALTER TABLE users
    ADD COLUMN IF NOT EXISTS cv_profile_limit INTEGER NOT NULL DEFAULT 1;

-- Billing must set this value to 5 when the user receives the Pro entitlement.
ALTER TABLE users
    ADD CONSTRAINT chk_users_cv_profile_limit_positive
    CHECK (cv_profile_limit > 0);
