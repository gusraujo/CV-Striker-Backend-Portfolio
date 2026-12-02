package com.gusgraujo.atsoptimizer.infrastructure.security;

import com.gusgraujo.atsoptimizer.domain.exception.TurnstileVerificationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class TurnstileService {

    private static final Logger log = LoggerFactory.getLogger(TurnstileService.class);
    private static final String VERIFY_URL = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

    private final boolean enabled;
    private final String secretKey;
    private final WebClient webClient;

    public TurnstileService(@Value("${turnstile.enabled:true}") boolean enabled,
                            @Value("${turnstile.secret-key:}") String secretKey) {
        this.enabled = enabled;
        this.secretKey = secretKey;
        this.webClient = WebClient.builder().baseUrl(VERIFY_URL).build();
    }

    public void verify(String token, String remoteIp) {
        if (!enabled) {
            return;
        }
        if (secretKey.isBlank() || token == null || token.isBlank()) {
            throw new TurnstileVerificationException();
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.post()
                    .uri("")
                    .body(BodyInserters.fromFormData("secret", secretKey)
                            .with("response", token)
                            .with("remoteip", remoteIp != null ? remoteIp : ""))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            boolean success = response != null && Boolean.TRUE.equals(response.get("success"));
            if (!success) {
                log.warn("Turnstile verification failed: codes={}", response != null ? response.get("error-codes") : "null");
                throw new TurnstileVerificationException();
            }
        } catch (TurnstileVerificationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Turnstile verification error: {}", e.getMessage());
            throw new TurnstileVerificationException();
        }
    }
}
