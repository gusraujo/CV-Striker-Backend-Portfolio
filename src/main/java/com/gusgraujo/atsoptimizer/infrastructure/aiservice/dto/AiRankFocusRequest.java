package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AiRankFocusRequest(
    @JsonProperty("priority_keywords") List<String> priorityKeywords,
    @JsonProperty("target_role") String targetRole,
    String area,
    String seniority
) {}
