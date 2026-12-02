package com.gusgraujo.atsoptimizer.infrastructure.analysis;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AtsPreAnalyzer {

    private static final Set<String> STOP_WORDS = new java.util.HashSet<>(java.util.Arrays.asList(
            "a", "o", "e", "é", "de", "do", "da", "dos", "das", "em", "no", "na",
            "nos", "nas", "um", "uma", "uns", "umas", "para", "por", "com", "que",
            "se", "ao", "às", "ou", "mas", "mais", "como", "seu", "sua", "seus",
            "suas", "este", "esta", "esse", "essa", "the", "an", "and", "or",
            "in", "on", "at", "to", "for", "of", "with", "is", "are", "was", "be",
            "as", "by", "from", "that", "this", "it", "have", "has", "will", "not",
            "you", "your", "we", "our", "they", "their", "can", "must", "should",
            "work", "team", "good", "strong", "ability", "skills", "experience",
            "year", "years", "time", "new", "high", "well", "also", "other",
            "boa", "bom", "forte", "fortes", "alta", "alto", "baixa", "baixo",
            "capacidade", "habilidade", "colaborativa", "colaborativo",
            "ambientes", "ambiente", "comunicacao", "proativo", "proativa",
            "dinamico", "organizado", "organizada", "responsavel", "dedicado",
            "criterio", "perfil", "atuacao", "atuando", "sempre", "muito",
            "forma", "nivel", "todas", "todos", "cada", "entre", "sobre"
    ));

    private static final int MIN_KEYWORD_LENGTH = 3;

    public AtsPreviewResult analyze(String rawCvText, String jobDescription) {
        Set<String> cvTokens = tokenize(rawCvText != null ? rawCvText : "");
        Set<String> jobTokens = tokenize(jobDescription);

        List<String> found = jobTokens.stream()
                .filter(cvTokens::contains)
                .sorted()
                .toList();

        List<String> missing = jobTokens.stream()
                .filter(t -> !cvTokens.contains(t))
                .sorted()
                .toList();

        int totalKeywords = found.size() + missing.size();
        double matchPercentage = totalKeywords == 0 ? 0.0
                : (found.size() * 100.0) / totalKeywords;

        int estimatedScore = (int) Math.round(matchPercentage * 0.7 + (rawCvText != null && !rawCvText.isBlank() ? 20 : 0));
        estimatedScore = Math.min(95, Math.max(0, estimatedScore));

        int tokenCount = jobDescription.split("\\s+").length;

        String recommendation = matchPercentage < 40.0 ? "LOW_MATCH" : "PROCEED";

        return new AtsPreviewResult(
                estimatedScore,
                found,
                missing,
                matchPercentage,
                tokenCount,
                recommendation
        );
    }

    private Set<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-záàâãéèêíìóòôõúùûç+#./\\-]+"))
                .filter(t -> t.length() >= MIN_KEYWORD_LENGTH)
                .filter(t -> !STOP_WORDS.contains(t))
                .collect(Collectors.toSet());
    }

    public record AtsPreviewResult(
            int estimatedScore,
            List<String> keywordsFound,
            List<String> keywordsMissing,
            double matchPercentage,
            int tokenCount,
            String recommendation
    ) {}
}
