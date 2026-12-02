package com.gusgraujo.atsoptimizer.application.usecase.candidate;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListMyCandidatesUseCase {

    private final CandidateRepositoryPort candidateRepository;

    public List<Candidate> execute(String userId) {
        return candidateRepository.findAllByUserId(userId);
    }
}
