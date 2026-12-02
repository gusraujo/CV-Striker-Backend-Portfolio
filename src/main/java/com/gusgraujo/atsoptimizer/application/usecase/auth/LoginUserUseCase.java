package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.EmailNotConfirmedException;
import com.gusgraujo.atsoptimizer.domain.exception.InvalidCredentialsException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginUserUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoder passwordEncoder;

    public User execute(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (user.passwordHash() == null || !passwordEncoder.matches(password, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        if (!user.active()) {
            throw new EmailNotConfirmedException();
        }

        return user;
    }
}
