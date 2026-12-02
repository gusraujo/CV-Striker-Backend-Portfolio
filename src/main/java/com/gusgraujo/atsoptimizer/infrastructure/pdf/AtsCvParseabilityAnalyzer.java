package com.gusgraujo.atsoptimizer.infrastructure.pdf;

import com.gusgraujo.atsoptimizer.domain.candidate.CvParseabilityHints;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AtsCvParseabilityAnalyzer {

    private static final int MIN_TEXT_LENGTH = 300;
    private static final List<String> EXPECTED_SECTIONS = List.of(
            "experiência", "experience", "educação", "education",
            "skills", "habilidades", "formação"
    );

    public CvParseabilityHints analyze(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return new CvParseabilityHints(0, List.of("Nenhum texto extraído do PDF. O arquivo pode ser baseado em imagem."));
        }

        List<String> warnings = new ArrayList<>();
        String lower = rawText.toLowerCase();

        if (rawText.length() < MIN_TEXT_LENGTH) {
            warnings.add("Texto muito curto (" + rawText.length() + " chars). O PDF pode ser uma imagem escaneada — ATS não consegue ler.");
        }

        boolean hasSection = EXPECTED_SECTIONS.stream().anyMatch(lower::contains);
        if (!hasSection) {
            warnings.add("Nenhuma seção padrão detectada (Experiência, Educação, Skills). ATS pode não estruturar seu currículo corretamente.");
        }

        double avgLineLength = rawText.lines()
                .filter(l -> !l.isBlank())
                .mapToLong(String::length)
                .average()
                .orElse(0.0);
        if (avgLineLength < 15) {
            warnings.add("Linhas muito curtas (média " + (long) avgLineLength + " chars). Pode indicar layout de múltiplas colunas que confunde leitores ATS.");
        }

        int score = Math.max(0, 100 - (warnings.size() * 30));
        return new CvParseabilityHints(score, warnings);
    }
}
