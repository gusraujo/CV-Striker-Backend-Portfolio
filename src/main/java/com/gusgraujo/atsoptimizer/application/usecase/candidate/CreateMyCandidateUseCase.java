package com.gusgraujo.atsoptimizer.application.usecase.candidate;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateMyCandidateUseCase {

    private final CandidateRepositoryPort candidateRepository;

    @Transactional
    public Candidate execute(Candidate candidate, User user) {
        Candidate withOwner = new Candidate(
                null,
                candidate.personalInfo(),
                candidate.summary(),
                candidate.skills(),
                candidate.experiences(),
                candidate.education(),
                candidate.certifications(),
                candidate.awards(),
                candidate.languages(),
                candidate.projects(),
                user.id(),
                null,
                null,
                candidate.rawCvText(),
                candidate.label()
        );

        return candidateRepository.save(withOwner);
    }
}