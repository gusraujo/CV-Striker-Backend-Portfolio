package com.gusgraujo.atsoptimizer.application.usecase.candidate;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.CandidateNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteMyCandidateUseCase {

    private final CandidateRepositoryPort candidateRepository;

    @Transactional
    public void execute(String candidateId, String userId) {
        candidateRepository.findById(candidateId)
                .filter(c -> userId.equals(c.userId()))
                .orElseThrow(() -> new ForbiddenException("Candidate does not belong to user"));
        candidateRepository.deleteById(candidateId);
    }
}
