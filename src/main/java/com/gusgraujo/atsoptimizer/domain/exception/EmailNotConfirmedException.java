package com.gusgraujo.atsoptimizer.domain.exception;

public class EmailNotConfirmedException extends RuntimeException {
    public EmailNotConfirmedException() {
        super("E-mail ainda não confirmado. Verifique sua caixa de entrada.");
    }
}
