-- V23: Add order columns to resume_education, resume_languages and resume_projects.
--
-- Root cause: Hibernate 6 uses PersistentBag for List<@Embeddable> @ElementCollection
-- fields without @OrderColumn. PersistentBag.equalsSnapshot() calls
-- CollectionJavaType.extractHashCode() on each element's component type. When one
-- attribute inside the @Embeddable is List<String> (even with @Convert), Hibernate
-- resolves CollectionJavaType for that attribute, which throws
-- UnsupportedOperationException (not implemented in Hibernate 6).
--
-- Fix: @OrderColumn converts PersistentBag -> PersistentList. PersistentList dirty-
-- check is positional and does NOT call extractHashCode, eliminating the exception.
--
-- Backfill: assign deterministic 0-based order to existing rows using ctid as a
-- stable tiebreaker within each resume_id partition.

-- ── resume_education ─────────────────────────────────────────────────────────────
ALTER TABLE resume_education
    ADD COLUMN IF NOT EXISTS education_order INTEGER;

UPDATE resume_education re
SET education_order = sub.rn
FROM (
    SELECT ctid,
           ROW_NUMBER() OVER (PARTITION BY resume_id ORDER BY ctid) - 1 AS rn
    FROM resume_education
) AS sub
WHERE re.ctid = sub.ctid;

-- ── resume_languages ─────────────────────────────────────────────────────────────
ALTER TABLE resume_languages
    ADD COLUMN IF NOT EXISTS languages_order INTEGER;

UPDATE resume_languages rl
SET languages_order = sub.rn
FROM (
    SELECT ctid,
           ROW_NUMBER() OVER (PARTITION BY resume_id ORDER BY ctid) - 1 AS rn
    FROM resume_languages
) AS sub
WHERE rl.ctid = sub.ctid;

-- ── resume_projects ──────────────────────────────────────────────────────────────
ALTER TABLE resume_projects
    ADD COLUMN IF NOT EXISTS projects_order INTEGER;

UPDATE resume_projects rp
SET projects_order = sub.rn
FROM (
    SELECT ctid,
           ROW_NUMBER() OVER (PARTITION BY resume_id ORDER BY ctid) - 1 AS rn
    FROM resume_projects
) AS sub
WHERE rp.ctid = sub.ctid;
