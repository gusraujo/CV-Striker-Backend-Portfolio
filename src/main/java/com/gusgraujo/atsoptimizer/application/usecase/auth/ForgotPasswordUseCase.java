package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.gusgraujo.atsoptimizer.application.port.EmailPort;
import com.gusgraujo.atsoptimizer.application.port.PasswordResetTokenRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class ForgotPasswordUseCase {

    private static final Logger log = LoggerFactory.getLogger(ForgotPasswordUseCase.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepositoryPort userRepository;
    private final PasswordResetTokenRepositoryPort tokenRepository;
    private final EmailPort emailPort;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public void execute(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            // Apenas usuários com senha local podem resetar (não OAuth)
            if (user.passwordHash() == null) {
                log.info("Password reset requested for OAuth user, ignoring: userId={}", user.id());
                return;
            }

            // Invalida tokens anteriores
            tokenRepository.deleteExpiredByUserId(user.id());

            // Gera token seguro
            byte[] bytes = new byte[48];
            RANDOM.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            Instant expiresAt = Instant.now().plus(1, ChronoUnit.HOURS);

            tokenRepository.save(user.id(), token, expiresAt);

            String resetLink = frontendUrl + "/reset-password?token=" + token;
            emailPort.sendPasswordReset(user.email(), resetLink);

            log.info("Password reset email sent: userId={}", user.id());
        });
        // Resposta idêntica mesmo se email não existir — evita user enumeration
    }
}
