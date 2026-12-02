package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AiWorkExperienceRequest(
        String company,
        String title,
        @JsonProperty("start_date") String startDate,
        @JsonProperty("end_date") String endDate,
        List<String> description,
        List<String> technologies
) {}
