package com.gusgraujo.atsoptimizer.domain.exception;

public class ResumeVariantNotFoundException extends RuntimeException {
    public ResumeVariantNotFoundException(String matchId) {
        super("Resume variant not found for match: " + matchId);
    }
}
