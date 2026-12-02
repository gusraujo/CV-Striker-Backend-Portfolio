package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.AnalyzeLinkedInProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.CreateSnapshotFromResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.GetLinkedInAnalysisUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.GetLinkedInSnapshotUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.ListLinkedInAnalysesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.ReevaluateLinkedInAnalysisUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.SaveLinkedInSnapshotUseCase;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot.SnapshotSource;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.ai.LinkedInTextImprovementService;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInAnalysisResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInAnalysisSummaryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInImproveSectionRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInSnapshotFromUrlRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInSnapshotResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeUpdateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.LinkedInResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.linkedin.LinkedInProfileFetcher;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfTextExtractor;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfImportTextValidator;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/linkedin/me")
@RequiredArgsConstructor
public class LinkedInController {

    private final UserService userService;
    private final LinkedInProfileFetcher linkedInProfileFetcher;
    private final SaveLinkedInSnapshotUseCase saveSnapshotUseCase;
    private final CreateSnapshotFromResumeUseCase createSnapshotFromResumeUseCase;
    private final GetLinkedInSnapshotUseCase getSnapshotUseCase;
    private final AnalyzeLinkedInProfileUseCase analyzeUseCase;
    private final ReevaluateLinkedInAnalysisUseCase reevaluateUseCase;
    private final GetLinkedInAnalysisUseCase getAnalysisUseCase;
    private final ListLinkedInAnalysesUseCase listAnalysesUseCase;
    private final LinkedInResponseMapper responseMapper;
    private final PdfTextExtractor pdfTextExtractor;
    private final CandidateExtractionPort candidateExtractionPort;
    private final ActivityTrackingService activityTrackingService;
    private final MetricsService metricsService;
    private final LinkedInTextImprovementService textImprovementService;
    private final PlanEntitlementService planEntitlementService;

    // ── Snapshot ────────────────────────────────────────────────────────────

    @GetMapping("/snapshot")
    public ResponseEntity<LinkedInSnapshotResponse> getSnapshot(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return ResponseEntity.ok(responseMapper.toSnapshotResponse(getSnapshotUseCase.execute(user.id())));
    }

    @PostMapping(value = "/snapshot/import-url", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkedInSnapshotResponse> importFromUrl(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody @Valid LinkedInSnapshotFromUrlRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String rawText = linkedInProfileFetcher.fetchProfileText(request.url());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toSnapshotResponse(
                saveSnapshotUseCase.execute(user.id(), rawText, request.url(), SnapshotSource.SCRAPING)
        ));
    }

    @PostMapping(value = "/snapshot/import-text", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<LinkedInSnapshotResponse> importFromText(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody String profileText
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toSnapshotResponse(
                saveSnapshotUseCase.execute(user.id(), profileText, null, SnapshotSource.MANUAL)
        ));
    }

    @PostMapping("/snapshot/import-resume/{resumeId}")
    public ResponseEntity<LinkedInSnapshotResponse> importFromResume(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String resumeId
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toSnapshotResponse(
                createSnapshotFromResumeUseCase.execute(user.id(), resumeId)
        ));
    }

    @PostMapping(value = "/snapshot/import-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<LinkedInSnapshotResponse> importFromFile(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestPart("file") MultipartFile file
    ) throws IOException {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String text = new String(file.getBytes(), StandardCharsets.UTF_8);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toSnapshotResponse(
                saveSnapshotUseCase.execute(user.id(), text, null, SnapshotSource.EXPORT)
        ));
    }

    @PostMapping(value = "/snapshot/import-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LinkedInSnapshotResponse> importSnapshotFromPdf(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestPart("file") MultipartFile file
    ) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo PDF é obrigatório.");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Envie o perfil do LinkedIn exportado em formato PDF.");
        }
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String text = pdfTextExtractor.extract(file);
        PdfImportTextValidator.ensureReadableForStructuredImport(text);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toSnapshotResponse(
                saveSnapshotUseCase.execute(user.id(), text, null, SnapshotSource.EXPORT)
        ));
    }

    @PostMapping(value = "/snapshot/extract-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResumeUpdateRequest> extractResumeFromPdf(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestPart("file") MultipartFile file
    ) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo PDF é obrigatório.");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IllegalArgumentException("Envie o perfil do LinkedIn exportado em formato PDF.");
        }

        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        activityTrackingService.track(user.id(), ActivityEventNames.LINKEDIN_PDF_IMPORT_STARTED,
                ActivityCategories.LINKEDIN, ActivityOutcomes.STARTED, "linkedin", user.id(), "import-pdf",
                null, Map.of("fileName", originalFilename));

        try {
            String text = pdfTextExtractor.extract(file);
            PdfImportTextValidator.ensureReadableForStructuredImport(text);
            Candidate candidate = candidateExtractionPort.extractFromText(text);
            PdfImportTextValidator.ensureStructuredCandidateDetected(candidate);
            SkillsRequest skills = candidate.skills() != null
                    ? new SkillsRequest(safeList(candidate.skills().technical()), safeList(candidate.skills().soft()))
                    : new SkillsRequest(List.of(), List.of());

            ResumeUpdateRequest parsed = new ResumeUpdateRequest(
                    null, null,
                    candidate.summary(),
                    skills,
                    safeList(candidate.experiences()).stream()
                            .map(e -> new ExperienceRequest(e.company(), e.role(), e.startMonth(), e.startYear(),
                                    e.endMonth(), e.endYear(), safeList(e.description()), safeList(e.technologies())))
                            .toList(),
                    safeList(candidate.education()).stream()
                            .map(ed -> new EducationRequest(ed.institution(), ed.degree(), ed.fieldOfStudy(),
                                    ed.startMonth(), ed.startYear(), ed.endMonth(), ed.endYear()))
                            .toList(),
                    safeList(candidate.certifications()),
                    safeList(candidate.languages()).stream().map(l -> new LanguageRequest(l.name(), l.level())).toList(),
                    safeList(candidate.projects()).stream()
                            .map(p -> new ProjectRequest(p.name(), p.description(),
                                    p.technologies() != null ? p.technologies() : List.of()))
                            .toList(),
                    List.of()
            );

            metricsService.recordPdfExtraction(true);
            activityTrackingService.track(user.id(), ActivityEventNames.LINKEDIN_PDF_IMPORT_SUCCEEDED,
                    ActivityCategories.LINKEDIN, ActivityOutcomes.SUCCESS, "linkedin", user.id(), "import-pdf",
                    System.currentTimeMillis() - startTime,
                    Map.of("fileName", originalFilename, "extractedChars", text.length()));
            metricsService.recordProductEvent(ActivityCategories.LINKEDIN, ActivityEventNames.LINKEDIN_PDF_IMPORT_SUCCEEDED, ActivityOutcomes.SUCCESS);
            return ResponseEntity.ok(parsed);
        } catch (RuntimeException ex) {
            metricsService.recordPdfExtraction(false);
            activityTrackingService.track(user.id(), ActivityEventNames.LINKEDIN_PDF_IMPORT_FAILED,
                    ActivityCategories.LINKEDIN, ActivityOutcomes.FAILURE, "linkedin", user.id(), "import-pdf",
                    System.currentTimeMillis() - startTime,
                    Map.of("fileName", originalFilename, "reason", ex.getClass().getSimpleName()));
            metricsService.recordProductEvent(ActivityCategories.LINKEDIN, ActivityEventNames.LINKEDIN_PDF_IMPORT_FAILED, ActivityOutcomes.FAILURE);
            throw ex;
        }
    }

    // ── Análise ─────────────────────────────────────────────────────────────

    @PostMapping("/analyze")
    public ResponseEntity<LinkedInAnalysisResponse> analyze(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        LinkedInAnalysis analysis = analyzeUseCase.execute(user.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toAnalysisResponse(analysis));
    }

    @PostMapping("/analyses/reevaluate")
    public ResponseEntity<LinkedInAnalysisResponse> reevaluate(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        LinkedInAnalysis analysis = reevaluateUseCase.execute(user.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toAnalysisResponse(analysis));
    }

    @GetMapping("/analyses/latest")
    public ResponseEntity<LinkedInAnalysisResponse> getLatestAnalysis(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return ResponseEntity.ok(responseMapper.toAnalysisResponse(getAnalysisUseCase.executeLatest(user.id())));
    }

    @GetMapping("/analyses")
    public ResponseEntity<List<LinkedInAnalysisSummaryResponse>> listAnalyses(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        List<LinkedInAnalysisSummaryResponse> list = listAnalysesUseCase.execute(user.id()).stream()
                .map(responseMapper::toSummaryResponse)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/analyses/{analysisId}")
    public ResponseEntity<LinkedInAnalysisResponse> getAnalysis(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String analysisId
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        return ResponseEntity.ok(responseMapper.toAnalysisResponse(
                getAnalysisUseCase.execute(user.id(), analysisId)
        ));
    }

    // ── Melhoria de texto ───────────────────────────────────────────────────

    @PostMapping("/improve-section")
    public ResponseEntity<Map<String, String>> improveSection(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody LinkedInImproveSectionRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        planEntitlementService.requirePro(user.id(), "Melhorar textos do LinkedIn");
        String result = textImprovementService.improve(request.type(), request.content(), request.context());
        return ResponseEntity.ok(Map.of("result", result));
    }

    private <T> List<T> safeList(List<T> values) {
        return values != null ? values : List.of();
    }
}
