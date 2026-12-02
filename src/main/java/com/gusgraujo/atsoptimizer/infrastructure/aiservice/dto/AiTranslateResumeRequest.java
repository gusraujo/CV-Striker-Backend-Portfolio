package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiTranslateResumeRequest(
        @JsonProperty("request_id") String requestId,
        @JsonProperty("user_id") String userId,
        AiResumeRequest variant,
        @JsonProperty("target_language") String targetLanguage,
        @JsonProperty("job_context") String jobContext
) {}
