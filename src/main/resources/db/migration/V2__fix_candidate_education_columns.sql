-- V2: Fix candidate_education — add missing month columns and rename field → field_of_study

ALTER TABLE candidate_education
    ADD COLUMN IF NOT EXISTS start_month VARCHAR(255),
    ADD COLUMN IF NOT EXISTS end_month   VARCHAR(255);

-- Rename field → field_of_study to match entity naming convention (idempotent)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'candidate_education' AND column_name = 'field'
    ) THEN
        ALTER TABLE candidate_education RENAME COLUMN field TO field_of_study;
    END IF;
END $$;
