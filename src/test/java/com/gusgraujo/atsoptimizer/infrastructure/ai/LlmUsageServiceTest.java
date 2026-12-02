package com.gusgraujo.atsoptimizer.infrastructure.ai;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.LlmUsageJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.LlmUsageEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LlmUsageServiceTest {

    @Mock
    private LlmUsageJpaRepository repository;

    @InjectMocks
    private LlmUsageService service;

    @Test
    void record_shouldDeriveProviderAsGoogle_forGeminiModel() {
        service.record("gemini-2.5-flash", "MatchAnalysisPrompt",
                1000, 500, 1500, 200L, true);

        var captor = ArgumentCaptor.forClass(LlmUsageEntity.class);
        verify(repository).save(captor.capture());

        LlmUsageEntity saved = captor.getValue();
        assertThat(saved.getProvider()).isEqualTo("google");
        assertThat(saved.getModel()).isEqualTo("gemini-2.5-flash");
        assertThat(saved.isSuccess()).isTrue();
    }

    @Test
    void record_shouldComputeEstimatedCostUsd() {
        // 1000 input tokens × $0.075/1M = $0.000075
        // 500 output tokens × $0.300/1M = $0.000150
        // total = $0.000225
        service.record("gemini-2.5-flash", "MatchAnalysisPrompt",
                1000, 500, 1500, 200L, true);

        var captor = ArgumentCaptor.forClass(LlmUsageEntity.class);
        verify(repository).save(captor.capture());

        BigDecimal cost = captor.getValue().getEstimatedCostUsd();
        assertThat(cost).isNotNull();
        assertThat(cost).isEqualByComparingTo(new BigDecimal("0.000225"));
    }

    @Test
    void record_shouldReturnNullCost_whenNoTokensConsumed() {
        service.record("gemini-2.5-flash", "MatchAnalysisPrompt",
                0, 0, 0, 0L, false);

        var captor = ArgumentCaptor.forClass(LlmUsageEntity.class);
        verify(repository).save(captor.capture());

        assertThat(captor.getValue().getEstimatedCostUsd()).isNull();
        assertThat(captor.getValue().isSuccess()).isFalse();
    }

    @Test
    void record_extendedSignature_shouldPopulateContextFields() {
        service.record("gemini-2.5-flash", "ImproveResumePrompt",
                2000, 800, 2800, 350L, true,
                null, "user-abc", "resume", "resume-uuid-1");

        var captor = ArgumentCaptor.forClass(LlmUsageEntity.class);
        verify(repository).save(captor.capture());

        LlmUsageEntity saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo("user-abc");
        assertThat(saved.getEntityType()).isEqualTo("resume");
        assertThat(saved.getEntityId()).isEqualTo("resume-uuid-1");
        assertThat(saved.getErrorType()).isNull();
    }

    @Test
    void record_shouldSetErrorType_onFailure() {
        service.record("gemini-2.5-flash", "MatchAnalysisPrompt",
                0, 0, 0, 0L, false,
                "CIRCUIT_OPEN", null, null, null);

        var captor = ArgumentCaptor.forClass(LlmUsageEntity.class);
        verify(repository).save(captor.capture());

        assertThat(captor.getValue().getErrorType()).isEqualTo("CIRCUIT_OPEN");
    }
}
