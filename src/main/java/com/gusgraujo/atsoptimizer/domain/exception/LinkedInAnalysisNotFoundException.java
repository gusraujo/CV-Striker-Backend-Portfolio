package com.gusgraujo.atsoptimizer.domain.exception;

public class LinkedInAnalysisNotFoundException extends RuntimeException {
    public LinkedInAnalysisNotFoundException(String id) {
        super("Análise de LinkedIn não encontrada: " + id);
    }
}
