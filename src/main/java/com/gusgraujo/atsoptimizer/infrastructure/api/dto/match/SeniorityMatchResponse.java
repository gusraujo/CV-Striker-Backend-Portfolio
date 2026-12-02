package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

public record SeniorityMatchResponse(
        int score,
        int requiredYears,
        int estimatedYears,
        String level
) {}
