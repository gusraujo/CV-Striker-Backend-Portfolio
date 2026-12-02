-- V14: Migrar dados de candidates para user_profiles e resumes
-- Idempotente: usa ON CONFLICT DO NOTHING em todos os inserts
-- Retrocompatível: candidate_* tables são mantidas intactas
--
-- NOTA: V9 dropou users.candidate_id — o join correto é candidates.user_id = users.id

-- ══════════════════════════════════════════════════════════════
-- Tornar resume_variants.candidate_id nullable (suporte a matches via resume)
-- ══════════════════════════════════════════════════════════════
ALTER TABLE resume_variants ALTER COLUMN candidate_id DROP NOT NULL;

-- ══════════════════════════════════════════════════════════════
-- 1. Inserir user_profiles a partir do primeiro candidate de cada user
--    Usa DISTINCT ON para garantir uma linha por usuário.
--    ON CONFLICT garante idempotência se já foi criado via UI.
-- ══════════════════════════════════════════════════════════════
INSERT INTO user_profiles (id, user_id, phone, city, state, linkedin, github, portfolio)
SELECT DISTINCT ON (c.user_id)
    gen_random_uuid()::VARCHAR,
    c.user_id,
    c.phone,
    CASE
        WHEN EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name = 'candidates' AND column_name = 'city'
        ) THEN c.city
        ELSE NULL
    END,
    CASE
        WHEN EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_name = 'candidates' AND column_name = 'state'
        ) THEN c.state
        ELSE NULL
    END,
    c.linkedin,
    c.github,
    c.portfolio
FROM candidates c
ORDER BY c.user_id, c.created_at ASC NULLS LAST
ON CONFLICT (user_id) DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 2. Inserir um resume por candidate existente
-- ══════════════════════════════════════════════════════════════
INSERT INTO resumes (id, user_id, name, summary)
SELECT
    gen_random_uuid()::VARCHAR,
    c.user_id,
    COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal'),
    c.summary
FROM candidates c;

-- ══════════════════════════════════════════════════════════════
-- Mapa auxiliar reutilizado em todos os blocos abaixo:
-- candidate_id → resume_id
-- Heurística: resume com mesmo user_id e label (ou 'Currículo Principal')
-- ══════════════════════════════════════════════════════════════

-- ══════════════════════════════════════════════════════════════
-- 3. Skills técnicas
-- ══════════════════════════════════════════════════════════════
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
)
INSERT INTO resume_skills_technical (resume_id, skill)
SELECT crm.resume_id, cts.skill
FROM candidate_resume_map crm
JOIN candidate_technical_skills cts ON cts.candidate_id = crm.candidate_id
ON CONFLICT DO NOTHING;

-- Skills soft
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
)
INSERT INTO resume_skills_soft (resume_id, skill)
SELECT crm.resume_id, css.skill
FROM candidate_resume_map crm
JOIN candidate_soft_skills css ON css.candidate_id = crm.candidate_id
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 4. Experiences (com descriptions e technologies)
-- ══════════════════════════════════════════════════════════════
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
),
inserted_experiences AS (
    INSERT INTO resume_experience (id, resume_id, company, role, start_month, start_year, end_month, end_year)
    SELECT
        gen_random_uuid(),
        crm.resume_id,
        ce.company,
        ce.role,
        ce.start_month,
        ce.start_year,
        ce.end_month,
        ce.end_year
    FROM candidate_resume_map crm
    JOIN candidate_experience ce ON ce.candidate_id = crm.candidate_id
    RETURNING id, resume_id
),
exp_map AS (
    SELECT ie.id AS new_exp_id, ce.id AS old_exp_id
    FROM inserted_experiences ie
    JOIN candidate_resume_map crm ON crm.resume_id = ie.resume_id
    JOIN candidate_experience ce ON ce.candidate_id = crm.candidate_id
        AND ce.company IS NOT DISTINCT FROM (SELECT company FROM resume_experience WHERE id = ie.id)
        AND ce.role    IS NOT DISTINCT FROM (SELECT role    FROM resume_experience WHERE id = ie.id)
        AND ce.start_year IS NOT DISTINCT FROM (SELECT start_year FROM resume_experience WHERE id = ie.id)
)
INSERT INTO resume_experience_descriptions (experience_id, description)
SELECT em.new_exp_id, ed.description
FROM exp_map em
JOIN experience_descriptions ed ON ed.experience_id = em.old_exp_id
ON CONFLICT DO NOTHING;

-- experience technologies
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
),
exp_map AS (
    SELECT re.id AS new_exp_id, ce.id AS old_exp_id
    FROM resume_experience re
    JOIN resumes r ON r.id = re.resume_id
    JOIN candidate_resume_map crm ON crm.resume_id = r.id
    JOIN candidate_experience ce ON ce.candidate_id = crm.candidate_id
        AND ce.company IS NOT DISTINCT FROM re.company
        AND ce.role IS NOT DISTINCT FROM re.role
        AND ce.start_year IS NOT DISTINCT FROM re.start_year
)
INSERT INTO resume_experience_technologies (experience_id, technology)
SELECT em.new_exp_id, et.technology
FROM exp_map em
JOIN experience_technologies et ON et.experience_id = em.old_exp_id
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 5. Education
-- ══════════════════════════════════════════════════════════════
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
)
INSERT INTO resume_education (resume_id, institution, degree, field_of_study, start_year, end_year)
SELECT
    crm.resume_id,
    ce.institution,
    ce.degree,
    ce.field_of_study,
    ce.start_year,
    ce.end_year
FROM candidate_resume_map crm
JOIN candidate_education ce ON ce.candidate_id = crm.candidate_id
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 6. Projects
-- ══════════════════════════════════════════════════════════════
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
)
INSERT INTO resume_projects (resume_id, name, description)
SELECT crm.resume_id, cp.name, cp.description
FROM candidate_resume_map crm
JOIN candidate_projects cp ON cp.candidate_id = crm.candidate_id
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 7. Certifications
-- ══════════════════════════════════════════════════════════════
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
)
INSERT INTO resume_certifications (resume_id, certification)
SELECT crm.resume_id, cc.certification
FROM candidate_resume_map crm
JOIN candidate_certifications cc ON cc.candidate_id = crm.candidate_id
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 8. Languages
-- ══════════════════════════════════════════════════════════════
WITH candidate_resume_map AS (
    SELECT c.id AS candidate_id, r.id AS resume_id
    FROM candidates c
    JOIN resumes r ON r.user_id = c.user_id
        AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
)
INSERT INTO resume_languages (resume_id, language)
SELECT crm.resume_id, cl.language
FROM candidate_resume_map crm
JOIN candidate_languages cl ON cl.candidate_id = crm.candidate_id
ON CONFLICT DO NOTHING;

-- ══════════════════════════════════════════════════════════════
-- 9. Atualizar match_records: SET resume_id via join candidates → resumes
-- ══════════════════════════════════════════════════════════════
UPDATE match_records mr
SET resume_id = r.id
FROM candidates c
JOIN resumes r ON r.user_id = c.user_id
    AND r.name = COALESCE(NULLIF(TRIM(c.label), ''), 'Currículo Principal')
WHERE mr.candidate_id = c.id
  AND mr.resume_id IS NULL;
