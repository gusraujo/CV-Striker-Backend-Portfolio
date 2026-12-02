package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.service.CvProfilePlanLimitService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.application.usecase.subscription.CreateBillingPortalSessionUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.subscription.CreateProMonthlySubscriptionCheckoutUseCase;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.subscription.BillingPortalResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.subscription.SubscriptionCheckoutRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.subscription.SubscriptionCheckoutResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.subscription.SubscriptionUsageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final UserService userService;
    private final UserRepositoryPort userRepository;
    private final CvProfilePlanLimitService planLimitService;
    private final PlanEntitlementService planEntitlementService;
    private final CreateProMonthlySubscriptionCheckoutUseCase createProMonthlySubscriptionCheckoutUseCase;
    private final CreateBillingPortalSessionUseCase createBillingPortalSessionUseCase;

    @Value("${cors.allowed-origins}")
    private String corsAllowedOrigins;

    @Value("${subscriptions.enabled:false}")
    private boolean subscriptionsEnabled;

    @GetMapping("/me")
    public ResponseEntity<SubscriptionUsageResponse> me(@AuthenticationPrincipal AuthenticatedUser auth) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        CvProfilePlanLimitService.Usage usage = planLimitService.usage(user.id());
        PlanEntitlementService.PlanUsage planUsage = planEntitlementService.usage(user.id());
        var state = userRepository.findSubscriptionState(user.id()).orElse(null);
        return ResponseEntity.ok(new SubscriptionUsageResponse(
                usage.used(),
                usage.limit(),
                usage.unlimited(),
                state == null ? "FREE" : state.tier(),
                state == null ? "INACTIVE" : state.status(),
                state == null ? null : state.currentPeriodEnd(),
                state != null && state.cancelAtPeriodEnd(),
                state == null ? null : state.graceUntil(),
                subscriptionsEnabled,
                planUsage.resumeAiImprovementsUsed(),
                planUsage.resumeAiImprovementsLimit(),
                planUsage.resetAt(),
                planUsage.pro(),
                planUsage.pro()
        ));
    }

    @PostMapping("/checkout/pro-monthly")
    public ResponseEntity<SubscriptionCheckoutResponse> checkoutProMonthly(
            @RequestBody @Valid SubscriptionCheckoutRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        validateRedirectUrls(request.successUrl(), request.cancelUrl());
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        CreateProMonthlySubscriptionCheckoutUseCase.Result result =
                createProMonthlySubscriptionCheckoutUseCase.execute(user.id(), request.successUrl(), request.cancelUrl());
        return ResponseEntity.ok(new SubscriptionCheckoutResponse(result.sessionId(), result.sessionUrl()));
    }

    @PostMapping("/portal")
    public ResponseEntity<BillingPortalResponse> billingPortal(
            @RequestBody @Valid SubscriptionCheckoutRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        validateRedirectUrls(request.successUrl(), request.cancelUrl());
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        String url = createBillingPortalSessionUseCase.execute(user.id(), request.successUrl());
        return ResponseEntity.ok(new BillingPortalResponse(url));
    }

    private void validateRedirectUrls(String successUrl, String cancelUrl) {
        List<String> allowedOrigins = Arrays.asList(corsAllowedOrigins.split(","));
        boolean successOk = allowedOrigins.stream().anyMatch(successUrl::startsWith);
        boolean cancelOk = allowedOrigins.stream().anyMatch(cancelUrl::startsWith);
        if (!successOk || !cancelOk) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Redirect URLs must point to the application frontend");
        }
    }
}
