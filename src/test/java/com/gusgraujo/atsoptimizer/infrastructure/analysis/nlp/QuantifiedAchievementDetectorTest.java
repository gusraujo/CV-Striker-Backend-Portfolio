package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QuantifiedAchievementDetectorTest {

    private final QuantifiedAchievementDetector detector = new QuantifiedAchievementDetector();

    @Test
    void bulletComPercentual_deveDetectarComoQuantificado() {
        String text = "Reduziu a latência de resposta em 40% após refatoração do pipeline.";

        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect(text);

        assertThat(result.quantifiedBullets()).isEqualTo(1);
        assertThat(result.examples()).hasSize(1);
    }

    @Test
    void bulletComNumeroEUnidade_deveDetectarComoQuantificado() {
        String text = "Liderou equipe de 8 pessoas no desenvolvimento do produto.";

        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect(text);

        assertThat(result.quantifiedBullets()).isEqualTo(1);
    }

    @Test
    void bulletComValorMonetario_deveDetectarComoQuantificado() {
        String text = "Negociou contratos no valor de R$ 500.000 com fornecedores estratégicos.";

        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect(text);

        assertThat(result.quantifiedBullets()).isEqualTo(1);
    }

    @Test
    void bulletComMultiplicador_deveDetectarComoQuantificado() {
        String text = "Aumentou throughput do sistema em 3x com implementação de cache.";

        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect(text);

        assertThat(result.quantifiedBullets()).isEqualTo(1);
    }

    @Test
    void textoSemMetricas_deveRetornarZeroEracioZero() {
        String text = """
                Desenvolveu funcionalidades no sistema legado.
                Participou de reuniões de alinhamento.
                Colaborou com a equipe de design.
                """;

        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect(text);

        assertThat(result.quantifiedBullets()).isEqualTo(0);
        assertThat(result.ratio()).isEqualTo(0.0);
    }

    @Test
    void listaVazia_deveRetornarRacioZeroSemExcecao() {
        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect("");

        assertThat(result.quantifiedBullets()).isEqualTo(0);
        assertThat(result.totalBullets()).isEqualTo(0);
        assertThat(result.ratio()).isEqualTo(0.0);
    }

    @Test
    void exemplosLimitadosAosTres() {
        String text = """
                Reduziu latência em 30%.
                Aumentou conversão em 20%.
                Gerenciou 15 pessoas.
                Entregou valor de $50000.
                Multiplicou throughput em 2x.
                """;

        QuantifiedAchievementDetector.QuantifiedAchievements result = detector.detect(text);

        assertThat(result.quantifiedBullets()).isEqualTo(5);
        assertThat(result.examples()).hasSize(3);
    }
}
