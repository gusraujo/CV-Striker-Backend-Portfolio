package com.gusgraujo.atsoptimizer.domain.jobsearch;

import java.util.List;

public record JobSearchProfile(
        String targetTitle,
        String seniority,
        List<String> skills,
        List<String> preferredLocations,
        String remotePreference,
        List<String> languages
) {
    public JobSearchProfile {
        targetTitle = trimToNull(targetTitle);
        seniority = trimToNull(seniority);
        remotePreference = normalizeRemotePreference(remotePreference);
        skills = normalizeList(skills);
        preferredLocations = normalizeList(preferredLocations);
        languages = normalizeList(languages);
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .map(JobSearchProfile::trimToNull)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .toList();
    }

    private static String normalizeRemotePreference(String value) {
        String normalized = trimToNull(value);
        return normalized == null ? "any" : normalized.toLowerCase();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
