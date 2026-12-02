-- V17: Make candidate_id nullable in match_records
-- New resume-based flow does not require a legacy candidate_id
ALTER TABLE match_records ALTER COLUMN candidate_id DROP NOT NULL;
