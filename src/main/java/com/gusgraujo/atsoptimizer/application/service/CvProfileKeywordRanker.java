package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CvProfileRankResult;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Project;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class CvProfileKeywordRanker {

    private static final Set<String> STOPWORDS = Set.of(
        "a", "as", "o", "os", "um", "uma", "de", "da", "do", "das", "dos", "em", "no", "na",
        "nos", "nas", "para", "por", "com", "sem", "que", "e", "ou", "ao", "aos", "sua", "seu",
        "suas", "seus", "como", "mais", "menos", "vaga", "empresa", "time", "pessoa", "profissional",
        "experiencia", "conhecimento", "responsabilidades", "requisitos", "desejavel", "diferencial"
    );

    private static final List<String> PHRASE_DICTIONARY = List.of(
        "java", "spring boot", "typescript", "javascript", "react", "next.js", "node.js", "python",
        "sql", "postgresql", "mysql", "oracle", "aws", "azure", "docker", "kubernetes", "devops",
        "ci cd", "git", "microservices", "apis", "rest", "scrum", "kanban", "agile", "product manager",
        "product owner", "ux", "ui", "figma", "design system", "marketing digital", "social media",
        "seo", "crm", "salesforce", "hubspot", "customer success", "vendas", "vendas consultivas",
        "b2b", "negociacao", "atendimento ao cliente", "power bi", "excel", "financeiro", "logistica",
        "compras", "recrutamento", "people analytics", "gestao de projetos", "lideranca"
    );

    public CvProfileRankResult rank(CvProfile profile, String jobDescription) {
        return rank(profile, jobDescription, false);
    }

    public CvProfileRankResult rank(CvProfile profile, String jobDescription, boolean isOutdated) {
        String normalizedJob = normalize(jobDescription);
        List<String> jobKeywords = extractJobKeywords(normalizedJob);
        List<String> profileKeywords = collectProfileKeywords(profile);
        Set<String> normalizedProfileKeywords = normalizedSet(profileKeywords);
        Set<String> matched = new LinkedHashSet<>();

        for (String keyword : profileKeywords) {
            String normalizedKeyword = normalize(keyword);
            if (normalizedKeyword.length() < 2) {
                continue;
            }
            if (matches(normalizedJob, normalizedKeyword)) {
                matched.add(keyword.trim());
            }
        }

        List<String> missing = jobKeywords.stream()
            .filter(keyword -> !profileContains(normalizedProfileKeywords, normalize(keyword)))
            .limit(8)
            .toList();

        int priorityMatches = countPriorityMatches(profile.priorityKeywords(), normalizedJob);
        int targetRoleBoost = targetRoleMatches(profile.targetRole(), normalizedJob) ? 8 : 0;
        int priorityBoost = Math.min(priorityMatches * 2, 8);
        int seniorityBoost = normalize(profile.seniority()).isBlank()
            ? 0
            : (matches(normalizedJob, normalize(profile.seniority())) ? 3 : 0);
        int boost = targetRoleBoost + priorityBoost + seniorityBoost;
        int base = calculateBaseScore(matched.size(), missing.size());
        int score = Math.min(100, base + boost);

        List<String> matchedKeywords = matched.stream().limit(12).toList();
        String explanation = buildExplanation(matchedKeywords, missing, boost > 0);

        return new CvProfileRankResult(
            profile.id(),
            profile.name(),
            profile.targetRole(),
            score,
            matchedKeywords,
            missing,
            boost > 0,
            explanation,
            profile.archived(),
            isOutdated
        );
    }

    private int calculateBaseScore(int matchedCount, int missingCount) {
        if (matchedCount == 0) {
            return 0;
        }
        int denominator = Math.max(matchedCount + missingCount + 3, 1);
        return (int) Math.round((matchedCount * 100.0) / denominator);
    }

    private String buildExplanation(List<String> matched, List<String> missing, boolean boosted) {
        if (matched.isEmpty()) {
            return "Pouca aderencia direta encontrada entre este CV e a vaga.";
        }

        String firstMatches = String.join(", ", matched.stream().limit(3).toList());
        String reason = "Esta variação tem maior aderência por: " + firstMatches + ".";
        if (!missing.isEmpty()) {
            reason += " Ainda faltam sinais como " + String.join(", ", missing.stream().limit(3).toList()) + ".";
        }
        if (boosted) {
            reason += " O foco do CV tambem ajudou no ranking.";
        }
        return reason;
    }

    private List<String> extractJobKeywords(String normalizedJob) {
        LinkedHashSet<String> keywords = new LinkedHashSet<>();
        for (String phrase : PHRASE_DICTIONARY) {
            String normalizedPhrase = normalize(phrase);
            if (matches(normalizedJob, normalizedPhrase)) {
                keywords.add(phrase);
            }
        }

        Map<String, Integer> frequency = new LinkedHashMap<>();
        for (String token : normalizedJob.split("\\s+")) {
            if (token.length() < 3 || STOPWORDS.contains(token)) {
                continue;
            }
            frequency.merge(token, 1, Integer::sum);
        }

        frequency.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
            .limit(18)
            .map(Map.Entry::getKey)
            .forEach(keywords::add);

        return keywords.stream().limit(24).toList();
    }

    private List<String> collectProfileKeywords(CvProfile profile) {
        List<String> keywords = new ArrayList<>();
        addIfPresent(keywords, profile.targetRole());
        addIfPresent(keywords, profile.area());
        addIfPresent(keywords, profile.seniority());
        addAll(keywords, profile.priorityKeywords());

        ResumeVariantData data = profile.resumeData();
        if (data == null) {
            return keywords;
        }

        Skills skills = data.skills();
        if (skills != null) {
            addAll(keywords, skills.technical());
            addAll(keywords, skills.soft());
        }

        if (data.experiences() != null) {
            for (Experience experience : data.experiences()) {
                addIfPresent(keywords, experience.role());
                addAll(keywords, experience.technologies());
            }
        }

        if (data.projects() != null) {
            for (Project project : data.projects()) {
                addIfPresent(keywords, project.name());
                addAll(keywords, project.technologies());
            }
        }

        return keywords.stream()
            .filter(value -> value != null && !value.isBlank())
            .map(String::trim)
            .distinct()
            .toList();
    }

    private Set<String> normalizedSet(List<String> values) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String value : values) {
            String key = normalize(value);
            if (!key.isBlank()) {
                normalized.add(key);
            }
        }
        return normalized;
    }

    private boolean profileContains(Set<String> profileKeywords, String jobKeyword) {
        if (jobKeyword.isBlank()) {
            return false;
        }
        for (String profileKeyword : profileKeywords) {
            if (profileKeyword.equals(jobKeyword) || profileKeyword.contains(jobKeyword) || jobKeyword.contains(profileKeyword)) {
                return true;
            }
        }
        return false;
    }

    private int countPriorityMatches(List<String> priorityKeywords, String normalizedJob) {
        if (priorityKeywords == null) {
            return 0;
        }
        int count = 0;
        for (String keyword : priorityKeywords) {
            if (matches(normalizedJob, normalize(keyword))) {
                count++;
            }
        }
        return count;
    }

    private boolean targetRoleMatches(String targetRole, String normalizedJob) {
        String normalizedRole = normalize(targetRole);
        if (normalizedRole.isBlank()) {
            return false;
        }
        if (matches(normalizedJob, normalizedRole)) {
            return true;
        }
        int matchedTokens = 0;
        for (String token : normalizedRole.split("\\s+")) {
            if (token.length() >= 3 && matches(normalizedJob, token)) {
                matchedTokens++;
            }
        }
        return matchedTokens >= 2;
    }

    private boolean matches(String normalizedText, String normalizedKeyword) {
        return !normalizedKeyword.isBlank() && (" " + normalizedText + " ").contains(" " + normalizedKeyword + " ");
    }

    private void addIfPresent(List<String> values, String value) {
        if (value != null && !value.isBlank()) {
            values.add(value);
        }
    }

    private void addAll(List<String> values, List<String> additions) {
        if (additions != null) {
            additions.stream()
                .filter(value -> value != null && !value.isBlank())
                .forEach(values::add);
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        String withoutAccents = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
        return withoutAccents
            .toLowerCase(Locale.ROOT)
            .replace("c#", "csharp")
            .replace("c++", "cplusplus")
            .replaceAll("[^a-z0-9+#.]+", " ")
            .replaceAll("\\s+", " ")
            .trim();
    }
}
