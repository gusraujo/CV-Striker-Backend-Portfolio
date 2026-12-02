-- V15: Add name and email to user_profiles (for CV display)
-- name: required display name (different from auth name)
-- email: optional custom email to show on resume (defaults to auth email)

ALTER TABLE user_profiles
    ADD COLUMN IF NOT EXISTS name  VARCHAR(255) NOT NULL DEFAULT '',
    ADD COLUMN IF NOT EXISTS email VARCHAR(255);
