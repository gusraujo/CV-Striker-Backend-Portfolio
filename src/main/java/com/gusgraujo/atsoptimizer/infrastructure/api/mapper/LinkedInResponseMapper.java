package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInAnalysisResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInAnalysisSummaryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInSnapshotResponse;
import org.springframework.stereotype.Component;

@Component
public class LinkedInResponseMapper {

    public LinkedInSnapshotResponse toSnapshotResponse(LinkedInProfileSnapshot snapshot) {
        return new LinkedInSnapshotResponse(
                snapshot.id(),
                snapshot.profileUrl(),
                snapshot.source().name(),
                snapshot.rawText() != null ? snapshot.rawText().length() : 0,
                snapshot.rawText(),
                snapshot.createdAt(),
                snapshot.updatedAt()
        );
    }

    public LinkedInAnalysisResponse toAnalysisResponse(LinkedInAnalysis analysis) {
        return new LinkedInAnalysisResponse(
                analysis.id(),
                analysis.snapshotId(),
                analysis.parentAnalysisId(),
                analysis.isReevaluation(),
                analysis.result(),
                analysis.createdAt()
        );
    }

    public LinkedInAnalysisSummaryResponse toSummaryResponse(LinkedInAnalysis analysis) {
        return new LinkedInAnalysisSummaryResponse(
                analysis.id(),
                analysis.snapshotId(),
                analysis.parentAnalysisId(),
                analysis.isReevaluation(),
                analysis.result().overallScore(),
                analysis.result().discoverabilityScore(),
                analysis.result().positioningScore(),
                analysis.result().completenessScore(),
                analysis.createdAt()
        );
    }
}
