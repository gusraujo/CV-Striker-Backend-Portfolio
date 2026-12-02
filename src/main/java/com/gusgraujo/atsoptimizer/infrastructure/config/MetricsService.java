package com.gusgraujo.atsoptimizer.infrastructure.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Centraliza todas as métricas customizadas do CV Striker via Micrometer.
 *
 * Responsabilidade: contadores/timers em memória, exportados para Prometheus/
 * Google Cloud Monitoring. Ideal para alertas em tempo real e SLOs operacionais.
 *
 * NÃO persiste no banco — isso é responsabilidade do ActivityTrackingService
 * (analytics de produto) e do LlmUsageService (custo de IA).
 *
 * Registro lazy via getOrCreate — evita duplicates.
 */
@Component
@RequiredArgsConstructor
public class MetricsService {

    private final MeterRegistry registry;

    // ── Analysis Counters ───────────────────────────────────────

    public void recordAnalysis(boolean success) {
        Counter.builder("cv.analysis.total")
                .description("Total de análises de compatibilidade realizadas")
                .tag("result", success ? "success" : "error")
                .register(registry)
                .increment();
    }

    public void recordAnalysisDuration(long millis) {
        Timer.builder("cv.analysis.duration")
                .description("Tempo de processamento da análise CV × vaga")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry)
                .record(millis, TimeUnit.MILLISECONDS);
    }

    public void recordAnalysisLimited() {
        Counter.builder("cv.analysis.limited.total")
                .description("Usuários free que atingiram o limite mensal")
                .register(registry)
                .increment();
    }

    // ── PDF Extraction ──────────────────────────────────────────

    public void recordPdfExtraction(boolean success) {
        Counter.builder("cv.pdf.extraction.total")
                .description("Extrações de texto de PDF")
                .tag("result", success ? "success" : "error")
                .register(registry)
                .increment();
    }

    // ── AI Calls ────────────────────────────────────────────────

    public void recordAiCall(String model, String promptType, boolean success) {
        Counter.builder("cv.ai.calls.total")
                .description("Chamadas à API de IA (Gemini)")
                .tag("model", model)
                .tag("type", promptType)
                .tag("result", success ? "success" : "error")
                .register(registry)
                .increment();
    }

    public void recordAiCallDuration(String model, String promptType, long millis) {
        Timer.builder("cv.ai.call.duration")
                .description("Latência da chamada de IA")
                .tag("model", model)
                .tag("type", promptType)
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry)
                .record(millis, TimeUnit.MILLISECONDS);
    }

    public void recordAiTokens(String model, String promptType, int promptTokens, int completionTokens) {
        List<Tag> tags = List.of(Tag.of("model", model), Tag.of("type", promptType));
        Counter.builder("cv.ai.tokens.prompt")
                .description("Tokens de entrada enviados à IA")
                .tags(tags)
                .register(registry)
                .increment(promptTokens);
        Counter.builder("cv.ai.tokens.completion")
                .description("Tokens de saída gerados pela IA")
                .tags(tags)
                .register(registry)
                .increment(completionTokens);
    }
    public void recordProductEvent(String category, String eventName, String outcome) {
        Counter.builder("cv.product.events.total")
                .description("Eventos de produto rastreados no backend")
                .tag("category", category)
                .tag("event", eventName)
                .tag("outcome", outcome)
                .register(registry)
                .increment();
    }

    public void recordSubscriptionEvent(String eventType, String outcome) {
        Counter.builder("cv.subscription.events.total")
                .description("Eventos de assinatura processados pelo backend")
                .tag("event", eventType)
                .tag("outcome", outcome)
                .register(registry)
                .increment();
    }
}
