-- Adiciona índices compostos que incluem `outcome`, necessários para os padrões
-- de consulta mais comuns dos dashboards de produto no Grafana:
--
--   WHERE event_name = ? AND outcome IN (?) AND occurred_at >= ?
--   WHERE category   = ? AND outcome = ?    AND occurred_at >= ?
--   WHERE outcome = 'FAILURE' AND occurred_at >= ?

-- Funil: queries por event_name + outcome + janela de tempo
CREATE INDEX IF NOT EXISTS idx_uae_event_outcome_time
    ON user_activity_events (event_name, outcome, occurred_at DESC);

-- Categoria: breakdown category × outcome × tempo
CREATE INDEX IF NOT EXISTS idx_uae_category_outcome_time
    ON user_activity_events (category, outcome, occurred_at DESC);

-- Friccao: índice parcial — apenas falhas, muito menor, queries rápidas
CREATE INDEX IF NOT EXISTS idx_uae_failures
    ON user_activity_events (occurred_at DESC, event_name)
    WHERE outcome = 'FAILURE';
