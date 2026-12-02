package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CvProfileEntity;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CvProfileJpaRepository extends JpaRepository<CvProfileEntity, String> {

    List<CvProfileEntity> findAllByUserIdOrderByUpdatedAtDesc(String userId);

    List<CvProfileEntity> findAllByUserIdAndArchivedAtIsNullOrderByUpdatedAtDesc(String userId);

    List<CvProfileEntity> findTop10ByUserIdAndArchivedAtIsNullOrderByUpdatedAtDesc(String userId);

    List<CvProfileEntity> findTop10ByUserIdOrderByUpdatedAtDesc(String userId);

    long countByUserIdAndArchivedAtIsNull(String userId);

    long countByUserIdAndProfileTypeAndArchivedAtIsNull(String userId, CvProfileType profileType);

    java.util.Optional<CvProfileEntity> findFirstByUserIdAndProfileTypeAndArchivedAtIsNull(
        String userId,
        CvProfileType profileType
    );

    java.util.Optional<CvProfileEntity> findBySourceResumeId(String sourceResumeId);

    @Modifying
    @Query("UPDATE CvProfileEntity c SET c.primaryProfile = false WHERE c.userId = :userId AND c.primaryProfile = true")
    void clearPrimaryForUser(@Param("userId") String userId);

    @Modifying
    @Query("UPDATE CvProfileEntity c SET c.lastUsedAt = :lastUsedAt WHERE c.id = :id")
    void touchLastUsedAt(@Param("id") String id, @Param("lastUsedAt") Instant lastUsedAt);
}
