package com.gusgraujo.atsoptimizer.domain.exception;

public class InsufficientCreditsException extends RuntimeException {

    public InsufficientCreditsException() {
        super("Você não tem créditos suficientes. Adquira mais créditos para continuar.");
    }
}
