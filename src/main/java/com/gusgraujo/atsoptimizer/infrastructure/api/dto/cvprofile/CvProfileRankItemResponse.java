package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import java.util.List;

public record CvProfileRankItemResponse(
    String cvProfileId,
    String name,
    String targetRole,
    int score,
    List<String> matchedKeywords,
    List<String> missingKeywords,
    boolean boostApplied,
    String explanation,
    boolean archived,
    boolean isOutdated
) {}
