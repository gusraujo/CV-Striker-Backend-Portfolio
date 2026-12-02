package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.application.port.SkillOrganizationPort;
import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.resume.CreateResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.DeleteResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.GetResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.ListResumesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.UpdateResumeUseCase;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillGroupResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeCreateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeListItemResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeUpdateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.ResumeApiMapper;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfTextExtractor;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfImportTextValidator;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final UserService userService;
    private final ListResumesUseCase listResumesUseCase;
    private final GetResumeUseCase getResumeUseCase;
    private final CreateResumeUseCase createResumeUseCase;
    private final UpdateResumeUseCase updateResumeUseCase;
    private final DeleteResumeUseCase deleteResumeUseCase;
    private final ResumeApiMapper resumeApiMapper;
    private final PdfTextExtractor pdfTextExtractor;
    private final CandidateExtractionPort candidateExtractionPort;
    private final SkillOrganizationPort skillOrganizationPort;
    private final ActivityTrackingService activityTrackingService;
    private final MetricsService metricsService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ResumeListItemResponse>> listMyResumes(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        List<ResumeListItemResponse> resumes = listResumesUseCase.execute(user.id())
                .stream()
                .map(resumeApiMapper::toListItemResponse)
                .toList();
        return ResponseEntity.ok(resumes);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ResumeResponse> getResume(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String id
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        Resume resume = getResumeUseCase.execute(id, user.id());
        return ResponseEntity.ok(resumeApiMapper.toResponse(resume));
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResumeResponse> createResume(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody @Valid ResumeCreateRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        Resume resume = createResumeUseCase.execute(user.id(), resumeApiMapper.toDomain(request));
        recordActivity(
                user.id(),
                ActivityEventNames.RESUME_CREATED,
                ActivityOutcomes.SUCCESS,
                resume.id(),
                "create",
                System.currentTimeMillis() - startTime,
                resume.templateId() != null ? Map.of("templateId", resume.templateId()) : Map.of()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeApiMapper.toResponse(resume));
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResumeResponse> updateResume(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String id,
            @RequestBody @Valid ResumeUpdateRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();
        Resume resume = updateResumeUseCase.execute(id, user.id(), resumeApiMapper.toDomain(request));
        recordActivity(
                user.id(),
                ActivityEventNames.RESUME_UPDATED,
                ActivityOutcomes.SUCCESS,
                resume.id(),
                "update",
                System.currentTimeMillis() - startTime,
                resume.templateId() != null ? Map.of("templateId", resume.templateId()) : Map.of()
        );
        return ResponseEntity.ok(resumeApiMapper.toResponse(resume));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String id
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        deleteResumeUseCase.execute(id, user.id());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            value = "/{id}/import-pdf",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ResumeUpdateRequest> importPdf(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String id,
            @RequestPart("file") MultipartFile file
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        Resume resume = getResumeUseCase.execute(id, user.id());
        long startTime = System.currentTimeMillis();
        recordActivity(
                user.id(),
                ActivityEventNames.RESUME_PDF_IMPORT_STARTED,
                ActivityOutcomes.STARTED,
                resume.id(),
                "import-pdf",
                null,
                Map.of("fileName", safeFileName(file))
        );

        try {
            String text = pdfTextExtractor.extract(file);
            PdfImportTextValidator.ensureReadableForStructuredImport(text);
            Candidate candidate = candidateExtractionPort.extractFromText(text);
            PdfImportTextValidator.ensureStructuredCandidateDetected(candidate);
            ResumeUpdateRequest parsed = toResumeUpdateRequest(resume, candidate);

            metricsService.recordPdfExtraction(true);
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_PDF_IMPORT_SUCCEEDED,
                    ActivityOutcomes.SUCCESS,
                    resume.id(),
                    "import-pdf",
                    System.currentTimeMillis() - startTime,
                    Map.of("fileName", safeFileName(file), "extractedChars", text.length())
            );
            return ResponseEntity.ok(parsed);
        } catch (RuntimeException ex) {
            metricsService.recordPdfExtraction(false);
            recordActivity(
                    user.id(),
                    ActivityEventNames.RESUME_PDF_IMPORT_FAILED,
                    ActivityOutcomes.FAILURE,
                    resume.id(),
                    "import-pdf",
                    System.currentTimeMillis() - startTime,
                    Map.of("fileName", safeFileName(file), "reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PostMapping(
            value = "/{id}/organize-skills",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<SkillGroupResponse>> organizeSkills(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @PathVariable String id,
            @RequestBody(required = false) OrganizeSkillsContextRequest body
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        Resume resume = getResumeUseCase.execute(id, user.id());
        String context = body != null ? body.context() : null;
        List<SkillGroup> groups = skillOrganizationPort.organize(
                resume.skills().technical(), context, user.id());
        List<SkillGroupResponse> response = groups.stream()
                .map(g -> new SkillGroupResponse(g.id(), g.name(), g.skills()))
                .toList();
        return ResponseEntity.ok(response);
    }

    public record OrganizeSkillsContextRequest(String context) {}

    private void recordActivity(
            String userId,
            String eventName,
            String outcome,
            String resumeId,
            String step,
            Long durationMs,
            Map<String, Object> metadata
    ) {
        activityTrackingService.track(
                userId,
                eventName,
                ActivityCategories.RESUME,
                outcome,
                "resume",
                resumeId,
                step,
                durationMs,
                metadata
        );
        metricsService.recordProductEvent(ActivityCategories.RESUME, eventName, outcome);
    }

    private String safeFileName(MultipartFile file) {
        return file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown.pdf";
    }

    private ResumeUpdateRequest toResumeUpdateRequest(Resume resume, Candidate candidate) {
        Skills skills = candidate != null ? candidate.skills() : null;

        return new ResumeUpdateRequest(
                resume.name(),
                resume.templateId(),
                candidate != null ? candidate.summary() : null,
                new SkillsRequest(
                        skills != null ? safeList(skills.technical()) : List.of(),
                        skills != null ? safeList(skills.soft()) : List.of()
                ),
                candidate != null ? safeList(candidate.experiences()).stream()
                        .map(e -> new ExperienceRequest(
                                e.company(),
                                e.role(),
                                e.startMonth(),
                                e.startYear(),
                                e.endMonth(),
                                e.endYear(),
                                safeList(e.description()),
                                safeList(e.technologies())
                        ))
                        .toList() : List.of(),
                candidate != null ? safeList(candidate.education()).stream()
                        .map(ed -> new EducationRequest(
                                ed.institution(),
                                ed.degree(),
                                ed.fieldOfStudy(),
                                ed.startMonth(),
                                ed.startYear(),
                                ed.endMonth(),
                                ed.endYear()
                        ))
                        .toList() : List.of(),
                candidate != null ? safeList(candidate.certifications()) : List.of(),
                candidate != null ? safeList(candidate.languages()).stream()
                        .map(l -> new LanguageRequest(l.name(), l.level()))
                        .toList() : List.of(),
                candidate != null ? safeList(candidate.projects()).stream()
                        .map(p -> new ProjectRequest(p.name(), p.description(), safeList(p.technologies())))
                        .toList() : List.of(),
                List.of()
        );
    }

    private <T> List<T> safeList(List<T> values) {
        return values != null ? values : List.of();
    }
}
