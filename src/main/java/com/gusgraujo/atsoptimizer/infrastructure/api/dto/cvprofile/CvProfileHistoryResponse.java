package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import java.time.Instant;

public record CvProfileHistoryResponse(
    String matchId,
    String jobTitle,
    int score,
    Instant createdAt,
    String cvProfileId
) {}
