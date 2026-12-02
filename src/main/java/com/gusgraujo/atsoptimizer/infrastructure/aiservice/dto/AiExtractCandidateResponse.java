package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiExtractCandidateResponse(
        @JsonProperty("request_id") String requestId,
        Candidate candidate,
        @JsonProperty("rag_used") boolean ragUsed
) {}
