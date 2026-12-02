package com.gusgraujo.atsoptimizer.domain.exception;

public class MatchRecordNotFoundException extends RuntimeException {

    public MatchRecordNotFoundException(String id) {
        super("Match record not found: " + id);
    }
}