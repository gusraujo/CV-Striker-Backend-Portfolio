package com.gusgraujo.atsoptimizer.domain.exception;

public class TranslationVariantLimitReachedException extends RuntimeException {

    public TranslationVariantLimitReachedException() {
        super("Voce atingiu o limite de variacoes do seu plano.");
    }
}
