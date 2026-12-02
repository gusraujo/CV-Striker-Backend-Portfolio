package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInAnalysisRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.LinkedInOptimizationPort;
import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInAnalysisNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot.SnapshotSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReevaluateLinkedInAnalysisUseCaseTest {

    @Mock private LinkedInAnalysisRepositoryPort analysisRepository;
    @Mock private LinkedInProfileSnapshotRepositoryPort snapshotRepository;
    @Mock private LinkedInOptimizationPort optimizationPort;
    @Mock private PlanEntitlementService planEntitlementService;
    @InjectMocks private ReevaluateLinkedInAnalysisUseCase useCase;

    private static final String USER_ID = "user-uuid";
    private static final LinkedInAnalysisResult RESULT = new LinkedInAnalysisResult(
            80, 78, 82, 80, "h", "a", "e", "s",
            List.of(), List.of(), List.of(), List.of(), "headline", "about",
            List.of(), List.of(), "summary", null, null, null, null, null, null);
    private static final LinkedInAnalysis LATEST = new LinkedInAnalysis(
            "latest-id", USER_ID, "old-snapshot", null, RESULT, null, Instant.now());
    private static final LinkedInProfileSnapshot SNAPSHOT = new LinkedInProfileSnapshot(
            "new-snapshot", USER_ID, null, "Updated profile", SnapshotSource.RESUME, Instant.now(), Instant.now());

    @Test
    void execute_shouldUseLatestAnalysisAsParentWithoutCreditTransaction() {
        when(analysisRepository.findLatestByUserId(USER_ID)).thenReturn(Optional.of(LATEST));
        when(snapshotRepository.findLatestByUserId(USER_ID)).thenReturn(Optional.of(SNAPSHOT));
        when(optimizationPort.analyze(SNAPSHOT.rawText())).thenReturn(RESULT);
        when(analysisRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.execute(USER_ID);

        verify(planEntitlementService).requirePro(USER_ID, "Otimizar LinkedIn");
        ArgumentCaptor<LinkedInAnalysis> captor = ArgumentCaptor.forClass(LinkedInAnalysis.class);
        verify(analysisRepository).save(captor.capture());
        assertThat(captor.getValue().parentAnalysisId()).isEqualTo(LATEST.id());
        assertThat(captor.getValue().creditTransactionId()).isNull();
    }

    @Test
    void execute_shouldRejectFreeUserBeforeReadingAnalyses() {
        doThrow(new CvProfileBusinessException("PRO_REQUIRED", "Pro required"))
                .when(planEntitlementService).requirePro(USER_ID, "Otimizar LinkedIn");

        assertThatThrownBy(() -> useCase.execute(USER_ID))
                .isInstanceOf(CvProfileBusinessException.class);
        verifyNoInteractions(analysisRepository, snapshotRepository, optimizationPort);
    }

    @Test
    void execute_shouldThrowWhenNoAnalysisExists() {
        when(analysisRepository.findLatestByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(USER_ID))
                .isInstanceOf(LinkedInAnalysisNotFoundException.class);
    }
}
