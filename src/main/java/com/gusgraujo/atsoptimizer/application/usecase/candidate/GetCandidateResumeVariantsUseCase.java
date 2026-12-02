package com.gusgraujo.atsoptimizer.application.usecase.candidate;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetCandidateResumeVariantsUseCase {

    private final ResumeVariantRepositoryPort variantRepository;
    private final MatchRecordRepositoryPort matchRecordRepository;

    public List<ResumeVariantSummaryResponse> execute(String candidateId) {
        return variantRepository.findByCandidateId(candidateId).stream()
                .map(variant -> toSummary(variant))
                .toList();
    }

    private ResumeVariantSummaryResponse toSummary(ResumeVariant variant) {
        Optional<MatchRecord> matchOpt = matchRecordRepository.findById(variant.matchId());
        String jobTitle = matchOpt.map(MatchRecord::jobTitle).orElse(null);
        String companyName = matchOpt.map(MatchRecord::companyName).orElse(null);
        int overallScore = matchOpt.map(m -> m.result().overallScore()).orElse(0);
        int atsScore = matchOpt.map(m -> m.result().atsScore()).orElse(0);
        return new ResumeVariantSummaryResponse(
                variant.id(),
                variant.matchId(),
                variant.candidateId(),
                jobTitle,
                companyName,
                overallScore,
                atsScore,
                variant.updatedAt()
        );
    }
}
