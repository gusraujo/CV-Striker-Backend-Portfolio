package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInAnalysisRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.LinkedInOptimizationPort;
import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInAnalysisNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReevaluateLinkedInAnalysisUseCase {

    private final LinkedInAnalysisRepositoryPort analysisRepository;
    private final LinkedInProfileSnapshotRepositoryPort snapshotRepository;
    private final LinkedInOptimizationPort optimizationPort;
    private final PlanEntitlementService planEntitlementService;

    @Transactional
    public LinkedInAnalysis execute(String userId) {
        planEntitlementService.requirePro(userId, "Otimizar LinkedIn");

        LinkedInAnalysis latest = analysisRepository.findLatestByUserId(userId)
                .orElseThrow(() -> new LinkedInAnalysisNotFoundException(
                        "Nenhuma analise encontrada para o usuario: " + userId));
        LinkedInProfileSnapshot snapshot = snapshotRepository.findLatestByUserId(userId)
                .orElseThrow(() -> new LinkedInProfileNotFoundException(userId));

        LinkedInAnalysisResult result = optimizationPort.analyze(snapshot.rawText());
        LinkedInAnalysis reevaluation = new LinkedInAnalysis(
                null, userId, snapshot.id(), latest.id(), result, null, null
        );

        return analysisRepository.save(reevaluation);
    }
}
