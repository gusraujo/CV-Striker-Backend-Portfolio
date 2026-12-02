package com.gusgraujo.atsoptimizer.application.usecase.candidate;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCandidateUseCase {

    private final CandidateRepositoryPort repository;
    private final MatchRecordRepositoryPort matchRecordRepository;

    @Transactional
    public Candidate execute(String id, Candidate candidate) {
        Candidate updated = repository.update(id, candidate);
        matchRecordRepository.markAllStaleForCandidate(id);
        return updated;
    }
}