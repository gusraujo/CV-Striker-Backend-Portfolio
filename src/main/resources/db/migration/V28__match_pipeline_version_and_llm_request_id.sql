-- Allows cache invalidation when scoring pipeline changes.
-- Existing records default to NULL and will be reanalysed on next request.
ALTER TABLE match_records
    ADD COLUMN pipeline_version VARCHAR(16);

-- Enables correlation between LLM calls and the HTTP request that triggered them.
ALTER TABLE llm_usage
    ADD COLUMN request_id VARCHAR(64);

CREATE INDEX idx_llm_usage_request_id ON llm_usage (request_id) WHERE request_id IS NOT NULL;
