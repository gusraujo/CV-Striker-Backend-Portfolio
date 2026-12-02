package com.gusgraujo.atsoptimizer.domain.exception;

public class ResumeNotFoundException extends RuntimeException {

    public ResumeNotFoundException(String id) {
        super("Resume not found: " + id);
    }
}
