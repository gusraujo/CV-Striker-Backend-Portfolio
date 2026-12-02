package com.gusgraujo.atsoptimizer.domain.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserNamePolicyTest {

    @Test
    void shouldKeepRegularHumanName() {
        String normalized = UserNamePolicy.normalizePersistedName("Alex Silva", "alex.silva@example.com");

        assertEquals("Alex Silva", normalized);
    }

    @Test
    void shouldDropNameWhenItMatchesWholeEmail() {
        String normalized = UserNamePolicy.normalizePersistedName("alex.silva@example.com", "alex.silva@example.com");

        assertNull(normalized);
    }

    @Test
    void shouldDropSuspiciousEmailLocalPartFallback() {
        String normalized = UserNamePolicy.normalizePersistedName("applicant2048", "applicant2048@example.com");

        assertNull(normalized);
    }

    @Test
    void shouldKeepShortNaturalNameEvenIfItMatchesLocalPart() {
        String normalized = UserNamePolicy.normalizePersistedName("john", "john@example.com");

        assertEquals("john", normalized);
    }

    @Test
    void shouldDropDotSeparatedEmailLocalPartFallback() {
        String normalized = UserNamePolicy.normalizePersistedName("alex.silva", "alex.silva@example.com");

        assertNull(normalized);
    }
}
