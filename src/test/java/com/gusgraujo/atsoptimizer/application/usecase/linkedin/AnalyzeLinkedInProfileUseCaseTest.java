package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInAnalysisRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.LinkedInOptimizationPort;
import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInProfileNotFoundException;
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
class AnalyzeLinkedInProfileUseCaseTest {

    @Mock private LinkedInProfileSnapshotRepositoryPort snapshotRepository;
    @Mock private LinkedInAnalysisRepositoryPort analysisRepository;
    @Mock private LinkedInOptimizationPort optimizationPort;
    @Mock private PlanEntitlementService planEntitlementService;
    @InjectMocks private AnalyzeLinkedInProfileUseCase useCase;

    private static final String USER_ID = "user-uuid";
    private static final LinkedInProfileSnapshot SNAPSHOT = new LinkedInProfileSnapshot(
            "snap-uuid", USER_ID, null, "Profile text", SnapshotSource.RESUME, Instant.now(), Instant.now());
    private static final LinkedInAnalysisResult RESULT = new LinkedInAnalysisResult(
            72, 68, 75, 74, "h", "a", "e", "s",
            List.of(), List.of(), List.of(), List.of(), "headline", "about",
            List.of(), List.of(), "summary", null, null, null, null, null, null);

    @Test
    void execute_shouldRequireProAndSaveAnalysisWithoutCreditTransaction() {
        when(snapshotRepository.findLatestByUserId(USER_ID)).thenReturn(Optional.of(SNAPSHOT));
        when(optimizationPort.analyze(SNAPSHOT.rawText())).thenReturn(RESULT);
        when(analysisRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        LinkedInAnalysis result = useCase.execute(USER_ID);

        verify(planEntitlementService).requirePro(USER_ID, "Otimizar LinkedIn");
        ArgumentCaptor<LinkedInAnalysis> captor = ArgumentCaptor.forClass(LinkedInAnalysis.class);
        verify(analysisRepository).save(captor.capture());
        assertThat(captor.getValue().creditTransactionId()).isNull();
        assertThat(result.result()).isEqualTo(RESULT);
    }

    @Test
    void execute_shouldRejectFreeUserBeforeCallingAi() {
        doThrow(new CvProfileBusinessException("PRO_REQUIRED", "Pro required"))
                .when(planEntitlementService).requirePro(USER_ID, "Otimizar LinkedIn");

        assertThatThrownBy(() -> useCase.execute(USER_ID))
                .isInstanceOf(CvProfileBusinessException.class);
        verifyNoInteractions(snapshotRepository, optimizationPort, analysisRepository);
    }

    @Test
    void execute_shouldThrowWhenSnapshotDoesNotExist() {
        when(snapshotRepository.findLatestByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(USER_ID))
                .isInstanceOf(LinkedInProfileNotFoundException.class);
        verifyNoInteractions(optimizationPort, analysisRepository);
    }
}
