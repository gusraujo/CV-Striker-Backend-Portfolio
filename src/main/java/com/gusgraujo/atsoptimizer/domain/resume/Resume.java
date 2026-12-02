package com.gusgraujo.atsoptimizer.domain.resume;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.Project;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public record Resume(
        String id,
        String userId,
        @NotBlank
        String name,
        String templateId,
        String summary,
        Skills skills,
        List<Experience> experiences,
        List<Education> education,
        List<String> certifications,
        List<Language> languages,
        List<Project> projects,
        List<SkillGroup> skillGroups,
        Instant createdAt,
        Instant updatedAt,
        Instant pdfImportedAt
) {
    public Resume(
            String id,
            String userId,
            String name,
            String templateId,
            String summary,
            Skills skills,
            List<Experience> experiences,
            List<Education> education,
            List<String> certifications,
            List<Language> languages,
            List<Project> projects,
            Instant createdAt,
            Instant updatedAt,
            Instant pdfImportedAt
    ) {
        this(id, userId, name, templateId, summary, skills, experiences, education,
                certifications, languages, projects, List.of(), createdAt, updatedAt, pdfImportedAt);
    }
}
