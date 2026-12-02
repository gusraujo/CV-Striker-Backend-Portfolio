package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.AtsMatchPort;
import com.gusgraujo.atsoptimizer.application.port.JobExtractionPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.ScoreBreakdown;
import com.gusgraujo.atsoptimizer.domain.match.SemanticMatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserNamePolicy;
import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.CompositeScoreEngine;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.PipelineVersionService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.SemanticMatchService;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class MatchCandidateJobUseCase {

    private static final int CACHE_WINDOW_DAYS = 30;

    /** In-flight lock by "resumeId:jobHash". Instance-local; prevents double-processing within the same pod. */
    private static final ConcurrentHashMap<String, Boolean> IN_FLIGHT = new ConcurrentHashMap<>();

    /** Virtual-thread executor for parallel IO phases (Java 21+). Cheap to create per-task; no pool saturation. */
    private static final Executor VIRTUAL = Executors.newVirtualThreadPerTaskExecutor();

    private final ResumeRepositoryPort resumeRepository;
    private final UserProfileRepositoryPort userProfileRepository;
    private final JobExtractionPort jobExtractionPort;
    private final AtsMatchPort atsMatchPort;
    private final MatchRecordRepositoryPort matchRecordRepository;
    private final UserRepositoryPort userRepository;
    private final MetricsService metricsService;
    private final NlpEnrichmentService nlpEnrichmentService;
    private final CompositeScoreEngine compositeScoreEngine;
    private final SemanticMatchService semanticMatchService;
    private final MatchPersistenceService matchPersistenceService;
    private final PipelineVersionService pipelineVersionService;
    private final CvProfileOwnershipService cvProfileOwnershipService;

    public MatchRecord execute(String userId, String resumeId, String jobDescription) {
        return execute(userId, resumeId, jobDescription, null);
    }

    public MatchRecord execute(String userId, String resumeId, String jobDescription, String cvProfileId) {
        long startTime = System.currentTimeMillis();
        String hash = hashJobDescription(jobDescription);
        String pipelineVersion = pipelineVersionService.getCurrentVersion();
        String normalizedCvProfileId = normalizeCvProfileId(cvProfileId);

        AnalysisSource analysisSource = resolveAnalysisSource(userId, resumeId, normalizedCvProfileId);
        Resume resume = analysisSource.resume();
        String recordResumeId = analysisSource.recordResumeId();

        // Cache check — only CURRENT records with matching pipelineVersion
        Instant since = Instant.now().minus(CACHE_WINDOW_DAYS, ChronoUnit.DAYS);
        Optional<MatchRecord> cached = normalizedCvProfileId == null
                ? matchRecordRepository.findCachedMatchByResumeId(recordResumeId, hash, since, pipelineVersion)
                : matchRecordRepository.findCachedMatchByCvProfileId(normalizedCvProfileId, hash, since, pipelineVersion);
        if (cached.isPresent()) {
            if (normalizedCvProfileId != null) {
                cvProfileOwnershipService.markUsed(normalizedCvProfileId);
            }
            return cached.get();
        }

        // Análises não têm limite por plano (decisão 2026-06-10) — o recurso medido é melhoria IA
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        // In-flight dedupe (instance-local)
        String dedupeKey = (normalizedCvProfileId == null ? "resume:" + recordResumeId : "cvprofile:" + normalizedCvProfileId) + ":" + hash;
        if (IN_FLIGHT.putIfAbsent(dedupeKey, Boolean.TRUE) != null) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Analysis already in progress for this CV and job");
        }

        // Enrich MDC for LLM usage tracking
        MDC.put("userId", userId);
        MDC.put("llmEntityType", "match");

        try {
            UserProfile profile = userProfileRepository.findByUserId(userId).orElse(null);
            PersonalInfo personalInfo = buildPersonalInfo(user, profile);

            // Phase 1 (parallel): LLM job extraction + local NLP enrichment — independent of each other
            CompletableFuture<Job>          jobFuture        = asyncMdc(() -> jobExtractionPort.extract(jobDescription));
            CompletableFuture<NlpEnrichment> enrichmentFuture = asyncMdc(() -> nlpEnrichmentService.enrich(resume));
            CompletableFuture.allOf(jobFuture, enrichmentFuture).join();
            Job          job        = getOrThrow(jobFuture);
            NlpEnrichment enrichment = getOrThrow(enrichmentFuture);

            // Phase 2 (parallel): LLM match + composite compute + semantic match — all depend on phase 1, independent of each other
            CompletableFuture<MatchResult>       llmFuture      = asyncMdc(() -> atsMatchPort.matchResume(resume, personalInfo, job, enrichment));
            CompletableFuture<ScoreBreakdown>    breakdownFuture = asyncMdc(() -> compositeScoreEngine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment)));
            CompletableFuture<SemanticMatchResult> semanticFuture = asyncMdc(() -> semanticMatchService.match(resume, job));
            CompletableFuture.allOf(llmFuture, breakdownFuture, semanticFuture).join();
            MatchResult         llmResult    = getOrThrow(llmFuture);
            ScoreBreakdown      breakdown    = getOrThrow(breakdownFuture);
            SemanticMatchResult semanticMatch = getOrThrow(semanticFuture);

            MatchResult result = compositeScoreEngine.applyTo(llmResult, breakdown, semanticMatch);

            ResumeVariantData variantData = new ResumeVariantData(
                    resume.summary(), resume.skills(), resume.experiences(),
                    resume.education(), resume.certifications(), null,
                    resume.languages(), resume.projects());

            // Atomic: debit credit + save match + save variant in one transaction
            MatchRecord saved = normalizedCvProfileId == null
                    ? matchPersistenceService.persist(
                            userId, recordResumeId, jobDescription, hash,
                            job.role() != null ? job.role().jobTitle() : null,
                            job.company() != null ? job.company().name() : null,
                            result, variantData, pipelineVersion)
                    : matchPersistenceService.persist(
                            userId, recordResumeId, jobDescription, hash,
                            job.role() != null ? job.role().jobTitle() : null,
                            job.company() != null ? job.company().name() : null,
                            result, variantData, pipelineVersion, normalizedCvProfileId);

            long duration = System.currentTimeMillis() - startTime;
            metricsService.recordAnalysis(true);
            metricsService.recordAnalysisDuration(duration);

            return saved;

        } catch (RuntimeException ex) {
            metricsService.recordAnalysis(false);
            throw ex;
        } finally {
            IN_FLIGHT.remove(dedupeKey);
            MDC.remove("userId");
            MDC.remove("llmEntityType");
        }
    }

    /** Runs supplier on a virtual thread, propagating the current MDC context. */
    private <T> CompletableFuture<T> asyncMdc(Supplier<T> supplier) {
        Map<String, String> mdc = MDC.getCopyOfContextMap();
        return CompletableFuture.supplyAsync(() -> {
            if (mdc != null) MDC.setContextMap(mdc);
            try {
                return supplier.get();
            } finally {
                MDC.clear();
            }
        }, VIRTUAL);
    }

    /** Unwraps CompletableFuture, rethrowing RuntimeException cleanly. */
    private static <T> T getOrThrow(CompletableFuture<T> future) {
        try {
            return future.get();
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            throw (cause instanceof RuntimeException re) ? re : new RuntimeException(cause);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Analysis interrupted", e);
        }
    }

    private String hashJobDescription(String jobDescription) {
        String normalized = jobDescription.trim().toLowerCase();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(normalized.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    private String normalizeCvProfileId(String cvProfileId) {
        if (cvProfileId == null || cvProfileId.isBlank()) {
            return null;
        }
        return cvProfileId.trim();
    }

    private AnalysisSource resolveAnalysisSource(String userId, String resumeId, String cvProfileId) {
        if (cvProfileId != null) {
            CvProfile cvProfile = cvProfileOwnershipService.requireOwnedActive(cvProfileId, userId);
            ResumeVariantData data = cvProfile.resumeData();
            if (data == null) {
                throw new CvProfileBusinessException(
                        "cv_profile_resume_data_missing",
                        "Este curriculo ainda nao possui dados suficientes para analise."
                );
            }
            String recordResumeId = cvProfile.sourceResumeId() != null && !cvProfile.sourceResumeId().isBlank()
                    ? cvProfile.sourceResumeId()
                    : null;
            return new AnalysisSource(toResume(cvProfile, data, userId, recordResumeId), recordResumeId);
        }

        if (resumeId == null || resumeId.isBlank()) {
            throw new ResumeNotFoundException("missing");
        }
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResumeNotFoundException(resumeId));
        if (!resume.userId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Resume does not belong to this user");
        }
        return new AnalysisSource(resume, resumeId);
    }

    private Resume toResume(CvProfile profile, ResumeVariantData data, String userId, String recordResumeId) {
        return new Resume(
                recordResumeId != null ? recordResumeId : profile.id(),
                userId,
                profile.name(),
                profile.templateId(),
                data.summary(),
                data.skills(),
                data.experiences(),
                data.education(),
                data.certifications(),
                data.languages(),
                data.projects(),
                null,
                profile.createdAt(),
                profile.updatedAt(),
                null
        );
    }

    private record AnalysisSource(Resume resume, String recordResumeId) {}

    private PersonalInfo buildPersonalInfo(User user, UserProfile profile) {
        String location = null;
        String phone = null;
        String linkedin = null;
        String github = null;
        String displayName = UserNamePolicy.normalizePersistedName(user.name(), user.email());
        String displayEmail = user.email();

        if (profile != null) {
            if (profile.name() != null && !profile.name().isBlank()) displayName = profile.name();
            if (profile.email() != null && !profile.email().isBlank()) displayEmail = profile.email();
            phone = profile.phone();
            linkedin = profile.linkedin();
            github = profile.github();
            if (profile.city() != null || profile.state() != null) {
                location = profile.city() != null && profile.state() != null
                        ? profile.city() + ", " + profile.state()
                        : profile.city() != null ? profile.city() : profile.state();
            }
        }

        return new PersonalInfo(displayName, displayEmail, phone, location, linkedin, github);
    }
}
