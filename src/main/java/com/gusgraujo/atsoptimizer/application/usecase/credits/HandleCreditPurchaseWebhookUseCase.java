package com.gusgraujo.atsoptimizer.application.usecase.credits;

import com.gusgraujo.atsoptimizer.application.service.StripeWebhookEventTracker;
import com.gusgraujo.atsoptimizer.application.usecase.subscription.ProcessStripeWebhookUseCase;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HandleCreditPurchaseWebhookUseCase {

    private final StripeService stripeService;
    private final StripeWebhookEventTracker eventTracker;
    private final ProcessStripeWebhookUseCase processor;

    public void execute(String payload, String sigHeader) {
        StripeService.WebhookEvent event = stripeService.parseWebhook(payload, sigHeader);
        if (!eventTracker.begin(event.eventId(), event.type())) {
            log.info("Stripe webhook already processing or completed. eventId={}", event.eventId());
            return;
        }
        try {
            processor.execute(event);
            eventTracker.complete(event.eventId());
        } catch (RuntimeException error) {
            eventTracker.fail(event.eventId(), error);
            throw error;
        }
    }
}
