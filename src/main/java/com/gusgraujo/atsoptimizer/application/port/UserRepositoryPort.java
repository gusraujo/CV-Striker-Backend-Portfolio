package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.subscription.SubscriptionState;

import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    User update(User user);

    Optional<User> findById(String id);

    Optional<User> findByExternalId(String externalId);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    long countAll();

    long countActive();

    int getCvVariantLimit(String userId);

    Optional<SubscriptionState> findSubscriptionState(String userId);

    Optional<SubscriptionState> findSubscriptionStateBySubscriptionId(String stripeSubscriptionId);

    Optional<MonthlyAiUsage> findMonthlyAiUsage(String userId);

    boolean consumeMonthlyResumeAiImprovement(String userId, int limit);

    void activateProSubscription(
            String userId,
            String stripeSubscriptionId,
            String stripeProductId,
            String stripePriceId,
            String status,
            java.time.Instant currentPeriodEnd,
            boolean cancelAtPeriodEnd,
            java.time.Instant graceUntil,
            int cvVariantLimit
    );

    void updateSubscriptionStatus(
            String stripeSubscriptionId,
            String stripeProductId,
            String stripePriceId,
            String status,
            java.time.Instant currentPeriodEnd,
            boolean cancelAtPeriodEnd,
            java.time.Instant graceUntil,
            java.time.Instant lastPaymentFailedAt,
            int cvVariantLimit
    );

    void deactivateSubscription(String stripeSubscriptionId, String status);

    record MonthlyAiUsage(int used, java.time.Instant resetAt) {}
}
