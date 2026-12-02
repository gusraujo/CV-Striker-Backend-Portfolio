ALTER TABLE resume_projects
    ADD COLUMN IF NOT EXISTS technologies TEXT DEFAULT '[]';
