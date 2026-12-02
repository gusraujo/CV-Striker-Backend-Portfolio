package com.gusgraujo.atsoptimizer.application.usecase.subscription;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateBillingPortalSessionUseCase {

    private final UserRepositoryPort userRepository;
    private final StripeService stripeService;

    public String execute(String userId, String returnUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        String customerId = user.stripeCustomerId();
        if (customerId == null || customerId.isBlank()) {
            throw new CvProfileBusinessException(
                    "NO_STRIPE_CUSTOMER",
                    "Nenhuma assinatura ativa encontrada para gerenciar."
            );
        }

        return stripeService.createBillingPortalSession(customerId, returnUrl);
    }
}
