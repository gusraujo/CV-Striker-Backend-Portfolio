package com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record AiRankResumeRequest(
    String id,
    @JsonProperty("user_id") String userId,
    @JsonProperty("full_name") String fullName,
    @JsonProperty("professional_summary") String professionalSummary,
    @JsonProperty("work_experiences") List<AiWorkExperienceRequest> workExperiences,
    List<AiEducationRequest> education,
    List<String> skills,
    List<String> certifications,
    List<String> languages,
    @JsonProperty("raw_text") String rawText
) {}
