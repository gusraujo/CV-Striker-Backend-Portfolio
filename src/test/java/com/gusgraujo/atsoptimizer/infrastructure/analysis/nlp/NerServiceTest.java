package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NerServiceTest {

    private NerService nerService;

    @BeforeEach
    void setUp() {
        nerService = new NerService();
    }

    @Test
    void detecta_tech_skills_simples() {
        NerService.ExtractedEntities result = nerService.extract("Tenho experiência com Java e Docker");

        assertThat(result.techSkills()).contains("java", "docker");
    }

    @Test
    void detecta_skill_multi_palavra_spring_boot() {
        NerService.ExtractedEntities result = nerService.extract("Trabalhou com Spring Boot e PostgreSQL");

        assertThat(result.techSkills()).contains("spring boot", "postgresql");
    }

    @Test
    void detecta_soft_skill_lideranca() {
        NerService.ExtractedEntities result = nerService.extract("Demonstra liderança e comunicação eficaz");

        assertThat(result.softSkills()).contains("liderança", "comunicação");
    }

    @Test
    void texto_vazio_retorna_listas_vazias() {
        NerService.ExtractedEntities result = nerService.extract("");

        assertThat(result.techSkills()).isEmpty();
        assertThat(result.softSkills()).isEmpty();
    }

    @Test
    void texto_nulo_retorna_listas_vazias() {
        NerService.ExtractedEntities result = nerService.extract(null);

        assertThat(result.techSkills()).isEmpty();
        assertThat(result.softSkills()).isEmpty();
    }

    @Test
    void javascript_nao_causa_falso_positivo_para_java() {
        NerService.ExtractedEntities result = nerService.extract("Desenvolvedor JavaScript frontend");

        assertThat(result.techSkills()).contains("javascript");
        assertThat(result.techSkills()).doesNotContain("java");
    }
}
