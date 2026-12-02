package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, String> {

    Optional<UserEntity> findByExternalId(String externalId);

    Optional<UserEntity> findByEmail(String email);

    long countByActiveTrue();

    @Query(value = """
            SELECT CASE
                WHEN subscription_status = 'PAST_DUE'
                     AND subscription_grace_until IS NOT NULL
                     AND subscription_grace_until <= CURRENT_TIMESTAMP
                THEN 1
                ELSE cv_variant_limit
            END
            FROM users
            WHERE id = :userId
            """, nativeQuery = true)
    Integer findCvVariantLimitById(@Param("userId") String userId);

    @Query(value = """
            SELECT subscription_tier AS tier,
                   subscription_status AS status,
                   stripe_subscription_id AS subscriptionId,
                   stripe_product_id AS productId,
                   stripe_price_id AS priceId,
                   subscription_current_period_end AS currentPeriodEnd,
                   subscription_cancel_at_period_end AS cancelAtPeriodEnd,
                   subscription_grace_until AS graceUntil,
                   subscription_last_payment_failed_at AS lastPaymentFailedAt
            FROM users
            WHERE id = :userId
            """, nativeQuery = true)
    Optional<SubscriptionStateProjection> findSubscriptionStateById(@Param("userId") String userId);

    @Query(value = """
            SELECT subscription_tier AS tier,
                   subscription_status AS status,
                   stripe_subscription_id AS subscriptionId,
                   stripe_product_id AS productId,
                   stripe_price_id AS priceId,
                   subscription_current_period_end AS currentPeriodEnd,
                   subscription_cancel_at_period_end AS cancelAtPeriodEnd,
                   subscription_grace_until AS graceUntil,
                   subscription_last_payment_failed_at AS lastPaymentFailedAt
            FROM users
            WHERE stripe_subscription_id = :stripeSubscriptionId
            """, nativeQuery = true)
    Optional<SubscriptionStateProjection> findSubscriptionStateBySubscriptionId(
            @Param("stripeSubscriptionId") String stripeSubscriptionId
    );

    @Query(value = """
            SELECT resume_ai_improvements_used AS used,
                   resume_ai_improvements_reset_at AS resetAt
            FROM users
            WHERE id = :userId
            """, nativeQuery = true)
    Optional<MonthlyAiUsageProjection> findMonthlyAiUsageById(@Param("userId") String userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE users
            SET resume_ai_improvements_used =
                    CASE
                        WHEN resume_ai_improvements_reset_at IS NULL
                             OR resume_ai_improvements_reset_at <= CURRENT_TIMESTAMP
                        THEN 1
                        ELSE resume_ai_improvements_used + 1
                    END,
                resume_ai_improvements_reset_at =
                    CASE
                        WHEN resume_ai_improvements_reset_at IS NULL
                             OR resume_ai_improvements_reset_at <= CURRENT_TIMESTAMP
                        THEN CURRENT_TIMESTAMP + INTERVAL '1 month'
                        ELSE resume_ai_improvements_reset_at
                    END
            WHERE id = :userId
              AND CASE
                    WHEN resume_ai_improvements_reset_at IS NULL
                         OR resume_ai_improvements_reset_at <= CURRENT_TIMESTAMP
                    THEN 0
                    ELSE resume_ai_improvements_used
                  END < :limit
            """, nativeQuery = true)
    int consumeMonthlyResumeAiImprovement(@Param("userId") String userId, @Param("limit") int limit);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE users
            SET subscription_tier = 'PRO',
                subscription_status = :status,
                stripe_subscription_id = :stripeSubscriptionId,
                stripe_product_id = :stripeProductId,
                stripe_price_id = :stripePriceId,
                subscription_current_period_end = :currentPeriodEnd,
                subscription_cancel_at_period_end = :cancelAtPeriodEnd,
                subscription_grace_until = :graceUntil,
                subscription_last_payment_failed_at = NULL,
                cv_variant_limit = :cvVariantLimit
            WHERE id = :userId
            """, nativeQuery = true)
    int activateProSubscription(
            @Param("userId") String userId,
            @Param("stripeSubscriptionId") String stripeSubscriptionId,
            @Param("stripeProductId") String stripeProductId,
            @Param("stripePriceId") String stripePriceId,
            @Param("status") String status,
            @Param("currentPeriodEnd") Instant currentPeriodEnd,
            @Param("cancelAtPeriodEnd") boolean cancelAtPeriodEnd,
            @Param("graceUntil") Instant graceUntil,
            @Param("cvVariantLimit") int cvVariantLimit
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE users
            SET subscription_tier = CASE WHEN :cvVariantLimit <= 1 THEN 'FREE' ELSE 'PRO' END,
                subscription_status = :status,
                stripe_product_id = COALESCE(:stripeProductId, stripe_product_id),
                stripe_price_id = COALESCE(:stripePriceId, stripe_price_id),
                subscription_current_period_end = :currentPeriodEnd,
                subscription_cancel_at_period_end = :cancelAtPeriodEnd,
                subscription_grace_until = :graceUntil,
                subscription_last_payment_failed_at = :lastPaymentFailedAt,
                cv_variant_limit = :cvVariantLimit
            WHERE stripe_subscription_id = :stripeSubscriptionId
            """, nativeQuery = true)
    int updateSubscriptionStatus(
            @Param("stripeSubscriptionId") String stripeSubscriptionId,
            @Param("stripeProductId") String stripeProductId,
            @Param("stripePriceId") String stripePriceId,
            @Param("status") String status,
            @Param("currentPeriodEnd") Instant currentPeriodEnd,
            @Param("cancelAtPeriodEnd") boolean cancelAtPeriodEnd,
            @Param("graceUntil") Instant graceUntil,
            @Param("lastPaymentFailedAt") Instant lastPaymentFailedAt,
            @Param("cvVariantLimit") int cvVariantLimit
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE users
            SET subscription_tier = 'FREE',
                subscription_status = :status,
                subscription_cancel_at_period_end = FALSE,
                subscription_grace_until = NULL,
                cv_variant_limit = 1
            WHERE stripe_subscription_id = :stripeSubscriptionId
            """, nativeQuery = true)
    int deactivateSubscription(
            @Param("stripeSubscriptionId") String stripeSubscriptionId,
            @Param("status") String status
    );

    interface SubscriptionStateProjection {
        String getTier();
        String getStatus();
        String getSubscriptionId();
        String getProductId();
        String getPriceId();
        Instant getCurrentPeriodEnd();
        Boolean getCancelAtPeriodEnd();
        Instant getGraceUntil();
        Instant getLastPaymentFailedAt();
    }

    interface MonthlyAiUsageProjection {
        Integer getUsed();
        Instant getResetAt();
    }
}
