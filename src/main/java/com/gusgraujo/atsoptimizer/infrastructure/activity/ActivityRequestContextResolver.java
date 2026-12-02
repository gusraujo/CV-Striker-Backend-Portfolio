package com.gusgraujo.atsoptimizer.infrastructure.activity;

import com.gusgraujo.atsoptimizer.infrastructure.config.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class ActivityRequestContextResolver {

    public ActivityRequestContext resolve() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return ActivityRequestContext.empty();
        }

        HttpServletRequest request = attributes.getRequest();
        String requestId = firstNonBlank(
                (String) request.getAttribute(RequestIdFilter.REQUEST_ID_ATTRIBUTE),
                request.getHeader(RequestIdFilter.REQUEST_ID_HEADER)
        );
        String sessionId = request.getHeader("X-Session-Id");
        String source = request.getMethod() + " " + request.getRequestURI();
        return new ActivityRequestContext(
                requestId,
                StringUtils.hasText(sessionId) ? sessionId : null,
                source,
                hash(resolveIp(request)),
                hash(request.getHeader("User-Agent"))
        );
    }

    private String resolveIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String hash(String rawValue) {
        if (!StringUtils.hasText(rawValue)) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawValue.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (StringUtils.hasText(candidate)) {
                return candidate;
            }
        }
        return null;
    }
}
