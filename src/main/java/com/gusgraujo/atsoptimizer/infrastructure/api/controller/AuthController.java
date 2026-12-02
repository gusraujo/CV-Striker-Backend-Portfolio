package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.usecase.auth.ConfirmEmailUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.auth.ForgotPasswordUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.auth.GoogleAuthUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.auth.LoginUserUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.auth.RegisterUserUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.auth.ResendEmailConfirmationUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.auth.ResetPasswordUseCase;
import com.gusgraujo.atsoptimizer.domain.exception.InvalidCredentialsException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.AuthResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.ConfirmEmailRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.ForgotPasswordRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.GoogleAuthRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.LoginRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.RegisterRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.RegisterResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.ResendConfirmationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.auth.ResetPasswordRequest;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.security.JwtTokenService;
import com.gusgraujo.atsoptimizer.infrastructure.security.TurnstileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final RegisterUserUseCase registerUseCase;
    private final LoginUserUseCase loginUseCase;
    private final GoogleAuthUseCase googleAuthUseCase;
    private final JwtTokenService jwtTokenService;
    private final ForgotPasswordUseCase forgotPasswordUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    private final ConfirmEmailUseCase confirmEmailUseCase;
    private final ResendEmailConfirmationUseCase resendEmailConfirmationUseCase;
    private final TurnstileService turnstileService;
    private final ActivityTrackingService activityTrackingService;
    private final MetricsService metricsService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody @Valid RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = resolveIp(httpRequest);
        turnstileService.verify(request.turnstileToken(), ip);
        long startTime = System.currentTimeMillis();
        log.info("Register attempt: email={}, ip={}", request.email(), ip);

        try {
            User user = registerUseCase.execute(request.email(), request.password(), request.name());
            recordActivity(
                    user.id(),
                    ActivityEventNames.USER_REGISTERED,
                    ActivityOutcomes.SUCCESS,
                    "user",
                    user.id(),
                    "register",
                    System.currentTimeMillis() - startTime,
                    Map.of("provider", "local")
            );
            log.info("Register successful: userId={}, email={}", user.id(), user.email());
            RegisterResponse body = new RegisterResponse(
                    user.email(),
                    "Cadastro recebido. Enviamos um e-mail para confirmar sua conta.",
                    true
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(body);
        } catch (RuntimeException ex) {
            recordActivity(
                    null,
                    ActivityEventNames.USER_REGISTERED,
                    ActivityOutcomes.FAILURE,
                    "user",
                    null,
                    "register",
                    System.currentTimeMillis() - startTime,
                    Map.of("provider", "local", "reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody @Valid LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = resolveIp(httpRequest);
        turnstileService.verify(request.turnstileToken(), ip);
        long startTime = System.currentTimeMillis();

        try {
            User user = loginUseCase.execute(request.email(), request.password());
            String token = jwtTokenService.generateToken(user);
            recordActivity(
                    user.id(),
                    ActivityEventNames.USER_LOGIN_SUCCEEDED,
                    ActivityOutcomes.SUCCESS,
                    "user",
                    user.id(),
                    "login",
                    System.currentTimeMillis() - startTime,
                    Map.of("provider", "local")
            );
            log.info("Login successful: userId={}, email={}, ip={}", user.id(), user.email(), ip);
            return ResponseEntity.ok(new AuthResponse(token, user.role()));
        } catch (InvalidCredentialsException ex) {
            recordActivity(
                    null,
                    ActivityEventNames.USER_LOGIN_FAILED,
                    ActivityOutcomes.FAILURE,
                    "user",
                    null,
                    "login",
                    System.currentTimeMillis() - startTime,
                    Map.of("provider", "local", "reason", "invalid_credentials")
            );
            log.warn("Login FAILED: email={}, ip={}", request.email(), ip);
            throw ex;
        }
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleAuth(
            @RequestBody @Valid GoogleAuthRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = resolveIp(httpRequest);
        long startTime = System.currentTimeMillis();
        log.info("Google auth attempt: ip={}", ip);

        try {
            User user = googleAuthUseCase.execute(request.idToken());
            String token = jwtTokenService.generateToken(user);
            recordActivity(
                    user.id(),
                    ActivityEventNames.USER_LOGIN_SUCCEEDED,
                    ActivityOutcomes.SUCCESS,
                    "user",
                    user.id(),
                    "google-auth",
                    System.currentTimeMillis() - startTime,
                    Map.of("provider", "google")
            );
            log.info("Google auth successful: userId={}, email={}", user.id(), user.email());
            return ResponseEntity.ok(new AuthResponse(token, user.role()));
        } catch (RuntimeException ex) {
            recordActivity(
                    null,
                    ActivityEventNames.USER_LOGIN_FAILED,
                    ActivityOutcomes.FAILURE,
                    "user",
                    null,
                    "google-auth",
                    System.currentTimeMillis() - startTime,
                    Map.of("provider", "google", "reason", ex.getClass().getSimpleName())
            );
            throw ex;
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(
            @RequestBody @Valid ForgotPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        turnstileService.verify(request.turnstileToken(), resolveIp(httpRequest));
        forgotPasswordUseCase.execute(request.email());
        recordActivity(
                null,
                ActivityEventNames.PASSWORD_RESET_REQUESTED,
                ActivityOutcomes.SUCCESS,
                "user",
                null,
                "forgot-password",
                null,
                Map.of("provider", "local")
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        resetPasswordUseCase.execute(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/confirm-email")
    public ResponseEntity<AuthResponse> confirmEmail(@RequestBody @Valid ConfirmEmailRequest request) {
        User user = confirmEmailUseCase.execute(request.token());
        String token = jwtTokenService.generateToken(user);
        recordActivity(
                user.id(),
                ActivityEventNames.USER_REGISTERED,
                ActivityOutcomes.SUCCESS,
                "user",
                user.id(),
                "confirm-email",
                null,
                Map.of("provider", "local")
        );
        log.info("Email confirmed: userId={}, email={}", user.id(), user.email());
        return ResponseEntity.ok(new AuthResponse(token, user.role()));
    }

    @PostMapping("/resend-confirmation")
    public ResponseEntity<Void> resendConfirmation(
            @RequestBody @Valid ResendConfirmationRequest request,
            HttpServletRequest httpRequest
    ) {
        turnstileService.verify(request.turnstileToken(), resolveIp(httpRequest));
        resendEmailConfirmationUseCase.execute(request.email());
        return ResponseEntity.noContent().build();
    }

    private String resolveIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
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
                ActivityCategories.AUTH,
                outcome,
                entityType,
                entityId,
                step,
                durationMs,
                metadata
        );
        metricsService.recordProductEvent(ActivityCategories.AUTH, eventName, outcome);
    }
}
