package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AiOrganizeSkillsRequest(
        @JsonProperty("request_id") String requestId,
        @JsonProperty("user_id") String userId,
        List<String> skills,
        String context
) {}
