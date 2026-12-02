-- V21: Add level column to language tables for fluency tracking
ALTER TABLE candidate_languages ADD COLUMN IF NOT EXISTS level VARCHAR(50);
ALTER TABLE resume_languages    ADD COLUMN IF NOT EXISTS level VARCHAR(50);
