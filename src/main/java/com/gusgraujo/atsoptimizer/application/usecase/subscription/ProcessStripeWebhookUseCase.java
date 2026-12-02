package com.gusgraujo.atsoptimizer.application.usecase.subscription;

import com.gusgraujo.atsoptimizer.application.port.CreditPackageRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.CreditTransactionRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;
import com.gusgraujo.atsoptimizer.domain.credits.CreditTransaction;
import com.gusgraujo.atsoptimizer.domain.credits.TransactionType;
import com.gusgraujo.atsoptimizer.domain.exception.StripeIntegrationException;
import com.gusgraujo.atsoptimizer.domain.subscription.SubscriptionState;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessStripeWebhookUseCase {

    private static final int PRO_MONTHLY_VARIANT_LIMIT = 5;
    private static final int FREE_VARIANT_LIMIT = 1;
    private static final int PAYMENT_FAILURE_GRACE_DAYS = 3;
    private static final Set<String> SUBSCRIPTION_EVENTS = Set.of(
            "customer.subscription.created",
            "customer.subscription.updated",
            "customer.subscription.deleted",
            "customer.subscription.paused",
            "customer.subscription.resumed",
            "invoice.paid",
            "invoice.payment_failed"
    );

    private final UserRepositoryPort userRepository;
    private final CreditPackageRepositoryPort creditPackageRepository;
    private final CreditTransactionRepositoryPort creditTransactionRepository;
    private final StripeService stripeService;
    private final ActivityTrackingService activityTrackingService;
    private final MetricsService metricsService;

    @Transactional
    public void execute(StripeService.WebhookEvent event) {
        if (SUBSCRIPTION_EVENTS.contains(event.type())) {
            handleSubscriptionEvent(event);
            return;
        }
        if ("checkout.session.completed".equals(event.type())) {
            handleCheckoutCompleted(event);
            return;
        }
        log.debug("Ignoring Stripe event: {}", event.type());
    }

    private void handleCheckoutCompleted(StripeService.WebhookEvent event) {
        if (event.paymentStatus() == null) {
            throw new StripeIntegrationException("handleWebhook",
                    "NULL_PAYMENT_STATUS: checkout.session.completed arrived with null paymentStatus. sessionId=" + event.sessionId());
        }
        if (!"paid".equals(event.paymentStatus())) {
            log.warn("checkout.session.completed paymentStatus={} (not paid). sessionId={}. Skipping.",
                    event.paymentStatus(), event.sessionId());
            return;
        }
        if (event.userId() == null) {
            throw new StripeIntegrationException("handleWebhook",
                    "MISSING_USER_ID: checkout.session.completed missing userId in metadata. sessionId=" + event.sessionId());
        }
        if (isProSubscriptionCheckout(event)) {
            StripeService.SubscriptionSnapshot snapshot = requireExpectedSubscription(event);
            userRepository.activateProSubscription(
                    event.userId(),
                    snapshot.subscriptionId(),
                    snapshot.productId(),
                    snapshot.priceId(),
                    normalizeStatus(snapshot.status()),
                    toInstant(snapshot.currentPeriodEnd()),
                    snapshot.cancelAtPeriodEnd(),
                    null,
                    PRO_MONTHLY_VARIANT_LIMIT
            );
            metricsService.recordSubscriptionEvent("checkout_completed", "success");
            return;
        }
        handleCreditCheckout(event);
    }

    private void handleSubscriptionEvent(StripeService.WebhookEvent event) {
        StripeService.SubscriptionSnapshot snapshot = requireExpectedSubscription(event);
        String status = normalizeStatus(snapshot.status());

        if ("customer.subscription.deleted".equals(event.type())
                || "customer.subscription.paused".equals(event.type())
                || "CANCELED".equals(status)
                || "UNPAID".equals(status)) {
            userRepository.updateSubscriptionStatus(
                    snapshot.subscriptionId(), snapshot.productId(), snapshot.priceId(), status,
                    toInstant(snapshot.currentPeriodEnd()), snapshot.cancelAtPeriodEnd(),
                    null, null, FREE_VARIANT_LIMIT
            );
            metricsService.recordSubscriptionEvent(event.type(), "access_revoked");
            return;
        }

        if (event.userId() != null && isActive(status)) {
            userRepository.activateProSubscription(
                    event.userId(), snapshot.subscriptionId(), snapshot.productId(), snapshot.priceId(), status,
                    toInstant(snapshot.currentPeriodEnd()), snapshot.cancelAtPeriodEnd(), null,
                    PRO_MONTHLY_VARIANT_LIMIT
            );
            metricsService.recordSubscriptionEvent(event.type(), "activated");
            return;
        }

        Instant paymentFailedAt = null;
        Instant graceUntil = null;
        int variantLimit = isActive(status) ? PRO_MONTHLY_VARIANT_LIMIT : FREE_VARIANT_LIMIT;
        if ("invoice.payment_failed".equals(event.type()) || "PAST_DUE".equals(status)) {
            SubscriptionState current = userRepository.findSubscriptionStateBySubscriptionId(snapshot.subscriptionId())
                    .orElse(null);
            paymentFailedAt = current != null && current.lastPaymentFailedAt() != null
                    ? current.lastPaymentFailedAt()
                    : Instant.now();
            graceUntil = current != null && current.graceUntil() != null
                    ? current.graceUntil()
                    : paymentFailedAt.plus(PAYMENT_FAILURE_GRACE_DAYS, ChronoUnit.DAYS);
            variantLimit = graceUntil.isAfter(Instant.now()) ? PRO_MONTHLY_VARIANT_LIMIT : FREE_VARIANT_LIMIT;
        }

        userRepository.updateSubscriptionStatus(
                snapshot.subscriptionId(), snapshot.productId(), snapshot.priceId(), status,
                toInstant(snapshot.currentPeriodEnd()), snapshot.cancelAtPeriodEnd(),
                graceUntil, paymentFailedAt, variantLimit
        );
        metricsService.recordSubscriptionEvent(event.type(), "processed");
    }

    private StripeService.SubscriptionSnapshot requireExpectedSubscription(StripeService.WebhookEvent event) {
        if (event.subscriptionId() == null || event.subscriptionId().isBlank()) {
            throw new StripeIntegrationException("handleWebhook",
                    "MISSING_SUBSCRIPTION_ID: event=" + event.type() + " sessionId=" + event.sessionId());
        }
        StripeService.SubscriptionSnapshot snapshot;
        if (event.productId() != null && event.priceId() != null) {
            snapshot = new StripeService.SubscriptionSnapshot(
                    event.subscriptionId(), event.subscriptionStatus(), event.currentPeriodEnd(),
                    event.productId(), event.priceId(), event.cancelAtPeriodEnd()
            );
        } else {
            snapshot = stripeService.retrieveSubscriptionSnapshot(event.subscriptionId());
        }
        stripeService.validateProMonthlySubscription(snapshot);
        return snapshot;
    }

    private void handleCreditCheckout(StripeService.WebhookEvent event) {
        String sessionId = event.sessionId();
        if (sessionId != null && creditTransactionRepository.existsByReferenceId(sessionId)) {
            return;
        }
        User user = userRepository.findById(event.userId()).orElse(null);
        if (user == null) {
            throw new StripeIntegrationException("handleWebhook",
                    "USER_NOT_FOUND: userId=" + event.userId() + " sessionId=" + sessionId);
        }

        int creditsToAdd;
        String description;
        if (event.packageId() != null) {
            CreditPackage pkg = creditPackageRepository.findById(event.packageId()).orElse(null);
            if (pkg == null) {
                throw new StripeIntegrationException("handleWebhook",
                        "PACKAGE_NOT_FOUND: packageId=" + event.packageId() + " sessionId=" + sessionId);
            }
            creditsToAdd = pkg.creditsAmount();
            description = "Compra: " + pkg.name();
        } else if (event.creditsAmount() != null) {
            try {
                creditsToAdd = Integer.parseInt(event.creditsAmount());
            } catch (NumberFormatException e) {
                throw new StripeIntegrationException("handleWebhook",
                        "INVALID_CREDITS_AMOUNT: value=" + event.creditsAmount() + " sessionId=" + sessionId);
            }
            description = "Compra personalizada: " + creditsToAdd + " creditos";
        } else {
            throw new StripeIntegrationException("handleWebhook", "MISSING_CREDITS_METADATA: sessionId=" + sessionId);
        }

        userRepository.update(user.withCredits(user.credits() + creditsToAdd));
        creditTransactionRepository.save(new CreditTransaction(
                null, event.userId(), creditsToAdd, TransactionType.PURCHASE, sessionId, description, null
        ));
        activityTrackingService.track(
                event.userId(), ActivityEventNames.CREDITS_PURCHASE_COMPLETED, ActivityCategories.CREDITS,
                ActivityOutcomes.SUCCESS, "checkout-session", sessionId, "stripe-webhook", null,
                java.util.Map.of("creditsAdded", creditsToAdd,
                        "packageId", event.packageId() == null ? "custom" : event.packageId())
        );
        metricsService.recordProductEvent(
                ActivityCategories.CREDITS, ActivityEventNames.CREDITS_PURCHASE_COMPLETED, ActivityOutcomes.SUCCESS
        );
    }

    private boolean isProSubscriptionCheckout(StripeService.WebhookEvent event) {
        return "subscription".equalsIgnoreCase(event.purchaseType()) && "pro".equalsIgnoreCase(event.plan());
    }

    private boolean isActive(String status) {
        return "ACTIVE".equals(status) || "TRIALING".equals(status);
    }

    private String normalizeStatus(String status) {
        return status == null || status.isBlank() ? "UNKNOWN" : status.toUpperCase();
    }

    private Instant toInstant(Long epochSeconds) {
        return epochSeconds == null ? null : Instant.ofEpochSecond(epochSeconds);
    }
}
