package com.gusgraujo.atsoptimizer.domain.subscription;

import java.time.Instant;
import java.util.Locale;

public record SubscriptionState(
        String tier,
        String status,
        String subscriptionId,
        String productId,
        String priceId,
        Instant currentPeriodEnd,
        boolean cancelAtPeriodEnd,
        Instant graceUntil,
        Instant lastPaymentFailedAt
) {

    public boolean blocksNewCheckout() {
        if (subscriptionId == null || subscriptionId.isBlank()) {
            return false;
        }
        String normalized = status == null ? "" : status.toLowerCase(Locale.ROOT);
        return !normalized.equals("canceled")
                && !normalized.equals("unpaid")
                && !normalized.equals("incomplete_expired")
                && !normalized.equals("inactive");
    }
}
