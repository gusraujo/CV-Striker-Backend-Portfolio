package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.gusgraujo.atsoptimizer.support.MatchTestData.SAMPLE_MATCH_RECORD;
import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.TEST_USER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TranslateResumeVariantUseCaseTest {

    @Mock private MatchRecordRepositoryPort matchRecordRepository;
    @Mock private ResumeVariantRepositoryPort variantRepository;
    @Mock private ResumeTranslationRepositoryPort translationRepository;
    @Mock private ResumeTranslationPort resumeTranslationPort;
    @Mock private PlanEntitlementService planEntitlementService;
    @InjectMocks private TranslateResumeVariantUseCase useCase;

    @Test
    void execute_shouldRequireProEvenForCachedTranslation() {
        ResumeTranslation cached = new ResumeTranslation(
                "translation-1", "match-uuid-123", "EN", sampleData("Cached"), null, null);
        when(translationRepository.findByMatchIdAndTargetLanguage("match-uuid-123", "EN"))
                .thenReturn(Optional.of(cached));

        ResumeTranslation result = useCase.execute("match-uuid-123", "en", false, TEST_USER);

        verify(planEntitlementService).requirePro(TEST_USER.id(), "Traduzir o curriculo");
        assertThat(result).isSameAs(cached);
        verifyNoInteractions(matchRecordRepository, variantRepository, resumeTranslationPort);
    }

    @Test
    void execute_shouldTranslateAndSaveWithoutChargingCredits() {
        ResumeVariantData source = sampleData("Original");
        ResumeVariantData translated = sampleData("Translated");
        ResumeVariant variant = new ResumeVariant("variant-1", "match-uuid-123", null, source, null, null, null, null);
        ResumeTranslation saved = new ResumeTranslation("translation-1", "match-uuid-123", "EN", translated, null, null);
        when(translationRepository.findByMatchIdAndTargetLanguage("match-uuid-123", "EN")).thenReturn(Optional.empty());
        when(matchRecordRepository.findById("match-uuid-123")).thenReturn(Optional.of(SAMPLE_MATCH_RECORD));
        when(variantRepository.findByMatchId("match-uuid-123")).thenReturn(Optional.of(variant));
        when(resumeTranslationPort.translate(source, SAMPLE_MATCH_RECORD, "EN")).thenReturn(translated);
        when(translationRepository.save(any())).thenReturn(saved);

        assertThat(useCase.execute("match-uuid-123", "EN", false, TEST_USER)).isSameAs(saved);
    }

    @Test
    void execute_shouldRejectFreeUserBeforeReadingTranslation() {
        doThrow(new CvProfileBusinessException("PRO_REQUIRED", "Pro required"))
                .when(planEntitlementService).requirePro(TEST_USER.id(), "Traduzir o curriculo");

        assertThatThrownBy(() -> useCase.execute("match-uuid-123", "ES", false, TEST_USER))
                .isInstanceOf(CvProfileBusinessException.class);
        verifyNoInteractions(translationRepository, matchRecordRepository, variantRepository, resumeTranslationPort);
    }

    private ResumeVariantData sampleData(String summary) {
        return new ResumeVariantData(
                summary, new Skills(List.of("Java"), List.of("Communication")),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
