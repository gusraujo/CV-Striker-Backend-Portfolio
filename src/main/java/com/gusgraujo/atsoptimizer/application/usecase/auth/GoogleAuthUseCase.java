package com.gusgraujo.atsoptimizer.application.usecase.auth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.FirebaseAuthException;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserNamePolicy;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoogleAuthUseCase {

    private static final Logger log = LoggerFactory.getLogger(GoogleAuthUseCase.class);

    private final UserRepositoryPort userRepository;

    public User execute(String firebaseIdToken) {
        FirebaseToken decoded;
        try {
            String preview = firebaseIdToken != null && firebaseIdToken.length() > 60
                ? firebaseIdToken.substring(0, 30) + "..." + firebaseIdToken.substring(firebaseIdToken.length() - 10)
                : firebaseIdToken;
            log.info("Google token received: length={}, parts={}, preview={}",
                firebaseIdToken != null ? firebaseIdToken.length() : 0,
                firebaseIdToken != null ? firebaseIdToken.split("\\.").length : 0,
                preview);
            decoded = FirebaseAuth.getInstance().verifyIdToken(firebaseIdToken);
        } catch (Exception e) {
            log.warn("Firebase ID token verification failed: {}", e.getMessage());
            throw new FirebaseAuthException("Token do Google inválido ou expirado.", e);
        }

        String uid = decoded.getUid();
        String email = decoded.getEmail();
        String name = UserNamePolicy.normalizePersistedName(decoded.getName(), email);

        return userRepository.findByExternalId(uid)
                .map(existing -> {
                    String existingName = UserNamePolicy.normalizePersistedName(existing.name(), existing.email());
                    String normalizedName = name != null ? name : existingName;
                    if ((normalizedName == null && existing.name() == null)
                            || (normalizedName != null && normalizedName.equals(existing.name()))) {
                        return existing;
                    }
                    User updated = new User(
                            existing.id(), existing.externalId(), existing.email(), normalizedName,
                            existing.role(), existing.active(),
                            existing.createdAt(), existing.updatedAt(), existing.passwordHash(),
                            existing.stripeCustomerId(), existing.credits()
                    );
                    return userRepository.update(updated);
                })
                .or(() -> userRepository.findByEmail(email).map(existing -> {
                    log.info("Linking Google account to existing user: email={}, uid={}", email, uid);
                    String existingName = UserNamePolicy.normalizePersistedName(existing.name(), existing.email());
                    String linkedName = name != null ? name : existingName;
                    User linked = new User(
                            existing.id(), uid, existing.email(), linkedName,
                            existing.role(), true,
                            existing.createdAt(), existing.updatedAt(), existing.passwordHash(),
                            existing.stripeCustomerId(), existing.credits()
                    );
                    return userRepository.update(linked);
                }))
                .orElseGet(() -> {
                    log.info("Creating new user via Google OAuth: email={}", email);
                    return userRepository.save(User.createFromOAuth(uid, email, name, UserRole.USER));
                });
    }
}
