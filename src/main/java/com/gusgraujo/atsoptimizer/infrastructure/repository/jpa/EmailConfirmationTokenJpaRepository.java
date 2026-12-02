package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.EmailConfirmationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface EmailConfirmationTokenJpaRepository extends JpaRepository<EmailConfirmationTokenEntity, String> {

    Optional<EmailConfirmationTokenEntity> findByToken(String token);

    @Modifying
    @Query("UPDATE EmailConfirmationTokenEntity t SET t.used = true WHERE t.token = :token")
    void markUsed(@Param("token") String token);

    @Modifying
    @Query("DELETE FROM EmailConfirmationTokenEntity t WHERE t.userId = :userId AND (t.expiresAt < :now OR t.used = true)")
    void deleteExpiredOrUsedByUserId(@Param("userId") String userId, @Param("now") Instant now);
}
