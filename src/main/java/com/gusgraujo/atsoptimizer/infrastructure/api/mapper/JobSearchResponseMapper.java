package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.jobsearch.JobResult;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobResultDTO;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobSearchResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class JobSearchResponseMapper {

    public JobSearchResponseDTO toResponse(JobSearchResponse response) {
        return new JobSearchResponseDTO(
                response.jobs().stream().map(this::toResponse).toList(),
                response.totalFound(),
                response.sourcesUsed(),
                response.partialFailures(),
                response.cacheHit()
        );
    }

    private JobResultDTO toResponse(JobResult job) {
        return new JobResultDTO(
                job.title(),
                job.company(),
                job.location(),
                job.url(),
                job.source(),
                job.postedAt(),
                job.descriptionSnippet(),
                job.employmentType(),
                job.seniority(),
                job.isRemote(),
                job.matchScore(),
                job.matchReasons(),
                job.matchGaps(),
                job.scoringMode()
        );
    }
}
