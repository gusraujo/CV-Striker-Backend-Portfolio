-- V13: Add resume_id FK to match_records
-- Permite associar um match a um resume específico (nullable — retrocompatível)

ALTER TABLE match_records ADD COLUMN IF NOT EXISTS resume_id VARCHAR(36) REFERENCES resumes(id) ON DELETE SET NULL;
