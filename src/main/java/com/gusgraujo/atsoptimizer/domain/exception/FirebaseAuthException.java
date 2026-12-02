package com.gusgraujo.atsoptimizer.domain.exception;

public class FirebaseAuthException extends RuntimeException {

    public FirebaseAuthException(String message) {
        super(message);
    }

    public FirebaseAuthException(String message, Throwable cause) {
        super(message, cause);
    }
}
