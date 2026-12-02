package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

public record RoleDto(
        String jobTitle,
        String department,
        String seniority,
        String yearsExperience,
        String employmentType,
        String location,
        String remotePolicy
) {}
