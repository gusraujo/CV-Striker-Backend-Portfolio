package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AiRankProfilesResponse(
    @JsonProperty("weighted_keywords") List<AiWeightedKeywordResponse> weightedKeywords,
    List<AiRankScoreResponse> scores
) {}
