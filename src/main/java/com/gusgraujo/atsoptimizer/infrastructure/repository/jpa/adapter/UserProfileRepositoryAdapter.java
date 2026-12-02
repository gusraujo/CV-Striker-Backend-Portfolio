package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.UserProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.userprofile.UserProfile;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.UserProfileJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.UserProfileEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.UserProfileMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class UserProfileRepositoryAdapter implements UserProfileRepositoryPort {

    private final UserProfileJpaRepository jpaRepository;
    private final UserProfileMapper mapper;

    public UserProfileRepositoryAdapter(
            UserProfileJpaRepository jpaRepository,
            UserProfileMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserProfile> findByUserId(String userId) {
        return jpaRepository.findByUserId(userId).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public UserProfile save(UserProfile profile) {
        UserProfileEntity entity = mapper.toEntity(profile);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional
    public UserProfile update(String userId, UserProfile profile) {
        UserProfileEntity existing = jpaRepository.findByUserId(userId)
                .orElseGet(() -> {
                    UserProfileEntity newEntity = mapper.toEntity(profile);
                    newEntity.setUserId(userId);
                    return newEntity;
                });
        mapper.updateEntityFromDomain(profile, existing);
        return mapper.toDomain(jpaRepository.save(existing));
    }
}
