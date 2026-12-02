package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.MatchRecordEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MatchRecordJpaRepository extends JpaRepository<MatchRecordEntity, String> {

    List<MatchRecordEntity> findByCandidateId(String candidateId);

    List<MatchRecordEntity> findByCvProfileIdOrderByCreatedAtDesc(String cvProfileId, Pageable pageable);

    @Query(value = """
        SELECT m.* FROM match_records m
        JOIN resumes r ON m.resume_id = r.id AND r.user_id = :userId
        UNION
        SELECT m.* FROM match_records m
        JOIN candidates c ON m.candidate_id = c.id AND c.user_id = :userId
        UNION
        SELECT m.* FROM match_records m
        JOIN cv_profiles cv ON m.cv_profile_id = cv.id AND cv.user_id = :userId
        ORDER BY created_at DESC
        """, nativeQuery = true)
    List<MatchRecordEntity> findAllByUserId(@Param("userId") String userId);

    @Modifying
    @Query(value = "UPDATE match_records SET status = 'STALE' WHERE candidate_id = :candidateId AND status = 'CURRENT'", nativeQuery = true)
    void markAllStaleForCandidate(@Param("candidateId") String candidateId);

    @Query(value = """
        SELECT * FROM match_records
        WHERE resume_id = :resumeId
          AND job_description_hash = :hash
          AND created_at > :since
          AND status = 'CURRENT'
          AND pipeline_version = :pipelineVersion
        ORDER BY created_at DESC LIMIT 1
        """, nativeQuery = true)
    Optional<MatchRecordEntity> findCachedMatchByResumeId(
            @Param("resumeId") String resumeId,
            @Param("hash") String hash,
            @Param("since") Instant since,
            @Param("pipelineVersion") String pipelineVersion);

    @Query(value = """
        SELECT * FROM match_records
        WHERE cv_profile_id = :cvProfileId
          AND job_description_hash = :hash
          AND created_at > :since
          AND status = 'CURRENT'
          AND pipeline_version = :pipelineVersion
        ORDER BY created_at DESC LIMIT 1
        """, nativeQuery = true)
    Optional<MatchRecordEntity> findCachedMatchByCvProfileId(
            @Param("cvProfileId") String cvProfileId,
            @Param("hash") String hash,
            @Param("since") Instant since,
            @Param("pipelineVersion") String pipelineVersion);

    long countByCandidateId(String candidateId);

    @Query(value = """
        SELECT COUNT(*) FROM match_records m
        WHERE (m.resume_id IN (SELECT id FROM resumes WHERE user_id = :userId))
           OR (m.candidate_id IN (SELECT id FROM candidates WHERE user_id = :userId))
           OR (m.cv_profile_id IN (SELECT id FROM cv_profiles WHERE user_id = :userId))
        """, nativeQuery = true)
    long countByUserId(@Param("userId") String userId);

    long countByCreatedAtAfter(java.time.Instant date);

    @Query("SELECT COALESCE(AVG(m.overallScore), 0.0) FROM MatchRecordEntity m")
    double averageOverallScore();
}
