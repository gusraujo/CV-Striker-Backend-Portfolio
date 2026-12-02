package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import java.time.Instant;

public record ResumeVariantSummaryResponse(
        String variantId,
        String matchId,
        String candidateId,
        String jobTitle,
        String companyName,
        int overallScore,
        int atsScore,
        Instant updatedAt
) {}
