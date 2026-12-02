package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CandidateCreateRequest(

        @NotNull
        @Valid
        PersonalInfoCreateRequest personalInfo,

        @Size(max = 2000)
        String summary,

        @Valid
        SkillsRequest skills,

        @Size(max = 50)
        @Valid
        List<ExperienceCreateRequest> experiences,

        @Size(max = 20)
        @Valid
        List<EducationCreateRequest> education,

        List<@Size(max = 150) String> certifications,

        List<@Size(max = 150) String> awards,

        @Valid List<LanguageRequest> languages,

        @Size(max = 20)
        @Valid
        List<ProjectRequest> projects
) {
    public CandidateCreateRequest {
        skills = skills != null ? skills : new SkillsRequest(List.of(), List.of());
        experiences = experiences != null ? experiences : List.of();
        education = education != null ? education : List.of();
        certifications = certifications != null ? certifications : List.of();
        awards = awards != null ? awards : List.of();
        languages = languages != null ? languages : List.of();
        projects = projects != null ? projects : List.of();
    }
}
