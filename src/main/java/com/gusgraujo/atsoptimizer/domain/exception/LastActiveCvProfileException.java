package com.gusgraujo.atsoptimizer.domain.exception;

public class LastActiveCvProfileException extends RuntimeException {

    public LastActiveCvProfileException() {
        super("The only active CV profile cannot be archived");
    }
}
