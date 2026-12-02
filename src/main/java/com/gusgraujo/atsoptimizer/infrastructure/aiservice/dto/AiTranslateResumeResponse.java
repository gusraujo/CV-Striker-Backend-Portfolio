package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiTranslateResumeResponse(
        @JsonProperty("request_id") String requestId,
        AiResumeRequest translated
) {}
