-- V10: Add job_description_hash for deduplication of repeated analyses
--
-- Stores a SHA-256 hash of the normalized job description text so that
-- the same candidate analysing the same job within 30 days is served the
-- cached result without consuming an extra credit or calling the AI.

ALTER TABLE match_records
    ADD COLUMN IF NOT EXISTS job_description_hash VARCHAR(64);

CREATE INDEX IF NOT EXISTS idx_match_hash
    ON match_records(candidate_id, job_description_hash);

-- Back-fill existing rows so the NOT NULL constraint can be applied later
-- if needed. For now the column is nullable so existing data is unaffected.
