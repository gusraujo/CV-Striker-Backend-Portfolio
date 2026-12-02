package com.gusgraujo.atsoptimizer.infrastructure.jobhunter;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gusgraujo.atsoptimizer.application.port.JobHunterSearchPort;
import com.gusgraujo.atsoptimizer.domain.exception.JobHunterUnavailableException;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobResult;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchProfile;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchRequest;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JobHunterClient implements JobHunterSearchPort {

    private static final Logger log = LoggerFactory.getLogger(JobHunterClient.class);
    private static final String SERVICE_KEY_HEADER = "X-Service-Key";

    private final WebClient.Builder webClientBuilder;
    private final JobHunterProperties properties;

    @Override
    public JobSearchResponse search(JobSearchRequest request) {
        try {
            ExternalSearchResponse response = webClientBuilder
                    .baseUrl(properties.url())
                    .defaultHeader(SERVICE_KEY_HEADER, properties.serviceKey())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build()
                    .post()
                    .uri("/jobs/search")
                    .bodyValue(ExternalSearchRequest.from(request))
                    .retrieve()
                    .bodyToMono(ExternalSearchResponse.class)
                    .timeout(properties.timeout())
                    .block();

            if (response == null) {
                throw new JobHunterUnavailableException("Busca de vagas indisponivel no momento.");
            }
            return response.toDomain();
        } catch (WebClientResponseException e) {
            log.warn("Job Hunter returned status={} body={}", e.getStatusCode().value(), e.getResponseBodyAsString());
            throw new JobHunterUnavailableException("Busca de vagas indisponivel no momento.", e);
        } catch (JobHunterUnavailableException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Job Hunter request failed: {}", e.getMessage());
            throw new JobHunterUnavailableException("Busca de vagas indisponivel no momento.", e);
        }
    }

    private record ExternalSearchRequest(
            @JsonProperty("user_id") String userId,
            @JsonProperty("profile_hash") String profileHash,
            ExternalProfile profile,
            int limit
    ) {
        static ExternalSearchRequest from(JobSearchRequest request) {
            return new ExternalSearchRequest(
                    request.userId(),
                    request.profileHash(),
                    ExternalProfile.from(request.profile()),
                    request.limit()
            );
        }
    }

    private record ExternalProfile(
            @JsonProperty("target_title") String targetTitle,
            String seniority,
            List<String> skills,
            @JsonProperty("preferred_locations") List<String> preferredLocations,
            @JsonProperty("remote_preference") String remotePreference,
            List<String> languages
    ) {
        static ExternalProfile from(JobSearchProfile profile) {
            return new ExternalProfile(
                    profile.targetTitle(),
                    profile.seniority(),
                    profile.skills(),
                    profile.preferredLocations(),
                    profile.remotePreference(),
                    profile.languages()
            );
        }
    }

    private record ExternalSearchResponse(
            List<ExternalJobResult> jobs,
            @JsonAlias({"total_found", "totalFound"}) int totalFound,
            @JsonAlias({"sources_used", "sourcesUsed"}) List<String> sourcesUsed,
            @JsonAlias({"partial_failures", "partialFailures"}) List<String> partialFailures,
            @JsonAlias({"cache_hit", "cacheHit"}) boolean cacheHit
    ) {
        JobSearchResponse toDomain() {
            return new JobSearchResponse(
                    jobs == null ? List.of() : jobs.stream().map(ExternalJobResult::toDomain).toList(),
                    totalFound,
                    sourcesUsed,
                    partialFailures,
                    cacheHit
            );
        }
    }

    private record ExternalJobResult(
            String title,
            String company,
            String location,
            String url,
            String source,
            @JsonAlias({"posted_at", "postedAt"}) LocalDate postedAt,
            @JsonAlias({"description_snippet", "descriptionSnippet"}) String descriptionSnippet,
            @JsonAlias({"employment_type", "employmentType"}) String employmentType,
            String seniority,
            @JsonAlias({"is_remote", "isRemote"}) Boolean isRemote,
            @JsonAlias({"match_score", "matchScore"}) int matchScore,
            @JsonAlias({"match_reasons", "matchReasons"}) List<String> matchReasons,
            @JsonAlias({"match_gaps", "matchGaps"}) List<String> matchGaps,
            @JsonAlias({"scoring_mode", "scoringMode"}) String scoringMode
    ) {
        JobResult toDomain() {
            return new JobResult(
                    title,
                    company,
                    location,
                    url,
                    source,
                    postedAt,
                    descriptionSnippet,
                    employmentType,
                    seniority,
                    isRemote,
                    matchScore,
                    matchReasons,
                    matchGaps,
                    scoringMode
            );
        }
    }
}
