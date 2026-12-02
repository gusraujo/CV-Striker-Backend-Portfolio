package com.gusgraujo.atsoptimizer.domain.exception;

public class BaseCvProfileAlreadyExistsException extends RuntimeException {

    public BaseCvProfileAlreadyExistsException() {
        super("O usuário já possui um Currículo Base ativo.");
    }
}
