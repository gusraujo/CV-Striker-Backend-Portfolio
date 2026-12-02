package com.gusgraujo.atsoptimizer.infrastructure.api.dto.job;

import java.util.List;

public record JobSearchResponseDTO(
        List<JobResultDTO> jobs,
        int totalFound,
        List<String> sourcesUsed,
        List<String> partialFailures,
        boolean cacheHit
) {}
