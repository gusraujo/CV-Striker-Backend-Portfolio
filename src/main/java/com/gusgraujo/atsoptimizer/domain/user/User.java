package com.gusgraujo.atsoptimizer.domain.user;

import java.time.Instant;

public record User(
        String id,
        String externalId,
        String email,
        String name,
        UserRole role,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        String passwordHash,
        String stripeCustomerId,
        int credits
) {

    public static User createNew(String email, String name, String passwordHash) {
        return new User(null, email, email, name, UserRole.USER, false,
                Instant.now(), Instant.now(), passwordHash, null, 3);
    }

    public static User createFromOAuth(String externalId, String email, String name, UserRole role) {
        return new User(null, externalId, email, name,
                role != null ? role : UserRole.USER, true,
                Instant.now(), Instant.now(), null, null, 3);
    }

    public User withActive(boolean active) {
        return new User(id, externalId, email, name, role, active, createdAt, updatedAt,
                passwordHash, stripeCustomerId, credits);
    }

    public User withCredits(int credits) {
        return new User(id, externalId, email, name, role, active, createdAt, updatedAt,
                passwordHash, stripeCustomerId, credits);
    }

    public User withName(String name) {
        return new User(id, externalId, email, name, role, active, createdAt, updatedAt,
                passwordHash, stripeCustomerId, credits);
    }

    public User withStripeCustomerId(String stripeCustomerId) {
        return new User(id, externalId, email, name, role, active, createdAt, updatedAt,
                passwordHash, stripeCustomerId, credits);
    }
}
