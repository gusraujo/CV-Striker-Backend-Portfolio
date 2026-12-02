package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiRankCvProfileRequest(
    @JsonProperty("cv_profile_id") String cvProfileId,
    AiRankResumeRequest resume,
    AiRankFocusRequest focus
) {}
