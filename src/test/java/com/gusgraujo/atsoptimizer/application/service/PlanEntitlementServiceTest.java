package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanEntitlementServiceTest {

    @Mock private UserRepositoryPort userRepository;
    @Mock private MetricsService metricsService;
    @InjectMocks private PlanEntitlementService service;

    @Test
    void usage_shouldExposeFreeLimitAndResetExpiredUsage() {
        when(userRepository.getCvVariantLimit("user")).thenReturn(0);
        when(userRepository.findMonthlyAiUsage("user"))
                .thenReturn(Optional.of(new UserRepositoryPort.MonthlyAiUsage(3, Instant.now().minusSeconds(60))));

        PlanEntitlementService.PlanUsage usage = service.usage("user");

        assertThat(usage.pro()).isFalse();
        assertThat(usage.resumeAiImprovementsUsed()).isZero();
        assertThat(usage.resumeAiImprovementsLimit()).isEqualTo(3);
    }

    @Test
    void usage_shouldExposeProLimitAndUnlimitedEntitlements() {
        when(userRepository.getCvVariantLimit("user")).thenReturn(4);
        when(userRepository.findMonthlyAiUsage("user")).thenReturn(Optional.empty());

        PlanEntitlementService.PlanUsage usage = service.usage("user");

        assertThat(usage.pro()).isTrue();
        assertThat(usage.resumeAiImprovementsLimit()).isEqualTo(30);
    }

    @Test
    void requirePro_shouldRejectFreeUser() {
        when(userRepository.getCvVariantLimit("user")).thenReturn(0);

        assertThatThrownBy(() -> service.requirePro("user", "LinkedIn"))
                .isInstanceOf(CvProfileBusinessException.class)
                .hasMessageContaining("Pro");
    }

    @Test
    void consumeShouldUsePlanLimitAndRejectWhenExhausted() {
        when(userRepository.getCvVariantLimit("user")).thenReturn(4);
        when(userRepository.consumeMonthlyResumeAiImprovement("user", 30)).thenReturn(false);

        assertThatThrownBy(() -> service.consumeResumeAiImprovement("user"))
                .isInstanceOf(CvProfileBusinessException.class)
                .hasMessageContaining("30");
        verify(userRepository).consumeMonthlyResumeAiImprovement("user", 30);
    }
}
