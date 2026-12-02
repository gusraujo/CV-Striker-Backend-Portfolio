package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.LinkedInAnalysisRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.LinkedInAnalysisJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.LinkedInAnalysisMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LinkedInAnalysisRepositoryAdapter implements LinkedInAnalysisRepositoryPort {

    private final LinkedInAnalysisJpaRepository jpaRepository;
    private final LinkedInAnalysisMapper mapper;

    @Override
    public LinkedInAnalysis save(LinkedInAnalysis analysis) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(analysis)));
    }

    @Override
    public Optional<LinkedInAnalysis> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LinkedInAnalysis> findLatestByUserId(String userId) {
        return jpaRepository.findLatestByUserId(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LinkedInAnalysis> findAllByUserId(String userId) {
        return jpaRepository.findAllByUserId(userId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
