package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CandidateUpdateRequest(

        @NotNull
        @Valid
        PersonalInfoRequest personalInfo,

        @NotBlank
        @Size(max = 2000)
        String summary,

        @NotNull
        @Valid
        SkillsRequest skills,

        @NotNull
        @Size(max = 50)
        @Valid
        List<ExperienceRequest> experiences,

        @NotNull
        @Size(max = 20)
        @Valid
        List<EducationRequest> education,

        @NotNull
        List<
                @NotBlank
                @Size(max = 150)
                        String> certifications,

        @NotNull
        List<
                @NotBlank
                @Size(max = 150)
                        String> awards,

        @NotNull
        @Valid
        List<LanguageRequest> languages,

        @NotNull
        @Size(max = 20)
        @Valid
        List<ProjectRequest> projects,

        String rawCvText
) {
}
