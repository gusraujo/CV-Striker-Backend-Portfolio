package com.gusgraujo.atsoptimizer.support;

import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import com.gusgraujo.atsoptimizer.infrastructure.security.AuthenticatedUser;
import com.gusgraujo.atsoptimizer.infrastructure.security.UserAuthentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

public final class SecurityTestHelper {

    private SecurityTestHelper() {}

    public static final String TEST_EXTERNAL_ID = "test-ext-id";
    public static final String TEST_EMAIL = "test@test.com";
    public static final String TEST_CANDIDATE_ID = "candidate-test-uuid";

    public static final AuthenticatedUser USER_PRINCIPAL =
            new AuthenticatedUser(TEST_EXTERNAL_ID, TEST_EMAIL, UserRole.USER);

    public static final AuthenticatedUser ADMIN_PRINCIPAL =
            new AuthenticatedUser("admin-ext-id", "admin@test.com", UserRole.ADMIN);

    public static final UserAuthentication USER_AUTH = new UserAuthentication(
            USER_PRINCIPAL, List.of(new SimpleGrantedAuthority("ROLE_USER")));

    public static final UserAuthentication ADMIN_AUTH = new UserAuthentication(
            ADMIN_PRINCIPAL, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

    public static final User TEST_USER = new User(
            "user-uuid", TEST_EXTERNAL_ID, TEST_EMAIL, "test",
            UserRole.USER, true,
            Instant.parse("2024-01-01T00:00:00Z"), null, null, null, 3);

    public static final User TEST_USER_NO_CANDIDATE = new User(
            "user-uuid", TEST_EXTERNAL_ID, TEST_EMAIL, "test",
            UserRole.USER, true,
            Instant.parse("2024-01-01T00:00:00Z"), null, null, null, 3);

    public static Jwt testJwt() {
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject(TEST_EXTERNAL_ID)
                .claim("email", TEST_EMAIL)
                .claim("role", "USER")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }

    public static Jwt testAdminJwt() {
        return Jwt.withTokenValue("admin-token")
                .header("alg", "RS256")
                .subject("admin-ext-id")
                .claim("email", "admin@test.com")
                .claim("role", "ADMIN")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }
}