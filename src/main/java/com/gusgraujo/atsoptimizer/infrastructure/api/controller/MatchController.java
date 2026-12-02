package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.match.AddKeywordsToMatchUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.GetMatchRecordUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.GetResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.ImproveResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.MatchCandidateJobUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.RewriteResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.TranslateResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.UpdateImprovedResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.UpdateResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.AtsPreAnalyzer;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.ResumeTextAssembler;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.AddKeywordsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchHistorySummaryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchPreviewRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchPreviewResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchRecordResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeImproveRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeTranslationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantUpdateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.MatchRecordResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.ResumeVariantMapper;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import com.gusgraujo.atsoptimizer.infrastructure.security.MatchAuthorizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeRepositoryPort resumeRepository;
    private final MatchCandidateJobUseCase matchUseCase;
    private final GetMatchRecordUseCase getMatchRecordUseCase;
    private final MatchRecordResponseMapper mapper;
    private final UserService userService;
    private final GetResumeVariantUseCase getResumeVariantUseCase;
    private final UpdateResumeVariantUseCase updateResumeVariantUseCase;
    private final UpdateImprovedResumeVariantUseCase updateImprovedResumeVariantUseCase;
    private final ImproveResumeVariantUseCase improveResumeVariantUseCase;
    private final RewriteResumeVariantUseCase rewriteResumeVariantUseCase;
    private final TranslateResumeVariantUseCase translateResumeVariantUseCase;
    private final AddKeywordsToMatchUseCase addKeywordsToMatchUseCase;
    private final ResumeVariantMapper resumeVariantMapper;
    private final MatchAuthorizationService matchAuthz;
    private final AtsPreAnalyzer atsPreAnalyzer;
    private final ResumeTextAssembler resumeTextAssembler;
    private final ActivityTrackingService activityTrackingService;
    private final MetricsService metricsService;

    @PostMapping("/preview")
    public ResponseEntity<MatchPreviewResponse> preview(
            @RequestBody @Valid MatchPreviewRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String userId = user.id();
        String rawCvText = null;

        Resume resume = resumeRepository.findById(request.resumeId()).orElse(null);
        if (resume != null && !resume.userId().equals(user.id())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (resume != null) {
            rawCvText = resumeTextAssembler.toSearchableText(resume);
        }

        try {
            AtsPreAnalyzer.AtsPreviewResult result = atsPreAnalyzer.analyze(rawCvText, request.jobDescription());
            recordActivity(
                    userId,
                    ActivityEventNames.JOB_PREVIEW_REQUESTED,
                    ActivityOutcomes.SUCCESS,
                    "resume",
                    request.resumeId(),
                    "preview",
                    null,
                    Map.of("keywordsMissing", result.keywordsMissing().size())
            );
            return ResponseEntity.ok(new MatchPreviewResponse(
                    result.estimatedScore(),
                    result.keywordsFound(),
                    result.keywordsMissing(),
                    result.matchPercentage(),
                    result.tokenCount(),
                    result.recommendation()
            ));
        } catch (RuntimeException ex) {
            recordActivity(
                    userId,
                    ActivityEventNames.JOB_PREVIEW_REQUESTED,
                    ActivityOutcomes.FAILURE,
                    "resume",
                    request.resumeId(),
                    "preview",
                    null,
                    Map.of("reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PostMapping
    public ResponseEntity<MatchRecordResponse> match(
            @RequestBody @Valid MatchRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        boolean usingCvProfile = request.cvProfileId() != null && !request.cvProfileId().isBlank();
        String activityEntityType = usingCvProfile ? "cv_profile" : "resume";
        String activityEntityId = usingCvProfile ? request.cvProfileId() : request.resumeId();

        recordActivity(
                user.id(),
                ActivityEventNames.MATCH_REQUESTED,
                ActivityOutcomes.STARTED,
                activityEntityType,
                activityEntityId,
                "match",
                null,
                Map.of(
                        "jobDescriptionLength", request.jobDescription().length(),
                        "cvProfileId", request.cvProfileId() != null ? request.cvProfileId() : ""
                )
        );

        try {
            MatchRecord record = !usingCvProfile
                    ? matchUseCase.execute(user.id(), request.resumeId(), request.jobDescription())
                    : matchUseCase.execute(user.id(), request.resumeId(), request.jobDescription(), request.cvProfileId());
            recordActivity(
                    user.id(),
                    ActivityEventNames.MATCH_COMPLETED,
                    ActivityOutcomes.SUCCESS,
                    "match",
                    record.id(),
                    "match",
                    System.currentTimeMillis() - startTime,
                    Map.of(
                            "resumeId", request.resumeId() != null ? request.resumeId() : "",
                            "cvProfileId", request.cvProfileId() != null ? request.cvProfileId() : "",
                            "overallScore", record.result().overallScore()
                    )
            );
            return ResponseEntity.ok(mapper.toResponse(record));
        } catch (RuntimeException ex) {
            recordActivity(
                    user.id(),
                    ActivityEventNames.MATCH_FAILED,
                    ActivityOutcomes.FAILURE,
                    activityEntityType,
                    activityEntityId,
                    "match",
                    System.currentTimeMillis() - startTime,
                    Map.of("reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<MatchHistorySummaryResponse>> history(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        List<MatchRecord> allRecords = matchRecordRepository.findAllByUserId(user.id());
        return ResponseEntity.ok(mapper.toSummaryList(allRecords));
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchRecordResponse> get(
            @PathVariable String matchId,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        MatchRecord record = getMatchRecordUseCase.execute(matchId);
        return ResponseEntity.ok(mapper.toResponse(record));
    }

    @GetMapping("/{matchId}/resume")
    public ResponseEntity<ResumeVariantResponse> getResume(
            @PathVariable String matchId,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        GetResumeVariantUseCase.Result result = getResumeVariantUseCase.execute(matchId);
        return ResponseEntity.ok(resumeVariantMapper.toResponse(result.variant(), result.personalInfo()));
    }

    @PostMapping("/{matchId}/resume/improve")
    public ResponseEntity<ResumeVariantResponse> improve(
            @PathVariable String matchId,
            @RequestBody(required = false) ResumeImproveRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        boolean regenerate = request != null && request.regenerate();
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        recordActivity(
                user.id(),
                ActivityEventNames.RESUME_IMPROVE_REQUESTED,
                ActivityOutcomes.STARTED,
                "match",
                matchId,
                "resume-improve",
                null,
                Map.of("regenerate", regenerate)
        );

        try {
            ResumeVariant variant = improveResumeVariantUseCase.execute(matchId, user.id(), regenerate);
            GetResumeVariantUseCase.Result withPersonalInfo = getResumeVariantUseCase.execute(matchId);
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_IMPROVE_COMPLETED,
                    ActivityOutcomes.SUCCESS,
                    "match",
                    matchId,
                    "resume-improve",
                    System.currentTimeMillis() - startTime,
                    Map.of("variantId", variant.id())
            );
            return ResponseEntity.ok(resumeVariantMapper.toResponse(variant, withPersonalInfo.personalInfo()));
        } catch (RuntimeException ex) {
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_IMPROVE_FAILED,
                    ActivityOutcomes.FAILURE,
                    "match",
                    matchId,
                    "resume-improve",
                    System.currentTimeMillis() - startTime,
                    Map.of("reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PutMapping("/{matchId}/resume")
    public ResponseEntity<ResumeVariantResponse> updateResume(
            @PathVariable String matchId,
            @RequestBody @Valid ResumeVariantUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        GetResumeVariantUseCase.Result existing = getResumeVariantUseCase.execute(matchId);
        ResumeVariantData newData = resumeVariantMapper.toData(request);
        ResumeVariant updated = updateResumeVariantUseCase.execute(matchId, newData);
        return ResponseEntity.ok(resumeVariantMapper.toResponse(updated, existing.personalInfo()));
    }

    @PutMapping("/{matchId}/resume/improved")
    public ResponseEntity<ResumeVariantResponse> updateImprovedResume(
            @PathVariable String matchId,
            @RequestBody @Valid ResumeVariantUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        GetResumeVariantUseCase.Result existing = getResumeVariantUseCase.execute(matchId);
        ResumeVariantData newData = resumeVariantMapper.toData(request);
        ResumeVariant updated = updateImprovedResumeVariantUseCase.execute(matchId, newData);
        return ResponseEntity.ok(resumeVariantMapper.toResponse(updated, existing.personalInfo()));
    }

    @PostMapping("/{matchId}/resume/rewrite")
    public ResponseEntity<ResumeVariantResponse> rewrite(
            @PathVariable String matchId,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        recordActivity(
                user.id(),
                ActivityEventNames.RESUME_REWRITE_REQUESTED,
                ActivityOutcomes.STARTED,
                "match",
                matchId,
                "resume-rewrite",
                null,
                Map.of()
        );

        try {
            ResumeVariant variant = rewriteResumeVariantUseCase.execute(matchId, user);
            GetResumeVariantUseCase.Result withPersonalInfo = getResumeVariantUseCase.execute(matchId);
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_REWRITE_COMPLETED,
                    ActivityOutcomes.SUCCESS,
                    "match",
                    matchId,
                    "resume-rewrite",
                    System.currentTimeMillis() - startTime,
                    Map.of("variantId", variant.id())
            );
            return ResponseEntity.ok(resumeVariantMapper.toResponse(variant, withPersonalInfo.personalInfo()));
        } catch (RuntimeException ex) {
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_REWRITE_FAILED,
                    ActivityOutcomes.FAILURE,
                    "match",
                    matchId,
                    "resume-rewrite",
                    System.currentTimeMillis() - startTime,
                    Map.of("reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PostMapping("/{matchId}/resume/translate")
    public ResponseEntity<ResumeVariantResponse> translate(
            @PathVariable String matchId,
            @RequestBody @Valid ResumeTranslationRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        recordActivity(
                user.id(),
                ActivityEventNames.RESUME_TRANSLATE_REQUESTED,
                ActivityOutcomes.STARTED,
                "match",
                matchId,
                "resume-translate",
                null,
                Map.of("targetLanguage", request.targetLanguage(), "regenerate", request.regenerate())
        );

        try {
            ResumeTranslation translation = translateResumeVariantUseCase.execute(
                    matchId,
                    request.targetLanguage(),
                    request.regenerate(),
                    user
            );
            GetResumeVariantUseCase.Result withPersonalInfo = getResumeVariantUseCase.execute(matchId);
            ResumeVariant translatedVariant = new ResumeVariant(
                    withPersonalInfo.variant().id(),
                    matchId,
                    withPersonalInfo.variant().candidateId(),
                    translation.data(),
                    null,
                    null,
                    withPersonalInfo.variant().createdAt(),
                    withPersonalInfo.variant().updatedAt()
            );
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_TRANSLATE_COMPLETED,
                    ActivityOutcomes.SUCCESS,
                    "match",
                    matchId,
                    "resume-translate",
                    System.currentTimeMillis() - startTime,
                    Map.of("translationId", translation.id(), "targetLanguage", translation.targetLanguage())
            );
            return ResponseEntity.ok(resumeVariantMapper.toResponse(translatedVariant, withPersonalInfo.personalInfo()));
        } catch (RuntimeException ex) {
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_TRANSLATE_FAILED,
                    ActivityOutcomes.FAILURE,
                    "match",
                    matchId,
                    "resume-translate",
                    System.currentTimeMillis() - startTime,
                    Map.of("reason", ex.getClass().getSimpleName(), "targetLanguage", request.targetLanguage())
            );
            throw ex;
        }
    }

    @PostMapping("/{matchId}/keywords/add")
    public ResponseEntity<ResumeVariantResponse> addKeywords(
            @PathVariable String matchId,
            @RequestBody @Valid AddKeywordsRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        if (!matchAuthz.canAccessMatch(matchId, auth)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            ResumeVariant variant = addKeywordsToMatchUseCase.execute(matchId, request.keywords());
            GetResumeVariantUseCase.Result withPersonalInfo = getResumeVariantUseCase.execute(matchId);
            return ResponseEntity.ok(resumeVariantMapper.toResponse(variant, withPersonalInfo.personalInfo()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    private void recordActivity(
            String userId,
            String eventName,
            String outcome,
            String entityType,
            String entityId,
            String step,
            Long durationMs,
            Map<String, Object> metadata
    ) {
        activityTrackingService.track(
                userId,
                eventName,
                ActivityCategories.MATCH,
                outcome,
                entityType,
                entityId,
                step,
                durationMs,
                metadata
        );
        metricsService.recordProductEvent(ActivityCategories.MATCH, eventName, outcome);
    }
}
