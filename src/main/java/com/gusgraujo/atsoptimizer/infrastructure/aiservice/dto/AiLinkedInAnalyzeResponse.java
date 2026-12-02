package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiLinkedInAnalyzeResponse(
        @JsonProperty("request_id") String requestId,
        LinkedInAnalysisResult analysis,
        @JsonProperty("rag_used") boolean ragUsed
) {}
