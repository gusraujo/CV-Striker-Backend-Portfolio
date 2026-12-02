package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PlanEntitlementService {

    public static final int FREE_RESUME_AI_IMPROVEMENT_LIMIT = 3;
    public static final int PRO_RESUME_AI_IMPROVEMENT_LIMIT = 30;

    private final UserRepositoryPort userRepository;
    private final MetricsService metricsService;

    public PlanUsage usage(String userId) {
        boolean pro = isPro(userId);
        UserRepositoryPort.MonthlyAiUsage usage = userRepository.findMonthlyAiUsage(userId)
                .orElse(new UserRepositoryPort.MonthlyAiUsage(0, null));
        int used = usage.resetAt() != null && !usage.resetAt().isAfter(Instant.now())
                ? 0
                : usage.used();
        return new PlanUsage(pro, used, pro ? PRO_RESUME_AI_IMPROVEMENT_LIMIT : FREE_RESUME_AI_IMPROVEMENT_LIMIT,
                usage.resetAt());
    }

    public void requirePro(String userId, String feature) {
        if (!isPro(userId)) {
            metricsService.recordProductEvent("plan", "pro_required", feature);
            throw new CvProfileBusinessException(
                    "PRO_REQUIRED",
                    feature + " e exclusivo do plano Pro."
            );
        }
    }

    public void consumeResumeAiImprovement(String userId) {
        boolean pro = isPro(userId);
        int limit = pro ? PRO_RESUME_AI_IMPROVEMENT_LIMIT : FREE_RESUME_AI_IMPROVEMENT_LIMIT;
        if (!userRepository.consumeMonthlyResumeAiImprovement(userId, limit)) {
            metricsService.recordProductEvent("plan", "monthly_ai_limit_reached", pro ? "pro" : "free");
            throw new CvProfileBusinessException(
                    "MONTHLY_RESUME_AI_LIMIT_REACHED",
                    "Voce atingiu o limite mensal de " + limit + " melhorias de curriculo com IA."
            );
        }
        metricsService.recordProductEvent("plan", "ai_improvement_consumed", pro ? "pro" : "free");
    }

    private boolean isPro(String userId) {
        return userRepository.getCvVariantLimit(userId) >= 4;
    }

    public record PlanUsage(boolean pro, int resumeAiImprovementsUsed, int resumeAiImprovementsLimit, Instant resetAt) {}
}
