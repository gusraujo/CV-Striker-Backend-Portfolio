package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.CreateMyCandidateUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.DeleteMyCandidateUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.GetCandidateResumeVariantsUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.GetMyCandidateUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.ListMyCandidatesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.UpdateCandidateUseCase;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.CvParseabilityHints;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.api.CandidateInputResolver;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.CandidateCreateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.CandidateExtractionResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.CandidateUpdateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LinkedInImportRequest;
import com.gusgraujo.atsoptimizer.infrastructure.linkedin.LinkedInProfileFetcher;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantSummaryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.CandidateRequestMapper;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.CandidateResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.AtsCvParseabilityAnalyzer;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/candidates/me")
@RequiredArgsConstructor
public class CandidateMeController {

    private final UserService userService;
    private final CandidateExtractionPort extractionPort;
    private final CreateMyCandidateUseCase createMyCandidateUseCase;
    private final ListMyCandidatesUseCase listMyCandidatesUseCase;
    private final GetMyCandidateUseCase getMyCandidateUseCase;
    private final UpdateCandidateUseCase updateCandidateUseCase;
    private final DeleteMyCandidateUseCase deleteMyCandidateUseCase;
    private final GetCandidateResumeVariantsUseCase getCandidateResumeVariantsUseCase;
    private final CandidateResponseMapper responseMapper;
    private final CandidateRequestMapper requestMapper;
    private final CandidateInputResolver inputResolver;
    private final AtsCvParseabilityAnalyzer parseabilityAnalyzer;
    private final LinkedInProfileFetcher linkedInProfileFetcher;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CandidateExtractionResponse>> getMe(@AuthenticationPrincipal AuthenticatedUser auth) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        List<CandidateExtractionResponse> responses = listMyCandidatesUseCase.execute(user.id()).stream()
                .map(responseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping(
            value = "/extract",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> extractWithFile(
            @RequestPart(value = "file") MultipartFile file
    ) {
        String text = inputResolver.resolve(file, null);
        Candidate extracted = extractionPort.extractFromText(text).withRawCvText(text);
        CvParseabilityHints hints = parseabilityAnalyzer.analyze(text);
        return ResponseEntity.ok(responseWithHints(extracted, hints));
    }

    @PostMapping(
            value = "/extract/linkedin",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> extractFromLinkedIn(
            @RequestBody @Valid LinkedInImportRequest request
    ) {
        String text = linkedInProfileFetcher.fetchProfileText(request.url());
        Candidate extracted = extractionPort.extractFromText(text).withRawCvText(text);
        CvParseabilityHints hints = parseabilityAnalyzer.analyze(text);
        return ResponseEntity.ok(responseWithHints(extracted, hints));
    }

    @PostMapping(
            value = "/linkedin",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> createFromLinkedIn(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody @Valid LinkedInImportRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String text = linkedInProfileFetcher.fetchProfileText(request.url());
        Candidate candidate = extractionPort.extractFromText(text).withRawCvText(text).withLabel(request.label());
        Candidate saved = createMyCandidateUseCase.execute(candidate, user);
        CvParseabilityHints hints = parseabilityAnalyzer.analyze(text);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseWithHints(saved, hints));
    }

    @PostMapping(
            value = "/extract",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> extractWithJson(
            @RequestBody String rawJson
    ) {
        String text = inputResolver.resolve(null, rawJson);
        Candidate extracted = extractionPort.extractFromText(text);
        return ResponseEntity.ok(responseMapper.toResponse(extracted));
    }

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> createMeWithFile(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestPart(value = "file") MultipartFile file,
            @RequestParam(value = "label", required = false) String label
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String text = inputResolver.resolve(file, null);
        Candidate candidate = extractionPort.extractFromText(text).withRawCvText(text).withLabel(label);
        Candidate saved = createMyCandidateUseCase.execute(candidate, user);
        CvParseabilityHints hints = parseabilityAnalyzer.analyze(text);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseWithHints(saved, hints));
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> createMeWithJson(
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody JsonNode jsonBody,
            @RequestParam(value = "label", required = false) String label
    ) throws JsonProcessingException {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        Candidate candidate;
        if (jsonBody.isTextual()) {
            candidate = extractionPort.extractFromText(jsonBody.asText()).withLabel(label);
        } else if (jsonBody.isObject()) {
            CandidateCreateRequest request = objectMapper.treeToValue(jsonBody, CandidateCreateRequest.class);
            Set<ConstraintViolation<CandidateCreateRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                throw new ConstraintViolationException(violations);
            }
            candidate = requestMapper.toDomain(request).withLabel(label);
        } else {
            throw new UnsupportedMediaTypeStatusException("No valid input provided");
        }
        Candidate saved = createMyCandidateUseCase.execute(candidate, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseMapper.toResponse(saved));
    }

    @PutMapping(
            value = "/{candidateId}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CandidateExtractionResponse> updateMe(
            @PathVariable String candidateId,
            @AuthenticationPrincipal AuthenticatedUser auth,
            @RequestBody @Valid CandidateUpdateRequest request
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        boolean owns = listMyCandidatesUseCase.execute(user.id()).stream()
                .anyMatch(c -> candidateId.equals(c.id()));
        if (!owns) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        Candidate updated = updateCandidateUseCase.execute(candidateId, requestMapper.toDomain(request));
        return ResponseEntity.ok(responseMapper.toResponse(updated));
    }

    @GetMapping(value = "/{candidateId}/resume-variants", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ResumeVariantSummaryResponse>> getResumeVariants(
            @PathVariable String candidateId,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        boolean owns = listMyCandidatesUseCase.execute(user.id()).stream()
                .anyMatch(c -> candidateId.equals(c.id()));
        if (!owns) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(getCandidateResumeVariantsUseCase.execute(candidateId));
    }

    @DeleteMapping("/{candidateId}")
    public ResponseEntity<Void> deleteMe(
            @PathVariable String candidateId,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        deleteMyCandidateUseCase.execute(candidateId, user.id());
        return ResponseEntity.noContent().build();
    }

    private CandidateExtractionResponse responseWithHints(Candidate candidate, CvParseabilityHints hints) {
        CandidateExtractionResponse base = responseMapper.toResponse(candidate);
        return new CandidateExtractionResponse(
                base.id(), base.personalInfo(), base.summary(), base.skills(),
                base.experiences(), base.education(), base.certifications(),
                base.awards(), base.languages(), base.projects(),
                base.userId(), base.createdAt(), base.updatedAt(),
                base.rawCvText(), hints, base.label()
        );
    }
}
