package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

public record AiWeightedKeywordResponse(
    String term,
    double weight
) {}
