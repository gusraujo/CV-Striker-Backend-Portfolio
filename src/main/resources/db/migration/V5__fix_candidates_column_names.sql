-- V5: Add missing columns to candidates table.
-- The PersonalInfo embeddable uses 'name' and 'location' fields, but V1
-- created 'full_name', 'city', 'state' instead. Adding the correct columns
-- while keeping the old ones (extra columns are safe for Hibernate validate).
-- On prod (tables created by Hibernate with correct names from the start),
-- the ADD COLUMN IF NOT EXISTS is a no-op and the backfill block is skipped.

ALTER TABLE candidates ADD COLUMN IF NOT EXISTS name     VARCHAR(255);
ALTER TABLE candidates ADD COLUMN IF NOT EXISTS location VARCHAR(255);

-- Backfill only if old columns exist (staging has them, prod never did)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'candidates' AND column_name = 'full_name'
    ) THEN
        UPDATE candidates
            SET name = full_name
            WHERE name IS NULL AND full_name IS NOT NULL;
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'candidates' AND column_name = 'city'
    ) THEN
        UPDATE candidates
            SET location = TRIM(
                COALESCE(city, '') ||
                CASE WHEN state IS NOT NULL AND state <> '' THEN ', ' || state ELSE '' END
            )
            WHERE location IS NULL AND (city IS NOT NULL OR state IS NOT NULL);
    END IF;
END $$;
