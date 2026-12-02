package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.subscription.SubscriptionState;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.UserJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.UserEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public User update(User user) {
        UserEntity entity = jpaRepository.findById(user.id())
                .orElseThrow(() -> new RuntimeException("User not found: " + user.id()));
        mapper.updateEntityFromDomain(user, entity);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<User> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByExternalId(String externalId) {
        return jpaRepository.findByExternalId(externalId).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countAll() {
        return jpaRepository.count();
    }

    @Override
    public long countActive() {
        return jpaRepository.countByActiveTrue();
    }

    @Override
    public int getCvVariantLimit(String userId) {
        Integer limit = jpaRepository.findCvVariantLimitById(userId);
        return limit != null ? limit : 0;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SubscriptionState> findSubscriptionState(String userId) {
        return jpaRepository.findSubscriptionStateById(userId).map(this::toSubscriptionState);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SubscriptionState> findSubscriptionStateBySubscriptionId(String stripeSubscriptionId) {
        return jpaRepository.findSubscriptionStateBySubscriptionId(stripeSubscriptionId).map(this::toSubscriptionState);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MonthlyAiUsage> findMonthlyAiUsage(String userId) {
        return jpaRepository.findMonthlyAiUsageById(userId)
                .map(usage -> new MonthlyAiUsage(usage.getUsed() == null ? 0 : usage.getUsed(), usage.getResetAt()));
    }

    @Override
    @Transactional
    public boolean consumeMonthlyResumeAiImprovement(String userId, int limit) {
        return jpaRepository.consumeMonthlyResumeAiImprovement(userId, limit) == 1;
    }

    private SubscriptionState toSubscriptionState(UserJpaRepository.SubscriptionStateProjection state) {
        return new SubscriptionState(
                state.getTier(),
                state.getStatus(),
                state.getSubscriptionId(),
                state.getProductId(),
                state.getPriceId(),
                state.getCurrentPeriodEnd(),
                Boolean.TRUE.equals(state.getCancelAtPeriodEnd()),
                state.getGraceUntil(),
                state.getLastPaymentFailedAt()
        );
    }

    @Override
    @Transactional
    public void activateProSubscription(
            String userId,
            String stripeSubscriptionId,
            String stripeProductId,
            String stripePriceId,
            String status,
            Instant currentPeriodEnd,
            boolean cancelAtPeriodEnd,
            Instant graceUntil,
            int cvVariantLimit
    ) {
        jpaRepository.activateProSubscription(userId, stripeSubscriptionId, stripeProductId, stripePriceId,
                status, currentPeriodEnd, cancelAtPeriodEnd, graceUntil, cvVariantLimit);
    }

    @Override
    @Transactional
    public void updateSubscriptionStatus(
            String stripeSubscriptionId,
            String stripeProductId,
            String stripePriceId,
            String status,
            Instant currentPeriodEnd,
            boolean cancelAtPeriodEnd,
            Instant graceUntil,
            Instant lastPaymentFailedAt,
            int cvVariantLimit
    ) {
        jpaRepository.updateSubscriptionStatus(stripeSubscriptionId, stripeProductId, stripePriceId, status,
                currentPeriodEnd, cancelAtPeriodEnd, graceUntil, lastPaymentFailedAt, cvVariantLimit);
    }

    @Override
    @Transactional
    public void deactivateSubscription(String stripeSubscriptionId, String status) {
        jpaRepository.deactivateSubscription(stripeSubscriptionId, status);
    }
}
