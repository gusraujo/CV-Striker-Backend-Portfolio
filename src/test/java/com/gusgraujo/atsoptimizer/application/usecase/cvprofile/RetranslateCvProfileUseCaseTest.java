package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.CvProfileTranslationPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileDerivationType;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RetranslateCvProfileUseCaseTest {

    private final CvProfileRepositoryPort repository = mock(CvProfileRepositoryPort.class);
    private final CvProfileOwnershipService ownershipService = mock(CvProfileOwnershipService.class);
    private final PlanEntitlementService entitlementService = mock(PlanEntitlementService.class);
    private final CvProfileTranslationPort translationPort = mock(CvProfileTranslationPort.class);
    private final CvProfileRankCache rankCache = mock(CvProfileRankCache.class);
    private RetranslateCvProfileUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RetranslateCvProfileUseCase(
            repository, ownershipService, entitlementService, translationPort,
            new CvProfileSanitizer(), rankCache
        );
    }

    @Test
    void manualVariantShouldBeRejected() {
        when(ownershipService.requireOwnedActive("variant", "user"))
            .thenReturn(variant(CvProfileDerivationType.MANUAL));

        assertThatThrownBy(() -> useCase.execute("user", "variant"))
            .isInstanceOf(CvProfileBusinessException.class)
            .hasMessageContaining("traduzidas");
        verifyNoInteractions(translationPort, repository);
    }

    @Test
    void shouldOverwriteResumeAndSyncBaseVersion() {
        CvProfile variant = variant(CvProfileDerivationType.TRANSLATED);
        CvProfile base = base();
        ResumeVariantData translated = resume("Fresh translation");
        when(ownershipService.requireOwnedActive("variant", "user")).thenReturn(variant);
        when(ownershipService.requireOwnedBase("base", "user")).thenReturn(base);
        when(translationPort.translateProfile(base.resumeData(), "EN")).thenReturn(translated);
        when(repository.update(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CvProfile result = useCase.execute("user", "variant");

        assertThat(result.resumeData().summary()).isEqualTo("Fresh translation");
        assertThat(result.syncedBaseVersion()).isEqualTo(base.baseVersion());
        assertThat(result.derivationType()).isEqualTo(CvProfileDerivationType.TRANSLATED);
        verify(rankCache).evictUser("user");
    }

    private CvProfile base() {
        return new CvProfile(
            "base", "user", CvProfileType.BASE, null, CvProfileStatus.ACTIVE,
            CvProfileDerivationType.MANUAL, null, 5, 5, "Base", "Backend Engineer",
            "Tecnologia", "Senior", List.of(), true, "ats", null, "PT_BR",
            resume("Resumo atualizado"), null, null, null, null
        );
    }

    private CvProfile variant(CvProfileDerivationType derivationType) {
        return new CvProfile(
            "variant", "user", CvProfileType.VARIANT, "base", CvProfileStatus.ACTIVE,
            derivationType, null, 2, 2, "CV EN", "Backend Engineer",
            "Tecnologia", "Senior", List.of(), false, "ats", null, "EN",
            resume("Old translation"), null, null, null, null
        );
    }

    private ResumeVariantData resume(String summary) {
        return new ResumeVariantData(summary, new Skills(List.of("Java"), List.of()),
            List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
