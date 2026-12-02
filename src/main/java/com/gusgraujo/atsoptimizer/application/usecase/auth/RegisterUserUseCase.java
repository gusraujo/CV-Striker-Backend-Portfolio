package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.gusgraujo.atsoptimizer.application.port.EmailConfirmationTokenRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.EmailPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.domain.exception.EmailAlreadyExistsException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityCategories;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityEventNames;
import com.gusgraujo.atsoptimizer.infrastructure.activity.ActivityOutcomes;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class RegisterUserUseCase {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailPort emailPort;
    private final EmailConfirmationTokenRepositoryPort confirmationTokenRepository;
    private final ActivityTrackingService activityTrackingService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public User execute(String email, String password, String name) {
        userRepository.findByEmail(email).ifPresent(u -> {
            throw new EmailAlreadyExistsException(email);
        });

        String hash = passwordEncoder.encode(password);
        User user = userRepository.save(User.createNew(email, name, hash));

        String token = generateAndSaveConfirmationToken(user.id());
        String confirmLink = frontendUrl + "/confirm-email?token=" + token;
        emailPort.sendEmailConfirmation(user.email(), user.name(), confirmLink);

        activityTrackingService.track(
                user.id(),
                ActivityEventNames.USER_REGISTERED,
                ActivityCategories.AUTH,
                ActivityOutcomes.SUCCESS,
                "user",
                user.id(),
                "register",
                null,
                null
        );

        return user;
    }

    String generateAndSaveConfirmationToken(String userId) {
        confirmationTokenRepository.deleteExpiredByUserId(userId);
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiresAt = Instant.now().plus(24, ChronoUnit.HOURS);
        confirmationTokenRepository.save(userId, token, expiresAt);
        return token;
    }
}
