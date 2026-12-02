-- V12: Create user_profiles and resumes tables
-- user_profiles: dados pessoais do usuário (1:1 com users)
-- resumes: currículos independentes (1:N com users)

-- ══════════════════════════════════════════════════════════════
-- USER PROFILES
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS user_profiles (
    id          VARCHAR(36)  PRIMARY KEY,
    user_id     VARCHAR(36)  NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    phone       VARCHAR(255),
    city        VARCHAR(255),
    state       VARCHAR(255),
    linkedin    VARCHAR(255),
    github      VARCHAR(255),
    portfolio   VARCHAR(255),
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ══════════════════════════════════════════════════════════════
-- RESUMES
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resumes (
    id          VARCHAR(36)  PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     VARCHAR(36)  NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    template_id VARCHAR(50),
    summary     TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_resumes_user_id ON resumes(user_id);

-- ══════════════════════════════════════════════════════════════
-- RESUME SKILLS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_skills_technical (
    resume_id   VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    skill       VARCHAR(255) NOT NULL,
    PRIMARY KEY (resume_id, skill)
);

CREATE TABLE IF NOT EXISTS resume_skills_soft (
    resume_id   VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    skill       VARCHAR(255) NOT NULL,
    PRIMARY KEY (resume_id, skill)
);

-- ══════════════════════════════════════════════════════════════
-- RESUME EXPERIENCE
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_experience (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    resume_id   VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    company     VARCHAR(255),
    role        VARCHAR(255),
    start_month VARCHAR(255),
    start_year  VARCHAR(255),
    end_month   VARCHAR(255),
    end_year    VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_resume_experience_resume ON resume_experience(resume_id);

CREATE TABLE IF NOT EXISTS resume_experience_descriptions (
    experience_id   UUID         NOT NULL REFERENCES resume_experience(id) ON DELETE CASCADE,
    description     VARCHAR(2000),
    PRIMARY KEY (experience_id, description)
);

CREATE TABLE IF NOT EXISTS resume_experience_technologies (
    experience_id   UUID         NOT NULL REFERENCES resume_experience(id) ON DELETE CASCADE,
    technology      VARCHAR(255) NOT NULL,
    PRIMARY KEY (experience_id, technology)
);

-- ══════════════════════════════════════════════════════════════
-- RESUME EDUCATION
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_education (
    resume_id       VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    institution     VARCHAR(255),
    degree          VARCHAR(255),
    field_of_study  VARCHAR(255),
    start_month     VARCHAR(255),
    start_year      VARCHAR(255),
    end_month       VARCHAR(255),
    end_year        VARCHAR(255),
    PRIMARY KEY (resume_id, institution, degree)
);

-- ══════════════════════════════════════════════════════════════
-- RESUME PROJECTS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_projects (
    resume_id       VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    name            VARCHAR(255),
    description     VARCHAR(2000),
    PRIMARY KEY (resume_id, name)
);

-- ══════════════════════════════════════════════════════════════
-- RESUME CERTIFICATIONS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_certifications (
    resume_id       VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    certification   VARCHAR(255) NOT NULL,
    PRIMARY KEY (resume_id, certification)
);

-- ══════════════════════════════════════════════════════════════
-- RESUME LANGUAGES
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_languages (
    resume_id   VARCHAR(36)  NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
    language    VARCHAR(255) NOT NULL,
    PRIMARY KEY (resume_id, language)
);
