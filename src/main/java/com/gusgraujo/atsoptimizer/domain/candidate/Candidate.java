package com.gusgraujo.atsoptimizer.domain.candidate;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public record Candidate(
        String id,
        @NotNull
        PersonalInfo personalInfo,

        String summary,

        @NotNull
        Skills skills,

        List<Experience> experiences,
        List<Education> education,
        List<String> certifications,
        List<String> awards,
        List<Language> languages,
        List<Project> projects,
        String userId,
        Instant createdAt,
        Instant updatedAt,
        String rawCvText,
        String label

) {
    public Candidate withRawCvText(String rawCvText) {
        return new Candidate(id, personalInfo, summary, skills, experiences, education,
                certifications, awards, languages, projects, userId, createdAt, updatedAt, rawCvText, label);
    }

    public Candidate withLabel(String label) {
        return new Candidate(id, personalInfo, summary, skills, experiences, education,
                certifications, awards, languages, projects, userId, createdAt, updatedAt, rawCvText, label);
    }
}
