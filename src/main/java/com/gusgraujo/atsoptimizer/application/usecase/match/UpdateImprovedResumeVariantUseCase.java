package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateImprovedResumeVariantUseCase {

    private final ResumeVariantRepositoryPort variantRepository;

    public ResumeVariant execute(String matchId, ResumeVariantData newImprovedData) {
        ResumeVariant existing = variantRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResumeVariantNotFoundException(matchId));

        ResumeVariant updated = new ResumeVariant(
                existing.id(),
                existing.matchId(),
                existing.candidateId(),
                existing.data(),
                newImprovedData,
                existing.improvedAt(),
                existing.createdAt(),
                null
        );

        return variantRepository.update(updated);
    }
}
