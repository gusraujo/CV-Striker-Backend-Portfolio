package com.gusgraujo.atsoptimizer.domain.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Este email já está cadastrado.");
    }
}
