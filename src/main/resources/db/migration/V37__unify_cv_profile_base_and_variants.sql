ALTER TABLE users DROP CONSTRAINT IF EXISTS chk_users_cv_profile_limit_positive;
ALTER TABLE users RENAME COLUMN cv_profile_limit TO cv_variant_limit;
ALTER TABLE users ALTER COLUMN cv_variant_limit SET DEFAULT 0;

UPDATE users
SET cv_variant_limit = CASE
    WHEN cv_variant_limit = 1 THEN 0
    WHEN cv_variant_limit = 5 THEN 4
    ELSE cv_variant_limit
END;

ALTER TABLE users
    ADD CONSTRAINT chk_users_cv_variant_limit
    CHECK (cv_variant_limit >= -1);

ALTER TABLE cv_profiles
    ADD COLUMN profile_type VARCHAR(20),
    ADD COLUMN base_profile_id VARCHAR(36),
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN source_resume_id VARCHAR(36),
    ADD COLUMN base_version INTEGER NOT NULL DEFAULT 1,
    ADD COLUMN synced_base_version INTEGER NOT NULL DEFAULT 1;

UPDATE cv_profiles
SET status = CASE WHEN archived_at IS NULL THEN 'ACTIVE' ELSE 'ARCHIVED' END;

WITH ranked AS (
    SELECT id,
           ROW_NUMBER() OVER (
               PARTITION BY user_id
               ORDER BY
                   CASE WHEN archived_at IS NULL AND is_primary = TRUE THEN 0 ELSE 1 END,
                   CASE WHEN archived_at IS NULL THEN 0 ELSE 1 END,
                   created_at ASC,
                   id ASC
           ) AS position
    FROM cv_profiles
)
UPDATE cv_profiles profile
SET profile_type = CASE WHEN ranked.position = 1 THEN 'BASE' ELSE 'VARIANT' END
FROM ranked
WHERE profile.id = ranked.id;

WITH bases AS (
    SELECT user_id, id
    FROM cv_profiles
    WHERE profile_type = 'BASE'
)
UPDATE cv_profiles profile
SET base_profile_id = bases.id
FROM bases
WHERE profile.user_id = bases.user_id
  AND profile.profile_type = 'VARIANT';

ALTER TABLE cv_profiles
    ALTER COLUMN profile_type SET NOT NULL;

ALTER TABLE cv_profiles
    ADD CONSTRAINT fk_cv_profiles_base
        FOREIGN KEY (base_profile_id) REFERENCES cv_profiles(id),
    ADD CONSTRAINT fk_cv_profiles_source_resume
        FOREIGN KEY (source_resume_id) REFERENCES resumes(id) ON DELETE SET NULL,
    ADD CONSTRAINT chk_cv_profiles_profile_type
        CHECK (profile_type IN ('BASE', 'VARIANT')),
    ADD CONSTRAINT chk_cv_profiles_status
        CHECK (status IN ('DRAFT', 'ACTIVE', 'ARCHIVED')),
    ADD CONSTRAINT chk_cv_profiles_variant_has_base
        CHECK (
            (profile_type = 'BASE' AND base_profile_id IS NULL)
            OR (profile_type = 'VARIANT' AND base_profile_id IS NOT NULL)
        ),
    ADD CONSTRAINT chk_cv_profiles_versions_positive
        CHECK (base_version > 0 AND synced_base_version > 0);

CREATE UNIQUE INDEX ux_cv_profiles_one_active_base_per_user
    ON cv_profiles(user_id)
    WHERE profile_type = 'BASE' AND archived_at IS NULL;

CREATE UNIQUE INDEX ux_cv_profiles_source_resume
    ON cv_profiles(source_resume_id)
    WHERE source_resume_id IS NOT NULL;

CREATE INDEX idx_cv_profiles_base_profile
    ON cv_profiles(base_profile_id, updated_at DESC);

CREATE INDEX idx_cv_profiles_active_variants
    ON cv_profiles(user_id, profile_type, archived_at);
