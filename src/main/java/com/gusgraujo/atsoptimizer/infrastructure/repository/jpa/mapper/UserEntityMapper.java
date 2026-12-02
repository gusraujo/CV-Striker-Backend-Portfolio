package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserEntityMapper {

    public UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity();
        entity.setExternalId(user.externalId());
        entity.setEmail(user.email());
        entity.setName(user.name());
        entity.setRole(user.role());
        entity.setActive(user.active());
        entity.setPasswordHash(user.passwordHash());
        entity.setStripeCustomerId(user.stripeCustomerId());
        entity.setCredits(user.credits());
        return entity;
    }

    public User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getExternalId(),
                entity.getEmail(),
                entity.getName(),
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getPasswordHash(),
                entity.getStripeCustomerId(),
                entity.getCredits()
        );
    }

    public void updateEntityFromDomain(User user, UserEntity entity) {
        entity.setEmail(user.email());
        entity.setName(user.name());
        entity.setRole(user.role());
        entity.setActive(user.active());
        entity.setStripeCustomerId(user.stripeCustomerId());
        entity.setCredits(user.credits());
    }
}
