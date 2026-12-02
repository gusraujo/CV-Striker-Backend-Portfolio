package com.gusgraujo.atsoptimizer.domain.linkedin;

import java.time.Instant;

public record LinkedInAnalysis(
        String id,
        String userId,
        String snapshotId,
        String parentAnalysisId,
        LinkedInAnalysisResult result,
        String creditTransactionId,
        Instant createdAt
) {
    public boolean isReevaluation() {
        return parentAnalysisId != null;
    }
}
