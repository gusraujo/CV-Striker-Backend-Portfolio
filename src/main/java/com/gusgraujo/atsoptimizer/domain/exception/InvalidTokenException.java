package com.gusgraujo.atsoptimizer.domain.exception;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException() {
        super("Token inválido ou expirado.");
    }
}
