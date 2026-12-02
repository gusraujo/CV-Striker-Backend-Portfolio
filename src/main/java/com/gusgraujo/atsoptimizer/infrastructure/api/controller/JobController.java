package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.usecase.job.ExtractJobUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.job.SearchJobsUseCase;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobResult;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchProfile;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.ExtractedJobDataResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobSearchRequestDTO;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobSearchResponseDTO;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.JobSearchResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.JobResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.DoubleSummaryStatistics;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final ExtractJobUseCase extractJob;
    private final SearchJobsUseCase searchJobs;
    private final JobResponseMapper mapper;
    private final JobSearchResponseMapper jobSearchResponseMapper;
    private final ActivityTrackingService activityTrackingService;

    @PostMapping("/extract")
    public ResponseEntity<ExtractedJobDataResponse> analyze(@RequestBody String jobDescription) {
        Job job = extractJob.execute(jobDescription);
        ExtractedJobDataResponse response = mapper.toResponse(job);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/search")
    public ResponseEntity<JobSearchResponseDTO> search(
            @RequestBody @Valid JobSearchRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        long startedAt = System.currentTimeMillis();
        String userId = auth.externalId();
        activityTrackingService.track(
                userId,
                ActivityEventNames.JOB_SEARCH_REQUESTED,
                ActivityCategories.JOB_SEARCH,
                ActivityOutcomes.SUCCESS,
                "job_search",
                null,
                "private",
                null,
                requestMetadata(request)
        );

        JobSearchProfile profile = new JobSearchProfile(
                request.targetTitle(),
                request.seniority(),
                request.skills(),
                request.preferredLocations(),
                request.remotePreference(),
                request.languages()
        );
        try {
            JobSearchResponse response = searchJobs.execute(userId, profile, request.limit());
            long durationMs = System.currentTimeMillis() - startedAt;
            activityTrackingService.track(
                    userId,
                    ActivityEventNames.JOB_SEARCH_COMPLETED,
                    ActivityCategories.JOB_SEARCH,
                    response.cacheHit() ? ActivityOutcomes.CACHED : ActivityOutcomes.SUCCESS,
                    "job_search",
                    null,
                    "private",
                    durationMs,
                    completedMetadata(request, response)
            );
            return ResponseEntity.ok(jobSearchResponseMapper.toResponse(response));
        } catch (RuntimeException e) {
            long durationMs = System.currentTimeMillis() - startedAt;
            activityTrackingService.track(
                    userId,
                    ActivityEventNames.JOB_SEARCH_FAILED,
                    ActivityCategories.JOB_SEARCH,
                    ActivityOutcomes.FAILURE,
                    "job_search",
                    null,
                    "private",
                    durationMs,
                    failedMetadata(request, e)
            );
            throw e;
        }
    }

    private Map<String, Object> requestMetadata(JobSearchRequestDTO request) {
        return Map.of(
                "visibility", "private",
                "targetTitle", safe(request.targetTitle()),
                "seniority", safe(request.seniority()),
                "remotePreference", safe(request.remotePreference()),
                "preferredLocationsCount", size(request.preferredLocations()),
                "skillsCount", size(request.skills()),
                "languagesCount", size(request.languages()),
                "limit", request.limit() == null ? 10 : request.limit()
        );
    }

    private Map<String, Object> completedMetadata(JobSearchRequestDTO request, JobSearchResponse response) {
        DoubleSummaryStatistics scoreStats = response.jobs().stream()
                .mapToDouble(JobResult::matchScore)
                .summaryStatistics();
        return Map.ofEntries(
                Map.entry("visibility", "private"),
                Map.entry("targetTitle", safe(request.targetTitle())),
                Map.entry("seniority", safe(request.seniority())),
                Map.entry("remotePreference", safe(request.remotePreference())),
                Map.entry("preferredLocationsCount", size(request.preferredLocations())),
                Map.entry("skillsCount", size(request.skills())),
                Map.entry("languagesCount", size(request.languages())),
                Map.entry("limit", request.limit() == null ? 10 : request.limit()),
                Map.entry("jobsReturned", response.jobs().size()),
                Map.entry("totalFound", response.totalFound()),
                Map.entry("sourcesUsed", response.sourcesUsed()),
                Map.entry("partialFailures", response.partialFailures()),
                Map.entry("partialFailuresCount", response.partialFailures().size()),
                Map.entry("cacheHit", response.cacheHit()),
                Map.entry("avgMatchScore", scoreStats.getCount() == 0 ? 0 : Math.round(scoreStats.getAverage())),
                Map.entry("topMatchScore", scoreStats.getCount() == 0 ? 0 : Math.round(scoreStats.getMax()))
        );
    }

    private Map<String, Object> failedMetadata(JobSearchRequestDTO request, RuntimeException e) {
        return Map.of(
                "visibility", "private",
                "targetTitle", safe(request.targetTitle()),
                "seniority", safe(request.seniority()),
                "remotePreference", safe(request.remotePreference()),
                "skillsCount", size(request.skills()),
                "limit", request.limit() == null ? 10 : request.limit(),
                "errorType", e.getClass().getSimpleName()
        );
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private int size(java.util.List<?> values) {
        return values == null ? 0 : values.size();
    }
}
