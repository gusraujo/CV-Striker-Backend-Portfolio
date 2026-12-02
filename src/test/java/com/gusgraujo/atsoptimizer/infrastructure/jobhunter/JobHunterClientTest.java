package com.gusgraujo.atsoptimizer.infrastructure.jobhunter;

import com.gusgraujo.atsoptimizer.domain.exception.JobHunterUnavailableException;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchProfile;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchRequest;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JobHunterClientTest {

    private HttpServer server;

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldCallJobHunterWithServiceKeyAndParseSnakeCaseResponse() throws Exception {
        AtomicReference<String> serviceKey = new AtomicReference<>();
        AtomicReference<String> requestBody = new AtomicReference<>();
        server = startServer(200, """
                {
                  "jobs": [
                    {
                      "title": "Assistente Administrativo",
                      "company": "Acme",
                      "location": "Remoto",
                      "url": "https://example.com/job",
                      "source": "remotive",
                      "posted_at": "2026-04-29",
                      "description_snippet": "Rotinas administrativas com Excel.",
                      "employment_type": "CLT",
                      "seniority": "junior",
                      "is_remote": true,
                      "match_score": 88,
                      "match_reasons": ["A vaga menciona Excel."],
                      "match_gaps": [],
                      "scoring_mode": "heuristic"
                    }
                  ],
                  "total_found": 1,
                  "sources_used": ["remotive"],
                  "partial_failures": [],
                  "cache_hit": false
                }
                """, serviceKey, requestBody);

        JobHunterClient client = new JobHunterClient(
                WebClient.builder(),
                new JobHunterProperties(baseUrl(), "secret-key", Duration.ofSeconds(2))
        );

        JobSearchResponse response = client.search(request());

        assertThat(serviceKey.get()).isEqualTo("secret-key");
        assertThat(requestBody.get()).contains("\"user_id\":\"user-123\"");
        assertThat(requestBody.get()).contains("\"profile_hash\":\"hash-123\"");
        assertThat(requestBody.get()).contains("\"target_title\":\"Assistente Administrativo\"");
        assertThat(response.totalFound()).isEqualTo(1);
        assertThat(response.jobs()).hasSize(1);
        assertThat(response.jobs().get(0).matchScore()).isEqualTo(88);
        assertThat(response.jobs().get(0).postedAt()).hasToString("2026-04-29");
    }

    @Test
    void shouldThrowUnavailableWhenJobHunterReturnsServerError() throws Exception {
        server = startServer(500, "{\"detail\":\"boom\"}", new AtomicReference<>(), new AtomicReference<>());
        JobHunterClient client = new JobHunterClient(
                WebClient.builder(),
                new JobHunterProperties(baseUrl(), "secret-key", Duration.ofSeconds(2))
        );

        assertThatThrownBy(() -> client.search(request()))
                .isInstanceOf(JobHunterUnavailableException.class)
                .hasMessageContaining("Busca de vagas indisponivel");
    }

    private HttpServer startServer(
            int status,
            String responseBody,
            AtomicReference<String> serviceKey,
            AtomicReference<String> requestBody
    ) throws IOException {
        HttpServer httpServer = HttpServer.create(new InetSocketAddress(0), 0);
        httpServer.createContext("/jobs/search", exchange -> {
            serviceKey.set(exchange.getRequestHeaders().getFirst("X-Service-Key"));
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

    private JobSearchRequest request() {
        JobSearchProfile profile = new JobSearchProfile(
                "Assistente Administrativo",
                "junior",
                List.of("Excel", "CRM"),
                List.of("Porto Alegre"),
                "hybrid",
                List.of("pt")
        );
        return new JobSearchRequest("user-123", "hash-123", profile, 10);
    }
}
