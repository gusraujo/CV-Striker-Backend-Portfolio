package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SeniorityMatchScore(
        int score,
        int requiredYears,
        int estimatedYears,
        String level
) {
    public SeniorityMatchScore {
        level = level == null ? "" : level;
    }
}
