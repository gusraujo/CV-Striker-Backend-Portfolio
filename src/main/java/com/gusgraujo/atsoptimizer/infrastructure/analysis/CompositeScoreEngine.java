package com.gusgraujo.atsoptimizer.infrastructure.analysis;

import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.ImprovementOpportunity;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.ScoreBreakdown;
import com.gusgraujo.atsoptimizer.domain.match.SemanticMatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NerService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.SegmentedResume;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Component
@RequiredArgsConstructor
public class CompositeScoreEngine {

    private static final int MAX_IMPROVEMENTS = 3;
    private static final int LOW_CONFIDENCE_THRESHOLD = 45;
    private static final int STRUCTURE_CONFIDENCE_THRESHOLD = 70;
    private static final int CONTENT_CONFIDENCE_THRESHOLD = 65;
    private static final Set<String> NON_ACTIONABLE_KEYWORDS = Set.of(
            "alta", "alto", "baixa", "baixo", "boa", "bom", "forte", "fortes",
            "capacidade", "habilidade", "habilidades", "skills", "experience", "experiencia",
            "comunicacao", "colaboracao", "colaborativa", "colaborativo", "ambientes", "ambiente",
            "protagonismo", "resolucao", "problemas", "problem", "problems",
            "technical", "tecnica", "tecnico", "tecnicas", "nivel", "perfil",
            "atuacao", "atuando", "sempre", "forma", "trabalho", "trabalhar",
            "teams", "team", "boa comunicacao", "boa comunicacao escrita"
    );

    private final AtsPreAnalyzer atsPreAnalyzer;
    private final NerService nerService;
    private final CompositeWeightsProperties weights;

    public record ComputeInput(
            Resume resume,
            Job job,
            NlpEnrichment enrichment
    ) {}

    public ScoreBreakdown compute(ComputeInput input) {
        String cvText = buildCvText(input.resume());
        String jobText = buildJobText(input.job());

        log.info("CompositeScoreEngine.compute: cvText.len={} jobText.len={} jobText.preview='{}'",
                cvText.length(), jobText.length(),
                jobText.length() > 200 ? jobText.substring(0, 200) : jobText);

        AtsPreAnalyzer.AtsPreviewResult pre = atsPreAnalyzer.analyze(cvText, jobText);
        int atsScore = (int) Math.round(pre.matchPercentage());

        log.info("CompositeScoreEngine.atsPreAnalyzer: matchPct={} atsScore={} found={} missing={}",
                pre.matchPercentage(), atsScore, pre.keywordsFound(), pre.keywordsMissing());

        NlpEnrichment enrichment = input.enrichment();
        int qualityScore = (int) Math.round(
                enrichment.achievements().ratio() * 100 * weights.achievementWeight() +
                enrichment.actionVerbs().ratio() * 100 * weights.actionVerbWeight() +
                enrichment.parseabilityScore() * weights.parseabilityWeight() +
                enrichment.completenessScore() * weights.completenessWeight()
        );

        int requiredMonths = extractRequiredMonths(input.job());
        int actualMonths = enrichment.experienceSummary().totalMonths();
        int experienceScore = computeExperienceScore(actualMonths, requiredMonths);
        String seniorityAlignment = computeSeniorityAlignment(actualMonths, requiredMonths);
        log.info(
                "CompositeScoreEngine.seniority: actualMonths={} requiredMonths={} experienceScore={} seniority={} qualityScore={}",
                actualMonths, requiredMonths, experienceScore, seniorityAlignment, qualityScore
        );

        String fullCvText = buildCvText(input.resume()) + " " +
                (enrichment.segmented() != null && enrichment.segmented().rawText() != null
                        ? enrichment.segmented().rawText()
                        : "");
        NerService.ExtractedEntities entities = nerService.extract(fullCvText);

        SegmentedResume segmented = enrichment.segmented();
        return new ScoreBreakdown(
                atsScore,
                qualityScore,
                experienceScore,
                pre.keywordsFound().size(),
                pre.keywordsFound().size() + pre.keywordsMissing().size(),
                pre.keywordsFound(),
                pre.keywordsMissing(),
                enrichment.achievements().ratio(),
                enrichment.actionVerbs().ratio(),
                enrichment.parseabilityScore(),
                enrichment.completenessScore(),
                seniorityAlignment,
                actualMonths,
                requiredMonths,
                entities.techSkills(),
                entities.softSkills(),
                1.0,
                null,
                enrichment.achievements().examples(),
                enrichment.actionVerbs().missingVerbExamples(),
                computeDetectedSections(segmented),
                computeMissingSections(segmented),
                computeWeakSections(segmented)
        );
    }

    public MatchResult applyTo(MatchResult llmResult, ScoreBreakdown breakdown, SemanticMatchResult semanticMatch) {
        double semanticScore = semanticMatch != null
                ? (semanticMatch.skillsSemanticScore() * 0.50 +
                semanticMatch.experienceSemanticScore() * 0.30 +
                semanticMatch.educationSemanticScore() * 0.20) * 100
                : breakdown.atsScore();

        int llmBaseScore = Math.min(100, Math.max(0, llmResult.overallScore()));

        int rawOverallScore = (int) Math.round(
                llmBaseScore * weights.llmBlendWeight() +
                breakdown.atsScore() * weights.atsBlendWeight() +
                semanticScore * weights.semanticBlendWeight() +
                breakdown.qualityScore() * weights.qualityBlendWeight()
        );

        int dealBreakerCount = llmResult.dealBreakers().size();

        log.info("CompositeScoreEngine.applyTo: llmBase={} atsScore={} semantic={} quality={} rawOverall={} dealBreakers={}",
                llmBaseScore, breakdown.atsScore(), (int) semanticScore, breakdown.qualityScore(),
                rawOverallScore, dealBreakerCount);
        double penaltyFactor;
        String penaltyReason;
        if (dealBreakerCount >= 3) {
            penaltyFactor = 0.55;
            penaltyReason = dealBreakerCount + " requisitos obrigatorios nao atendidos";
        } else if (dealBreakerCount == 2) {
            penaltyFactor = 0.75;
            penaltyReason = "2 requisitos obrigatorios nao atendidos";
        } else if (dealBreakerCount == 1) {
            penaltyFactor = 0.90;
            penaltyReason = "1 requisito obrigatorio nao atendido";
        } else {
            penaltyFactor = 1.0;
            penaltyReason = null;
        }

        int overallScore = Math.min(100, Math.max(0, (int) (rawOverallScore * penaltyFactor)));

        ScoreBreakdown enrichedBreakdown = new ScoreBreakdown(
                breakdown.atsScore(),
                breakdown.qualityScore(),
                breakdown.experienceScore(),
                breakdown.keywordsFound(),
                breakdown.totalKeywords(),
                breakdown.matchedKeywords(),
                breakdown.missingKeywords(),
                breakdown.achievementRatio(),
                breakdown.actionVerbRatio(),
                breakdown.parseabilityScore(),
                breakdown.completenessScore(),
                breakdown.seniorityAlignment(),
                breakdown.totalExperienceMonths(),
                breakdown.requiredExperienceMonths(),
                breakdown.extractedTechSkills(),
                breakdown.extractedSoftSkills(),
                penaltyFactor,
                penaltyReason,
                breakdown.achievementExamples(),
                breakdown.missingActionVerbExamples(),
                breakdown.detectedSections(),
                breakdown.missingSections(),
                breakdown.weakSections()
        );

        List<String> scoreDrivers = buildScoreDrivers(llmBaseScore, breakdown, (int) semanticScore);
        List<String> blockingReasons = buildBlockingReasons(llmResult.dealBreakers(), breakdown);
        int analysisConfidence = computeAnalysisConfidence(breakdown);
        List<ImprovementOpportunity> improvements = buildImprovements(llmResult, breakdown, analysisConfidence);

        // Usa o verdict gerado pelo LLM (verdictExplanation) se disponível — é específico para a vaga e o candidato.
        // Fallback para o label genérico baseado em score.
        String finalVerdict = llmResult.verdict() != null && !llmResult.verdict().isBlank()
                && !llmResult.verdict().equalsIgnoreCase("poor")
                && !llmResult.verdict().equalsIgnoreCase("fair")
                && !llmResult.verdict().equalsIgnoreCase("good")
                && !llmResult.verdict().equalsIgnoreCase("excellent")
                ? llmResult.verdict()
                : buildFinalVerdict(overallScore);

        return new MatchResult(
                overallScore,
                breakdown.atsScore(),
                llmResult.skills(),
                llmResult.experience(),
                llmResult.education(),
                llmResult.languages(),
                llmResult.mustHave(),
                llmResult.dealBreakers(),
                llmResult.suggestions(),
                finalVerdict,
                llmResult.keywordGaps(),
                breakdown.parseabilityScore(),
                breakdown.completenessScore(),
                llmResult.contentQuality(),
                llmResult.seniorityMatch(),
                semanticMatch,
                enrichedBreakdown,
                scoreDrivers,
                blockingReasons,
                analysisConfidence,
                improvements,
                llmResult.executiveDiagnosis(),
                llmResult.recruiterSummary(),
                llmResult.atsReading()
        );
    }

    private String buildFinalVerdict(int overallScore) {
        if (overallScore >= 85) {
            return "Excelente aderencia";
        }
        if (overallScore >= 70) {
            return "Alta aderencia";
        }
        if (overallScore >= 55) {
            return "Boa aderencia";
        }
        if (overallScore >= 40) {
            return "Aderencia parcial";
        }
        return "Baixa aderencia";
    }

    private List<String> buildScoreDrivers(int llmScore, ScoreBreakdown breakdown, int semanticScore) {
        List<String> drivers = new ArrayList<>();
        addDriver(drivers, "Avaliacao qualitativa", llmScore);
        addDriver(drivers, "Termos da vaga", breakdown.atsScore());
        addDriver(drivers, "Compatibilidade semantica", semanticScore);
        addDriver(drivers, "Formato e clareza", breakdown.qualityScore());
        addDriver(drivers, "Compatibilidade de senioridade", breakdown.experienceScore());
        return List.copyOf(drivers);
    }

    private void addDriver(List<String> list, String label, int score) {
        if (score >= 75) {
            list.add(label + ": forte (" + score + ")");
        } else if (score < 50) {
            list.add(label + ": fraco (" + score + ")");
        }
    }

    private List<String> buildBlockingReasons(List<String> dealBreakers, ScoreBreakdown breakdown) {
        List<String> reasons = new ArrayList<>(dealBreakers);
        if ("abaixo".equals(breakdown.seniorityAlignment()) && breakdown.requiredExperienceMonths() > 0) {
            reasons.add(
                    "Senioridade abaixo do exigido (" +
                            breakdown.totalExperienceMonths() +
                            " meses vs " +
                            breakdown.requiredExperienceMonths() +
                            " exigidos)"
            );
        }
        if (breakdown.atsScore() < 30) {
            reasons.add("Poucas palavras-chave da vaga encontradas no CV");
        }
        return List.copyOf(reasons);
    }

    private List<ImprovementOpportunity> buildImprovements(
            MatchResult llmResult,
            ScoreBreakdown breakdown,
            int analysisConfidence
    ) {
        List<ImprovementOpportunity> opportunities = new ArrayList<>();
        boolean reliableStructureSignals = hasReliableStructureSignals(breakdown, analysisConfidence);
        boolean reliableContentSignals = hasReliableContentSignals(breakdown, analysisConfidence);
        List<String> actionableKeywordGaps = collectActionableKeywordGaps(llmResult, breakdown);

        if (analysisConfidence < LOW_CONFIDENCE_THRESHOLD) {
            opportunities.add(opportunity(
                    "Confirme a estrutura do curriculo primeiro",
                    "Revise se experiencia, habilidades e formacao foram importadas corretamente antes de seguir com ajustes finos.",
                    "ALTA",
                    "FORMATO",
                    100,
                    analysisConfidence,
                    "A leitura estrutural do curriculo ficou baixa para orientar recomendacoes detalhadas com seguranca.",
                    mergeEvidence(
                            formatEvidence("Secoes detectadas", breakdown.detectedSections(), 3),
                            formatEvidence("Secoes com leitura fraca", breakdown.weakSections(), 2),
                            formatEvidence("Secoes possivelmente ausentes", breakdown.missingSections(), 3)
                    )
            ));
        }

        if (!llmResult.dealBreakers().isEmpty()) {
            opportunities.add(opportunity(
                    "Cubra os requisitos mais criticos da vaga",
                    "Priorize os requisitos obrigatorios que ainda nao estao evidentes no curriculo antes de ajustar detalhes secundarios.",
                    "ALTA",
                    "EXPERIENCIA",
                    95,
                    Math.max(analysisConfidence, 75),
                    "Existem requisitos obrigatorios ou criterios eliminatorios que derrubam o match imediatamente.",
                    llmResult.dealBreakers().stream().limit(3).toList()
            ));
        }

        if ("abaixo".equals(breakdown.seniorityAlignment()) && breakdown.requiredExperienceMonths() > 0) {
            int gapMonths = Math.max(0, breakdown.requiredExperienceMonths() - breakdown.totalExperienceMonths());
            opportunities.add(opportunity(
                    "Compense o gap de senioridade com escopo e impacto",
                    "Deixe mais explicito o tamanho dos projetos, a responsabilidade tecnica e os resultados entregues para compensar o gap atual.",
                    gapMonths >= 12 ? "ALTA" : "MEDIA",
                    "EXPERIENCIA",
                    gapMonths >= 12 ? 92 : 78,
                    Math.max(analysisConfidence, 70),
                    "A vaga pede mais tempo de experiencia do que o curriculo deixa evidente hoje.",
                    List.of(
                            "Gap estimado: " + gapMonths + " meses",
                            "Experiencia atual: " + breakdown.totalExperienceMonths() + " meses",
                            "Experiencia pedida: " + breakdown.requiredExperienceMonths() + " meses"
                    )
            ));
        }

        if (!actionableKeywordGaps.isEmpty() && breakdown.atsScore() < 65) {
            opportunities.add(opportunity(
                    "Reforce os termos centrais da vaga",
                    "Adicione de 3 a 5 termos tecnicos centrais nas experiencias e habilidades em que eles realmente apareceram.",
                    breakdown.atsScore() < 40 ? "ALTA" : "MEDIA",
                    "ATS",
                    breakdown.atsScore() < 40 ? 90 : 72,
                    Math.max(analysisConfidence, 80),
                    "O ATS encontrou pouca aderencia literal aos requisitos principais da vaga.",
                    actionableKeywordGaps.stream().limit(5).toList()
            ));
        }

        if (reliableContentSignals && breakdown.achievementRatio() < 0.20) {
            opportunities.add(opportunity(
                    "Quantifique o impacto das experiencias",
                    "Inclua numeros, percentuais, volumes ou escala de responsabilidade nas experiencias mais relevantes para a vaga.",
                    "ALTA",
                    "CONTEUDO",
                    82,
                    analysisConfidence,
                    "Os bullets atuais mostram contexto tecnico, mas ainda comunicam pouco impacto mensuravel.",
                    formatEvidence("Exemplos ja quantificados", breakdown.achievementExamples(), 2)
            ));
        }

        if (reliableContentSignals
                && breakdown.actionVerbRatio() > 0.0
                && breakdown.actionVerbRatio() < 0.50
                && !breakdown.missingActionVerbExamples().isEmpty()) {
            opportunities.add(opportunity(
                    "Reescreva bullets fracos com verbos de acao",
                    "Comece os bullets mais importantes com verbos fortes e orientados a entrega para aumentar clareza e impacto.",
                    "MEDIA",
                    "FORMATO",
                    68,
                    analysisConfidence,
                    "Parte das experiencias ainda nao comunica ownership e resultado logo no inicio da frase.",
                    breakdown.missingActionVerbExamples().stream().limit(2).toList()
            ));
        }

        if (reliableStructureSignals
                && !breakdown.missingSections().isEmpty()
                && !breakdown.detectedSections().isEmpty()) {
            opportunities.add(opportunity(
                    "Preencha secoes essenciais do curriculo",
                    "Inclua apenas as secoes que realmente estiverem faltando para facilitar leitura e comparacao da vaga.",
                    "MEDIA",
                    "FORMATO",
                    60,
                    analysisConfidence,
                    "A estrutura geral foi reconhecida, mas ainda ha lacunas importantes para esta analise.",
                    breakdown.missingSections().stream().limit(3).toList()
            ));
        }

        opportunities.sort((left, right) -> {
            int byPriority = Integer.compare(right.priority(), left.priority());
            if (byPriority != 0) {
                return byPriority;
            }
            int byImpact = Integer.compare(impactOrder(left.impact()), impactOrder(right.impact()));
            if (byImpact != 0) {
                return byImpact;
            }
            return Integer.compare(right.confidence(), left.confidence());
        });

        return opportunities.stream()
                .limit(MAX_IMPROVEMENTS)
                .toList();
    }

    private int impactOrder(String impact) {
        return switch (impact) {
            case "ALTA" -> 0;
            case "MEDIA" -> 1;
            default -> 2;
        };
    }

    private int computeAnalysisConfidence(ScoreBreakdown breakdown) {
        int contentBase = (int) Math.round(
                breakdown.completenessScore() * 0.50 +
                breakdown.parseabilityScore() * 0.25
        );
        // Stronger boost when verifiable experience history exists
        boolean hasExpBlocks = breakdown.detectedSections().contains("experiencia");
        int expBonus = breakdown.totalExperienceMonths() >= 12 ? 20
                     : breakdown.totalExperienceMonths() > 0  ? 12
                     : hasExpBlocks                           ? 8
                     : 0;
        int contentBonus = (breakdown.actionVerbRatio() > 0.0 || breakdown.achievementRatio() > 0.0) ? 10 : 0;
        return Math.min(100, contentBase + expBonus + contentBonus);
    }

    private boolean hasReliableStructureSignals(ScoreBreakdown breakdown, int analysisConfidence) {
        return analysisConfidence >= STRUCTURE_CONFIDENCE_THRESHOLD
                && !breakdown.detectedSections().isEmpty();
    }

    private boolean hasReliableContentSignals(ScoreBreakdown breakdown, int analysisConfidence) {
        return analysisConfidence >= CONTENT_CONFIDENCE_THRESHOLD
                && (!breakdown.detectedSections().isEmpty()
                || breakdown.actionVerbRatio() > 0.0
                || breakdown.achievementRatio() > 0.0);
    }

    private List<String> collectActionableKeywordGaps(MatchResult llmResult, ScoreBreakdown breakdown) {
        List<String> source = !llmResult.keywordGaps().isEmpty()
                ? llmResult.keywordGaps()
                : breakdown.missingKeywords();

        LinkedHashSet<String> filtered = new LinkedHashSet<>();
        for (String value : source) {
            if (value == null || value.isBlank()) {
                continue;
            }
            String trimmed = value.trim();
            String normalized = normalize(trimmed);
            if (normalized.length() < 3 || NON_ACTIONABLE_KEYWORDS.contains(normalized)) {
                continue;
            }
            filtered.add(trimmed);
        }
        return List.copyOf(filtered);
    }

    private String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private ImprovementOpportunity opportunity(
            String title,
            String description,
            String impact,
            String category,
            int priority,
            int confidence,
            String reason,
            List<String> evidence
    ) {
        return new ImprovementOpportunity(
                title,
                description,
                impact,
                category,
                priority,
                confidence,
                reason,
                evidence
        );
    }

    private List<String> formatEvidence(String label, List<String> items, int limit) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
                .limit(limit)
                .map(item -> label + ": " + item)
                .toList();
    }

    @SafeVarargs
    private final List<String> mergeEvidence(List<String>... evidenceGroups) {
        List<String> merged = new ArrayList<>();
        for (List<String> group : evidenceGroups) {
            if (group != null) {
                merged.addAll(group);
            }
        }
        return List.copyOf(merged);
    }

    private List<String> computeDetectedSections(SegmentedResume segmented) {
        if (segmented == null) {
            return List.of();
        }
        List<String> detected = new ArrayList<>();
        if (segmented.summarySection() != null && !segmented.summarySection().isBlank()) {
            detected.add("resumo");
        }
        if (!segmented.experienceBlocks().isEmpty()) {
            detected.add("experiencia");
        }
        if (!segmented.educationBlocks().isEmpty()) {
            detected.add("educacao");
        }
        if (segmented.skillsSection() != null && !segmented.skillsSection().isBlank()) {
            detected.add("habilidades");
        }
        if (!segmented.projectBlocks().isEmpty()) {
            detected.add("projetos");
        }
        if (segmented.certificationsSection() != null && !segmented.certificationsSection().isBlank()) {
            detected.add("certificacoes");
        }
        if (segmented.languagesSection() != null && !segmented.languagesSection().isBlank()) {
            detected.add("idiomas");
        }
        return List.copyOf(detected);
    }

    private List<String> computeMissingSections(SegmentedResume segmented) {
        if (segmented == null) {
            return List.of();
        }
        List<String> missing = new ArrayList<>();
        if (segmented.summarySection() == null || segmented.summarySection().isBlank()) {
            missing.add("resumo");
        }
        if (segmented.experienceBlocks().isEmpty()) {
            missing.add("experiencia");
        }
        if (segmented.educationBlocks().isEmpty()) {
            missing.add("educacao");
        }
        if (segmented.skillsSection() == null || segmented.skillsSection().isBlank()) {
            missing.add("habilidades");
        }
        if (segmented.languagesSection() == null || segmented.languagesSection().isBlank()) {
            missing.add("idiomas");
        }
        return List.copyOf(missing);
    }

    private List<String> computeWeakSections(SegmentedResume segmented) {
        if (segmented == null) {
            return List.of();
        }
        List<String> weak = new ArrayList<>();
        if (segmented.summarySection() != null
                && !segmented.summarySection().isBlank()
                && segmented.summarySection().length() < 80) {
            weak.add("resumo muito curto");
        }
        if (segmented.experienceBlocks().size() == 1) {
            weak.add("apenas 1 experiencia profissional");
        }
        if (segmented.skillsSection() != null
                && !segmented.skillsSection().isBlank()
                && segmented.skillsSection().split("[,;\\n]+").length < 4) {
            weak.add("poucas habilidades listadas");
        }
        return List.copyOf(weak);
    }

    private int computeExperienceScore(int actualMonths, int requiredMonths) {
        if (requiredMonths == 0) {
            return 100;
        }
        double ratio = (double) actualMonths / requiredMonths;
        if (ratio >= 1.0) {
            return 100;
        }
        if (ratio >= 0.85) {
            return 85;
        }
        if (ratio >= 0.70) {
            return 70;
        }
        if (ratio >= 0.50) {
            return 50;
        }
        return 30;
    }

    private String computeSeniorityAlignment(int actualMonths, int requiredMonths) {
        if (requiredMonths == 0 || actualMonths >= requiredMonths) {
            return "acima";
        }
        return (requiredMonths - actualMonths) <= 6 ? "alinhado" : "abaixo";
    }

    private int extractRequiredMonths(Job job) {
        if (job.requirements() == null || job.requirements().experienceRequirements() == null) {
            return 0;
        }
        return job.requirements().experienceRequirements().stream()
                .mapToInt(requirement -> requirement.requiredYears() * 12)
                .max()
                .orElse(0);
    }

    private String buildCvText(Resume resume) {
        StringBuilder sb = new StringBuilder();
        if (resume.summary() != null) {
            sb.append(resume.summary()).append(" ");
        }
        if (resume.skills() != null) {
            if (resume.skills().technical() != null) {
                resume.skills().technical().forEach(skill -> sb.append(skill).append(" "));
            }
            if (resume.skills().soft() != null) {
                resume.skills().soft().forEach(skill -> sb.append(skill).append(" "));
            }
        }
        if (resume.certifications() != null) {
            resume.certifications().forEach(certification -> sb.append(certification).append(" "));
        }
        if (resume.languages() != null) {
            resume.languages().forEach(language -> sb.append(language.name()).append(" "));
        }
        if (resume.experiences() != null) {
            for (var experience : resume.experiences()) {
                if (experience.role() != null) {
                    sb.append(experience.role()).append(" ");
                }
                if (experience.company() != null) {
                    sb.append(experience.company()).append(" ");
                }
                if (experience.description() != null) {
                    experience.description().forEach(description -> sb.append(description).append(" "));
                }
                if (experience.technologies() != null) {
                    experience.technologies().forEach(tech -> sb.append(tech).append(" "));
                }
            }
        }
        if (resume.education() != null) {
            for (var education : resume.education()) {
                if (education.institution() != null) {
                    sb.append(education.institution()).append(" ");
                }
                if (education.degree() != null) {
                    sb.append(education.degree()).append(" ");
                }
                if (education.fieldOfStudy() != null) {
                    sb.append(education.fieldOfStudy()).append(" ");
                }
            }
        }
        if (resume.projects() != null) {
            for (var project : resume.projects()) {
                if (project.name() != null) {
                    sb.append(project.name()).append(" ");
                }
                if (project.description() != null) {
                    sb.append(project.description()).append(" ");
                }
                if (project.technologies() != null) {
                    project.technologies().forEach(technology -> sb.append(technology).append(" "));
                }
            }
        }
        return sb.toString().trim();
    }

    private String buildJobText(Job job) {
        if (job.requirements() == null) {
            return "";
        }
        Stream<String> required = job.requirements().requiredSkills() != null
                ? job.requirements().requiredSkills().stream()
                : Stream.empty();
        Stream<String> niceToHave = job.requirements().niceToHaveSkills() != null
                ? job.requirements().niceToHaveSkills().stream()
                : Stream.empty();
        Stream<String> technologies = job.requirements().technologies() != null
                ? job.requirements().technologies().stream()
                : Stream.empty();
        Stream<String> responsibilities = job.requirements().responsibilities() != null
                ? job.requirements().responsibilities().stream()
                : Stream.empty();
        Stream<String> mustHave = job.evaluationCriteria() != null && job.evaluationCriteria().mustHave() != null
                ? job.evaluationCriteria().mustHave().stream()
                : Stream.empty();
        return Stream.of(required, niceToHave, technologies, responsibilities, mustHave)
                .flatMap(s -> s)
                .collect(Collectors.joining(" "));
    }
}
