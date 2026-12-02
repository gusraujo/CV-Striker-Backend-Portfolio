package com.gusgraujo.atsoptimizer.application.usecase.credits;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PurchaseCustomCreditsUseCase {

    private final UserRepositoryPort userRepository;
    private final StripeService stripeService;

    public record Result(String sessionUrl, String sessionId) {}

    public static BigDecimal pricePerCredit(int amount) {
        if (amount >= 100) return new BigDecimal("1.50");
        if (amount >= 30)  return new BigDecimal("2.00");
        if (amount >= 10)  return new BigDecimal("2.50");
        return new BigDecimal("2.90");
    }

    public Result execute(String userId, int creditsAmount, String successUrl, String cancelUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        String customerId = user.stripeCustomerId();
        if (customerId == null) {
            customerId = stripeService.createCustomer(user.email(), user.name());
            userRepository.update(user.withStripeCustomerId(customerId));
        }

        BigDecimal totalPrice = pricePerCredit(creditsAmount)
                .multiply(BigDecimal.valueOf(creditsAmount))
                .setScale(2, java.math.RoundingMode.HALF_UP);

        StripeService.CheckoutResult checkout = stripeService.createCustomCreditPurchaseSession(
                customerId, creditsAmount, totalPrice, userId, successUrl, cancelUrl
        );
        return new Result(checkout.url(), checkout.sessionId());
    }
}
