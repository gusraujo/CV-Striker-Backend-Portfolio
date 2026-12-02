CREATE TABLE user_activity_events (
    id UUID PRIMARY KEY,
    user_id VARCHAR(255),
    event_name VARCHAR(120) NOT NULL,
    category VARCHAR(80) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    request_id VARCHAR(120),
    session_id VARCHAR(120),
    source VARCHAR(255),
    entity_type VARCHAR(80),
    entity_id VARCHAR(255),
    step VARCHAR(120),
    outcome VARCHAR(40) NOT NULL,
    duration_ms BIGINT,
    metadata_json JSONB,
    ip_hash VARCHAR(128),
    user_agent_hash VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_activity_user_time
    ON user_activity_events (user_id, occurred_at DESC);

CREATE INDEX idx_user_activity_event_time
    ON user_activity_events (event_name, occurred_at DESC);

CREATE INDEX idx_user_activity_category_time
    ON user_activity_events (category, occurred_at DESC);

CREATE INDEX idx_user_activity_request
    ON user_activity_events (request_id);

CREATE INDEX idx_user_activity_entity
    ON user_activity_events (entity_type, entity_id);
