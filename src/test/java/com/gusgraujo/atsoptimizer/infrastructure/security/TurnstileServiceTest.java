package com.gusgraujo.atsoptimizer.infrastructure.security;

import com.gusgraujo.atsoptimizer.domain.exception.TurnstileVerificationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TurnstileServiceTest {

    @Test
    void enabledVerificationRejectsRequestsWithoutCredentials() {
        TurnstileService service = new TurnstileService(true, "");

        assertThrows(TurnstileVerificationException.class, () -> service.verify("sample-token", null));
    }

    @Test
    void explicitlyDisabledVerificationSupportsLocalDevelopment() {
        TurnstileService service = new TurnstileService(false, "");

        assertDoesNotThrow(() -> service.verify(null, null));
    }
}
