ALTER TABLE users
    ADD COLUMN IF NOT EXISTS resume_ai_improvements_used INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS resume_ai_improvements_reset_at TIMESTAMPTZ;

ALTER TABLE users DROP CONSTRAINT IF EXISTS chk_users_resume_ai_improvements_used;
ALTER TABLE users
    ADD CONSTRAINT chk_users_resume_ai_improvements_used
    CHECK (resume_ai_improvements_used >= 0);
