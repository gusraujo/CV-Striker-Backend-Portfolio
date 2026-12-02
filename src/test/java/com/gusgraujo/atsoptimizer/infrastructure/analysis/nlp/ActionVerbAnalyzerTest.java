package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ActionVerbAnalyzerTest {

    private final ActionVerbAnalyzer analyzer = new ActionVerbAnalyzer();

    @Test
    void bulletEmPortuguesComVerboDeAcao_deveContarComoVerbStarting() {
        String text = "Desenvolveu sistema de pagamentos do zero usando Spring Boot.";

        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze(text);

        assertThat(result.verbStartingBullets()).isEqualTo(1);
        assertThat(result.totalBullets()).isEqualTo(1);
    }

    @Test
    void bulletEmInglesComVerboDeAcao_deveContarComoVerbStarting() {
        String text = "Led a team of 5 engineers in a multi-cloud migration project.";

        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze(text);

        assertThat(result.verbStartingBullets()).isEqualTo(1);
    }

    @Test
    void bulletPassivo_naoDeveContarComoVerboDeAcao() {
        String text = "Sistema de pagamentos desenvolvido em parceria com o time de produto.";

        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze(text);

        assertThat(result.verbStartingBullets()).isEqualTo(0);
        assertThat(result.missingVerbExamples()).hasSize(1);
    }

    @Test
    void listaVazia_deveRetornarRacioZeroSemExcecao() {
        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze("");

        assertThat(result.verbStartingBullets()).isEqualTo(0);
        assertThat(result.totalBullets()).isEqualTo(0);
        assertThat(result.ratio()).isEqualTo(0.0);
    }

    @Test
    void mixDeVerbosEPassivos_deveCalcularRacioCorreto() {
        String text = """
                Implementou pipeline de CI/CD com GitHub Actions.
                Reunião semanal de alinhamento com stakeholders.
                Automatizou deploys reduzindo o tempo de 1h para 5min.
                Relatório mensal de desempenho entregue ao time.
                """;

        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze(text);

        assertThat(result.verbStartingBullets()).isEqualTo(2);
        assertThat(result.totalBullets()).isEqualTo(4);
        assertThat(result.ratio()).isEqualTo(0.5);
        assertThat(result.missingVerbExamples()).hasSize(2);
    }

    @Test
    void bulletComBulletChar_deveIgnorarCharEVerificarVerbo() {
        String text = "• Liderou equipe de 10 engenheiros durante migração para cloud.";

        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze(text);

        assertThat(result.verbStartingBullets()).isEqualTo(1);
    }

    @Test
    void missingVerbExemplosLimitadosATres() {
        String text = """
                Algo que não é verbo A.
                Algo que não é verbo B.
                Algo que não é verbo C.
                Algo que não é verbo D.
                """;

        ActionVerbAnalyzer.ActionVerbAnalysis result = analyzer.analyze(text);

        assertThat(result.missingVerbExamples()).hasSize(3);
    }
}
