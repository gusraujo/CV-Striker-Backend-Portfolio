package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class NlpEnrichmentService {

    public record NlpEnrichment(
            SegmentedResume segmented,
            ExperienceDurationCalculator.ExperienceSummary experienceSummary,
            QuantifiedAchievementDetector.QuantifiedAchievements achievements,
            ActionVerbAnalyzer.ActionVerbAnalysis actionVerbs,
            int parseabilityScore,
            int completenessScore
    ) {}

    private final NlpSectionSegmenter segmenter;
    private final ExperienceDurationCalculator durationCalculator;
    private final QuantifiedAchievementDetector achievementDetector;
    private final ActionVerbAnalyzer actionVerbAnalyzer;

    public NlpEnrichmentService(NlpSectionSegmenter segmenter,
                                 ExperienceDurationCalculator durationCalculator,
                                 QuantifiedAchievementDetector achievementDetector,
                                 ActionVerbAnalyzer actionVerbAnalyzer) {
        this.segmenter = segmenter;
        this.durationCalculator = durationCalculator;
        this.achievementDetector = achievementDetector;
        this.actionVerbAnalyzer = actionVerbAnalyzer;
    }

    public NlpEnrichment enrich(String rawCvText) {
        SegmentedResume segmented = segmenter.segment(rawCvText);

        ExperienceDurationCalculator.ExperienceSummary experienceSummary =
                durationCalculator.calculate(rawCvText);

        QuantifiedAchievementDetector.QuantifiedAchievements achievements =
                achievementDetector.detect(rawCvText);

        ActionVerbAnalyzer.ActionVerbAnalysis actionVerbs =
                actionVerbAnalyzer.analyze(rawCvText);

        int parseabilityScore = computeParseabilityScore(segmented);
        int completenessScore = computeCompletenessScore(segmented);

        return new NlpEnrichment(segmented, experienceSummary, achievements, actionVerbs,
                parseabilityScore, completenessScore);
    }

    public NlpEnrichment enrich(Resume resume) {
        List<String> experienceBullets = resume.experiences() == null ? List.of() :
                resume.experiences().stream()
                        .filter(e -> e.description() != null)
                        .flatMap(e -> e.description().stream())
                        .filter(s -> s != null && !s.isBlank())
                        .toList();

        SegmentedResume segmented = buildSegmentedResume(resume);

        ExperienceDurationCalculator.ExperienceSummary experienceSummary =
                durationCalculator.calculate(buildDurationText(resume));

        QuantifiedAchievementDetector.QuantifiedAchievements achievements =
                achievementDetector.detect(experienceBullets);

        ActionVerbAnalyzer.ActionVerbAnalysis actionVerbs =
                actionVerbAnalyzer.analyze(experienceBullets);

        int parseabilityScore = computeParseabilityScore(segmented);
        int completenessScore = computeCompletenessScore(segmented);

        return new NlpEnrichment(segmented, experienceSummary, achievements, actionVerbs,
                parseabilityScore, completenessScore);
    }

    private SegmentedResume buildSegmentedResume(Resume resume) {
        String summary = resume.summary();

        List<String> experienceBlocks = resume.experiences() == null ? List.of() :
                resume.experiences().stream()
                        .filter(e -> e != null)
                        .map(e -> {
                            StringBuilder sb = new StringBuilder();
                            if (e.role() != null) sb.append(e.role());
                            if (e.company() != null) sb.append(" – ").append(e.company());
                            if (e.description() != null)
                                e.description().forEach(d -> sb.append("\n").append(d));
                            return sb.toString().trim();
                        })
                        .filter(s -> !s.isBlank())
                        .toList();

        List<String> educationBlocks = resume.education() == null ? List.of() :
                resume.education().stream()
                        .filter(e -> e != null)
                        .map(e -> Stream.of(e.institution(), e.degree(), e.fieldOfStudy())
                                .filter(s -> s != null && !s.isBlank())
                                .collect(Collectors.joining(" ")))
                        .filter(s -> !s.isBlank())
                        .toList();

        String skillsSection = resume.skills() == null ? null :
                Stream.concat(
                        resume.skills().technical() != null ? resume.skills().technical().stream() : Stream.empty(),
                        resume.skills().soft() != null ? resume.skills().soft().stream() : Stream.empty()
                ).collect(Collectors.joining(", "));

        List<String> projectBlocks = resume.projects() == null ? List.of() :
                resume.projects().stream()
                        .filter(p -> p != null && p.name() != null)
                        .map(p -> p.name() + (p.description() != null ? " " + p.description() : ""))
                        .filter(s -> !s.isBlank())
                        .toList();

        String certificationsSection = resume.certifications() == null ? null :
                String.join(", ", resume.certifications());

        String languagesSection = resume.languages() == null ? null :
                resume.languages().stream()
                        .filter(l -> l != null && l.name() != null)
                        .map(l -> l.name() + (l.level() != null ? " " + l.level() : ""))
                        .collect(Collectors.joining(", "));

        return new SegmentedResume(
                (summary != null && !summary.isBlank()) ? summary : null,
                experienceBlocks,
                educationBlocks,
                (skillsSection != null && !skillsSection.isBlank()) ? skillsSection : null,
                projectBlocks,
                (certificationsSection != null && !certificationsSection.isBlank()) ? certificationsSection : null,
                (languagesSection != null && !languagesSection.isBlank()) ? languagesSection : null,
                null
        );
    }

    private String buildDurationText(Resume resume) {
        if (resume.experiences() == null) return "";
        StringBuilder sb = new StringBuilder();
        for (var exp : resume.experiences()) {
            if (exp.startYear() != null && !exp.startYear().isBlank()) {
                String end = (exp.endYear() != null && !exp.endYear().isBlank())
                        ? exp.endYear() : "present";
                sb.append(exp.startYear()).append(" – ").append(end).append("\n");
            }
        }
        return sb.toString();
    }

    // 1 point per section (summary, experiences, education, skills, languages) → /5 * 100
    private int computeParseabilityScore(SegmentedResume s) {
        int present = 0;
        if (s.summarySection() != null && !s.summarySection().isBlank()) present++;
        if (!s.experienceBlocks().isEmpty()) present++;
        if (!s.educationBlocks().isEmpty()) present++;
        if (s.skillsSection() != null && !s.skillsSection().isBlank()) present++;
        if (s.languagesSection() != null && !s.languagesSection().isBlank()) present++;
        return present * 100 / 5;
    }

    // experienceBlocks non-empty (40) + skillsSection non-blank (25) + educationBlocks non-empty (20) + summarySection non-blank (15)
    private int computeCompletenessScore(SegmentedResume s) {
        int score = 0;
        if (!s.experienceBlocks().isEmpty()) score += 40;
        if (s.skillsSection() != null && !s.skillsSection().isBlank()) score += 25;
        if (!s.educationBlocks().isEmpty()) score += 20;
        if (s.summarySection() != null && !s.summarySection().isBlank()) score += 15;
        return score;
    }
}
