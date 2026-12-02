package com.gusgraujo.atsoptimizer.infrastructure.ai;

import org.springframework.stereotype.Component;

@Component
public class LinkedInTextImprovementService {

    private static final String SYSTEM = """
            Você é um especialista em otimização de perfil LinkedIn para o mercado brasileiro.
            Melhore os textos mantendo especificidade, verbos de ação e impacto quantificado.
            Retorne APENAS o texto melhorado — sem prefixos, sem explicações, sem aspas envolvendo a resposta.""";

    private static final int MAX_CONTENT_LENGTH = 8_000;

    private final AiClient aiClient;

    public LinkedInTextImprovementService(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public String improve(String type, String content, String context) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Conteúdo vazio.");
        if (content.length() > MAX_CONTENT_LENGTH) throw new IllegalArgumentException("Conteúdo excede o limite permitido.");
        return aiClient.executeText(SYSTEM, buildPrompt(type, content.trim(), context));
    }

    private String buildPrompt(String type, String content, String context) {
        return switch (type) {
            case "headline" ->
                "Melhore este headline de LinkedIn. Máximo 220 caracteres. " +
                "Formato: Cargo + senioridade + 2-3 tecnologias + diferencial específico. " +
                "Retorne apenas o headline melhorado.\n\nHeadline atual:\n" + content;

            case "about" ->
                "Melhore esta seção 'Sobre' do LinkedIn. Seja específico: trajetória com tecnologias, " +
                "escala de sistemas, impacto quantificado. Voz ativa. Máximo 2600 caracteres. " +
                "Retorne apenas o texto melhorado.\n\nSobre atual:\n" + content;

            case "experience" ->
                "Melhore estes bullets de experiência para o cargo '" +
                (context != null && !context.isBlank() ? context : "não especificado") + "'. " +
                "Use verbos de ação no passado + escopo + resultado quantificado. " +
                "Um bullet por linha, começando com '•'. Retorne apenas os bullets melhorados.\n\nBullets atuais:\n" + content;

            default -> throw new IllegalArgumentException("Tipo inválido: " + type);
        };
    }
}
