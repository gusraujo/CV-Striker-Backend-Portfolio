package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class QuantifiedAchievementDetector {

    public record QuantifiedAchievements(
            int quantifiedBullets,
            int totalBullets,
            double ratio,
            List<String> examples
    ) {}

    private static final Pattern SECTION_HEADER = Pattern.compile(
            "^(RESUMO|OBJETIVO|PERFIL|SOBRE|SUMMARY|OBJECTIVE|PROFILE|ABOUT|" +
            "EXPERI[EÊ]NCIA|EXPERI[EÊ]NCIA PROFISSIONAL|EXPERIENCE|WORK HISTORY|PROFESSIONAL EXPERIENCE|" +
            "EDUCA[CÇ][AÃ]O|FORMA[CÇ][AÃ]O|EDUCATION|ACADEMIC BACKGROUND|" +
            "HABILIDADES|COMPET[EÊ]NCIAS|SKILLS|TECHNICAL SKILLS|" +
            "PROJETOS|PROJECTS|PORTFOLIO|PORTF[OÓ]LIO|" +
            "CERTIFICA[CÇ][ÕOOE]ES|CERTIFICATIONS|IDIOMAS|LANGUAGES)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern PERCENTAGE = Pattern.compile("\\d+\\s*%");

    private static final Pattern NUMBER_WITH_UNIT = Pattern.compile(
            "\\d+\\s*(pessoas|usuários|usuarios|users|clientes|clients|mil|milhões|milhoes|k\\b|M\\b)",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern MONETARY = Pattern.compile(
            "R\\$\\s*\\d+|\\$\\s*\\d+|USD\\s*\\d+",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern MULTIPLIER = Pattern.compile("\\d+[xX]\\b");

    public QuantifiedAchievements detect(String text) {
        if (text == null || text.isBlank()) {
            return new QuantifiedAchievements(0, 0, 0.0, List.of());
        }

        List<String> bullets = extractBullets(text);
        int total = bullets.size();
        if (total == 0) {
            return new QuantifiedAchievements(0, 0, 0.0, List.of());
        }

        List<String> examples = new ArrayList<>();
        int quantified = 0;

        for (String bullet : bullets) {
            if (isQuantified(bullet)) {
                quantified++;
                if (examples.size() < 3) {
                    examples.add(bullet);
                }
            }
        }

        double ratio = (double) quantified / total;
        return new QuantifiedAchievements(quantified, total, ratio, List.copyOf(examples));
    }

    public QuantifiedAchievements detect(List<String> bullets) {
        int total = bullets.size();
        if (total == 0) {
            return new QuantifiedAchievements(0, 0, 0.0, List.of());
        }
        List<String> examples = new ArrayList<>();
        int quantified = 0;
        for (String bullet : bullets) {
            if (isQuantified(bullet)) {
                quantified++;
                if (examples.size() < 3) examples.add(bullet);
            }
        }
        double ratio = (double) quantified / total;
        return new QuantifiedAchievements(quantified, total, ratio, List.copyOf(examples));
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

    private boolean isQuantified(String bullet) {
        return PERCENTAGE.matcher(bullet).find()
                || NUMBER_WITH_UNIT.matcher(bullet).find()
                || MONETARY.matcher(bullet).find()
                || MULTIPLIER.matcher(bullet).find();
    }
}
