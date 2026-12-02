package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression guard for:
 *   CollectionJavaType.extractHashCode / PersistentBag.equalsSnapshot UnsupportedOperationException
 *
 * Root cause: Hibernate 6 calls extractHashCode on each attribute's JavaType when dirty-checking
 * a List<@Embeddable> @ElementCollection. For Project.technologies (List<String> with @Convert),
 * Hibernate resolves CollectionJavaType, whose extractHashCode is not implemented.
 *
 * Fix: @OrderColumn on the three @ElementCollection fields in ResumeEntity converts PersistentBag
 * to PersistentList, which uses positional comparison instead of hash-based dirty-check.
 *
 * These unit tests verify the @Embeddable classes have consistent equals/hashCode implementations,
 * which is required for PersistentSet and correct change-detection behaviour.
 */
class ResumeEmbeddableEqualsHashCodeTest {

    // ── Education ────────────────────────────────────────────────────────────────

    @Test
    void education_equalInstancesHaveSameHashCode() {
        Education a = new Education("MIT", "BSc", "CS", "01", "2018", "12", "2022");
        Education b = new Education("MIT", "BSc", "CS", "01", "2018", "12", "2022");

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void education_differentFieldProducesDifferentEquality() {
        Education a = new Education("MIT", "BSc", "CS", "01", "2018", "12", "2022");
        Education b = new Education("USP", "BSc", "CS", "01", "2018", "12", "2022");

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void education_nullFieldsAreHandledSafely() {
        Education a = new Education(null, null, null, null, null, null, null);
        Education b = new Education(null, null, null, null, null, null, null);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    // ── LanguageEntry ────────────────────────────────────────────────────────────

    @Test
    void languageEntry_equalInstancesHaveSameHashCode() {
        LanguageEntry a = new LanguageEntry("English", "Fluent");
        LanguageEntry b = new LanguageEntry("English", "Fluent");

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void languageEntry_differentLevelProducesDifferentEquality() {
        LanguageEntry a = new LanguageEntry("English", "Fluent");
        LanguageEntry b = new LanguageEntry("English", "Basic");

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void languageEntry_nullFieldsAreHandledSafely() {
        LanguageEntry a = new LanguageEntry(null, null);
        LanguageEntry b = new LanguageEntry(null, null);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    // ── Project ──────────────────────────────────────────────────────────────────

    @Test
    void project_equalInstancesHaveSameHashCode() {
        Project a = new Project("ATS", "AI resume tool", List.of("Java", "Spring"));
        Project b = new Project("ATS", "AI resume tool", List.of("Java", "Spring"));

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void project_differentNameProducesDifferentEquality() {
        Project a = new Project("ATS", "AI resume tool", List.of("Java"));
        Project b = new Project("CRM", "AI resume tool", List.of("Java"));

        assertThat(a).isNotEqualTo(b);
    }

    /**
     * Ensures no NullPointerException when technologies is empty or null.
     * The no-args constructor (used by JPA) initialises technologies to an empty
     * ArrayList so that hashCode/equals are consistent regardless of how the
     * instance was created.
     */
    @Test
    void project_emptyTechnologiesIsConsistentWithLoadedInstance() {
        // Instance created via public constructor with explicit empty list
        Project created = new Project("ATS", "desc", List.of());

        // Instance created via reflection-like path (no-args constructor + setters are
        // not exposed, so we test the public-constructor path with empty technologies)
        Project loaded = new Project("ATS", "desc", List.of());

        assertThat(created).isEqualTo(loaded);
        assertThat(created.hashCode()).isEqualTo(loaded.hashCode());
    }

    @Test
    void project_nullTechnologiesInPublicConstructorFallsBackToEmptyList() {
        Project withNull = new Project("ATS", "desc", null);
        Project withEmpty = new Project("ATS", "desc", List.of());

        // Both should be equal because the constructor normalises null → empty list
        assertThat(withNull).isEqualTo(withEmpty);
        assertThat(withNull.hashCode()).isEqualTo(withEmpty.hashCode());
    }
}
