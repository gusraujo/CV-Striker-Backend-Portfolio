package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.EmailConfirmationTokenRepositoryPort;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.EmailConfirmationTokenJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.EmailConfirmationTokenEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmailConfirmationTokenRepositoryAdapter implements EmailConfirmationTokenRepositoryPort {

    private final EmailConfirmationTokenJpaRepository jpaRepository;

    @Override
    public void save(String userId, String token, Instant expiresAt) {
        EmailConfirmationTokenEntity entity = new EmailConfirmationTokenEntity();
        entity.setUserId(userId);
        entity.setToken(token);
        entity.setExpiresAt(expiresAt);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<TokenInfo> findByToken(String token) {
        return jpaRepository.findByToken(token)
                .map(e -> new TokenInfo(e.getUserId(), e.getExpiresAt(), e.isUsed()));
    }

    @Override
    @Transactional
    public void markUsed(String token) {
        jpaRepository.markUsed(token);
    }

    @Override
    @Transactional
    public void deleteExpiredByUserId(String userId) {
        jpaRepository.deleteExpiredOrUsedByUserId(userId, Instant.now());
    }
}
