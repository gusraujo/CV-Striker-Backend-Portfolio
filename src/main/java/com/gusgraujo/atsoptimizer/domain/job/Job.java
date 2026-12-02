package com.gusgraujo.atsoptimizer.domain.job;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Job(
        Company company,
        Role role,
        Requirements requirements,
        EvaluationCriteria evaluationCriteria
) {}
