package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.CvProfileTranslationPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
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
import com.gusgraujo.atsoptimizer.domain.exception.TranslationVariantLimitReachedException;
import com.gusgraujo.atsoptimizer.domain.exception.VariantLimitReachedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TranslateCvProfileUseCaseTest {

    private final CvProfileRepositoryPort repository = mock(CvProfileRepositoryPort.class);
    private final CvProfileOwnershipService ownershipService = mock(CvProfileOwnershipService.class);
    private final CvProfilePlanLimitService planLimitService = mock(CvProfilePlanLimitService.class);
    private final PlanEntitlementService entitlementService = mock(PlanEntitlementService.class);
    private final CvProfileTranslationPort translationPort = mock(CvProfileTranslationPort.class);
    private final CvProfileRankCache rankCache = mock(CvProfileRankCache.class);
    private TranslateCvProfileUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new TranslateCvProfileUseCase(
            repository, ownershipService, planLimitService, entitlementService,
            translationPort, new CvProfileSanitizer(), rankCache
        );
    }

    @Test
    void freeUserShouldBeRejectedBeforeReadingBase() {
        doThrow(new CvProfileBusinessException("PRO_REQUIRED", "Pro required"))
            .when(entitlementService).requirePro("user", "Traduzir curriculos");

        assertThatThrownBy(() -> useCase.execute("user", "base", "CV EN", "EN"))
            .isInstanceOf(CvProfileBusinessException.class);
        verifyNoInteractions(ownershipService, translationPort, repository);
    }

    @Test
    void sameLanguageAsBaseShouldBeRejected() {
        when(ownershipService.requireOwnedBase("base", "user")).thenReturn(base("EN"));

        assertThatThrownBy(() -> useCase.execute("user", "base", "CV EN", "EN"))
            .isInstanceOf(CvProfileBusinessException.class)
            .hasMessageContaining("diferente");
        verifyNoInteractions(translationPort, repository);
    }

    @Test
    void reachedVariantLimitShouldReturnTranslationConflict() {
        when(ownershipService.requireOwnedBase("base", "user")).thenReturn(base("PT_BR"));
        doThrow(new VariantLimitReachedException(4, 4)).when(planLimitService).ensureCanCreateVariant("user");

        assertThatThrownBy(() -> useCase.execute("user", "base", "CV EN", "EN"))
            .isInstanceOf(TranslationVariantLimitReachedException.class);
        verifyNoInteractions(translationPort, repository);
    }

    @Test
    void shouldCreateTranslatedVariantWithCompleteTranslatedResume() {
        CvProfile base = base("PT_BR");
        ResumeVariantData translated = resume("Translated summary");
        when(ownershipService.requireOwnedBase("base", "user")).thenReturn(base);
        when(translationPort.translateProfile(base.resumeData(), "EN")).thenReturn(translated);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CvProfile result = useCase.execute("user", "base", "My CV - EN", "EN");

        assertThat(result.profileType()).isEqualTo(CvProfileType.VARIANT);
        assertThat(result.derivationType()).isEqualTo(CvProfileDerivationType.TRANSLATED);
        assertThat(result.baseProfileId()).isEqualTo("base");
        assertThat(result.lang()).isEqualTo("EN");
        assertThat(result.resumeData().summary()).isEqualTo("Translated summary");
        verify(rankCache).evictUser("user");
    }

    private CvProfile base(String lang) {
        return new CvProfile(
            "base", "user", CvProfileType.BASE, null, CvProfileStatus.ACTIVE,
            CvProfileDerivationType.MANUAL, null, 2, 2, "Base", "Backend Engineer",
            "Tecnologia", "Senior", List.of("Java"), true, "ats", null, lang,
            resume("Resumo"), null, null, null, null
        );
    }

    private ResumeVariantData resume(String summary) {
        return new ResumeVariantData(summary, new Skills(List.of("Java"), List.of()),
            List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
