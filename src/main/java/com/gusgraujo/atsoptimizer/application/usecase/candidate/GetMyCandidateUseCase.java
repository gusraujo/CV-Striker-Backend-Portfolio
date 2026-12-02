package com.gusgraujo.atsoptimizer.application.usecase.candidate;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetMyCandidateUseCase {

    private final CandidateRepositoryPort candidateRepository;

    public Optional<Candidate> execute(String candidateId) {
        if (candidateId == null) return Optional.empty();
        return candidateRepository.findById(candidateId);
    }
}