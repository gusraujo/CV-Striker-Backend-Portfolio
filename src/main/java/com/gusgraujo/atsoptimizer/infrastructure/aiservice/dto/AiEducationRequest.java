package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiEducationRequest(
        String institution,
        String degree,
        String field,
        @JsonProperty("graduation_year") Integer graduationYear
) {}
