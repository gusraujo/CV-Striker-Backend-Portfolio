package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NlpSectionSegmenterTest {

    private final NlpSectionSegmenter segmenter = new NlpSectionSegmenter();

    @Test
    void cvComCabecalhosEmPortugues_deveSegmentarCorretamente() {
        String cv = """
                RESUMO
                Engenheiro com 10 anos de experiência.

                EXPERIÊNCIA
                Empresa A – jan 2020 – jan 2023
                Desenvolveu sistemas críticos.

                HABILIDADES
                Java, Spring Boot, PostgreSQL

                EDUCAÇÃO
                Universidade Federal – Ciência da Computação 2015

                IDIOMAS
                Inglês fluente
                """;

        SegmentedResume result = segmenter.segment(cv);

        assertThat(result.summarySection()).isNotBlank();
        assertThat(result.summarySection()).contains("Engenheiro com 10 anos");
        assertThat(result.experienceBlocks()).isNotEmpty();
        assertThat(result.skillsSection()).isNotBlank();
        assertThat(result.skillsSection()).contains("Java");
        assertThat(result.educationBlocks()).isNotEmpty();
        assertThat(result.languagesSection()).isNotBlank();
    }

    @Test
    void cvComCabecalhosEmIngles_deveSegmentarCorretamente() {
        String cv = """
                SUMMARY
                Senior engineer with 8 years of experience.

                EXPERIENCE
                Company B – Jan 2019 – Jan 2022
                Led a team of 5 engineers.

                SKILLS
                Python, Docker, Kubernetes

                EDUCATION
                MIT – Computer Science 2016

                LANGUAGES
                Portuguese, English
                """;

        SegmentedResume result = segmenter.segment(cv);

        assertThat(result.summarySection()).isNotBlank();
        assertThat(result.summarySection()).contains("Senior engineer");
        assertThat(result.experienceBlocks()).isNotEmpty();
        assertThat(result.skillsSection()).isNotBlank();
        assertThat(result.educationBlocks()).isNotEmpty();
        assertThat(result.languagesSection()).isNotBlank();
    }

    @Test
    void cvSemCabecalhos_deveRetornarRawTextPreenchidoEExperienceVazia() {
        String cv = "Texto sem nenhum cabeçalho estruturado. Só texto corrido sem datas nem seções.";

        SegmentedResume result = segmenter.segment(cv);

        assertThat(result.rawText()).isEqualTo(cv);
        assertThat(result.experienceBlocks()).isEmpty();
        assertThat(result.summarySection()).isNull();
    }

    @Test
    void cvComCabecalho_deveColocarConteudoNaSecaoCorreta() {
        String cv = """
                HABILIDADES
                Java, Kotlin, Spring Boot

                EXPERIÊNCIA
                Empresa XYZ – 2018 – 2021
                Implementou microsserviços.

                EDUCAÇÃO
                PUC – Engenharia de Software
                """;

        SegmentedResume result = segmenter.segment(cv);

        assertThat(result.skillsSection()).contains("Java");
        assertThat(result.skillsSection()).doesNotContain("Empresa XYZ");
        assertThat(result.experienceBlocks()).anyMatch(b -> b.contains("Implementou"));
        assertThat(result.educationBlocks()).anyMatch(b -> b.contains("PUC"));
    }

    @Test
    void cvVazio_deveRetornarSegmentedResumeComRawTextNulo() {
        SegmentedResume result = segmenter.segment("");

        assertThat(result.summarySection()).isNull();
        assertThat(result.experienceBlocks()).isEmpty();
    }
}
