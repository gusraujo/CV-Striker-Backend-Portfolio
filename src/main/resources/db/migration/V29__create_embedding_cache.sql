CREATE TABLE embedding_cache (
    cache_key   VARCHAR(64)  NOT NULL PRIMARY KEY,
    vector      TEXT         NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_embedding_cache_created ON embedding_cache (created_at);
