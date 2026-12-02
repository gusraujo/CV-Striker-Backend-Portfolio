package com.gusgraujo.atsoptimizer.infrastructure.linkedin;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class LinkedInProfileFetcher {

    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/124.0.0.0 Safari/537.36";

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final WebClient webClient;

    public LinkedInProfileFetcher(WebClient.Builder builder) {
        this.webClient = builder
                .defaultHeader("User-Agent", USER_AGENT)
                .defaultHeader("Accept-Language", "pt-BR,pt;q=0.9,en-US;q=0.8,en;q=0.7")
                .defaultHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build();
    }

    /**
     * Fetches a LinkedIn public profile URL and returns the extracted plain text.
     * Throws {@link LinkedInFetchException} if the profile is private, blocked, or unreachable.
     */
    public String fetchProfileText(String url) {
        validateUrl(url);

        String html = webClient.get()
                .uri(url)
                .retrieve()
                .onStatus(status -> status.value() == 999 || status.is3xxRedirection(),
                        response -> Mono.error(new LinkedInFetchException(
                                "LinkedIn bloqueou o acesso ou o perfil é privado. " +
                                "Exporte seu perfil como PDF pelo LinkedIn (Perfil → Mais → Salvar como PDF) e faça upload.")))
                .bodyToMono(String.class)
                .timeout(TIMEOUT)
                .onErrorMap(WebClientResponseException.class, e ->
                        new LinkedInFetchException("Erro ao acessar o LinkedIn (HTTP " + e.getStatusCode().value() + "). " +
                                "Tente exportar o PDF do perfil diretamente pelo LinkedIn."))
                .onErrorMap(Exception.class, e -> {
                    if (e instanceof LinkedInFetchException) return e;
                    return new LinkedInFetchException("Não foi possível acessar o perfil. Verifique a URL e tente novamente.");
                })
                .block();

        if (html == null || html.isBlank()) {
            throw new LinkedInFetchException("LinkedIn retornou resposta vazia. O perfil pode ser privado.");
        }

        String text = extractTextFromHtml(html);

        if (isBlockedResponse(text)) {
            throw new LinkedInFetchException(
                    "LinkedIn bloqueou o acesso ou exige login para este perfil. " +
                    "Exporte seu perfil como PDF pelo LinkedIn (Perfil → Mais → Salvar como PDF) e faça upload.");
        }

        if (text.length() < 100) {
            throw new LinkedInFetchException("Conteúdo do perfil insuficiente. Verifique se a URL está correta e se o perfil é público.");
        }

        return text;
    }

    private String extractTextFromHtml(String html) {
        Document doc = Jsoup.parse(html);

        // Remove elementos que não contêm informação de CV
        doc.select("script, style, nav, footer, header, [class*='cookie'], [class*='banner'], [class*='ad-'], [id*='ad-']").remove();

        // Tenta extrair JSON-LD primeiro (mais estruturado)
        Element jsonLd = doc.selectFirst("script[type='application/ld+json']");
        if (jsonLd != null) {
            String structured = jsonLd.data().trim();
            if (!structured.isBlank()) {
                return "LinkedIn Profile Data:\n" + structured + "\n\n" + doc.body().text();
            }
        }

        return doc.body().text();
    }

    private boolean isBlockedResponse(String text) {
        String lower = text.toLowerCase();
        return lower.contains("authwall") ||
               lower.contains("join linkedin") ||
               lower.contains("sign in") && lower.contains("linkedin") ||
               lower.contains("log in to linkedin") ||
               lower.contains("be seen by people who matter");
    }

    private void validateUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new LinkedInFetchException("URL do LinkedIn não pode ser vazia.");
        }
        if (!url.startsWith("https://www.linkedin.com/in/") && !url.startsWith("https://linkedin.com/in/")) {
            throw new LinkedInFetchException("URL inválida. Use o formato: https://www.linkedin.com/in/seu-perfil");
        }
    }
}
