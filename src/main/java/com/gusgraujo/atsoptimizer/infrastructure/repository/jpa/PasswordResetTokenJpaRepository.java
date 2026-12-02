package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetTokenEntity, String> {

    Optional<PasswordResetTokenEntity> findByToken(String token);

    @Modifying
    @Query("UPDATE PasswordResetTokenEntity t SET t.used = true WHERE t.token = :token")
    void markUsed(@Param("token") String token);

    @Modifying
    @Query("DELETE FROM PasswordResetTokenEntity t WHERE t.userId = :userId AND (t.expiresAt < :now OR t.used = true)")
    void deleteExpiredOrUsedByUserId(@Param("userId") String userId, @Param("now") Instant now);
}
