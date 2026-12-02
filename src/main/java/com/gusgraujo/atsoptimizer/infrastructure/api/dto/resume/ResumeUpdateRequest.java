package com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume;

import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillGroupRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ResumeUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        @Size(max = 50)
        String templateId,

        @Size(max = 3000)
        String summary,

        @Valid
        SkillsRequest skills,

        @Size(max = 50)
        @Valid
        List<ExperienceRequest> experiences,

        @Size(max = 20)
        @Valid
        List<EducationRequest> education,

        List<@Size(max = 150) String> certifications,

        @Valid List<LanguageRequest> languages,

        @Size(max = 20)
        @Valid
        List<ProjectRequest> projects,

        @Size(max = 20)
        @Valid
        List<SkillGroupRequest> skillGroups
) {
    public ResumeUpdateRequest {
        skills = skills != null ? skills : new SkillsRequest(List.of(), List.of());
        experiences = experiences != null ? experiences : List.of();
        education = education != null ? education : List.of();
        certifications = certifications != null ? certifications : List.of();
        languages = languages != null ? languages : List.of();
        projects = projects != null ? projects : List.of();
        skillGroups = skillGroups != null ? skillGroups : List.of();
    }
}
