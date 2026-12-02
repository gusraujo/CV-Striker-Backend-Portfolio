package com.gusgraujo.atsoptimizer.infrastructure.config;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTest {

    private final RateLimitFilter filter = new RateLimitFilter();

    @Test
    void doFilter_shouldThrottleResumeImproveEndpointAfterThirdRequest() throws ServletException, IOException {
        for (int attempt = 1; attempt <= 4; attempt++) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/match/match-1/resume/improve");
            request.setServletPath("/api/match/match-1/resume/improve");
            request.setRemoteAddr("127.0.0.1");
            request.addHeader("Authorization", bearerTokenFor("user-123"));

            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            if (attempt <= 3) {
                assertThat(response.getStatus()).isNotEqualTo(429);
            } else {
                assertThat(response.getStatus()).isEqualTo(429);
                assertThat(response.getContentAsString()).contains("Resume improvement rate limit exceeded");
            }
        }
    }

    @Test
    void shouldNotFilter_shouldSkipHealthProbeEndpoints() {
        MockHttpServletRequest readiness = new MockHttpServletRequest("GET", "/actuator/health/readiness");
        readiness.setServletPath("/actuator/health/readiness");

        MockHttpServletRequest liveness = new MockHttpServletRequest("GET", "/actuator/health/liveness");
        liveness.setServletPath("/actuator/health/liveness");

        assertThat(filter.shouldNotFilter(readiness)).isTrue();
        assertThat(filter.shouldNotFilter(liveness)).isTrue();
    }

    @Test
    void doFilter_shouldAllowAdminDashboardBurstWithoutGlobalThrottle() throws ServletException, IOException {
        for (int attempt = 1; attempt <= 100; attempt++) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/admin/metrics");
            request.setServletPath("/api/admin/metrics");
            request.setRemoteAddr("127.0.0.1");
            request.addHeader("Authorization", bearerTokenFor("admin-123"));

            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            assertThat(response.getStatus()).isNotEqualTo(429);
        }
    }

    private String bearerTokenFor(String subject) {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\"" + subject + "\"}").getBytes(StandardCharsets.UTF_8));
        return "Bearer " + header + "." + payload + ".signature";
    }
}
