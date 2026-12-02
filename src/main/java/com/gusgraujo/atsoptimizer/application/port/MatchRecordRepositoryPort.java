package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MatchRecordRepositoryPort {

    MatchRecord save(MatchRecord record);

    MatchRecord update(MatchRecord record);

    Optional<MatchRecord> findById(String id);

    List<MatchRecord> findByCandidateId(String candidateId);

    List<MatchRecord> findAllByUserId(String userId);

    List<MatchRecord> findByCvProfileId(String cvProfileId, int page, int size);

    void markAllStaleForCandidate(String candidateId);

    Optional<MatchRecord> findCachedMatchByResumeId(String resumeId, String jobDescriptionHash, Instant since, String pipelineVersion);

    Optional<MatchRecord> findCachedMatchByCvProfileId(String cvProfileId, String jobDescriptionHash, Instant since, String pipelineVersion);

    long countAll();

    long countByCandidateId(String candidateId);

    long countByUserId(String userId);

    long countAfterDate(java.time.Instant date);

    double averageOverallScore();
}
