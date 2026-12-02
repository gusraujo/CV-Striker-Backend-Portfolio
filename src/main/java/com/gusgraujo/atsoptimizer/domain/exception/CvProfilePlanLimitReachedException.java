package com.gusgraujo.atsoptimizer.domain.exception;

public class CvProfilePlanLimitReachedException extends RuntimeException {

    private final int limit;

    public CvProfilePlanLimitReachedException(int limit) {
        super("CV profile plan limit reached");
        this.limit = limit;
    }

    public int getLimit() {
        return limit;
    }
}
