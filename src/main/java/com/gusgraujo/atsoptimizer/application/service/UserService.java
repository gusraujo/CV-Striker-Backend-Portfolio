package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserNamePolicy;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepositoryPort userRepository;

    public User getOrCreate(String externalId, String email, UserRole role) {
        return userRepository.findByExternalId(externalId)
                .map(this::sanitizeLegacyFallbackName)
                .orElseGet(() -> userRepository.save(
                        User.createFromOAuth(externalId, email, null, role)
                ));
    }

    private User sanitizeLegacyFallbackName(User user) {
        String normalizedName = UserNamePolicy.normalizePersistedName(user.name(), user.email());
        if ((normalizedName == null && user.name() == null)
                || (normalizedName != null && normalizedName.equals(user.name()))) {
            return user;
        }
        return userRepository.update(user.withName(normalizedName));
    }
}
