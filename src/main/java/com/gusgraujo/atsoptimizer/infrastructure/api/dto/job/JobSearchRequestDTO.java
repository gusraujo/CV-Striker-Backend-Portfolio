package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record JobSearchRequestDTO(
        @Size(max = 120) String targetTitle,
        @Size(max = 60) String seniority,
        @Size(max = 80) List<@Size(max = 80) String> skills,
        @Size(max = 10) List<@Size(max = 120) String> preferredLocations,
        @Pattern(regexp = "^(remote|hybrid|onsite|any)$", message = "must be one of: remote, hybrid, onsite, any")
        String remotePreference,
        @Size(max = 10) List<@Size(max = 40) String> languages,
        @Min(1) @Max(50) Integer limit
) {}
