package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import com.gusgraujo.atsoptimizer.domain.match.MatchStatus;

import java.time.Instant;

public record MatchHistorySummaryResponse(
        String matchId,
        String candidateId,
        String resumeId,
        String cvProfileId,
        String jobTitle,
        String companyName,
        int overallScore,
        int atsScore,
        MatchStatus status,
        Instant analyzedAt,
        Instant updatedAt
) {}
