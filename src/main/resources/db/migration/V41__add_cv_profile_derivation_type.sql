ALTER TABLE cv_profiles
    ADD COLUMN IF NOT EXISTS derivation_type VARCHAR(20) NOT NULL DEFAULT 'MANUAL';

ALTER TABLE cv_profiles DROP CONSTRAINT IF EXISTS chk_cv_profiles_derivation_type;
ALTER TABLE cv_profiles
    ADD CONSTRAINT chk_cv_profiles_derivation_type
    CHECK (derivation_type IN ('MANUAL', 'TRANSLATED'));
