package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.PersonalInfoResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsResponse;

import java.time.Instant;
import java.util.List;

public record ResumeVariantResponse(
        String id,
        String matchId,
        PersonalInfoResponse personalInfo,
        String summary,
        SkillsResponse skills,
        List<ExperienceResponse> experiences,
        List<EducationResponse> education,
        List<String> certifications,
        List<String> awards,
        List<LanguageResponse> languages,
        List<ProjectResponse> projects,
        ResumeVariantDataResponse improvedData,
        Instant improvedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public record ResumeVariantDataResponse(
            String summary,
            SkillsResponse skills,
            List<ExperienceResponse> experiences,
            List<EducationResponse> education,
            List<String> certifications,
            List<String> awards,
            List<LanguageResponse> languages,
            List<ProjectResponse> projects
    ) {}
}
