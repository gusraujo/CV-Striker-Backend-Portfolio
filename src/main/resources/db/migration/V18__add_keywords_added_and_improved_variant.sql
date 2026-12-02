-- Flag one-shot para controlar se keywords faltantes já foram adicionadas ao match
ALTER TABLE match_records
    ADD COLUMN keywords_added BOOLEAN NOT NULL DEFAULT FALSE;

-- Armazena o currículo melhorado pela IA separado do original (resume_variants.data)
ALTER TABLE resume_variants
    ADD COLUMN improved_data JSONB,
    ADD COLUMN improved_at TIMESTAMPTZ;
