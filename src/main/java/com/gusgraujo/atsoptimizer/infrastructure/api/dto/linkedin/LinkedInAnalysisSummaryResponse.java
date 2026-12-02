package com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin;

import java.time.Instant;

public record LinkedInAnalysisSummaryResponse(
        String id,
        String snapshotId,
        String parentAnalysisId,
        boolean isReevaluation,
        int overallScore,
        int discoverabilityScore,
        int positioningScore,
        int completenessScore,
        Instant createdAt
) {}
