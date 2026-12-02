CREATE TABLE IF NOT EXISTS cv_profiles (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(60) NOT NULL,
    target_role VARCHAR(120),
    area VARCHAR(50) NOT NULL,
    seniority VARCHAR(30) NOT NULL,
    priority_keywords JSONB NOT NULL DEFAULT '[]'::jsonb,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    template_id VARCHAR(50),
    color_id VARCHAR(50),
    lang VARCHAR(10) NOT NULL,
    resume_data JSONB,
    last_used_at TIMESTAMPTZ,
    archived_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_cv_profiles_one_primary_active
    ON cv_profiles(user_id)
    WHERE is_primary = TRUE AND archived_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_cv_profiles_user_active
    ON cv_profiles(user_id, archived_at, updated_at DESC);
