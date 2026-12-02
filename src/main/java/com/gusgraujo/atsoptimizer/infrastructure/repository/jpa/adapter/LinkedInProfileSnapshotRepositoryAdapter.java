package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.LinkedInProfileSnapshotJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.LinkedInSnapshotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LinkedInProfileSnapshotRepositoryAdapter implements LinkedInProfileSnapshotRepositoryPort {

    private final LinkedInProfileSnapshotJpaRepository jpaRepository;
    private final LinkedInSnapshotMapper mapper;

    @Override
    public LinkedInProfileSnapshot save(LinkedInProfileSnapshot snapshot) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(snapshot)));
    }

    @Override
    public Optional<LinkedInProfileSnapshot> findLatestByUserId(String userId) {
        return jpaRepository.findLatestByUserId(userId).map(mapper::toDomain);
    }

    @Override
    public Optional<LinkedInProfileSnapshot> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }
}
