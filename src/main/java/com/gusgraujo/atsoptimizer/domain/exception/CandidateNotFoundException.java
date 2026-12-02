package com.gusgraujo.atsoptimizer.domain.exception;

public class CandidateNotFoundException extends RuntimeException {

    public CandidateNotFoundException(String id) {
        super("Candidate not found: " + id);
    }
}