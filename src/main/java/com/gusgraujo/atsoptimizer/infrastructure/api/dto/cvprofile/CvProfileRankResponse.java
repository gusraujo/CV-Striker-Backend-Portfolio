package com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile;

import java.util.List;

public record CvProfileRankResponse(
    CvProfileRankItemResponse recommended,
    List<CvProfileRankItemResponse> alternatives,
    int alternativeCount,
    List<CvProfileRankItemResponse> scores,
    boolean cached
) {}
