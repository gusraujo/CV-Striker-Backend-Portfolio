-- V3: Convert candidate_experience.id and experience collection FK columns
-- from VARCHAR(36) to native UUID type, as required by the Experience entity
-- which declares 'private UUID id'.
--
-- All other entities use 'private String id' so their columns stay VARCHAR.
-- This migration is idempotent: already-UUID columns are a no-op via USING cast.
-- Constraint names are discovered dynamically to be safe on any DB origin
-- (Hibernate-created tables vs Flyway-created tables have different naming).

DO $$
DECLARE
    pk_name TEXT;
    fk_name TEXT;
BEGIN
    -- ── experience_descriptions ──────────────────────────────────────────

    -- Drop FK on experience_id → candidate_experience
    SELECT c.conname INTO fk_name
    FROM pg_constraint c
    JOIN pg_class t ON c.conrelid = t.oid
    WHERE t.relname = 'experience_descriptions' AND c.contype = 'f';
    IF fk_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE experience_descriptions DROP CONSTRAINT %I', fk_name);
    END IF;

    -- Drop composite PK
    SELECT c.conname INTO pk_name
    FROM pg_constraint c
    JOIN pg_class t ON c.conrelid = t.oid
    WHERE t.relname = 'experience_descriptions' AND c.contype = 'p';
    IF pk_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE experience_descriptions DROP CONSTRAINT %I', pk_name);
    END IF;

    -- ── experience_technologies ──────────────────────────────────────────

    -- Drop FK on experience_id → candidate_experience
    SELECT c.conname INTO fk_name
    FROM pg_constraint c
    JOIN pg_class t ON c.conrelid = t.oid
    WHERE t.relname = 'experience_technologies' AND c.contype = 'f';
    IF fk_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE experience_technologies DROP CONSTRAINT %I', fk_name);
    END IF;

    -- Drop composite PK
    SELECT c.conname INTO pk_name
    FROM pg_constraint c
    JOIN pg_class t ON c.conrelid = t.oid
    WHERE t.relname = 'experience_technologies' AND c.contype = 'p';
    IF pk_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE experience_technologies DROP CONSTRAINT %I', pk_name);
    END IF;
END $$;

-- Convert candidate_experience.id to UUID (safe if already UUID via USING)
ALTER TABLE candidate_experience ALTER COLUMN id TYPE UUID USING id::UUID;

-- Convert FK columns in experience collection tables
ALTER TABLE experience_descriptions ALTER COLUMN experience_id TYPE UUID USING experience_id::UUID;
ALTER TABLE experience_technologies ALTER COLUMN experience_id TYPE UUID USING experience_id::UUID;

-- Restore PKs
ALTER TABLE experience_descriptions ADD PRIMARY KEY (experience_id, description);
ALTER TABLE experience_technologies ADD PRIMARY KEY (experience_id, technology);

-- Restore FKs
ALTER TABLE experience_descriptions ADD CONSTRAINT experience_descriptions_experience_id_fkey
    FOREIGN KEY (experience_id) REFERENCES candidate_experience(id) ON DELETE CASCADE;
ALTER TABLE experience_technologies ADD CONSTRAINT experience_technologies_experience_id_fkey
    FOREIGN KEY (experience_id) REFERENCES candidate_experience(id) ON DELETE CASCADE;
