package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AiRankProfilesRequest(
    @JsonProperty("job_description") String jobDescription,
    @JsonProperty("cv_profiles") List<AiRankCvProfileRequest> cvProfiles
) {}
