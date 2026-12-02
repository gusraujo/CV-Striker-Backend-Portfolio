package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.CvProfileJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CvProfileEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.CvProfileEntityMapper;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CvProfileRepositoryAdapter implements CvProfileRepositoryPort {

    private final CvProfileJpaRepository jpaRepository;
    private final CvProfileEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CvProfile> findAllByUserId(String userId, boolean includeArchived) {
        List<CvProfileEntity> entities = includeArchived
            ? jpaRepository.findAllByUserIdOrderByUpdatedAtDesc(userId)
            : jpaRepository.findAllByUserIdAndArchivedAtIsNullOrderByUpdatedAtDesc(userId);

        return entities.stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CvProfile> findTop10ActiveByUserId(String userId) {
        return jpaRepository.findTop10ByUserIdAndArchivedAtIsNullOrderByUpdatedAtDesc(userId)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CvProfile> findTop10ByUserId(String userId) {
        return jpaRepository.findTop10ByUserIdOrderByUpdatedAtDesc(userId)
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveByUserId(String userId) {
        return jpaRepository.countByUserIdAndArchivedAtIsNull(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveByUserIdAndType(String userId, CvProfileType type) {
        return jpaRepository.countByUserIdAndProfileTypeAndArchivedAtIsNull(userId, type);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CvProfile> findActiveBaseByUserId(String userId) {
        return jpaRepository.findFirstByUserIdAndProfileTypeAndArchivedAtIsNull(userId, CvProfileType.BASE)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CvProfile> findBySourceResumeId(String sourceResumeId) {
        return jpaRepository.findBySourceResumeId(sourceResumeId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CvProfile> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public CvProfile save(CvProfile profile) {
        return mapper.toDomain(jpaRepository.saveAndFlush(mapper.toEntity(profile)));
    }

    @Override
    @Transactional
    public CvProfile update(CvProfile profile) {
        CvProfileEntity entity = jpaRepository.findById(profile.id()).orElseThrow();
        mapper.apply(profile, entity);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional
    public void flush() {
        jpaRepository.flush();
    }

    @Override
    @Transactional
    public void clearPrimaryForUser(String userId) {
        jpaRepository.clearPrimaryForUser(userId);
    }

    @Override
    @Transactional
    public void touchLastUsedAt(String id, Instant lastUsedAt) {
        jpaRepository.touchLastUsedAt(id, lastUsedAt);
    }
}
