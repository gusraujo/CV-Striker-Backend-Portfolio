package com.gusgraujo.atsoptimizer.domain.exception;

public class CvProfileBusinessException extends RuntimeException {

    private final String reason;

    public CvProfileBusinessException(String reason, String message) {
        super(message);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
