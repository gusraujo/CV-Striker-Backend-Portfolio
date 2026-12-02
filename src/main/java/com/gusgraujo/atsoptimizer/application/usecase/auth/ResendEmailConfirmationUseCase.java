package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.gusgraujo.atsoptimizer.application.port.EmailPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResendEmailConfirmationUseCase {

    private static final Logger log = LoggerFactory.getLogger(ResendEmailConfirmationUseCase.class);

    private final UserRepositoryPort userRepository;
    private final EmailPort emailPort;
    private final RegisterUserUseCase registerUseCase;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public void execute(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            if (user.passwordHash() == null) {
                log.info("Resend confirmation requested for OAuth user, ignoring: userId={}", user.id());
                return;
            }
            if (user.active()) {
                log.info("Resend confirmation requested for already-active user, ignoring: userId={}", user.id());
                return;
            }

            String token = registerUseCase.generateAndSaveConfirmationToken(user.id());
            String confirmLink = frontendUrl + "/confirm-email?token=" + token;
            emailPort.sendEmailConfirmation(user.email(), user.name(), confirmLink);

            log.info("Email confirmation resent: userId={}", user.id());
        });
    }
}
