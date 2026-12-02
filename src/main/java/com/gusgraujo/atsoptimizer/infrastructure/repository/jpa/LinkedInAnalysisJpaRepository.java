package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.LinkedInAnalysisEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LinkedInAnalysisJpaRepository extends JpaRepository<LinkedInAnalysisEntity, String> {

    @Query("SELECT e FROM LinkedInAnalysisEntity e WHERE e.userId = :userId ORDER BY e.createdAt DESC LIMIT 1")
    Optional<LinkedInAnalysisEntity> findLatestByUserId(String userId);

    @Query("SELECT e FROM LinkedInAnalysisEntity e WHERE e.userId = :userId ORDER BY e.createdAt DESC")
    List<LinkedInAnalysisEntity> findAllByUserId(String userId);
}
