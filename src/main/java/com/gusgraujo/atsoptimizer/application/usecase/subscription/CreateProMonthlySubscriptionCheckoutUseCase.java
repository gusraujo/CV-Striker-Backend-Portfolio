package com.gusgraujo.atsoptimizer.application.usecase.subscription;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateProMonthlySubscriptionCheckoutUseCase {

    private final UserRepositoryPort userRepository;
    private final StripeService stripeService;

    @Value("${subscriptions.enabled:false}")
    private boolean subscriptionsEnabled;

    public record Result(String sessionUrl, String sessionId) {}

    public Result execute(String userId, String successUrl, String cancelUrl) {
        if (!subscriptionsEnabled) {
            throw new CvProfileBusinessException(
                    "SUBSCRIPTIONS_DISABLED",
                    "As assinaturas mensais estao temporariamente indisponiveis."
            );
        }
        if (userRepository.findSubscriptionState(userId)
                .map(state -> state.blocksNewCheckout())
                .orElse(false)) {
            throw new CvProfileBusinessException(
                    "SUBSCRIPTION_ALREADY_EXISTS",
                    "Voce ja possui uma assinatura. Use o portal para gerencia-la."
            );
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        String customerId = user.stripeCustomerId();
        if (customerId == null) {
            customerId = stripeService.createCustomer(user.email(), user.name());
            userRepository.update(user.withStripeCustomerId(customerId));
        }

        StripeService.CheckoutResult checkout = stripeService.createProMonthlySubscriptionSession(
                customerId, userId, successUrl, cancelUrl
        );
        return new Result(checkout.url(), checkout.sessionId());
    }
}
