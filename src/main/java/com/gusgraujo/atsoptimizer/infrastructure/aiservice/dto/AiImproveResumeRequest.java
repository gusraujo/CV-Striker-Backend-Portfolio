package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record AiImproveResumeRequest(
        @JsonProperty("request_id") String requestId,
        @JsonProperty("user_id") String userId,
        AiResumeRequest variant,
        @JsonProperty("match_result") Map<String, Object> matchResult,
        @JsonProperty("job_title") String jobTitle,
        @JsonProperty("job_company") String jobCompany,
        @JsonProperty("required_skills") List<String> requiredSkills,
        @JsonProperty("keyword_gaps") List<String> keywordGaps
) {}
