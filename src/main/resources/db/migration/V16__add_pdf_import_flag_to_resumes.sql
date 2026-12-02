-- V16: Adicionar flag de controle de importação de PDF nos currículos
ALTER TABLE resumes ADD COLUMN pdf_imported_at TIMESTAMPTZ;
