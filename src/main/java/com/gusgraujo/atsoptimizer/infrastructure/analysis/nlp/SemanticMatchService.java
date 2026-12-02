package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.SemanticMatchResult;
import com.gusgraujo.atsoptimizer.domain.match.SemanticSkillMatch;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.CompositeWeightsProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SemanticMatchService {

    private final EmbeddingCacheService embeddingCache;
    private final CompositeWeightsProperties weights;

    public SemanticMatchResult match(Resume resume, Job job) {
        List<String> cvSkills    = extractCvSkills(resume);
        List<String> reqSkills   = extractRequiredSkills(job);
        List<String> niceToHave  = job.requirements() != null && job.requirements().niceToHaveSkills() != null
                ? job.requirements().niceToHaveSkills()
                : List.of();

        // skills matching
        List<SemanticSkillMatch> matchedSkills    = new ArrayList<>();
        List<String>             unmatchedRequired = new ArrayList<>();

        for (String req : reqSkills) {
            List<Double> reqEmb    = embeddingCache.getOrCompute(req);
            double       bestSim   = 0.0;
            String       bestCvSkill = null;

            for (String cvSkill : cvSkills) {
                double sim = cosineSimilarity(embeddingCache.getOrCompute(cvSkill), reqEmb);
                if (sim > bestSim) {
                    bestSim    = sim;
                    bestCvSkill = cvSkill;
                }
            }

            if (bestSim >= weights.semanticSkillsThreshold()) {
                matchedSkills.add(new SemanticSkillMatch(bestCvSkill, req, bestSim, bestSim >= weights.semanticExactMatchThreshold()));
            } else {
                unmatchedRequired.add(req);
            }
        }

        List<String> unmatchedNice = new ArrayList<>();
        for (String nice : niceToHave) {
            List<Double> niceEmb = embeddingCache.getOrCompute(nice);
            boolean found = cvSkills.stream()
                    .anyMatch(cv -> cosineSimilarity(embeddingCache.getOrCompute(cv), niceEmb) >= weights.semanticNiceToHaveThreshold());
            if (!found) unmatchedNice.add(nice);
        }

        double skillsScore = reqSkills.isEmpty() ? 1.0 : (double) matchedSkills.size() / reqSkills.size();

        double expScore = computeTextSimilarity(
                buildExperienceText(resume),
                buildResponsibilitiesText(job),
                weights.semanticExperienceThreshold()
        );

        double eduScore = computeTextSimilarity(
                buildEducationText(resume),
                buildEducationReqText(job),
                weights.semanticEducationThreshold()
        );

        return new SemanticMatchResult(skillsScore, expScore, eduScore,
                matchedSkills, unmatchedRequired, unmatchedNice);
    }

    private double computeTextSimilarity(String textA, String textB, double threshold) {
        if (textA.isBlank() || textB.isBlank()) return 0.5;
        double sim = cosineSimilarity(
                embeddingCache.getOrCompute(textA),
                embeddingCache.getOrCompute(textB)
        );
        return sim >= threshold ? sim : sim * 0.7;
    }

    private double cosineSimilarity(List<Double> a, List<Double> b) {
        if (a == null || b == null || a.size() != b.size()) return 0.0;
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.size(); i++) {
            dot   += a.get(i) * b.get(i);
            normA += a.get(i) * a.get(i);
            normB += b.get(i) * b.get(i);
        }
        return (normA == 0 || normB == 0) ? 0.0 : dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    // --- helpers de extração ---

    private List<String> extractCvSkills(Resume resume) {
        if (resume.skills() == null) return List.of();
        return Stream.concat(
                resume.skills().technical() != null ? resume.skills().technical().stream() : Stream.empty(),
                resume.skills().soft()      != null ? resume.skills().soft().stream()      : Stream.empty()
        ).collect(Collectors.toList());
    }

    private List<String> extractRequiredSkills(Job job) {
        if (job.requirements() == null) return List.of();
        return Stream.concat(
                job.requirements().requiredSkills() != null ? job.requirements().requiredSkills().stream() : Stream.empty(),
                job.requirements().technologies()   != null ? job.requirements().technologies().stream()   : Stream.empty()
        ).distinct().collect(Collectors.toList());
    }

    private String buildExperienceText(Resume resume) {
        if (resume.experiences() == null || resume.experiences().isEmpty()) return "";
        return resume.experiences().stream()
                .map(this::experienceToText)
                .collect(Collectors.joining(" "));
    }

    private String experienceToText(Experience exp) {
        StringBuilder sb = new StringBuilder();
        if (exp.role()    != null) sb.append(exp.role()).append(" ");
        if (exp.company() != null) sb.append(exp.company()).append(" ");
        if (exp.description() != null) exp.description().forEach(d -> sb.append(d).append(" "));
        if (exp.technologies() != null) exp.technologies().forEach(t -> sb.append(t).append(" "));
        return sb.toString().trim();
    }

    private String buildResponsibilitiesText(Job job) {
        if (job.requirements() == null) return "";
        List<String> responsibilities = job.requirements().responsibilities();
        if (responsibilities == null || responsibilities.isEmpty()) return "";
        return String.join(" ", responsibilities);
    }

    private String buildEducationText(Resume resume) {
        if (resume.education() == null || resume.education().isEmpty()) return "";
        return resume.education().stream()
                .map(this::educationToText)
                .collect(Collectors.joining(" "));
    }

    private String educationToText(Education edu) {
        StringBuilder sb = new StringBuilder();
        if (edu.degree()       != null) sb.append(edu.degree()).append(" ");
        if (edu.fieldOfStudy() != null) sb.append(edu.fieldOfStudy()).append(" ");
        if (edu.institution()  != null) sb.append(edu.institution()).append(" ");
        return sb.toString().trim();
    }

    private String buildEducationReqText(Job job) {
        if (job.requirements() == null) return "";
        List<String> eduReqs = job.requirements().educationRequirements();
        if (eduReqs == null || eduReqs.isEmpty()) return "";
        return String.join(" ", eduReqs);
    }
}
