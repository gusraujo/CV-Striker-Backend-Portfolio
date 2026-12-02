package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.credits.GetCreditPackagesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.credits.GetMyCreditsUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.credits.PurchaseCreditsUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.credits.PurchaseCustomCreditsUseCase;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits.CreditCheckoutResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits.CreditPackageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits.CreditTransactionResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits.PurchaseCreditsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits.PurchaseCustomCreditsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.credits.UserCreditsResponse;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/credits")
@RequiredArgsConstructor
public class CreditsController {

    private final GetCreditPackagesUseCase getCreditPackagesUseCase;
    private final GetMyCreditsUseCase getMyCreditsUseCase;
    private final PurchaseCreditsUseCase purchaseCreditsUseCase;
    private final PurchaseCustomCreditsUseCase purchaseCustomCreditsUseCase;
    private final UserService userService;
    private final ActivityTrackingService activityTrackingService;
    private final MetricsService metricsService;

    @Value("${cors.allowed-origins}")
    private String corsAllowedOrigins;

    @GetMapping("/packages")
    public ResponseEntity<List<CreditPackageResponse>> getPackages() {
        List<CreditPackageResponse> packages = getCreditPackagesUseCase.execute()
                .stream().map(CreditPackageResponse::from).toList();
        return ResponseEntity.ok(packages);
    }

    @GetMapping("/me")
    public ResponseEntity<UserCreditsResponse> getMyCredits(
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        GetMyCreditsUseCase.Result result = getMyCreditsUseCase.execute(user.id());
        List<CreditTransactionResponse> txs = result.transactions()
                .stream().map(CreditTransactionResponse::from).toList();
        return ResponseEntity.ok(new UserCreditsResponse(result.credits(), txs));
    }

    @PostMapping("/purchase")
    public ResponseEntity<CreditCheckoutResponse> purchase(
            @RequestBody @Valid PurchaseCreditsRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        validateRedirectUrls(request.successUrl(), request.cancelUrl());
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();

        recordActivity(
                user.id(),
                ActivityEventNames.CREDITS_PURCHASE_STARTED,
                ActivityOutcomes.STARTED,
                "credit-package",
                request.packageId(),
                "purchase",
                null,
                Map.of("purchaseType", "fixed")
        );

        try {
            PurchaseCreditsUseCase.Result result = purchaseCreditsUseCase.execute(
                    user.id(), request.packageId(), request.successUrl(), request.cancelUrl()
            );
            return ResponseEntity.ok(new CreditCheckoutResponse(result.sessionId(), result.sessionUrl()));
        } catch (RuntimeException ex) {
            recordActivity(
                    user.id(),
                    ActivityEventNames.CREDITS_PURCHASE_FAILED,
                    ActivityOutcomes.FAILURE,
                    "credit-package",
                    request.packageId(),
                    "purchase",
                    System.currentTimeMillis() - startTime,
                    Map.of("purchaseType", "fixed", "reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PostMapping("/purchase/custom")
    public ResponseEntity<CreditCheckoutResponse> purchaseCustom(
            @RequestBody @Valid PurchaseCustomCreditsRequest request,
            @AuthenticationPrincipal AuthenticatedUser auth
    ) {
        validateRedirectUrls(request.successUrl(), request.cancelUrl());
        User user = userService.getOrCreate(auth.externalId(), auth.email(), auth.role());
        long startTime = System.currentTimeMillis();

        recordActivity(
                user.id(),
                ActivityEventNames.CREDITS_PURCHASE_STARTED,
                ActivityOutcomes.STARTED,
                "credit-package",
                "custom",
                "purchase-custom",
                null,
                Map.of("purchaseType", "custom", "creditsAmount", request.creditsAmount())
        );

        try {
            PurchaseCustomCreditsUseCase.Result result = purchaseCustomCreditsUseCase.execute(
                    user.id(), request.creditsAmount(), request.successUrl(), request.cancelUrl()
            );
            return ResponseEntity.ok(new CreditCheckoutResponse(result.sessionId(), result.sessionUrl()));
        } catch (RuntimeException ex) {
            recordActivity(
                    user.id(),
                    ActivityEventNames.CREDITS_PURCHASE_FAILED,
                    ActivityOutcomes.FAILURE,
                    "credit-package",
                    "custom",
                    "purchase-custom",
                    System.currentTimeMillis() - startTime,
                    Map.of("purchaseType", "custom", "reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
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

    private void recordActivity(
            String userId,
            String eventName,
            String outcome,
            String entityType,
            String entityId,
            String step,
            Long durationMs,
            Map<String, Object> metadata
    ) {
        activityTrackingService.track(
                userId,
                eventName,
                ActivityCategories.CREDITS,
                outcome,
                entityType,
                entityId,
                step,
                durationMs,
                metadata
        );
        metricsService.recordProductEvent(ActivityCategories.CREDITS, eventName, outcome);
    }
}
