package com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;

import java.time.Instant;

public record LinkedInAnalysisResponse(
        String id,
        String snapshotId,
        String parentAnalysisId,
        boolean isReevaluation,
        LinkedInAnalysisResult result,
        Instant createdAt
) {}
