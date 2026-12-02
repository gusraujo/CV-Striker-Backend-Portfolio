CREATE TABLE IF NOT EXISTS linkedin_profile_snapshots (
    id          VARCHAR(36)  PRIMARY KEY,
    user_id     VARCHAR(36)  NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    profile_url TEXT,
    raw_text    TEXT         NOT NULL,
    source      VARCHAR(20)  NOT NULL DEFAULT 'MANUAL',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_linkedin_snapshots_user ON linkedin_profile_snapshots (user_id, created_at DESC);

CREATE TABLE IF NOT EXISTS linkedin_analyses (
    id                    VARCHAR(36)  PRIMARY KEY,
    user_id               VARCHAR(36)  NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    snapshot_id           VARCHAR(36)  NOT NULL REFERENCES linkedin_profile_snapshots(id) ON DELETE CASCADE,
    parent_analysis_id    VARCHAR(36)  REFERENCES linkedin_analyses(id) ON DELETE SET NULL,
    result               TEXT         NOT NULL,
    credit_transaction_id VARCHAR(36),
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_linkedin_analyses_user    ON linkedin_analyses (user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_linkedin_analyses_snapshot ON linkedin_analyses (snapshot_id, created_at DESC);
