package com.gusgraujo.atsoptimizer.application.usecase.credits;

import com.gusgraujo.atsoptimizer.application.port.CreditPackageRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.credits.CreditPackage;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PurchaseCreditsUseCase {

    private final UserRepositoryPort userRepository;
    private final CreditPackageRepositoryPort creditPackageRepository;
    private final StripeService stripeService;

    public record Result(String sessionUrl, String sessionId) {}

    public Result execute(String userId, String packageId, String successUrl, String cancelUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        CreditPackage pkg = creditPackageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Pacote de créditos não encontrado: " + packageId));

        String customerId = user.stripeCustomerId();
        if (customerId == null) {
            customerId = stripeService.createCustomer(user.email(), user.name());
            userRepository.update(user.withStripeCustomerId(customerId));
        }

        StripeService.CheckoutResult checkout = stripeService.createCreditPurchaseSession(
                customerId, pkg, userId, successUrl, cancelUrl
        );
        return new Result(checkout.url(), checkout.sessionId());
    }
}
