package com.gusgraujo.atsoptimizer.domain.jobsearch;

public record JobSearchRequest(
        String userId,
        String profileHash,
        JobSearchProfile profile,
        int limit
) {}
