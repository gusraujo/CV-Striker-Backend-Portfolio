package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.Project;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResumeVariantMarkdownSanitizerTest {

    @Test
    void sanitize_removesMarkdownMarkersFromNestedResumeVariantData() {
        ResumeVariantData data = new ResumeVariantData(
                "Especialista em **Java**, __Spring Boot__ e `APIs REST`.",
                new Skills(List.of("**Java**"), List.of("__Comunicacao__")),
                List.of(new Experience(
                        "**Empresa**",
                        "`Backend Developer`",
                        "01",
                        "2020",
                        "12",
                        "2024",
                        List.of("Construiu **microservicos** com `Docker`."),
                        List.of("**Docker**")
                )),
                List.of(new Education("__Universidade__", "**Bacharelado**", "`Computacao`", "", "2016", "", "2020")),
                List.of("**AWS**"),
                List.of("__Premio tecnico__"),
                List.of(new Language("**Ingles**", "`Avancado`")),
                List.of(new Project("**Plataforma ATS**", "Sistema com __Java__.", List.of("`PostgreSQL`")))
        );

        ResumeVariantData clean = ResumeVariantMarkdownSanitizer.sanitize(data);

        assertThat(clean.summary()).isEqualTo("Especialista em Java, Spring Boot e APIs REST.");
        assertThat(clean.skills().technical()).containsExactly("Java");
        assertThat(clean.skills().soft()).containsExactly("Comunicacao");
        assertThat(clean.experiences().getFirst().company()).isEqualTo("Empresa");
        assertThat(clean.experiences().getFirst().role()).isEqualTo("Backend Developer");
        assertThat(clean.experiences().getFirst().description()).containsExactly("Construiu microservicos com Docker.");
        assertThat(clean.experiences().getFirst().technologies()).containsExactly("Docker");
        assertThat(clean.education().getFirst().institution()).isEqualTo("Universidade");
        assertThat(clean.education().getFirst().degree()).isEqualTo("Bacharelado");
        assertThat(clean.education().getFirst().fieldOfStudy()).isEqualTo("Computacao");
        assertThat(clean.certifications()).containsExactly("AWS");
        assertThat(clean.awards()).containsExactly("Premio tecnico");
        assertThat(clean.languages().getFirst().name()).isEqualTo("Ingles");
        assertThat(clean.languages().getFirst().level()).isEqualTo("Avancado");
        assertThat(clean.projects().getFirst().name()).isEqualTo("Plataforma ATS");
        assertThat(clean.projects().getFirst().description()).isEqualTo("Sistema com Java.");
        assertThat(clean.projects().getFirst().technologies()).containsExactly("PostgreSQL");
    }
}
