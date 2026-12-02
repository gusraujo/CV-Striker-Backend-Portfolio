package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    void shouldCreateOAuthUserWithoutEmailPrefixNameFallback() {
        when(userRepository.findByExternalId("google-123")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = userService.getOrCreate("google-123", "applicant2048@example.com", UserRole.USER);

        assertNull(created.name());
        assertEquals("google-123", created.externalId());
        assertEquals("applicant2048@example.com", created.email());
    }

    @Test
    void shouldSanitizeLegacyEmailPrefixNameWhenLoadingExistingUser() {
        User legacyUser = new User(
                "user-1",
                "google-123",
                "applicant2048@example.com",
                "applicant2048",
                UserRole.USER,
                true,
                Instant.now(),
                Instant.now(),
                null,
                null,
                3
        );
        User sanitizedUser = legacyUser.withName(null);

        when(userRepository.findByExternalId("google-123")).thenReturn(Optional.of(legacyUser));
        when(userRepository.update(any(User.class))).thenReturn(sanitizedUser);

        User result = userService.getOrCreate("google-123", "applicant2048@example.com", UserRole.USER);

        assertNull(result.name());
        verify(userRepository).update(any(User.class));
    }

    @Test
    void shouldKeepExistingHumanNameUntouched() {
        User existingUser = new User(
                "user-2",
                "google-456",
                "john@example.com",
                "John",
                UserRole.USER,
                true,
                Instant.now(),
                Instant.now(),
                null,
                null,
                3
        );

        when(userRepository.findByExternalId("google-456")).thenReturn(Optional.of(existingUser));

        User result = userService.getOrCreate("google-456", "john@example.com", UserRole.USER);

        assertEquals("John", result.name());
        verify(userRepository, never()).update(any(User.class));
    }
}
