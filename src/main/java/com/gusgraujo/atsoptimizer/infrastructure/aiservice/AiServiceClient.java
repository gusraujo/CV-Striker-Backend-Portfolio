package com.gusgraujo.atsoptimizer.infrastructure.aiservice;

import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

@Component
public class AiServiceClient {

    private static final Logger log = LoggerFactory.getLogger(AiServiceClient.class);
    private static final String SERVICE_KEY_HEADER = "X-Service-Key";
    private static final String USER_ID_HEADER = "X-User-Id";

    private final WebClient webClient;
    private final AiServiceProperties properties;

    public AiServiceClient(@Qualifier("aiServiceWebClient") WebClient webClient,
                           AiServiceProperties properties) {
        this.webClient = webClient;
        this.properties = properties;
    }

    public <T> T post(String path, Object body, Class<T> responseType) {
        String userId = MDC.get("userId");
        long start = System.currentTimeMillis();
        try {
            T result = webClient.post()
                    .uri(path)
                    .header(SERVICE_KEY_HEADER, properties.serviceKey())
                    .headers(h -> { if (userId != null) h.add(USER_ID_HEADER, userId); })
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            response.bodyToMono(String.class)
                                    .map(b -> new AiServiceException("ai-service", path,
                                            response.statusCode().value(), "Client error: " + b, null)))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            response.bodyToMono(String.class)
                                    .map(b -> new AiServiceException("ai-service", path,
                                            response.statusCode().value(), "Server error: " + b, null)))
                    .bodyToMono(responseType)
                    .timeout(Duration.ofSeconds(properties.timeoutSeconds()))
                    .block();

            long elapsed = System.currentTimeMillis() - start;
            log.info("ai-service call: path={} userId={} elapsed={}ms status=ok", path, userId, elapsed);
            return result;

        } catch (AiServiceException e) {
            long elapsed = System.currentTimeMillis() - start;
            log.warn("ai-service error: path={} userId={} status={} elapsed={}ms",
                    path, userId, e.getHttpStatus(), elapsed);
            throw e;
        } catch (WebClientResponseException e) {
            long elapsed = System.currentTimeMillis() - start;
            log.warn("ai-service http error: path={} userId={} status={} elapsed={}ms",
                    path, userId, e.getStatusCode().value(), elapsed);
            throw new AiServiceException("ai-service", path, e.getStatusCode().value(),
                    "HTTP error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            log.warn("ai-service request failed: path={} userId={} error={} elapsed={}ms",
                    path, userId, e.getClass().getSimpleName(), elapsed);
            throw new AiServiceException("ai-service", path, null,
                    "Request failed: " + e.getMessage(), e);
        }
    }
}
