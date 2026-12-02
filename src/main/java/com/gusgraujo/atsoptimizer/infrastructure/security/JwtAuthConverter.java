package com.gusgraujo.atsoptimizer.infrastructure.security;

import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JwtAuthConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Value("${auth.jwt.role-claim:role}")
    private String roleClaimName;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String externalId = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        String roleStr = jwt.getClaimAsString(roleClaimName);
        UserRole role = parseRole(roleStr);

        AuthenticatedUser principal = new AuthenticatedUser(externalId, email, role);
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));

        return new UserAuthentication(principal, authorities);
    }

    private UserRole parseRole(String roleStr) {
        if (roleStr == null) return UserRole.USER;
        try {
            return UserRole.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UserRole.USER;
        }
    }
}