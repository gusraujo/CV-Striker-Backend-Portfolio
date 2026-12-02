package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Component
public class ActionVerbAnalyzer {

    public record ActionVerbAnalysis(
            int verbStartingBullets,
            int totalBullets,
            double ratio,
            List<String> missingVerbExamples
    ) {}

    private static final Pattern SECTION_HEADER = Pattern.compile(
            "^(RESUMO|OBJETIVO|PERFIL|SOBRE|SUMMARY|OBJECTIVE|PROFILE|ABOUT|" +
            "EXPERI[EÊ]NCIA|EXPERI[EÊ]NCIA PROFISSIONAL|EXPERIENCE|WORK HISTORY|PROFESSIONAL EXPERIENCE|" +
            "EDUCA[CÇ][AÃ]O|FORMA[CÇ][AÃ]O|EDUCATION|ACADEMIC BACKGROUND|" +
            "HABILIDADES|COMPET[EÊ]NCIAS|SKILLS|TECHNICAL SKILLS|" +
            "PROJETOS|PROJECTS|PORTFOLIO|PORTF[OÓ]LIO|" +
            "CERTIFICA[CÇ][ÕOOE]ES|CERTIFICATIONS|IDIOMAS|LANGUAGES)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    // Bullet chars to strip from the start of a line before verb check
    private static final Pattern BULLET_PREFIX = Pattern.compile("^[\\s•\\-*]+");

    // PT-BR verb prefixes (startsWith check, lowercased)
    private static final Set<String> PT_VERB_PREFIXES = Set.of(
            "liderou", "gerenci", "coordenou", "coordena", "supervisionou",
            "desenvolveu", "desenvolv", "implementou", "implement", "arquitetou",
            "refatorou", "otimizou", "otimiz", "reduziu", "reduz",
            "aumentou", "aument", "melhorou", "melhoro", "criou",
            "construiu", "entregou", "lançou", "lancou", "definiu",
            "estabeleceu", "conduziu", "colaborou", "apoiou", "treinou",
            "mentoreou", "automatizou", "automat", "migrou", "integrou",
            "configurou", "monitorou", "analisou", "identificou", "projetou",
            "planejou", "documentou", "manteve", "implantou"
    );

    // EN verb prefixes (startsWith check, lowercased)
    private static final Set<String> EN_VERB_PREFIXES = Set.of(
            "led", "managed", "coordinated", "supervised", "developed",
            "implemented", "architected", "refactored", "optimized", "reduced",
            "increased", "improved", "created", "built", "delivered",
            "launched", "defined", "established", "conducted", "collaborated",
            "supported", "trained", "mentored", "automated", "migrated",
            "integrated", "configured", "monitored", "analyzed", "identified",
            "designed", "planned", "documented", "maintained", "deployed",
            "streamlined", "accelerated", "spearheaded", "drove", "achieved"
    );

    public ActionVerbAnalysis analyze(String text) {
        if (text == null || text.isBlank()) {
            return new ActionVerbAnalysis(0, 0, 0.0, List.of());
        }

        List<String> bullets = extractBullets(text);
        int total = bullets.size();
        if (total == 0) {
            return new ActionVerbAnalysis(0, 0, 0.0, List.of());
        }

        int verbCount = 0;
        List<String> missingVerbExamples = new ArrayList<>();

        for (String bullet : bullets) {
            String stripped = BULLET_PREFIX.matcher(bullet).replaceFirst("").trim();
            String firstWord = extractFirstWord(stripped).toLowerCase();

            if (startsWithActionVerb(firstWord)) {
                verbCount++;
            } else if (missingVerbExamples.size() < 3) {
                missingVerbExamples.add(bullet);
            }
        }

        double ratio = (double) verbCount / total;
        return new ActionVerbAnalysis(verbCount, total, ratio, List.copyOf(missingVerbExamples));
    }

    public ActionVerbAnalysis analyze(List<String> bullets) {
        int total = bullets.size();
        if (total == 0) {
            return new ActionVerbAnalysis(0, 0, 0.0, List.of());
        }
        int verbCount = 0;
        List<String> missingVerbExamples = new ArrayList<>();
        for (String bullet : bullets) {
            String stripped = BULLET_PREFIX.matcher(bullet).replaceFirst("").trim();
            String firstWord = extractFirstWord(stripped).toLowerCase();
            if (startsWithActionVerb(firstWord)) {
                verbCount++;
            } else if (missingVerbExamples.size() < 3) {
                missingVerbExamples.add(bullet);
            }
        }
        double ratio = (double) verbCount / total;
        return new ActionVerbAnalysis(verbCount, total, ratio, List.copyOf(missingVerbExamples));
    }

    private List<String> extractBullets(String text) {
        List<String> bullets = new ArrayList<>();
        for (String line : text.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (!trimmed.isBlank() && !SECTION_HEADER.matcher(trimmed).matches()) {
                bullets.add(trimmed);
            }
        }
        return bullets;
    }

    private String extractFirstWord(String text) {
        int spaceIdx = text.indexOf(' ');
        return spaceIdx == -1 ? text : text.substring(0, spaceIdx);
    }

    private boolean startsWithActionVerb(String firstWord) {
        if (firstWord.isBlank()) return false;
        for (String prefix : PT_VERB_PREFIXES) {
            if (firstWord.startsWith(prefix)) return true;
        }
        for (String prefix : EN_VERB_PREFIXES) {
            if (firstWord.startsWith(prefix)) return true;
        }
        return false;
    }
}
