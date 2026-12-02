package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeImprovementPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.gusgraujo.atsoptimizer.support.MatchTestData.SAMPLE_MATCH_RECORD;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImproveResumeVariantUseCaseTest {

    private static final String MATCH_ID = "match-uuid-123";
    private static final String USER_ID = "user-123";

    @Mock private MatchRecordRepositoryPort matchRecordRepository;
    @Mock private ResumeVariantRepositoryPort variantRepository;
    @Mock private ResumeImprovementPort resumeImprovementPort;
    @Mock private PlanEntitlementService planEntitlementService;
    @InjectMocks private ImproveResumeVariantUseCase useCase;

    @Test
    void execute_shouldReturnCachedImprovementWithoutConsumingQuota() {
        ResumeVariant existing = new ResumeVariant(
                "variant-1", MATCH_ID, null, sampleData("Original"), sampleData("Improved"),
                null, null, null);
        when(matchRecordRepository.findById(MATCH_ID)).thenReturn(Optional.of(SAMPLE_MATCH_RECORD));
        when(variantRepository.findByMatchId(MATCH_ID)).thenReturn(Optional.of(existing));

        ResumeVariant result = useCase.execute(MATCH_ID, USER_ID, false);

        assertThat(result).isSameAs(existing);
        verifyNoInteractions(planEntitlementService, resumeImprovementPort);
        verify(variantRepository, never()).update(any());
    }

    @Test
    void execute_shouldConsumeAndGenerateWhenNoCacheExists() {
        ResumeVariant existing = new ResumeVariant(
                "variant-1", MATCH_ID, null, sampleData("Original"), null, null, null, null);
        ResumeVariantData improved = sampleData("Improved");
        when(matchRecordRepository.findById(MATCH_ID)).thenReturn(Optional.of(SAMPLE_MATCH_RECORD));
        when(variantRepository.findByMatchId(MATCH_ID)).thenReturn(Optional.of(existing));
        when(resumeImprovementPort.improve(existing.data(), SAMPLE_MATCH_RECORD)).thenReturn(improved);
        when(variantRepository.update(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(MATCH_ID, USER_ID, false);

        verify(planEntitlementService).consumeResumeAiImprovement(USER_ID);
        verify(resumeImprovementPort).improve(existing.data(), SAMPLE_MATCH_RECORD);
        verify(variantRepository).update(any());
    }

    @Test
    void execute_shouldConsumeAndRegenerateWhenRegenerateRequestedEvenWithCache() {
        ResumeVariant existing = new ResumeVariant(
                "variant-1", MATCH_ID, null, sampleData("Original"), sampleData("Old improved"),
                null, null, null);
        ResumeVariantData fresh = sampleData("Fresh improved");
        when(matchRecordRepository.findById(MATCH_ID)).thenReturn(Optional.of(SAMPLE_MATCH_RECORD));
        when(variantRepository.findByMatchId(MATCH_ID)).thenReturn(Optional.of(existing));
        when(resumeImprovementPort.improve(existing.data(), SAMPLE_MATCH_RECORD)).thenReturn(fresh);
        when(variantRepository.update(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(MATCH_ID, USER_ID, true);

        verify(planEntitlementService).consumeResumeAiImprovement(USER_ID);
        verify(resumeImprovementPort).improve(existing.data(), SAMPLE_MATCH_RECORD);
        verify(variantRepository).update(any());
    }

    private ResumeVariantData sampleData(String summary) {
        return new ResumeVariantData(
                summary, new Skills(List.of("Java"), List.of("Communication")),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
