-- V9: Change users<->candidates from 1:1 to 1:N
--
-- Before this migration:
--   users.candidate_id (VARCHAR 255) held the single candidate FK on the user side.
--   candidates.user_id (VARCHAR 255) already existed but was nullable and unindexed.
--
-- After this migration:
--   The FK ownership lives exclusively on candidates.user_id (1:N, correct side).
--   users.candidate_id is dropped.
--   candidates.user_id gains a NOT NULL constraint and an index.
--   candidates.label (VARCHAR 100) is added to let users distinguish their CVs.

-- ──────────────────────────────────────────────────────────────
-- STEP 1: Add label column to candidates
-- ──────────────────────────────────────────────────────────────
ALTER TABLE candidates
    ADD COLUMN IF NOT EXISTS label VARCHAR(100) DEFAULT 'Principal';

-- ──────────────────────────────────────────────────────────────
-- STEP 2: Ensure every candidate has a user_id before adding NOT NULL.
--         Rows with a null user_id are orphaned records; we attempt to
--         backfill from users.candidate_id (the old 1:1 pointer) if it
--         still references this candidate.
-- ──────────────────────────────────────────────────────────────
DO $$
BEGIN
    -- Only execute if users still has the candidate_id column
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'users' AND column_name = 'candidate_id'
    ) THEN
        UPDATE candidates c
        SET user_id = u.id
        FROM users u
        WHERE u.candidate_id = c.id
          AND c.user_id IS NULL;
    END IF;
END $$;

-- Safety check: abort if orphaned candidates still exist after backfill.
DO $$
DECLARE
    orphan_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO orphan_count
    FROM candidates
    WHERE user_id IS NULL;

    IF orphan_count > 0 THEN
        RAISE EXCEPTION
            'V9 aborted: % candidate(s) still have a NULL user_id after backfill. '
            'Assign a valid user_id to every candidate before running this migration.',
            orphan_count;
    END IF;
END $$;

-- ──────────────────────────────────────────────────────────────
-- STEP 3: Add NOT NULL constraint on candidates.user_id
-- ──────────────────────────────────────────────────────────────
ALTER TABLE candidates
    ALTER COLUMN user_id SET NOT NULL;

-- ──────────────────────────────────────────────────────────────
-- STEP 4: Create index on candidates.user_id
-- ──────────────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_candidates_user_id ON candidates(user_id);

-- ──────────────────────────────────────────────────────────────
-- STEP 5: Drop users.candidate_id (the old 1:1 FK pointer)
-- ──────────────────────────────────────────────────────────────
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'users' AND column_name = 'candidate_id'
    ) THEN
        ALTER TABLE users DROP COLUMN candidate_id;
    END IF;
END $$;

-- ══════════════════════════════════════════════════════════════
-- ROLLBACK (manual):
--
-- ALTER TABLE users ADD COLUMN IF NOT EXISTS candidate_id VARCHAR(255);
-- UPDATE users u
-- SET candidate_id = (
--     SELECT c.id FROM candidates c
--     WHERE c.user_id = u.id
--     ORDER BY c.created_at ASC
--     LIMIT 1
-- );
-- ALTER TABLE candidates ALTER COLUMN user_id DROP NOT NULL;
-- DROP INDEX IF EXISTS idx_candidates_user_id;
-- ALTER TABLE candidates DROP COLUMN IF EXISTS label;
-- ══════════════════════════════════════════════════════════════
