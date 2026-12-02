package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeImprovementPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ResumeVariantMarkdownSanitizer;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ImproveResumeVariantUseCase {

    private final MatchRecordRepositoryPort matchRecordRepository;
    private final ResumeVariantRepositoryPort variantRepository;
    private final ResumeImprovementPort resumeImprovementPort;
    private final PlanEntitlementService planEntitlementService;

    @Transactional
    public ResumeVariant execute(String matchId, String userId) {
        return execute(matchId, userId, false);
    }

    @Transactional
    public ResumeVariant execute(String matchId, String userId, boolean regenerate) {
        MatchRecord matchRecord = matchRecordRepository.findById(matchId)
                .orElseThrow(() -> new MatchRecordNotFoundException(matchId));

        ResumeVariant existing = variantRepository.findByMatchId(matchId)
                .orElseThrow(() -> new ResumeVariantNotFoundException(matchId));

        // Cache: melhoria já gerada e sem pedido explícito de regeração → devolve
        // o que existe sem consumir cota. Evita que reabrir/recarregar um resultado
        // já melhorado gaste do limite mensal de melhorias com IA.
        if (!regenerate && existing.improvedData() != null) {
            return existing;
        }

        planEntitlementService.consumeResumeAiImprovement(userId);

        ResumeVariantData improved = ResumeVariantMarkdownSanitizer.sanitize(
                resumeImprovementPort.improve(existing.data(), matchRecord)
        );

        ResumeVariant updated = new ResumeVariant(
                existing.id(),
                existing.matchId(),
                existing.candidateId(),
                existing.data(),
                improved,
                java.time.Instant.now(),
                existing.createdAt(),
                null
        );

        return variantRepository.update(updated);
    }
}
