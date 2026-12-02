-- Limites finais por plano (decisão 2026-06-10): Free = 1 variação, Pro = 5 variações
ALTER TABLE users ALTER COLUMN cv_variant_limit SET DEFAULT 1;

UPDATE users
SET cv_variant_limit = CASE
    WHEN cv_variant_limit = 0 THEN 1
    WHEN cv_variant_limit = 4 THEN 5
    ELSE cv_variant_limit
END;
