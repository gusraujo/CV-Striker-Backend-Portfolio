package com.gusgraujo.atsoptimizer.infrastructure.api.dto.subscription;

import java.time.Instant;

public record SubscriptionUsageResponse(
        long variantsUsed,
        int variantsLimit,
        boolean unlimited,
        String tier,
        String status,
        Instant currentPeriodEnd,
        boolean cancelAtPeriodEnd,
        Instant graceUntil,
        boolean subscriptionsEnabled,
        int resumeAiImprovementsUsed,
        int resumeAiImprovementsLimit,
        Instant resumeAiImprovementsResetAt,
        boolean linkedinOptimizationEnabled,
        boolean translationsEnabled
) {}
