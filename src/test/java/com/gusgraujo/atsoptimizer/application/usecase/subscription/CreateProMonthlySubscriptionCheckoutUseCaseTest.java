package com.gusgraujo.atsoptimizer.application.usecase.subscription;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.subscription.SubscriptionState;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import com.gusgraujo.atsoptimizer.infrastructure.stripe.StripeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateProMonthlySubscriptionCheckoutUseCaseTest {

    private final UserRepositoryPort userRepository = mock(UserRepositoryPort.class);
    private final StripeService stripeService = mock(StripeService.class);
    private final CreateProMonthlySubscriptionCheckoutUseCase useCase =
            new CreateProMonthlySubscriptionCheckoutUseCase(userRepository, stripeService);

    @BeforeEach
    void enableSubscriptions() {
        ReflectionTestUtils.setField(useCase, "subscriptionsEnabled", true);
    }

    @Test
    void blocksCheckoutWhenUserAlreadyHasSubscription() {
        when(userRepository.findSubscriptionState("user-1")).thenReturn(Optional.of(new SubscriptionState(
                "PRO", "ACTIVE", "sub_1", "prod_1", "price_1", null, false, null, null
        )));

        CvProfileBusinessException error = assertThrows(
                CvProfileBusinessException.class,
                () -> useCase.execute("user-1", "http://localhost:3000/success", "http://localhost:3000/cancel")
        );

        assertEquals("SUBSCRIPTION_ALREADY_EXISTS", error.getReason());
        verify(stripeService, never()).createProMonthlySubscriptionSession(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString()
        );
    }

    @Test
    void createsCheckoutWithExistingStripeCustomer() {
        User user = new User(
                "user-1", "external-1", "user@example.com", "User", UserRole.USER, true,
                Instant.now(), Instant.now(), null, "cus_1", 3
        );
        when(userRepository.findSubscriptionState("user-1")).thenReturn(Optional.empty());
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));
        when(stripeService.createProMonthlySubscriptionSession(
                "cus_1", "user-1", "http://localhost:3000/success", "http://localhost:3000/cancel"
        )).thenReturn(new StripeService.CheckoutResult("https://checkout.stripe.com/session", "cs_1"));

        CreateProMonthlySubscriptionCheckoutUseCase.Result result = useCase.execute(
                "user-1", "http://localhost:3000/success", "http://localhost:3000/cancel"
        );

        assertEquals("cs_1", result.sessionId());
        assertEquals("https://checkout.stripe.com/session", result.sessionUrl());
    }
}
