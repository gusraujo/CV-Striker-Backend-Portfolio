package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SectionAnalysis(
        String skills,
        String experience,
        String format,
        String narrative
) {
    public SectionAnalysis {
        skills = skills == null ? "" : skills;
        experience = experience == null ? "" : experience;
        format = format == null ? "" : format;
        narrative = narrative == null ? "" : narrative;
    }
}
