package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AiRankScoreResponse(
    @JsonProperty("cv_profile_id") String cvProfileId,
    int score,
    @JsonProperty("matched_keywords") List<String> matchedKeywords,
    @JsonProperty("missing_keywords") List<String> missingKeywords,
    @JsonProperty("boost_applied") boolean boostApplied,
    String explanation
) {}
