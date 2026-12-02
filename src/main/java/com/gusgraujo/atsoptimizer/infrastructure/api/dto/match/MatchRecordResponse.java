package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import com.gusgraujo.atsoptimizer.domain.match.MatchStatus;

import java.time.Instant;

public record MatchRecordResponse(
        String matchId,
        String candidateId,
        String resumeId,
        String cvProfileId,
        String jobTitle,
        String companyName,
        MatchStatus status,
        Instant analyzedAt,
        Instant updatedAt,
        MatchResponse result,
        boolean cached,
        String originalMatchId,
        boolean keywordsAdded
) {}
