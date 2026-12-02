package com.gusgraujo.atsoptimizer.infrastructure.api;

import com.gusgraujo.atsoptimizer.domain.exception.AiResponseParsingException;
import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.gusgraujo.atsoptimizer.domain.exception.TurnstileVerificationException;
import com.gusgraujo.atsoptimizer.domain.exception.InvalidTokenException;
import jakarta.validation.ConstraintViolationException;
import com.gusgraujo.atsoptimizer.domain.exception.InsufficientCreditsException;
import com.gusgraujo.atsoptimizer.domain.exception.CandidateNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfilePlanLimitReachedException;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.TranslationVariantLimitReachedException;
import com.gusgraujo.atsoptimizer.domain.exception.BaseCvProfileAlreadyExistsException;
import com.gusgraujo.atsoptimizer.domain.exception.VariantLimitReachedException;
import com.gusgraujo.atsoptimizer.domain.exception.LastActiveCvProfileException;
import com.gusgraujo.atsoptimizer.domain.exception.EmailAlreadyExistsException;
import com.gusgraujo.atsoptimizer.domain.exception.EmailNotConfirmedException;
import com.gusgraujo.atsoptimizer.domain.exception.FirebaseAuthException;
import com.gusgraujo.atsoptimizer.domain.exception.InvalidCredentialsException;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.SchemaSerializationException;
import com.gusgraujo.atsoptimizer.domain.exception.StripeIntegrationException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInAnalysisNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.JobHunterUnavailableException;
import com.gusgraujo.atsoptimizer.domain.exception.PdfTextUnreadableException;
import com.gusgraujo.atsoptimizer.infrastructure.linkedin.LinkedInFetchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TurnstileVerificationException.class)
    public ProblemDetail handleTurnstile(TurnstileVerificationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setType(URI.create("/errors/captcha-failed"));
        return detail;
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ProblemDetail handleInvalidToken(InvalidTokenException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setType(URI.create("/errors/invalid-token"));
        return detail;
    }

    @ExceptionHandler(InsufficientCreditsException.class)
    public ProblemDetail handleInsufficientCredits(InsufficientCreditsException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.PAYMENT_REQUIRED, ex.getMessage());
        detail.setType(URI.create("/errors/insufficient-credits"));
        detail.setProperty("buyCreditsUrl", "/api/credits/packages");
        return detail;
    }

    @ExceptionHandler(CandidateNotFoundException.class)
    public ProblemDetail handleCandidateNotFound(CandidateNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/candidate-not-found"));
        return detail;
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ProblemDetail handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setType(URI.create("/errors/email-already-exists"));
        return detail;
    }

    @ExceptionHandler(EmailNotConfirmedException.class)
    public ProblemDetail handleEmailNotConfirmed(EmailNotConfirmedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        detail.setType(URI.create("/errors/email-not-confirmed"));
        detail.setProperty("code", "EMAIL_NOT_CONFIRMED");
        return detail;
    }

    @ExceptionHandler(MatchRecordNotFoundException.class)
    public ProblemDetail handleMatchRecordNotFound(MatchRecordNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/match-record-not-found"));
        return detail;
    }

    @ExceptionHandler(ResumeNotFoundException.class)
    public ProblemDetail handleResumeNotFound(ResumeNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/resume-not-found"));
        return detail;
    }

    @ExceptionHandler(CvProfileNotFoundException.class)
    public ProblemDetail handleCvProfileNotFound(CvProfileNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/cv-profile-not-found"));
        return detail;
    }

    @ExceptionHandler(CvProfilePlanLimitReachedException.class)
    public ProblemDetail handleCvProfilePlanLimit(CvProfilePlanLimitReachedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        detail.setType(URI.create("/errors/cv-profile-plan-limit-reached"));
        detail.setProperty("reason", "plan_limit_reached");
        detail.setProperty("limit", ex.getLimit());
        return detail;
    }

    @ExceptionHandler(VariantLimitReachedException.class)
    public ProblemDetail handleVariantLimit(VariantLimitReachedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        detail.setType(URI.create("/errors/variant-limit-reached"));
        detail.setProperty("reason", "variant_limit_reached");
        detail.setProperty("variantsUsed", ex.getVariantsUsed());
        detail.setProperty("variantsLimit", ex.getVariantsLimit());
        return detail;
    }

    @ExceptionHandler(BaseCvProfileAlreadyExistsException.class)
    public ProblemDetail handleBaseAlreadyExists(BaseCvProfileAlreadyExistsException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setType(URI.create("/errors/base-cv-profile-already-exists"));
        detail.setProperty("reason", "base_already_exists");
        return detail;
    }

    @ExceptionHandler(CvProfileBusinessException.class)
    public ProblemDetail handleCvProfileBusiness(CvProfileBusinessException ex) {
        HttpStatus status = "PRO_REQUIRED".equals(ex.getReason())
            ? HttpStatus.PAYMENT_REQUIRED
            : HttpStatus.UNPROCESSABLE_ENTITY;
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        detail.setType(URI.create("/errors/cv-profile-business-rule"));
        detail.setProperty("reason", ex.getReason());
        return detail;
    }

    @ExceptionHandler(TranslationVariantLimitReachedException.class)
    public ProblemDetail handleTranslationVariantLimit(TranslationVariantLimitReachedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setType(URI.create("/errors/translation-variant-limit-reached"));
        detail.setProperty("reason", "VARIANT_LIMIT_REACHED");
        return detail;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "A operacao conflita com o estado atual dos dados."
        );
        detail.setType(URI.create("/errors/data-integrity-conflict"));
        detail.setProperty("reason", "data_integrity_conflict");
        return detail;
    }

    @ExceptionHandler(LastActiveCvProfileException.class)
    public ProblemDetail handleLastActiveCvProfile(LastActiveCvProfileException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setType(URI.create("/errors/last-active-cv-profile"));
        return detail;
    }

    @ExceptionHandler(ResumeVariantNotFoundException.class)
    public ProblemDetail handleResumeVariantNotFound(ResumeVariantNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/resume-variant-not-found"));
        return detail;
    }

    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail handleForbidden(ForbiddenException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        detail.setType(URI.create("/errors/forbidden"));
        return detail;
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(InvalidCredentialsException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        detail.setType(URI.create("/errors/invalid-credentials"));
        return detail;
    }

    @ExceptionHandler(FirebaseAuthException.class)
    public ProblemDetail handleFirebaseAuth(FirebaseAuthException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        detail.setType(URI.create("/errors/firebase-auth-failed"));
        return detail;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setType(URI.create("/errors/illegal-argument"));
        return detail;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        String detail = ex.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problemDetail.setType(URI.create("/errors/validation-failed"));
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problemDetail.setType(URI.create("/errors/validation-failed"));
        problemDetail.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                .map(e -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("field", e.getField());
                    m.put("message", e.getDefaultMessage());
                    m.put("rejectedValue", e.getRejectedValue());
                    return m;
                })
                .collect(Collectors.toList()));
        return problemDetail;
    }

    @ExceptionHandler(StripeIntegrationException.class)
    public ProblemDetail handleStripeIntegration(StripeIntegrationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, ex.getMessage());
        detail.setType(URI.create("/errors/stripe-integration"));
        detail.setProperty("operation", ex.getOperation());
        detail.setProperty("stripeErrorCode", ex.getStripeErrorCode());
        return detail;
    }

    @ExceptionHandler(AiServiceException.class)
    public ProblemDetail handleAiService(AiServiceException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        detail.setType(URI.create("/errors/ai-service"));
        detail.setProperty("model", ex.getModel());
        detail.setProperty("promptType", ex.getPromptType());
        detail.setProperty("httpStatus", ex.getHttpStatus());
        return detail;
    }

    @ExceptionHandler(LinkedInFetchException.class)
    public ProblemDetail handleLinkedInFetch(LinkedInFetchException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        detail.setType(URI.create("/errors/linkedin-fetch-failed"));
        detail.setProperty("suggestion", "Exporte o perfil como PDF pelo LinkedIn (Perfil → Mais → Salvar como PDF) e faça upload.");
        return detail;
    }

    @ExceptionHandler(SchemaSerializationException.class)
    public ProblemDetail handleSchemaSerialization(SchemaSerializationException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        detail.setType(URI.create("/errors/schema-serialization"));
        detail.setProperty("schemaClass", ex.getSchemaClass());
        detail.setProperty("targetFormat", ex.getTargetFormat());
        return detail;
    }

    @ExceptionHandler(AiResponseParsingException.class)
    public ProblemDetail handleAiResponseParsing(AiResponseParsingException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, ex.getMessage());
        detail.setType(URI.create("/errors/ai-response-parsing"));
        detail.setProperty("targetType", ex.getTargetType());
        return detail;
    }

    @ExceptionHandler(LinkedInProfileNotFoundException.class)
    public ProblemDetail handleLinkedInProfileNotFound(LinkedInProfileNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/linkedin-profile-not-found"));
        detail.setProperty("suggestion", "Importe seu perfil LinkedIn antes de solicitar a análise.");
        return detail;
    }

    @ExceptionHandler(LinkedInAnalysisNotFoundException.class)
    public ProblemDetail handleLinkedInAnalysisNotFound(LinkedInAnalysisNotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setType(URI.create("/errors/linkedin-analysis-not-found"));
        return detail;
    }

    @ExceptionHandler(JobHunterUnavailableException.class)
    public ProblemDetail handleJobHunterUnavailable(JobHunterUnavailableException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        detail.setType(URI.create("/errors/job-hunter-unavailable"));
        detail.setProperty("suggestion", "Tente buscar vagas novamente em alguns instantes.");
        return detail;
    }

    @ExceptionHandler(PdfTextUnreadableException.class)
    public ProblemDetail handlePdfTextUnreadable(PdfTextUnreadableException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        detail.setType(URI.create("/errors/pdf-text-unreadable"));
        detail.setProperty("warnings", ex.getWarnings());
        detail.setProperty("suggestion", "Use um PDF com texto selecionavel, em coluna unica quando possivel.");
        return detail;
    }
}
