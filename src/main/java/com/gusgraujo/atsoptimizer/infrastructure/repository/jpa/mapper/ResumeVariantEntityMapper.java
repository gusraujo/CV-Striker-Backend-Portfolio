package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeVariantEntity;
import org.springframework.stereotype.Component;

@Component
public class ResumeVariantEntityMapper {

    public ResumeVariantEntity toEntity(ResumeVariant variant) {
        ResumeVariantEntity entity = new ResumeVariantEntity();
        entity.setMatchId(variant.matchId());
        entity.setCandidateId(variant.candidateId());
        entity.setData(variant.data());
        return entity;
    }

    public ResumeVariant toDomain(ResumeVariantEntity entity) {
        return new ResumeVariant(
                entity.getId(),
                entity.getMatchId(),
                entity.getCandidateId(),
                entity.getData(),
                entity.getImprovedData(),
                entity.getImprovedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public void updateEntityFromDomain(ResumeVariant variant, ResumeVariantEntity entity) {
        entity.setData(variant.data());
        entity.setImprovedData(variant.improvedData());
        entity.setImprovedAt(variant.improvedAt());
    }
}
