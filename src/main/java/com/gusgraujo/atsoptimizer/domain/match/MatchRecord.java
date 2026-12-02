package com.gusgraujo.atsoptimizer.domain.match;

import java.time.Instant;

public record MatchRecord(
        String id,
        String candidateId,
        String resumeId,
        String cvProfileId,
        String jobDescription,
        String jobDescriptionHash,
        String jobTitle,
        String companyName,
        MatchResult result,
        MatchStatus status,
        boolean keywordsAdded,
        Instant createdAt,
        Instant updatedAt,
        String pipelineVersion
) {}
