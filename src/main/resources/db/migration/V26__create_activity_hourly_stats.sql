-- Materialized view com agregações horárias de user_activity_events.
-- Reduz custo dos painéis de série temporal no Grafana: em vez de
-- agrupar milhares de linhas brutas, os dashboards lêem esta view.
--
-- Refresh: executar manualmente ou via pg_cron (Supabase) a cada hora:
--   SELECT cron.schedule('refresh-activity-hourly', '0 * * * *',
--       'REFRESH MATERIALIZED VIEW CONCURRENTLY activity_hourly_stats');
--
-- Para habilitar pg_cron no Supabase: Dashboard → Database → Extensions → pg_cron.

CREATE MATERIALIZED VIEW activity_hourly_stats AS
SELECT
    date_trunc('hour', occurred_at)                                         AS hour,
    category,
    event_name,
    outcome,
    count(*)                                                                 AS event_count,
    count(DISTINCT user_id)                                                  AS unique_users,
    avg(duration_ms)                                                         AS avg_duration_ms,
    percentile_cont(0.95) WITHIN GROUP (ORDER BY duration_ms)               AS p95_duration_ms
FROM user_activity_events
WHERE occurred_at >= now() - interval '90 days'
GROUP BY 1, 2, 3, 4;

-- Índice único obrigatório para REFRESH CONCURRENTLY
CREATE UNIQUE INDEX idx_ahs_pk
    ON activity_hourly_stats (hour, category, event_name, outcome);

-- Índice de leitura para time range queries do Grafana
CREATE INDEX idx_ahs_hour
    ON activity_hourly_stats (hour DESC);

-- Função utilitária para refresh fácil
CREATE OR REPLACE FUNCTION refresh_activity_hourly_stats()
    RETURNS void
    LANGUAGE sql
    SECURITY DEFINER
AS $$
    REFRESH MATERIALIZED VIEW CONCURRENTLY activity_hourly_stats;
$$;
