package com.gusgraujo.atsoptimizer.domain.exception;

public class JobHunterUnavailableException extends RuntimeException {
    public JobHunterUnavailableException(String message) {
        super(message);
    }

    public JobHunterUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
