package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeImprovementPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.application.service.ResumeVariantMarkdownSanitizer;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RewriteResumeVariantUseCase {

    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeVariantRepositoryPort variantRepository;
    private final ResumeImprovementPort resumeImprovementPort;
    private final PlanEntitlementService planEntitlementService;

    @Transactional
    public ResumeVariant execute(String matchId, User user) {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(user.id(), "user.id must not be null");

        planEntitlementService.consumeResumeAiImprovement(user.id());

        MatchRecord matchRecord = matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));

        ResumeVariant existing = variantRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResumeVariantNotFoundException(matchId));

        ResumeVariantData rewritten = ResumeVariantMarkdownSanitizer.sanitize(
                resumeImprovementPort.improve(existing.data(), matchRecord)
        );

        ResumeVariant updated = new ResumeVariant(
                existing.id(),
                existing.matchId(),
                existing.candidateId(),
                existing.data(),
                rewritten,
                java.time.Instant.now(),
                existing.createdAt(),
                null
        );

        return variantRepository.update(updated);
    }
}
