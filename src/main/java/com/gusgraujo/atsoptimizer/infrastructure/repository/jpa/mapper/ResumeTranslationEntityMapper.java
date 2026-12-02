package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeTranslationEntity;
import org.springframework.stereotype.Component;

@Component
public class ResumeTranslationEntityMapper {

    public ResumeTranslationEntity toEntity(ResumeTranslation translation) {
        ResumeTranslationEntity entity = new ResumeTranslationEntity();
        entity.setMatchId(translation.matchId());
        entity.setTargetLanguage(translation.targetLanguage());
        entity.setData(translation.data());
        return entity;
    }

    public ResumeTranslation toDomain(ResumeTranslationEntity entity) {
        return new ResumeTranslation(
                entity.getId(),
                entity.getMatchId(),
                entity.getTargetLanguage(),
                entity.getData(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public void updateEntityFromDomain(ResumeTranslation translation, ResumeTranslationEntity entity) {
        entity.setTargetLanguage(translation.targetLanguage());
        entity.setData(translation.data());
    }
}
