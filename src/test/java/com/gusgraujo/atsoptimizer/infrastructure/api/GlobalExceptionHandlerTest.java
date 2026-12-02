package com.gusgraujo.atsoptimizer.infrastructure.api;

import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.TranslationVariantLimitReachedException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void proRequiredShouldReturnPaymentRequired() {
        ProblemDetail response = handler.handleCvProfileBusiness(
            new CvProfileBusinessException("PRO_REQUIRED", "Plano Pro obrigatorio.")
        );

        assertThat(response.getStatus()).isEqualTo(HttpStatus.PAYMENT_REQUIRED.value());
        assertThat(response.getProperties()).containsEntry("reason", "PRO_REQUIRED");
    }

    @Test
    void translationVariantLimitShouldReturnConflict() {
        ProblemDetail response = handler.handleTranslationVariantLimit(
            new TranslationVariantLimitReachedException()
        );

        assertThat(response.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(response.getProperties()).containsEntry("reason", "VARIANT_LIMIT_REACHED");
    }
}
