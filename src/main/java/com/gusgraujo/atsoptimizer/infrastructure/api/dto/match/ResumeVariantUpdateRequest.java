package com.gusgraujo.atsoptimizer.infrastructure.api.dto.match;

import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ResumeVariantUpdateRequest(
        @Size(max = 2000) String summary,
        @NotNull @Valid SkillsRequest skills,
        @NotNull @Size(max = 50) @Valid List<ExperienceRequest> experiences,
        @NotNull @Size(max = 20) @Valid List<EducationRequest> education,
        @NotNull List<@Size(max = 150) String> certifications,
        @NotNull List<@Size(max = 150) String> awards,
        @NotNull @Valid List<LanguageRequest> languages,
        @NotNull @Size(max = 20) @Valid List<ProjectRequest> projects
) {
    public ResumeVariantUpdateRequest {
        summary = summary != null ? summary : "";
        certifications = certifications != null ? certifications : List.of();
        awards = awards != null ? awards : List.of();
        languages = languages != null ? languages : List.of();
    }
}
