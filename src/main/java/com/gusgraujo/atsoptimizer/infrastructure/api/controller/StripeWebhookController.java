package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.usecase.credits.HandleCreditPurchaseWebhookUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class StripeWebhookController {

    private final HandleCreditPurchaseWebhookUseCase handleWebhookUseCase;

    @PostMapping("/stripe")
    public ResponseEntity<Void> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader
    ) {
        handleWebhookUseCase.execute(payload, sigHeader);
        return ResponseEntity.ok().build();
    }
}
