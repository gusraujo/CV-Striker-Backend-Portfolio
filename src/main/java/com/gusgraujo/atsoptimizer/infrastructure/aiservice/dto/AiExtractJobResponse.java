package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gusgraujo.atsoptimizer.domain.job.Job;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiExtractJobResponse(
        @JsonProperty("request_id") String requestId,
        Job job,
        @JsonProperty("rag_used") boolean ragUsed
) {}
