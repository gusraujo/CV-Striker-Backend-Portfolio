package com.gusgraujo.atsoptimizer.domain.candidate;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gusgraujo.atsoptimizer.infrastructure.ai.jackson.FlexibleStringListDeserializer;

import java.util.List;

public record ResumeVariantData(
        String summary,
        Skills skills,
        List<Experience> experiences,
        List<Education> education,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> certifications,
        @JsonDeserialize(using = FlexibleStringListDeserializer.class) List<String> awards,
        List<Language> languages,
        List<Project> projects
) {}
