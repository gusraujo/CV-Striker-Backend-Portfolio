package com.gusgraujo.atsoptimizer.domain.jobsearch;

import java.util.List;

public record JobSearchResponse(
        List<JobResult> jobs,
        int totalFound,
        List<String> sourcesUsed,
        List<String> partialFailures,
        boolean cacheHit
) {
    public JobSearchResponse {
        jobs = jobs == null ? List.of() : List.copyOf(jobs);
        sourcesUsed = sourcesUsed == null ? List.of() : List.copyOf(sourcesUsed);
        partialFailures = partialFailures == null ? List.of() : List.copyOf(partialFailures);
    }
}
