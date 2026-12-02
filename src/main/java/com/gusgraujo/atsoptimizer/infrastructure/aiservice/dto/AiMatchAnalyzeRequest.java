package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiMatchAnalyzeRequest(
        @JsonProperty("request_id") String requestId,
        AiResumeRequest resume,
        @JsonProperty("job_description") AiJobDescriptionRequest jobDescription
) {}
