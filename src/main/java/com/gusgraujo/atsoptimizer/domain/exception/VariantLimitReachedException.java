package com.gusgraujo.atsoptimizer.domain.exception;

public class VariantLimitReachedException extends RuntimeException {

    private final long variantsUsed;
    private final int variantsLimit;

    public VariantLimitReachedException(long variantsUsed, int variantsLimit) {
        super("Limite de variações ativas atingido.");
        this.variantsUsed = variantsUsed;
        this.variantsLimit = variantsLimit;
    }

    public long getVariantsUsed() {
        return variantsUsed;
    }

    public int getVariantsLimit() {
        return variantsLimit;
    }
}
