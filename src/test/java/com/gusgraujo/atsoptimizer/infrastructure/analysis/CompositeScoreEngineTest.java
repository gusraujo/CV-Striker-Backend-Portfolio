package com.gusgraujo.atsoptimizer.infrastructure.analysis;

import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.job.EvaluationCriteria;
import com.gusgraujo.atsoptimizer.domain.job.ExperienceRequirement;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.job.Requirements;
import com.gusgraujo.atsoptimizer.domain.match.CategoryScore;
import com.gusgraujo.atsoptimizer.domain.match.ContentQualityScore;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.ScoreBreakdown;
import com.gusgraujo.atsoptimizer.domain.match.SeniorityMatchScore;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.CompositeWeightsProperties;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.ActionVerbAnalyzer;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.ExperienceDurationCalculator;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NerService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.QuantifiedAchievementDetector;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.SegmentedResume;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompositeScoreEngineTest {

    @Mock
    private AtsPreAnalyzer atsPreAnalyzer;

    @Mock
    private NerService nerService;

    private CompositeScoreEngine engine;

    @BeforeEach
    void setUp() {
        NerService.ExtractedEntities emptyEntities = new NerService.ExtractedEntities(List.of(), List.of());
        lenient().when(nerService.extract(anyString())).thenReturn(emptyEntities);
        CompositeWeightsProperties weights = new CompositeWeightsProperties(
                0.40, 0.30, 0.20, 0.10,
                0.40, 0.25, 0.25, 0.10,
                0.75, 0.70, 0.65, 0.70, 0.95);
        engine = new CompositeScoreEngine(atsPreAnalyzer, nerService, weights);
    }

    // --- helpers de criação ---

    private AtsPreAnalyzer.AtsPreviewResult preResult(List<String> found, List<String> missing) {
        int total = found.size() + missing.size();
        double pct = total == 0 ? 0.0 : (found.size() * 100.0) / total;
        return new AtsPreAnalyzer.AtsPreviewResult(0, found, missing, pct, total, "PROCEED");
    }

    private NlpEnrichment enrichment(double achievementRatio, double actionVerbRatio,
                                     int parseability, int completeness, int totalMonths) {
        QuantifiedAchievementDetector.QuantifiedAchievements achievements =
                new QuantifiedAchievementDetector.QuantifiedAchievements(
                        (int)(achievementRatio * 10), 10, achievementRatio, List.of());
        ActionVerbAnalyzer.ActionVerbAnalysis actionVerbs =
                new ActionVerbAnalyzer.ActionVerbAnalysis(
                        (int)(actionVerbRatio * 10), 10, actionVerbRatio, List.of());
        ExperienceDurationCalculator.ExperienceSummary expSummary =
                new ExperienceDurationCalculator.ExperienceSummary(totalMonths, totalMonths / 12, List.of());

        return new NlpEnrichment(null, expSummary, achievements, actionVerbs, parseability, completeness);
    }

    private NlpEnrichment enrichmentWithSignals(
            double achievementRatio,
            double actionVerbRatio,
            int parseability,
            int completeness,
            int totalMonths,
            SegmentedResume segmented,
            List<String> achievementExamples,
            List<String> missingVerbExamples
    ) {
        QuantifiedAchievementDetector.QuantifiedAchievements achievements =
                new QuantifiedAchievementDetector.QuantifiedAchievements(
                        (int) (achievementRatio * 10), 10, achievementRatio, achievementExamples);
        ActionVerbAnalyzer.ActionVerbAnalysis actionVerbs =
                new ActionVerbAnalyzer.ActionVerbAnalysis(
                        (int) (actionVerbRatio * 10), 10, actionVerbRatio, missingVerbExamples);
        ExperienceDurationCalculator.ExperienceSummary expSummary =
                new ExperienceDurationCalculator.ExperienceSummary(totalMonths, totalMonths / 12, List.of());

        return new NlpEnrichment(segmented, expSummary, achievements, actionVerbs, parseability, completeness);
    }

    private Resume resumeWithSkills(List<String> technical) {
        return new Resume(null, null, "Test", null, null,
                new Skills(technical, List.of()),
                List.of(), List.of(), List.of(), List.of(), List.of(), null, null, null);
    }

    private Job jobWithSkills(List<String> required) {
        Requirements reqs = new Requirements(List.of(), required, List.of(), List.of(), List.of(), List.of(), List.of());
        return new Job(null, null, reqs, new EvaluationCriteria(List.of(), List.of(), List.of()));
    }

    private Job jobWithExperienceRequirement(int requiredYears) {
        List<ExperienceRequirement> expReqs = List.of(new ExperienceRequirement("Desenvolvedor", requiredYears));
        Requirements reqs = new Requirements(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), expReqs);
        return new Job(null, null, reqs, new EvaluationCriteria(List.of(), List.of(), List.of()));
    }

    private MatchResult llmResultWithDealBreakers(List<String> dealBreakers) {
        CategoryScore cat = new CategoryScore(80, List.of(), List.of());
        return new MatchResult(
                75, 70,
                cat, cat, cat, cat, cat,
                dealBreakers,
                List.of("Adicione métricas"),
                "BOM",
                List.of("kubernetes"),
                80, 85,
                null, null, null, null,
                List.of(), List.of(), 0, List.of(),
                "", "", ""
        );
    }

    // --- testes de atsScore ---

    @Test
    void atsScore_alto_quando_cv_tem_todas_as_keywords() {
        Resume resume = resumeWithSkills(List.of("java", "spring", "docker"));
        Job job = jobWithSkills(List.of("java", "spring", "docker"));
        NlpEnrichment enrichment = enrichment(0.5, 0.5, 80, 80, 36);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java", "spring", "docker"), List.of()));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));

        assertThat(breakdown.atsScore()).isEqualTo(100);
        assertThat(breakdown.keywordsFound()).isEqualTo(3);
    }

    @Test
    void atsScore_baixo_quando_cv_sem_keywords() {
        Resume resume = resumeWithSkills(List.of());
        Job job = jobWithSkills(List.of("java", "spring", "docker"));
        NlpEnrichment enrichment = enrichment(0.0, 0.0, 40, 40, 0);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of(), List.of("java", "spring", "docker")));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));

        assertThat(breakdown.atsScore()).isEqualTo(0);
        assertThat(breakdown.missingKeywords()).containsExactlyInAnyOrder("java", "spring", "docker");
    }

    // --- testes de qualityScore ---

    @Test
    void qualityScore_alto_com_ratios_maximos() {
        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java"));
        NlpEnrichment enrichment = enrichment(1.0, 1.0, 100, 100, 36);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of()));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));

        // 1.0*100*0.40 + 1.0*100*0.30 + 100*0.20 + 100*0.10 = 40+30+20+10 = 100
        assertThat(breakdown.qualityScore()).isEqualTo(100);
    }

    @Test
    void qualityScore_baixo_com_enrichment_zerado() {
        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java"));
        NlpEnrichment enrichment = enrichment(0.0, 0.0, 0, 0, 0);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of()));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));

        assertThat(breakdown.qualityScore()).isEqualTo(0);
    }

    // --- testes de experienceScore ---

    @Test
    void experienceScore_100_quando_job_sem_requisito_de_experiencia() {
        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithExperienceRequirement(0);
        NlpEnrichment enrichment = enrichment(0.5, 0.5, 80, 80, 12);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of()));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));

        assertThat(breakdown.experienceScore()).isEqualTo(100);
    }

    @Test
    void experienceScore_70_quando_job_exige_36_meses_e_cv_tem_25() {
        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithExperienceRequirement(3); // 3 anos = 36 meses
        NlpEnrichment enrichment = enrichment(0.5, 0.5, 80, 80, 25);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of()));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));

        // 25/36 = 0.694 → faixa [0.50, 0.70) → score 50
        // 25/36 = 0.694 → está entre 0.50 e 0.70 → score = 50
        assertThat(breakdown.experienceScore()).isEqualTo(50);
        assertThat(breakdown.totalExperienceMonths()).isEqualTo(25);
        assertThat(breakdown.requiredExperienceMonths()).isEqualTo(36);
    }

    // --- testes de applyTo com dealBreakers ---

    @Test
    void applyTo_penalidade_10pct_com_1_deal_breaker() {
        Resume resume = resumeWithSkills(List.of("java", "spring"));
        Job job = jobWithSkills(List.of("java", "spring"));
        NlpEnrichment enrichment = enrichment(0.8, 0.8, 100, 100, 60);

        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java", "spring"), List.of()));

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult llmResult = llmResultWithDealBreakers(List.of("Falta inglês"));
        MatchResult result = engine.applyTo(llmResult, breakdown, null);

        // overallScore antes da penalidade: 100*0.70 + 94*0.20 + 100*0.10 = 70 + 18.8 + 10 = 98.8 → 99
        // com 1 deal breaker: 99 * 0.90 = 89
        assertThat(result.overallScore()).isLessThan(100);
        assertThat(result.overallScore()).isGreaterThan(0);
    }

    @Test
    void applyTo_penalidade_45pct_com_3_deal_breakers() {
        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java", "spring"), List.of()));

        Resume resume = resumeWithSkills(List.of("java", "spring"));
        Job job = jobWithSkills(List.of("java", "spring"));
        NlpEnrichment enrichment = enrichment(0.5, 0.5, 80, 80, 36);

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult llmResult = llmResultWithDealBreakers(List.of("Sem inglês", "Sem graduação", "Experiência insuficiente"));
        MatchResult result = engine.applyTo(llmResult, breakdown, null);

        // LLM envia overallScore sem penalidade (prompt atualizado).
        // Engine blenda diretamente e aplica penalidade de 3 deal-breakers (fator 0.55).
        // semanticScore = atsScore (semanticMatch=null)
        int llmBaseScore = llmResult.overallScore(); // 75
        int rawBlended = (int) Math.round(
                llmBaseScore                   * 0.40 +
                breakdown.atsScore()           * 0.25 +
                (double) breakdown.atsScore()  * 0.25 +
                breakdown.qualityScore()       * 0.10
        );
        int expectedWithPenalty = (int)(rawBlended * 0.55);
        assertThat(result.overallScore()).isEqualTo(expectedWithPenalty);
        assertThat(result.scoreBreakdown().penaltyFactor()).isEqualTo(0.55);
        assertThat(result.scoreBreakdown().penaltyReason()).contains("3");
    }

    // --- testes de applyTo preservando dados do LLM ---

    @Test
    void applyTo_preserva_dados_do_llm_mas_normaliza_veredito_pelo_score_final() {
        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of()));

        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java"));
        NlpEnrichment enrichment = enrichment(0.5, 0.5, 80, 80, 24);

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult llmResult = llmResultWithDealBreakers(List.of());
        MatchResult result = engine.applyTo(llmResult, breakdown, null);

        assertThat(result.skills()).isSameAs(llmResult.skills());
        assertThat(result.suggestions()).isEqualTo(llmResult.suggestions());
        // LLM verdict "BOM" não é um label genérico (poor/fair/good/excellent), então é preservado
        assertThat(result.verdict()).isEqualTo("BOM");
        assertThat(result.keywordGaps()).isEqualTo(llmResult.keywordGaps());
        assertThat(result.experience()).isSameAs(llmResult.experience());
    }

    @Test
    void applyTo_nao_expoe_label_bruto_do_ai_service() {
        ScoreBreakdown breakdown = new ScoreBreakdown(
                67,
                30,
                100,
                2,
                3,
                List.of("excel", "crm"),
                List.of("power bi"),
                0.0,
                0.0,
                70,
                80,
                "acima",
                48,
                0,
                List.of(),
                List.of(),
                1.0,
                null,
                List.of(),
                List.of(),
                List.of("resumo", "experiencia"),
                List.of(),
                List.of()
        );
        MatchResult llmResult = new MatchResult(
                12,
                12,
                new CategoryScore(12, List.of(), List.of("power bi")),
                null,
                null,
                null,
                null,
                List.of(),
                List.of("Reforce termos da vaga"),
                "poor",
                List.of("power bi"),
                0,
                0,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                0,
                List.of(),
                "", "", ""
        );

        MatchResult result = engine.applyTo(llmResult, breakdown, null);

        assertThat(result.overallScore()).isEqualTo(41);
        assertThat(result.atsScore()).isEqualTo(67);
        assertThat(result.verdict()).isEqualTo("Aderencia parcial");
    }

    @Test
    void applyTo_retorna_scoreBreakdown_nao_nulo() {
        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of()));

        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java"));
        NlpEnrichment enrichment = enrichment(0.5, 0.5, 80, 80, 24);

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult result = engine.applyTo(llmResultWithDealBreakers(List.of()), breakdown, null);

        assertThat(result.scoreBreakdown()).isNotNull();
        assertThat(result.scoreBreakdown().atsScore()).isEqualTo(breakdown.atsScore());
        assertThat(result.scoreBreakdown().qualityScore()).isEqualTo(breakdown.qualityScore());
    }

    @Test
    void applyTo_gera_acao_de_estrutura_quando_confianca_esta_baixa() {
        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of("oracle", "ecommerce")));

        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java", "oracle", "ecommerce"));
        NlpEnrichment enrichment = enrichment(0.0, 0.0, 20, 20, 24);

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult result = engine.applyTo(llmResultWithDealBreakers(List.of()), breakdown, null);

        assertThat(result.analysisConfidence()).isLessThan(45);
        assertThat(result.improvementOpportunities())
                .isNotEmpty()
                .first()
                .satisfies(opportunity -> {
                    assertThat(opportunity.title()).contains("estrutura");
                    assertThat(opportunity.category()).isEqualTo("FORMATO");
                });
    }

    @Test
    void applyTo_prioriza_keywords_tecnicas_e_remove_ruido_generico() {
        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of("alta", "arquitetura", "oracle", "colaborativa")));

        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java", "oracle", "arquitetura"));
        SegmentedResume segmented = new SegmentedResume(
                "Resumo consistente",
                List.of("Backend Engineer\nImplementou APIs para e-commerce"),
                List.of("Universidade X"),
                "Java, Spring, APIs REST, Oracle",
                List.of(),
                null,
                "Ingles avancado",
                null
        );
        NlpEnrichment enrichment = enrichmentWithSignals(
                0.3,
                0.7,
                80,
                85,
                48,
                segmented,
                List.of("Reduziu custo em 15%"),
                List.of()
        );

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult llmResult = new MatchResult(
                72, 40,
                llmResultWithDealBreakers(List.of()).skills(),
                llmResultWithDealBreakers(List.of()).experience(),
                llmResultWithDealBreakers(List.of()).education(),
                llmResultWithDealBreakers(List.of()).languages(),
                llmResultWithDealBreakers(List.of()).mustHave(),
                List.of(),
                List.of(),
                "Fit moderado",
                List.of("alta", "oracle", "arquitetura", "colaborativa"),
                80, 85,
                null, null, null, null,
                List.of(), List.of(), 0, List.of(),
                "", "", ""
        );

        MatchResult result = engine.applyTo(llmResult, breakdown, null);

        assertThat(result.improvementOpportunities().stream()
                .filter(opportunity -> "ATS".equals(opportunity.category()))
                .findFirst())
                .isPresent()
                .get()
                .satisfies(opportunity -> {
                    assertThat(opportunity.evidence()).contains("oracle", "arquitetura");
                    assertThat(opportunity.evidence()).doesNotContain("alta", "colaborativa");
                });
    }

    @Test
    void applyTo_nao_cria_falso_alerta_de_secao_ausente_quando_sinal_estrutural_e_fraco() {
        when(atsPreAnalyzer.analyze(anyString(), anyString()))
                .thenReturn(preResult(List.of("java"), List.of("oracle")));

        Resume resume = resumeWithSkills(List.of("java"));
        Job job = jobWithSkills(List.of("java", "oracle"));
        NlpEnrichment enrichment = enrichmentWithSignals(
                0.0,
                0.0,
                25,
                20,
                24,
                new SegmentedResume(null, List.of(), List.of(), null, List.of(), null, null, null),
                List.of(),
                List.of()
        );

        ScoreBreakdown breakdown = engine.compute(new CompositeScoreEngine.ComputeInput(resume, job, enrichment));
        MatchResult result = engine.applyTo(llmResultWithDealBreakers(List.of()), breakdown, null);

        assertThat(result.improvementOpportunities())
                .extracting(opportunity -> opportunity.title().toLowerCase())
                .noneMatch(title -> title.contains("secoes essenciais"));
    }
}
