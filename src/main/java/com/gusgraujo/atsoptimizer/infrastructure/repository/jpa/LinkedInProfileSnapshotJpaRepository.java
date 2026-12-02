package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.LinkedInProfileSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface LinkedInProfileSnapshotJpaRepository extends JpaRepository<LinkedInProfileSnapshotEntity, String> {

    @Query("SELECT e FROM LinkedInProfileSnapshotEntity e WHERE e.userId = :userId ORDER BY e.createdAt DESC LIMIT 1")
    Optional<LinkedInProfileSnapshotEntity> findLatestByUserId(String userId);
}
