package com.gusgraujo.atsoptimizer.application.port;

import java.util.Optional;

public interface EmailConfirmationTokenRepositoryPort {

    void save(String userId, String token, java.time.Instant expiresAt);

    Optional<TokenInfo> findByToken(String token);

    void markUsed(String token);

    void deleteExpiredByUserId(String userId);

    record TokenInfo(String userId, java.time.Instant expiresAt, boolean used) {}
}
