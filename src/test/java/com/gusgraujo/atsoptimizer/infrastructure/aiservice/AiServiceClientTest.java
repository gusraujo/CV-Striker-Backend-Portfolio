package com.gusgraujo.atsoptimizer.infrastructure.aiservice;

import com.gusgraujo.atsoptimizer.domain.exception.AiServiceException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AiServiceClientTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldPostWithServiceKeyAndParseResponse() throws Exception {
        AtomicReference<String> serviceKey = new AtomicReference<>();
        AtomicReference<String> userId = new AtomicReference<>();
        AtomicReference<String> requestBody = new AtomicReference<>();
        server = startServer(200, "{\"result\":\"ok\"}", serviceKey, userId, requestBody);

        AiServiceClient client = new AiServiceClient(
                webClient(),
                new AiServiceProperties(baseUrl(), "secret-key", Duration.ofSeconds(2), true, true)
        );

        TestResponse response = client.post("/ai/extract/candidate", new TestRequest("CV da Ana"), TestResponse.class);

        assertThat(serviceKey.get()).isEqualTo("secret-key");
        assertThat(userId.get()).isNull();
        assertThat(requestBody.get()).contains("\"rawText\":\"CV da Ana\"");
        assertThat(response.result()).isEqualTo("ok");
    }

    @Test
    void shouldThrowAiServiceExceptionForServerError() throws Exception {
        server = startServer(503, "{\"detail\":\"temporarily down\"}", new AtomicReference<>(), new AtomicReference<>(), new AtomicReference<>());
        AiServiceClient client = new AiServiceClient(
                webClient(),
                new AiServiceProperties(baseUrl(), "secret-key", Duration.ofSeconds(2), true, true)
        );

        assertThatThrownBy(() -> client.post("/ai/extract/candidate", new TestRequest("CV"), TestResponse.class))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(503));
    }

    @Test
    void shouldThrowAiServiceExceptionForClientError() throws Exception {
        server = startServer(422, "{\"detail\":\"invalid contract\"}", new AtomicReference<>(), new AtomicReference<>(), new AtomicReference<>());
        AiServiceClient client = new AiServiceClient(
                webClient(),
                new AiServiceProperties(baseUrl(), "secret-key", Duration.ofSeconds(2), true, true)
        );

        assertThatThrownBy(() -> client.post("/ai/extract/candidate", new TestRequest("CV"), TestResponse.class))
                .isInstanceOf(AiServiceException.class)
                .satisfies(e -> assertThat(((AiServiceException) e).getHttpStatus()).isEqualTo(422));
    }

    private HttpServer startServer(
            int status,
            String responseBody,
            AtomicReference<String> serviceKey,
            AtomicReference<String> userId,
            AtomicReference<String> requestBody
    ) throws IOException {
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(0), 0);
        httpServer.createContext("/ai/extract/candidate", exchange -> {
            serviceKey.set(exchange.getRequestHeaders().getFirst("X-Service-Key"));
            userId.set(exchange.getRequestHeaders().getFirst("X-User-Id"));
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        httpServer.start();
        return httpServer;
    }

    private String baseUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    private WebClient webClient() {
        return WebClient.builder().baseUrl(baseUrl()).build();
    }

    private record TestRequest(String rawText) {}
    private record TestResponse(String result) {}
}
