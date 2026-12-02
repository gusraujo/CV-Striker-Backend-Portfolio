package com.gusgraujo.atsoptimizer.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import java.util.List;
import org.junit.jupiter.api.Test;

class CvProfileHierarchyServiceTest {

    private final CvProfileSanitizer sanitizer = new CvProfileSanitizer();
    private final CvProfileFreshnessService freshness = new CvProfileFreshnessService();
    private final CvProfileSyncService syncService = new CvProfileSyncService();

    @Test
    void shouldIncrementOnlyBaseVersionAndMarkVariantOutdated() {
        CvProfile base = profile("base", CvProfileType.BASE, null, 1, 1, data("Resumo antigo", "Java"));
        CvProfile variant = profile("variant", CvProfileType.VARIANT, "base", 1, 1, data("Resumo focado", "Java"));

        CvProfile updatedBase = sanitizer.forUpdate(base, draft(data("Resumo novo", "Java")));
        CvProfile updatedVariant = sanitizer.forUpdate(variant, draft(data("Resumo variante novo", "Java")));

        assertThat(updatedBase.baseVersion()).isEqualTo(2);
        assertThat(updatedVariant.baseVersion()).isEqualTo(1);
        assertThat(freshness.isOutdated(variant, updatedBase)).isTrue();
        assertThat(freshness.outdatedFields(variant, updatedBase)).contains("summary");
    }

    @Test
    void shouldSyncOnlySelectedFieldsAndPreserveVariantFocus() {
        CvProfile base = profile("base", CvProfileType.BASE, null, 3, 3, data("Resumo Base", "Java"));
        CvProfile variant = profile("variant", CvProfileType.VARIANT, "base", 3, 1, data("Resumo focado", "Python"));

        ResumeVariantData merged = syncService.merge(variant.resumeData(), base.resumeData(), List.of("skills"));
        CvProfile synced = sanitizer.synced(variant, base, merged);

        assertThat(synced.resumeData().summary()).isEqualTo("Resumo focado");
        assertThat(synced.resumeData().skills().technical()).containsExactly("Java");
        assertThat(synced.targetRole()).isEqualTo("Backend Java");
        assertThat(synced.syncedBaseVersion()).isEqualTo(3);
        assertThat(freshness.isOutdated(synced, base)).isFalse();
    }

    private CvProfile draft(ResumeVariantData data) {
        return new CvProfile(
            null, null, "Nome", "Backend Java", "Tecnologia", "Senior", List.of("Java"), false,
            "ats", "coral", "PT_BR", data, null, null, null, null
        );
    }

    private CvProfile profile(
        String id,
        CvProfileType type,
        String baseProfileId,
        int baseVersion,
        int syncedBaseVersion,
        ResumeVariantData data
    ) {
        return new CvProfile(
            id, "user-1", type, baseProfileId, CvProfileStatus.ACTIVE, null, baseVersion, syncedBaseVersion,
            "Nome", "Backend Java", "Tecnologia", "Senior", List.of("Java"), false,
            "ats", "coral", "PT_BR", data, null, null, null, null
        );
    }

    private ResumeVariantData data(String summary, String skill) {
        return new ResumeVariantData(
            summary, new Skills(List.of(skill), List.of()), List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
        );
    }
}
