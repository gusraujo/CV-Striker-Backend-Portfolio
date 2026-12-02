// ...existing code...
package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface CandidateRepositoryPort {

    /**
     * Persist a candidate and return its generated id.
     */
    Candidate save(Candidate candidate);

    Optional<Candidate> findById(String id);

    /**
     * Return a map of id -> candidate for all stored candidates.
     */
    Map<String, Candidate> findAll();

    void deleteById(String id);

    Candidate update(String id, Candidate candidate);

    List<Candidate> findAllByUserId(String userId);

    long countAll();
}
