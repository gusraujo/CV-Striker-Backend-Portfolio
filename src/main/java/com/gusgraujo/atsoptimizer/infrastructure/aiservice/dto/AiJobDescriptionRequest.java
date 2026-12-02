package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AiJobDescriptionRequest(
        String title,
        String company,
        String description,
        @JsonProperty("required_skills") List<String> requiredSkills,
        @JsonProperty("preferred_skills") List<String> preferredSkills
) {}
