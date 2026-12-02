package com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume;

import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillGroupResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsResponse;

import java.time.Instant;
import java.util.List;

public record ResumeResponse(
        String id,
        String userId,
        String name,
        String templateId,
        String summary,
        SkillsResponse skills,
        List<ExperienceResponse> experiences,
        List<EducationResponse> education,
        List<String> certifications,
        List<LanguageResponse> languages,
        List<ProjectResponse> projects,
        List<SkillGroupResponse> skillGroups,
        Instant createdAt,
        Instant updatedAt,
        Instant pdfImportedAt
) {
    public ResumeResponse(
            String id,
            String userId,
            String name,
            String templateId,
            String summary,
            SkillsResponse skills,
            List<ExperienceResponse> experiences,
            List<EducationResponse> education,
            List<String> certifications,
            List<LanguageResponse> languages,
            List<ProjectResponse> projects,
            Instant createdAt,
            Instant updatedAt,
            Instant pdfImportedAt
    ) {
        this(id, userId, name, templateId, summary, skills, experiences, education,
                certifications, languages, projects, List.of(), createdAt, updatedAt, pdfImportedAt);
    }
}
