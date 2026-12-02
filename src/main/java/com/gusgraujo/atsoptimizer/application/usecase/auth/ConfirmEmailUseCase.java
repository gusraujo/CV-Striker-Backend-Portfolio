package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.gusgraujo.atsoptimizer.application.port.EmailConfirmationTokenRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.EmailPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.InvalidTokenException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ConfirmEmailUseCase {

    private static final Logger log = LoggerFactory.getLogger(ConfirmEmailUseCase.class);

    private final EmailConfirmationTokenRepositoryPort tokenRepository;
    private final UserRepositoryPort userRepository;
    private final EmailPort emailPort;

    @Transactional
    public User execute(String token) {
        EmailConfirmationTokenRepositoryPort.TokenInfo info = tokenRepository.findByToken(token)
                .orElseThrow(InvalidTokenException::new);

        if (info.used() || Instant.now().isAfter(info.expiresAt())) {
            throw new InvalidTokenException();
        }

        User user = userRepository.findById(info.userId())
                .orElseThrow(InvalidTokenException::new);

        tokenRepository.markUsed(token);

        if (user.active()) {
            return user;
        }

        User activated = userRepository.update(user.withActive(true));
        log.info("Email confirmed and account activated: userId={}", activated.id());

        try {
            emailPort.sendWelcome(activated.email(), activated.name());
        } catch (Exception e) {
            log.warn("Welcome email failed after confirmation for userId={} but activation succeeded", activated.id(), e);
        }

        return activated;
    }
}
