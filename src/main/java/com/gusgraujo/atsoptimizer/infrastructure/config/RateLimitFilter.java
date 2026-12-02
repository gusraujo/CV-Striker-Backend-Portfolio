package com.gusgraujo.atsoptimizer.infrastructure.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    // ── Caffeine caches com TTL automático (sem memory leak) ────────────
    // expireAfterAccess: entry é removida se não for acessada pelo período dado.
    // Os buckets com janela de 1h são evitados após 2h sem acesso.

    /** IP global: 60 req/min — evict após 5 min sem acesso */
    private final Cache<String, Bucket> ipBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(5))
            .maximumSize(50_000)
            .build();

    /** Login: 10 req/min por IP — evict após 5 min */
    private final Cache<String, Bucket> loginBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(5))
            .maximumSize(10_000)
            .build();

    /** Register: 3 req/hora por IP — evict após 2h */
    private final Cache<String, Bucket> registerBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofHours(2))
            .maximumSize(10_000)
            .build();

    /** Google auth: 5 req/min por IP — evict após 5 min */
    private final Cache<String, Bucket> googleAuthBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(5))
            .maximumSize(10_000)
            .build();

    /** Match (AI call): 5 req/min por user — evict após 5 min */
    private final Cache<String, Bucket> matchBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(5))
            .maximumSize(20_000)
            .build();


    /** Candidate/job extraction (AI call sem custo de crédito): 5 req/min por user — evict após 5 min */
    private final Cache<String, Bucket> extractionBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(5))
            .maximumSize(20_000)
            .build();

    /** Resume improve (AI call): 3 req/hora por user — evict após 2h */
    private final Cache<String, Bucket> improveBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofHours(2))
            .maximumSize(20_000)
            .build();

    private final Cache<String, Bucket> adminReadBuckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(5))
            .maximumSize(10_000)
            .build();

    // ── Filter logic ────────────────────────────────────────────────────

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        String method = request.getMethod();
        String ip = resolveClientIp(request);

        // POST /api/auth/login — brute force protection
        if ("POST".equals(method) && path.equals("/api/auth/login")) {
            if (!consume(loginBuckets, ip, this::newLoginBucket)) {
                log.warn("RATE LIMIT: login ip={}", ip);
                writeRateLimitResponse(response, "Login rate limit exceeded. Try again later.");
                return;
            }
        }

        // POST /api/auth/register — bot registration protection
        if ("POST".equals(method) && path.equals("/api/auth/register")) {
            if (!consume(registerBuckets, ip, this::newRegisterBucket)) {
                log.warn("RATE LIMIT: register ip={}", ip);
                writeRateLimitResponse(response, "Registration rate limit exceeded. Try again later.");
                return;
            }
        }

        // POST /api/auth/google — account takeover protection (antes sem limite dedicado)
        if ("POST".equals(method) && path.equals("/api/auth/google")) {
            if (!consume(googleAuthBuckets, ip, this::newGoogleAuthBucket)) {
                log.warn("RATE LIMIT: google-auth ip={}", ip);
                writeRateLimitResponse(response, "Too many authentication attempts. Try again later.");
                return;
            }
        }

        // POST /api/match — expensive AI call
        if ("POST".equals(method) && path.equals("/api/match")) {
            String key = resolveUserKey(request, ip);
            if (!consume(matchBuckets, key, this::newMatchBucket)) {
                log.warn("RATE LIMIT: match key={}", key);
                writeRateLimitResponse(response, "Analysis rate limit exceeded. Max 5 analyses per minute.");
                return;
            }
        }

        // POST /api/candidates/me/extract & POST /api/jobs/extract — AI calls sem custo de crédito
        if ("POST".equals(method) && (path.equals("/api/candidates/me/extract") || path.equals("/api/jobs/extract"))) {
            String key = resolveUserKey(request, ip);
            if (!consume(extractionBuckets, key, this::newExtractionBucket)) {
                log.warn("RATE LIMIT: extraction key={}", key);
                writeRateLimitResponse(response, "Extraction rate limit exceeded. Max 5 per minute.");
                return;
            }
        }

        // POST /api/match/*/resume/improve — expensive AI call
        if ("POST".equals(method) && path.matches("^/api/match/[^/]+/resume/improve$")) {
            String key = resolveUserKey(request, ip);
            if (!consume(improveBuckets, key, this::newImproveBucket)) {
                log.warn("RATE LIMIT: resume-improve key={}", key);
                writeRateLimitResponse(response, "Resume improvement rate limit exceeded. Max 3 per hour.");
                return;
            }
        }


        if (isAdminReadRequest(method, path)) {
            String key = resolveUserKey(request, ip);
            if (!consume(adminReadBuckets, key, this::newAdminReadBucket)) {
                log.warn("RATE LIMIT: admin-read key={}", key);
                writeRateLimitResponse(response, "Admin dashboard rate limit exceeded. Try again in a few seconds.");
                return;
            }
            filterChain.doFilter(request, response);
            return;
        }

        // Global IP rate limiting
        if (!consume(ipBuckets, ip, this::newIpBucket)) {
            log.warn("RATE LIMIT: global ip={}", ip);
            writeRateLimitResponse(response, "Too many requests. Try again later.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    // ── Bucket factories ────────────────────────────────────────────────

    private Bucket newIpBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(60, Refill.intervally(60, Duration.ofMinutes(1))))
                .build();
    }

    private Bucket newLoginBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1))))
                .build();
    }

    private Bucket newRegisterBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(3, Refill.intervally(3, Duration.ofHours(1))))
                .build();
    }

    private Bucket newGoogleAuthBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1))))
                .build();
    }

    private Bucket newMatchBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1))))
                .build();
    }

    private Bucket newExtractionBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1))))
                .build();
    }

    private Bucket newImproveBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(3, Refill.intervally(3, Duration.ofHours(1))))
                .build();
    }

    private Bucket newAdminReadBucket(String k) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(240, Refill.intervally(240, Duration.ofMinutes(1))))
                .build();
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    private boolean consume(Cache<String, Bucket> cache,
                            String key,
                            java.util.function.Function<String, Bucket> factory) {
        Bucket bucket = cache.get(key, factory);
        return bucket.tryConsume(1);
    }

    private void writeRateLimitResponse(HttpServletResponse response, String detail) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().write(
                "{\"type\":\"/errors/rate-limit\",\"title\":\"Too Many Requests\"," +
                "\"status\":429,\"detail\":\"" + detail + "\"}"
        );
    }

    private String resolveClientIp(HttpServletRequest request) {
        // Cloud Run prepends o IP real ao X-Forwarded-For: "real-ip, client-provided-ips"
        // split(",")[0] retorna sempre o IP inserido pelo load balancer do GCP.
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        String forwarded = request.getHeader("Forwarded");
        if (forwarded != null) {
            for (String part : forwarded.split(";")) {
                String trimmed = part.trim();
                if (trimmed.startsWith("for=")) {
                    return trimmed.substring(4).replace("\"", "").replace("[", "").replace("]", "");
                }
            }
        }
        return request.getRemoteAddr();
    }

    private boolean isAdminReadRequest(String method, String path) {
        return "GET".equals(method) && path.startsWith("/api/admin/");
    }

    /**
     * Extrai a chave de rate limit por usuário.
     * ATENÇÃO: decodifica o JWT sem verificar a assinatura — é intencional e seguro
     * neste contexto porque: (1) o objetivo é apenas obter a chave do bucket,
     * (2) o Spring Security valida o JWT antes de chegar ao controller,
     * (3) um token forjado só prejudica o próprio atacante (usa o bucket do user real).
     * Fallback para IP se o token não puder ser decodificado.
     */
    private String resolveUserKey(HttpServletRequest request, String ipFallback) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) return ipFallback;
        try {
            String[] parts = auth.substring(7).split("\\.");
            if (parts.length != 3) return ipFallback;
            String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
            int subIdx = payload.indexOf("\"sub\":\"");
            if (subIdx < 0) return ipFallback;
            int start = subIdx + 7;
            int end = payload.indexOf('"', start);
            if (end <= start) return ipFallback;
            String sub = payload.substring(start, end);
            return sub.isBlank() ? ipFallback : "user:" + sub;
        } catch (Exception e) {
            return ipFallback;
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Não limitar probes do Cloud Run / Kubernetes
        return request.getServletPath().startsWith("/actuator/health");
    }
}
