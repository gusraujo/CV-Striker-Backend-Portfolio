package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExperienceDurationCalculatorTest {

    private final ExperienceDurationCalculator calculator = new ExperienceDurationCalculator();

    @Test
    void periodoExplicitoTresAnos_deveCalcular36Meses() {
        String text = "Empresa A jan 2020 – jan 2023 Desenvolveu sistemas.";

        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(text);

        assertThat(result.totalMonths()).isEqualTo(36);
        assertThat(result.totalYears()).isEqualTo(3);
    }

    @Test
    void periodoComPresenteKeyword_deveTerMesesPositivos() {
        String text = "Empresa B jan 2022 – presente Lidera equipe de engenharia.";

        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(text);

        assertThat(result.totalMonths()).isGreaterThan(0);
        assertThat(result.totalYears()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void periodoComAtualKeyword_deveTerMesesPositivos() {
        String text = "Empresa C 2023 – atual Desenvolvendo features.";

        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(text);

        assertThat(result.totalMonths()).isGreaterThan(0);
    }

    @Test
    void textoSemDatas_deveRetornarZeroMeses() {
        String text = "Experiência em desenvolvimento de software sem datas registradas.";

        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(text);

        assertThat(result.totalMonths()).isEqualTo(0);
        assertThat(result.totalYears()).isEqualTo(0);
        assertThat(result.gaps()).isEmpty();
    }

    @Test
    void doisPeriodosComSobreposicao_naoDeveSomarDuplamente() {
        // Jan 2019 – Jan 2022 (36 meses) e Jul 2021 – Jan 2023 (18 meses)
        // Merged: Jan 2019 – Jan 2023 = 48 meses
        String text = """
                Empresa A jan 2019 – jan 2022
                Empresa B jul 2021 – jan 2023
                """;

        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(text);

        // Total merged deve ser <= 48 (não 36+18=54)
        assertThat(result.totalMonths()).isLessThanOrEqualTo(48);
        assertThat(result.totalMonths()).isGreaterThan(36);
    }

    @Test
    void gapMaiorQueSesMeses_deveDetectarGap() {
        String text = """
                Empresa A jan 2018 – jan 2019
                Empresa B jan 2020 – jan 2022
                """;

        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(text);

        assertThat(result.gaps()).hasSize(1);
        assertThat(result.gaps().get(0).durationMonths()).isEqualTo(12);
    }

    @Test
    void textoNulo_deveRetornarZeroMeses() {
        ExperienceDurationCalculator.ExperienceSummary result = calculator.calculate(null);

        assertThat(result.totalMonths()).isEqualTo(0);
    }
}
