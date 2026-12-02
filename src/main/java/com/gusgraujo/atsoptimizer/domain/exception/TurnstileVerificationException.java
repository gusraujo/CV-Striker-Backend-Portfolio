package com.gusgraujo.atsoptimizer.domain.exception;

public class TurnstileVerificationException extends RuntimeException {
    public TurnstileVerificationException() {
        super("CAPTCHA verification failed. Please try again.");
    }
}
