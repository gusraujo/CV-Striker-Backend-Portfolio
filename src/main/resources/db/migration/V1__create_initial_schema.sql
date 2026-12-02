-- V1: Initial schema — ATS CV Analyzer
-- Generated from JPA entities
-- Uses IF NOT EXISTS for compatibility with existing databases

-- ══════════════════════════════════════════════════════════════
-- USERS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS users (
    id                      VARCHAR(36)  PRIMARY KEY,
    external_id             VARCHAR(255) NOT NULL UNIQUE,
    email                   VARCHAR(255) NOT NULL UNIQUE,
    name                    VARCHAR(255),
    role                    VARCHAR(20)  NOT NULL,
    active                  BOOLEAN      NOT NULL DEFAULT TRUE,
    candidate_id            VARCHAR(255),
    password_hash           VARCHAR(255),
    subscription_tier       VARCHAR(20)  NOT NULL DEFAULT 'FREE',
    subscription_status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    subscription_start      TIMESTAMP,
    subscription_end        TIMESTAMP,
    stripe_customer_id      VARCHAR(255),
    stripe_subscription_id  VARCHAR(255),
    analysis_count_this_month INTEGER    NOT NULL DEFAULT 0,
    analysis_reset_date     TIMESTAMP,
    created_at              TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_external_id ON users(external_id);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- ══════════════════════════════════════════════════════════════
-- CANDIDATES
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS candidates (
    id                      VARCHAR(36)  PRIMARY KEY,
    -- PersonalInfo embeddable
    full_name               VARCHAR(255),
    email                   VARCHAR(255),
    phone                   VARCHAR(50),
    city                    VARCHAR(255),
    state                   VARCHAR(255),
    linkedin                VARCHAR(255),
    github                  VARCHAR(255),
    portfolio               VARCHAR(255),
    summary                 VARCHAR(3000),
    -- Skills embeddable (stored in separate collections)
    user_id                 VARCHAR(255),
    created_at              TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ══════════════════════════════════════════════════════════════
-- CANDIDATE SKILLS (embedded collection)
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS candidate_technical_skills (
    candidate_id VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    skill        VARCHAR(255) NOT NULL,
    PRIMARY KEY (candidate_id, skill)
);

CREATE TABLE IF NOT EXISTS candidate_soft_skills (
    candidate_id VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    skill        VARCHAR(255) NOT NULL,
    PRIMARY KEY (candidate_id, skill)
);

-- ══════════════════════════════════════════════════════════════
-- EXPERIENCE
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS candidate_experience (
    id            VARCHAR(36)  PRIMARY KEY,
    company       VARCHAR(255),
    role          VARCHAR(255),
    start_month   VARCHAR(255),
    start_year    VARCHAR(255),
    end_month     VARCHAR(255),
    end_year      VARCHAR(255),
    candidate_id  VARCHAR(36) REFERENCES candidates(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_experience_candidate ON candidate_experience(candidate_id);

CREATE TABLE IF NOT EXISTS experience_descriptions (
    experience_id VARCHAR(36) NOT NULL REFERENCES candidate_experience(id) ON DELETE CASCADE,
    description   VARCHAR(2000),
    PRIMARY KEY (experience_id, description)
);

CREATE TABLE IF NOT EXISTS experience_technologies (
    experience_id VARCHAR(36) NOT NULL REFERENCES candidate_experience(id) ON DELETE CASCADE,
    technology    VARCHAR(255) NOT NULL,
    PRIMARY KEY (experience_id, technology)
);

-- ══════════════════════════════════════════════════════════════
-- EDUCATION
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS candidate_education (
    candidate_id VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    institution  VARCHAR(255),
    degree       VARCHAR(255),
    field        VARCHAR(255),
    start_year   VARCHAR(255),
    end_year     VARCHAR(255),
    PRIMARY KEY (candidate_id, institution, degree)
);

-- ══════════════════════════════════════════════════════════════
-- CERTIFICATIONS, AWARDS, LANGUAGES, PROJECTS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS candidate_certifications (
    candidate_id  VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    certification VARCHAR(255) NOT NULL,
    PRIMARY KEY (candidate_id, certification)
);

CREATE TABLE IF NOT EXISTS candidate_awards (
    candidate_id VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    award        VARCHAR(255) NOT NULL,
    PRIMARY KEY (candidate_id, award)
);

CREATE TABLE IF NOT EXISTS candidate_languages (
    candidate_id VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    language     VARCHAR(255) NOT NULL,
    PRIMARY KEY (candidate_id, language)
);

CREATE TABLE IF NOT EXISTS candidate_projects (
    candidate_id VARCHAR(36) NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    name         VARCHAR(255),
    description  VARCHAR(2000),
    url          VARCHAR(255),
    technologies VARCHAR(255),
    PRIMARY KEY (candidate_id, name)
);

-- ══════════════════════════════════════════════════════════════
-- MATCH RECORDS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS match_records (
    id                VARCHAR(36)  PRIMARY KEY,
    candidate_id      VARCHAR(255) NOT NULL,
    job_description   TEXT         NOT NULL,
    job_title         VARCHAR(255),
    company_name      VARCHAR(255),
    match_result      TEXT         NOT NULL,
    overall_score     INTEGER      NOT NULL DEFAULT 0,
    status            VARCHAR(20)  NOT NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_match_candidate ON match_records(candidate_id);

-- ══════════════════════════════════════════════════════════════
-- RESUME VARIANTS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS resume_variants (
    id           VARCHAR(36)  PRIMARY KEY,
    match_id     VARCHAR(255) NOT NULL UNIQUE,
    candidate_id VARCHAR(255) NOT NULL,
    data         TEXT         NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_resume_variant_match ON resume_variants(match_id);
CREATE INDEX IF NOT EXISTS idx_resume_variant_candidate ON resume_variants(candidate_id);

-- ══════════════════════════════════════════════════════════════
-- PRICING PLANS
-- ══════════════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS pricing_plans (
    id              BIGSERIAL    PRIMARY KEY,
    tier            VARCHAR(20)  NOT NULL,
    name            VARCHAR(255) NOT NULL,
    price           NUMERIC(10,2) NOT NULL,
    billing_period  VARCHAR(20)  NOT NULL,
    analysis_limit  INTEGER      NOT NULL,
    features        TEXT,
    active          BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ══════════════════════════════════════════════════════════════
-- FLYWAY TRACKING
-- ══════════════════════════════════════════════════════════════
-- Flyway manages this automatically, no manual table creation needed
