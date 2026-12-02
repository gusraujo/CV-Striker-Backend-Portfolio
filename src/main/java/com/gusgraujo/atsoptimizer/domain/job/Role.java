package com.gusgraujo.atsoptimizer.domain.job;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Role(
        String jobTitle,
        String department,
        String seniority,
        String yearsExperience,
        String employmentType,
        String location,
        String remotePolicy
) {}
