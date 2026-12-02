CREATE TABLE llm_usage (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    model       VARCHAR(120) NOT NULL,
    prompt_type VARCHAR(120) NOT NULL,
    prompt_tokens     INTEGER NOT NULL DEFAULT 0,
    completion_tokens INTEGER NOT NULL DEFAULT 0,
    total_tokens      INTEGER NOT NULL DEFAULT 0,
    duration_ms       BIGINT  NOT NULL DEFAULT 0,
    success     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_llm_usage_created  ON llm_usage (created_at DESC);
CREATE INDEX idx_llm_usage_model    ON llm_usage (model, created_at DESC);
CREATE INDEX idx_llm_usage_type     ON llm_usage (prompt_type, created_at DESC);
