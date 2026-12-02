ALTER TABLE match_records
    ADD COLUMN IF NOT EXISTS cv_profile_id VARCHAR(36);

ALTER TABLE match_records
    ADD CONSTRAINT fk_match_records_cv_profile
    FOREIGN KEY (cv_profile_id)
    REFERENCES cv_profiles(id)
    ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_match_records_cv_profile_created
    ON match_records(cv_profile_id, created_at DESC);
