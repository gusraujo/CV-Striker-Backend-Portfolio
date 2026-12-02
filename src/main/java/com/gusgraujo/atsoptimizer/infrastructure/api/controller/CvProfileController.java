package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.ArchiveCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CreateCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CreateBaseFromResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.LinkResumeToProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.DuplicateCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.DeriveCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.GetCvProfileHistoryUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.ListCvProfilesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.RankCvProfilesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.RestoreCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.SetPrimaryCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.SetAsBaseCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.SyncCvProfileWithBaseUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.TranslateCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.RetranslateCvProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.UpdateCvProfileUseCase;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileHistoryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileLinkResumeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileDeriveRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileRankRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileRankResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileSyncRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileSyncResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileTranslateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.CvProfileApiMapper;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.annotation.Validated;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileValidationGroups;

@RestController
@RequestMapping("/api/cv-profiles")
@RequiredArgsConstructor
public class CvProfileController {

    private final UserService userService;
    private final ListCvProfilesUseCase listCvProfilesUseCase;
    private final CreateCvProfileUseCase createCvProfileUseCase;
    private final CreateBaseFromResumeUseCase createBaseFromResumeUseCase;
    private final LinkResumeToProfileUseCase linkResumeToProfileUseCase;
    private final UpdateCvProfileUseCase updateCvProfileUseCase;
    private final DuplicateCvProfileUseCase duplicateCvProfileUseCase;
    private final DeriveCvProfileUseCase deriveCvProfileUseCase;
    private final SetPrimaryCvProfileUseCase setPrimaryCvProfileUseCase;
    private final ArchiveCvProfileUseCase archiveCvProfileUseCase;
    private final RestoreCvProfileUseCase restoreCvProfileUseCase;
    private final SetAsBaseCvProfileUseCase setAsBaseCvProfileUseCase;
    private final SyncCvProfileWithBaseUseCase syncCvProfileWithBaseUseCase;
    private final RankCvProfilesUseCase rankCvProfilesUseCase;
    private final GetCvProfileHistoryUseCase getCvProfileHistoryUseCase;
    private final TranslateCvProfileUseCase translateCvProfileUseCase;
    private final RetranslateCvProfileUseCase retranslateCvProfileUseCase;
    private final CvProfileApiMapper mapper;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CvProfileResponse>> list(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @RequestParam(defaultValue = "false") boolean includeArchived
    ) {
        User user = currentUser(auth);
        List<CvProfile> profiles = listCvProfilesUseCase.execute(user.id(), includeArchived);
        CvProfile base = profiles.stream().filter(CvProfile::base).findFirst().orElse(null);
        List<CvProfileResponse> response = profiles.stream().map(profile -> mapper.toResponse(profile, base)).toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/derive", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> derive(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @RequestBody @Valid CvProfileDeriveRequest request
    ) {
        User user = currentUser(auth);
        CvProfile focus = new CvProfile(
            null, user.id(), CvProfileType.VARIANT, request.baseProfileId(),
            request.status() == null ? CvProfileStatus.ACTIVE : request.status(), null, 1, 1,
            request.name(), request.targetRole(), request.area(), request.seniority(), request.priorityKeywords(),
            false, request.templateId(), request.colorId(), request.lang(), null, null, null, null, null
        );
        CvProfile profile = deriveCvProfileUseCase.execute(user.id(), request.baseProfileId(), focus);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(profile));
    }

    @PostMapping(value = "/{baseProfileId}/translate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> translate(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String baseProfileId,
        @RequestBody @Valid CvProfileTranslateRequest request
    ) {
        User user = currentUser(auth);
        CvProfile profile = translateCvProfileUseCase.execute(user.id(), baseProfileId, request.name(), request.targetLang());
        return ResponseEntity.ok(mapper.toResponse(profile));
    }

    @PostMapping(value = "/{id}/retranslate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> retranslate(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        return ResponseEntity.ok(mapper.toResponse(retranslateCvProfileUseCase.execute(user.id(), id)));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> create(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @RequestBody @Validated({Default.class, CvProfileValidationGroups.Create.class}) CvProfileRequest request
    ) {
        User user = currentUser(auth);
        CvProfile profile = createCvProfileUseCase.execute(user.id(), mapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(profile));
    }

    @PostMapping(value = "/from-resume/{resumeId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> createBaseFromResume(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String resumeId
    ) {
        User user = currentUser(auth);
        CvProfile profile = createBaseFromResumeUseCase.execute(user.id(), resumeId);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(profile));
    }

    @PostMapping(value = "/{id}/link-resume", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileLinkResumeResponse> linkResume(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        String resumeId = linkResumeToProfileUseCase.execute(user.id(), id);
        return ResponseEntity.ok(new CvProfileLinkResumeResponse(resumeId));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> update(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id,
        @RequestBody @Valid CvProfileRequest request
    ) {
        User user = currentUser(auth);
        CvProfile profile = updateCvProfileUseCase.execute(user.id(), id, mapper.toDomain(request));
        return ResponseEntity.ok(mapper.toResponse(profile));
    }

    @PostMapping(value = "/{id}/duplicate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> duplicate(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        CvProfile profile = duplicateCvProfileUseCase.execute(user.id(), id);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(profile));
    }

    @PatchMapping(value = "/{id}/set-primary", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> setPrimary(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        CvProfile profile = setPrimaryCvProfileUseCase.execute(user.id(), id);
        return ResponseEntity.ok(mapper.toResponse(profile));
    }

    @PatchMapping(value = "/{id}/set-as-base", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> setAsBase(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        return ResponseEntity.ok(mapper.toResponse(setAsBaseCvProfileUseCase.execute(user.id(), id)));
    }

    @PostMapping(value = "/{id}/sync-base", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileSyncResponse> syncBase(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id,
        @RequestParam(defaultValue = "false") boolean dryRun,
        @RequestBody @Valid CvProfileSyncRequest request
    ) {
        User user = currentUser(auth);
        SyncCvProfileWithBaseUseCase.Result result =
            syncCvProfileWithBaseUseCase.execute(user.id(), id, request.fields(), dryRun);
        return ResponseEntity.ok(new CvProfileSyncResponse(
            request.fields(), result.before(), result.after(), result.dryRun(), result.profile().syncedBaseVersion()
        ));
    }

    @PatchMapping(value = "/{id}/archive", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> archive(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        CvProfile profile = archiveCvProfileUseCase.execute(user.id(), id);
        return ResponseEntity.ok(mapper.toResponse(profile));
    }

    @PatchMapping(value = "/{id}/restore", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileResponse> restore(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id
    ) {
        User user = currentUser(auth);
        CvProfile profile = restoreCvProfileUseCase.execute(user.id(), id);
        return ResponseEntity.ok(mapper.toResponse(profile));
    }

    @PostMapping(value = "/rank", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CvProfileRankResponse> rank(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @RequestBody @Valid CvProfileRankRequest request
    ) {
        User user = currentUser(auth);
        RankCvProfilesUseCase.Result result = rankCvProfilesUseCase.execute(user.id(), request.jobDescription());
        List<com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileRankItemResponse> scores =
            result.results().stream().map(mapper::toRankResponse).toList();
        return ResponseEntity.ok(new CvProfileRankResponse(
            scores.isEmpty() ? null : scores.get(0),
            scores.size() <= 1 ? List.of() : scores.subList(1, scores.size()),
            Math.max(0, scores.size() - 1),
            scores,
            result.cached()
        ));
    }

    @GetMapping(value = "/{id}/history", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CvProfileHistoryResponse>> history(
        @AuthenticationPrincipal AuthenticatedUser auth,
        @PathVariable String id,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        User user = currentUser(auth);
        List<MatchRecord> records = getCvProfileHistoryUseCase.execute(user.id(), id, page, size);
        return ResponseEntity.ok(records.stream().map(mapper::toHistoryResponse).toList());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, detail);
        problem.setType(URI.create("/errors/cv-profile-validation-failed"));
        problem.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
            .map(error -> Map.of("field", error.getField(), "message", error.getDefaultMessage()))
            .toList());
        return problem;
    }

    private User currentUser(AuthenticatedUser auth) {
        return userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
    }
}
