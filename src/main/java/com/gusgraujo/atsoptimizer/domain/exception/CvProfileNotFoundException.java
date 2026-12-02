package com.gusgraujo.atsoptimizer.domain.exception;

public class CvProfileNotFoundException extends RuntimeException {
    public CvProfileNotFoundException(String cvProfileId) {
        super("CV profile not found: " + cvProfileId);
    }
}
