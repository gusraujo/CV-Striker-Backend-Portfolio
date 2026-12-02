package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.ResumeTranslationRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.ResumeTranslationJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeTranslationEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.ResumeTranslationEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ResumeTranslationRepositoryAdapter implements ResumeTranslationRepositoryPort {

    private final ResumeTranslationJpaRepository jpaRepository;
    private final ResumeTranslationEntityMapper mapper;

    @Override
    public ResumeTranslation save(ResumeTranslation translation) {
        ResumeTranslationEntity entity = mapper.toEntity(translation);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public ResumeTranslation update(ResumeTranslation translation) {
        ResumeTranslationEntity entity = jpaRepository
                .findByMatchIdAndTargetLanguage(translation.matchId(), translation.targetLanguage())
                .orElseGet(() -> mapper.toEntity(translation));
        mapper.updateEntityFromDomain(translation, entity);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ResumeTranslation> findByMatchIdAndTargetLanguage(String matchId, String targetLanguage) {
        return jpaRepository.findByMatchIdAndTargetLanguage(matchId, targetLanguage).map(mapper::toDomain);
    }
}
