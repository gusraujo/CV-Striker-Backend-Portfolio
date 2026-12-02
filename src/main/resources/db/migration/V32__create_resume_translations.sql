CREATE TABLE IF NOT EXISTS resume_translations (
    id VARCHAR(36) PRIMARY KEY,
    match_id VARCHAR(36) NOT NULL,
    target_language VARCHAR(8) NOT NULL,
    data TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_resume_translations_match_language UNIQUE (match_id, target_language)
);

CREATE INDEX IF NOT EXISTS idx_resume_translations_match_id
    ON resume_translations(match_id);
