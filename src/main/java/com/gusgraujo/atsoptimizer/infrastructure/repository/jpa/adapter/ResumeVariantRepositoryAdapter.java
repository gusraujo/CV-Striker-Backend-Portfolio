package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeVariantNotFoundException;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.ResumeVariantJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeVariantEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.ResumeVariantEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ResumeVariantRepositoryAdapter implements ResumeVariantRepositoryPort {

    private final ResumeVariantJpaRepository jpaRepository;
    private final ResumeVariantEntityMapper mapper;

    @Override
    public ResumeVariant save(ResumeVariant variant) {
        ResumeVariantEntity entity = mapper.toEntity(variant);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public ResumeVariant update(ResumeVariant variant) {
        ResumeVariantEntity entity = jpaRepository.findByMatchId(variant.matchId())
                .orElseThrow(() -> new ResumeVariantNotFoundException(variant.matchId()));
        mapper.updateEntityFromDomain(variant, entity);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ResumeVariant> findByMatchId(String matchId) {
        return jpaRepository.findByMatchId(matchId).map(mapper::toDomain);
    }

    @Override
    public List<ResumeVariant> findByCandidateId(String candidateId) {
        return jpaRepository.findByCandidateId(candidateId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
