package com.gusgraujo.atsoptimizer.domain.candidate;

import java.time.Instant;

public record ResumeVariant(
        String id,
        String matchId,
        String candidateId,
        ResumeVariantData data,
        ResumeVariantData improvedData,
        Instant improvedAt,
        Instant createdAt,
        Instant updatedAt
) {}
