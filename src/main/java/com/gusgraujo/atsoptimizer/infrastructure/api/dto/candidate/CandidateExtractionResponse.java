package com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate;

import com.gusgraujo.atsoptimizer.domain.candidate.CvParseabilityHints;

import java.time.Instant;
import java.util.List;

public record CandidateExtractionResponse(
        String id,
        PersonalInfoResponse personalInfo,
        String summary,
        SkillsResponse skills,
        List<ExperienceResponse> experiences,
        List<EducationResponse> education,
        List<String> certifications,
        List<String> awards,
        List<LanguageResponse> languages,
        List<ProjectResponse> projects,
        String userId,
        Instant createdAt,
        Instant updatedAt,
        String rawCvText,
        CvParseabilityHints cvParseabilityHints,
        String label
) {
}
