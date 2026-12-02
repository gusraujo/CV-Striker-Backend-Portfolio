-- Evolução incremental de llm_usage para dashboards de custo e rastreabilidade.
-- Todas as colunas são nullable para compatibilidade com dados existentes.

ALTER TABLE llm_usage
    -- Provedor da IA (ex: "google", "openai") — preenchido sempre pelo backend
    ADD COLUMN IF NOT EXISTS provider          VARCHAR(60),

    -- Tipo de usuário da feature — derivado de user_id no security context
    ADD COLUMN IF NOT EXISTS user_id           VARCHAR(255),

    -- Entidade processada (ex: resume, match_record)
    ADD COLUMN IF NOT EXISTS entity_type       VARCHAR(80),
    ADD COLUMN IF NOT EXISTS entity_id         VARCHAR(255),

    -- Tipo de erro em chamadas falhas (ex: "CIRCUIT_OPEN", "HTTP_429")
    ADD COLUMN IF NOT EXISTS error_type        VARCHAR(120),

    -- Custo estimado em USD, calculado pelo backend no momento do registro
    -- Gemini Flash (2025-2026): ~$0.075/1M input + $0.30/1M output
    ADD COLUMN IF NOT EXISTS estimated_cost_usd NUMERIC(10, 6);

-- Índice composto para dashboards de custo por provider ao longo do tempo
CREATE INDEX IF NOT EXISTS idx_llm_usage_provider_time
    ON llm_usage (provider, created_at DESC);

-- Índice parcial para alertas de falha
CREATE INDEX IF NOT EXISTS idx_llm_usage_failures
    ON llm_usage (created_at DESC, model)
    WHERE success = FALSE;
