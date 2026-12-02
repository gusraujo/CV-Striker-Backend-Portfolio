package com.gusgraujo.atsoptimizer.domain.job;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExperienceRequirement(
        String role,
        int requiredYears
) {}