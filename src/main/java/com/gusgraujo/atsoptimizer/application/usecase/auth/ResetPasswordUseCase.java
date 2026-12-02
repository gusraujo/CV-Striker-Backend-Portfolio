package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.gusgraujo.atsoptimizer.application.port.PasswordResetTokenRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.InvalidTokenException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ResetPasswordUseCase {

    private static final Logger log = LoggerFactory.getLogger(ResetPasswordUseCase.class);

    private final PasswordResetTokenRepositoryPort tokenRepository;
    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void execute(String token, String newPassword) {
        PasswordResetTokenRepositoryPort.TokenInfo info = tokenRepository.findByToken(token)
                .orElseThrow(InvalidTokenException::new);

        if (info.used() || Instant.now().isAfter(info.expiresAt())) {
            throw new InvalidTokenException();
        }

        String hash = passwordEncoder.encode(newPassword);

        userRepository.findById(info.userId()).ifPresent(user -> {
            // Atualiza senha via update (não cria novo user)
            userRepository.update(new com.gusgraujo.atsoptimizer.domain.user.User(
                    user.id(), user.externalId(), user.email(), user.name(), user.role(),
                    user.active(), user.createdAt(), user.updatedAt(),
                    hash, user.stripeCustomerId(), user.credits()
            ));
            log.info("Password reset successful: userId={}", user.id());
        });

        tokenRepository.markUsed(token);
    }
}
