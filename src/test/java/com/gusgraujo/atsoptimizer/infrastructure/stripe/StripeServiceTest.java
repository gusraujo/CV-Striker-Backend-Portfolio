package com.gusgraujo.atsoptimizer.infrastructure.stripe;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class StripeServiceTest {

    @Test
    void acceptsConfiguredProductAndPriceWithSurroundingWhitespace() {
        StripeService service = new StripeService();
        ReflectionTestUtils.setField(service, "proMonthlyPriceId", " price_123 ");
        ReflectionTestUtils.setField(service, "proMonthlyProductId", " prod_123 ");

        StripeService.SubscriptionSnapshot snapshot = new StripeService.SubscriptionSnapshot(
                "sub_123", "active", null, "prod_123", "price_123", false
        );

        assertDoesNotThrow(() -> service.validateProMonthlySubscription(snapshot));
    }
}
