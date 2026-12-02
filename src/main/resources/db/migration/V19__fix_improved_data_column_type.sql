-- Fix: improved_data deve ser TEXT (igual ao campo data) para compatibilidade com o JPA converter
ALTER TABLE resume_variants
    ALTER COLUMN improved_data TYPE TEXT USING improved_data::TEXT;
