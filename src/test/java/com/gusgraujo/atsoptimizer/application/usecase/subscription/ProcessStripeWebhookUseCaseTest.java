package com.gusgraujo.atsoptimizer.application.usecase.subscription;

import com.gusgraujo.atsoptimizer.application.port.CreditPackageRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.CreditTransactionRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProcessStripeWebhookUseCaseTest {

    private final UserRepositoryPort userRepository = mock(UserRepositoryPort.class);
    private final StripeService stripeService = mock(StripeService.class);
    private final MetricsService metricsService = mock(MetricsService.class);
    private ProcessStripeWebhookUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProcessStripeWebhookUseCase(
                userRepository,
                mock(CreditPackageRepositoryPort.class),
                mock(CreditTransactionRepositoryPort.class),
                stripeService,
                mock(ActivityTrackingService.class),
                metricsService
        );
    }

    @Test
    void activatesProOnlyAfterValidatingConfiguredSubscription() {
        StripeService.WebhookEvent event = event(
                "checkout.session.completed", "user-1", "sub_1", "paid",
                "subscription", "pro", null, null, null
        );
        StripeService.SubscriptionSnapshot snapshot = new StripeService.SubscriptionSnapshot(
                "sub_1", "active", 2_000_000_000L, "prod_pro", "price_monthly", false
        );
        when(stripeService.retrieveSubscriptionSnapshot("sub_1")).thenReturn(snapshot);

        useCase.execute(event);

        verify(stripeService).validateProMonthlySubscription(snapshot);
        verify(userRepository).activateProSubscription(
                eq("user-1"), eq("sub_1"), eq("prod_pro"), eq("price_monthly"), eq("ACTIVE"),
                any(), eq(false), isNull(), eq(5)
        );
    }

    @Test
    void keepsProAccessDuringPaymentFailureGracePeriod() {
        StripeService.WebhookEvent event = event(
                "invoice.payment_failed", null, "sub_1", null,
                null, null, "past_due", "prod_pro", "price_monthly"
        );

        useCase.execute(event);

        verify(userRepository).updateSubscriptionStatus(
                eq("sub_1"), eq("prod_pro"), eq("price_monthly"), eq("PAST_DUE"),
                any(), eq(false), any(), any(), eq(5)
        );
        verify(metricsService).recordSubscriptionEvent("invoice.payment_failed", "processed");
    }

    @Test
    void revokesAccessWhenSubscriptionIsDeleted() {
        StripeService.WebhookEvent event = event(
                "customer.subscription.deleted", null, "sub_1", null,
                null, null, "canceled", "prod_pro", "price_monthly"
        );

        useCase.execute(event);

        verify(userRepository).updateSubscriptionStatus(
                eq("sub_1"), eq("prod_pro"), eq("price_monthly"), eq("CANCELED"),
                any(), eq(false), isNull(), isNull(), eq(1)
        );
        verify(metricsService).recordSubscriptionEvent("customer.subscription.deleted", "access_revoked");
    }

    private StripeService.WebhookEvent event(
            String type,
            String userId,
            String subscriptionId,
            String paymentStatus,
            String purchaseType,
            String plan,
            String subscriptionStatus,
            String productId,
            String priceId
    ) {
        return new StripeService.WebhookEvent(
                "evt_1", type, "cs_1", userId, null, null, paymentStatus, purchaseType, plan,
                subscriptionId, subscriptionStatus, 2_000_000_000L, productId, priceId, false
        );
    }
}
