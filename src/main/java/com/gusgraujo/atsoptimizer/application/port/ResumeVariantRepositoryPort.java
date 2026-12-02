package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;

import java.util.List;
import java.util.Optional;

public interface ResumeVariantRepositoryPort {

    ResumeVariant save(ResumeVariant variant);

    ResumeVariant update(ResumeVariant variant);

    Optional<ResumeVariant> findByMatchId(String matchId);

    List<ResumeVariant> findByCandidateId(String candidateId);
}
