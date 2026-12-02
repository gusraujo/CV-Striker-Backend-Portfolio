package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NlpEnrichmentServiceTest {

    private NlpEnrichmentService service;

    @BeforeEach
    void setUp() {
        NlpSectionSegmenter segmenter = new NlpSectionSegmenter();
        ExperienceDurationCalculator durationCalculator = new ExperienceDurationCalculator();
        QuantifiedAchievementDetector achievementDetector = new QuantifiedAchievementDetector();
        ActionVerbAnalyzer actionVerbAnalyzer = new ActionVerbAnalyzer();
        service = new NlpEnrichmentService(segmenter, durationCalculator, achievementDetector, actionVerbAnalyzer);
    }

    @Test
    void cvComTodasAsSecoes_deveRetornarParseabilityScore100() {
        String cv = """
                RESUMO
                Engenheiro sênior com 8 anos de experiência em Java.

                EXPERIÊNCIA
                Empresa A jan 2016 – jan 2022
                Desenvolveu microsserviços.

                EDUCAÇÃO
                Universidade Federal – Ciência da Computação 2015

                HABILIDADES
                Java, Spring Boot, Kubernetes

                IDIOMAS
                Português nativo, Inglês fluente
                """;

        NlpEnrichmentService.NlpEnrichment result = service.enrich(cv);

        assertThat(result).isNotNull();
        assertThat(result.parseabilityScore()).isEqualTo(100);
    }

    @Test
    void cvSemEducacaoESemSummary_deveTerScoresMenores() {
        String cv = """
                EXPERIÊNCIA
                Empresa B jan 2020 – jan 2023
                Implementou pipelines de dados.

                HABILIDADES
                Python, Spark, Kafka
                """;

        NlpEnrichmentService.NlpEnrichment result = service.enrich(cv);

        assertThat(result).isNotNull();
        // Só experiences(1) + skills(1) = 2/5 * 100 = 40
        assertThat(result.parseabilityScore()).isLessThan(100);
        // Sem summary (15pts) e sem education (20pts) — completeness max = 65
        assertThat(result.completenessScore()).isLessThan(100);
    }

    @Test
    void textoVazio_deveRetornarNlpEnrichmentNaoNulo() {
        NlpEnrichmentService.NlpEnrichment result = service.enrich("");

        assertThat(result).isNotNull();
        assertThat(result.parseabilityScore()).isEqualTo(0);
        assertThat(result.completenessScore()).isEqualTo(0);
        assertThat(result.experienceSummary().totalMonths()).isEqualTo(0);
        assertThat(result.achievements().totalBullets()).isEqualTo(0);
        assertThat(result.actionVerbs().totalBullets()).isEqualTo(0);
    }

    @Test
    void cvComExperiencias_devePreencherExperienceSummary() {
        String cv = """
                EXPERIÊNCIA
                Empresa A jan 2018 – jan 2021
                Liderou time de desenvolvimento.

                HABILIDADES
                Java, Docker
                """;

        NlpEnrichmentService.NlpEnrichment result = service.enrich(cv);

        assertThat(result.experienceSummary()).isNotNull();
        assertThat(result.experienceSummary().totalMonths()).isGreaterThan(0);
    }

    @Test
    void enrich_comResumeMapeado_deveRetornarScoresPositivos() {
        Resume resume = new Resume(
                "r1", "u1", "CV Teste", null,
                "Engenheiro backend sênior com 8 anos de experiência em Java e Spring Boot.",
                new Skills(
                        List.of("Java", "Spring Boot", "PostgreSQL", "Docker", "Kubernetes"),
                        List.of("Liderança", "Comunicação")
                ),
                List.of(
                        new Experience("Empresa Alpha", "Engenheiro de Software Sênior",
                                "01", "2019", "12", "2023",
                                List.of(
                                        "Liderou o desenvolvimento de microsserviços com Java e Spring Boot",
                                        "Implementou pipeline de CI/CD reduzindo tempo de deploy em 40%",
                                        "Coordenou equipe de 5 engenheiros no redesign da arquitetura de dados"
                                ),
                                List.of("Java", "Spring Boot", "Docker")),
                        new Experience("Empresa Beta", "Desenvolvedor Backend Pleno",
                                "03", "2016", "12", "2018",
                                List.of(
                                        "Desenvolveu APIs REST para integração com parceiros externos",
                                        "Refatorou módulo legado melhorando cobertura de testes de 30% para 85%"
                                ),
                                List.of("Java", "PostgreSQL"))
                ),
                List.of(new Education("USP", "Bacharelado", "Ciência da Computação",
                        "01", "2012", "12", "2015")),
                List.of("AWS Certified Developer"),
                List.of(new Language("Português", "Nativo"), new Language("Inglês", "Avançado")),
                null,
                Instant.now(), Instant.now(), null
        );

        NlpEnrichmentService.NlpEnrichment result = service.enrich(resume);

        assertThat(result).isNotNull();
        assertThat(result.parseabilityScore()).isGreaterThan(0);
        assertThat(result.completenessScore()).isGreaterThan(0);
        // Verifica que experiências estruturadas geraram bullets corretos
        assertThat(result.actionVerbs().totalBullets()).isEqualTo(5);
        assertThat(result.actionVerbs().verbStartingBullets()).isGreaterThanOrEqualTo(3);
        assertThat(result.actionVerbs().ratio()).isGreaterThan(0.5);
        // Duração calculada dos anos estruturados
        assertThat(result.experienceSummary().totalMonths()).isGreaterThan(0);
        // Seções detectadas via objeto estruturado
        assertThat(result.segmented().experienceBlocks()).hasSize(2);
        assertThat(result.segmented().educationBlocks()).hasSize(1);
        assertThat(result.segmented().skillsSection()).isNotBlank();
        assertThat(result.segmented().languagesSection()).isNotBlank();
    }

    @Test
    void completenessScore_deveSerCalculadoCorretamente() {
        // experiences(40) + skills(25) + education(20) + summary(15) = 100
        String cv = """
                RESUMO
                Profissional experiente.

                EXPERIÊNCIA
                Empresa X 2019 – 2022
                Desenvolveu soluções.

                EDUCAÇÃO
                Faculdade ABC – 2018

                HABILIDADES
                Java, Python
                """;

        NlpEnrichmentService.NlpEnrichment result = service.enrich(cv);

        assertThat(result.completenessScore()).isEqualTo(100);
    }
}
