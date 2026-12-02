package com.gusgraujo.atsoptimizer.domain.candidate;

import java.time.Instant;

public record ResumeTranslation(
        String id,
        String matchId,
        String targetLanguage,
        ResumeVariantData data,
        Instant createdAt,
        Instant updatedAt
) {}
