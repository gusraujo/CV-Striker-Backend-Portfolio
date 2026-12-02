package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.LinkedInAnalysisEntity;
import org.springframework.stereotype.Component;

@Component
public class LinkedInAnalysisMapper {

    public LinkedInAnalysisEntity toEntity(LinkedInAnalysis domain) {
        LinkedInAnalysisEntity e = new LinkedInAnalysisEntity();
        e.setUserId(domain.userId());
        e.setSnapshotId(domain.snapshotId());
        e.setParentAnalysisId(domain.parentAnalysisId());
        e.setResult(domain.result());
        e.setCreditTransactionId(domain.creditTransactionId());
        return e;
    }

    public LinkedInAnalysis toDomain(LinkedInAnalysisEntity e) {
        return new LinkedInAnalysis(
                e.getId(),
                e.getUserId(),
                e.getSnapshotId(),
                e.getParentAnalysisId(),
                e.getResult(),
                e.getCreditTransactionId(),
                e.getCreatedAt()
        );
    }
}
