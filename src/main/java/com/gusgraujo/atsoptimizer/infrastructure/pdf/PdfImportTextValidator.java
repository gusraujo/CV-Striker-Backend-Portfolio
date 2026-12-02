package com.gusgraujo.atsoptimizer.infrastructure.pdf;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.CvParseabilityHints;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.PdfTextUnreadableException;

import java.util.List;

public final class PdfImportTextValidator {

    private static final int MIN_IMPORT_SCORE = 40;
    private static final AtsCvParseabilityAnalyzer ANALYZER = new AtsCvParseabilityAnalyzer();
    private static final String DEFAULT_MESSAGE =
            "Nao conseguimos ler texto suficiente desse PDF. "
                    + "Ele pode ser uma imagem escaneada ou ter um layout dificil para leitura automatica. "
                    + "Exporte um PDF com texto selecionavel e tente novamente.";
    private static final String EMPTY_EXTRACTION_MESSAGE =
            "Conseguimos ler parte do PDF, mas nao identificar informacoes suficientes para preencher o curriculo. "
                    + "Tente um PDF com texto selecionavel e estrutura mais simples.";

    private PdfImportTextValidator() {
    }

    public static void ensureReadableForStructuredImport(String extractedText) {
        CvParseabilityHints hints = ANALYZER.analyze(extractedText);
        if (extractedText == null || extractedText.isBlank() || hints.score() <= MIN_IMPORT_SCORE) {
            throw new PdfTextUnreadableException(DEFAULT_MESSAGE, hints.warnings());
        }
    }

    public static void ensureStructuredCandidateDetected(Candidate candidate) {
        if (!hasStructuredCandidateContent(candidate)) {
            throw new PdfTextUnreadableException(
                    EMPTY_EXTRACTION_MESSAGE,
                    List.of("Nao foi possivel identificar resumo, experiencias, formacao, skills ou projetos suficientes no conteudo extraido.")
            );
        }
    }

    private static boolean hasStructuredCandidateContent(Candidate candidate) {
        if (candidate == null) {
            return false;
        }

        Skills skills = candidate.skills();
        return hasText(candidate.summary())
                || !safeList(candidate.experiences()).isEmpty()
                || !safeList(candidate.education()).isEmpty()
                || !safeList(candidate.projects()).isEmpty()
                || !safeList(candidate.certifications()).isEmpty()
                || !safeList(candidate.languages()).isEmpty()
                || skills != null && (
                !safeList(skills.technical()).isEmpty()
                        || !safeList(skills.soft()).isEmpty()
        );
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static <T> List<T> safeList(List<T> values) {
        return values != null ? values : List.of();
    }
}
