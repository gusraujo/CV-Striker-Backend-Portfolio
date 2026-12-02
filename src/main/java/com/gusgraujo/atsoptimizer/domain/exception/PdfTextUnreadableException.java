package com.gusgraujo.atsoptimizer.domain.exception;

import java.util.List;

public class PdfTextUnreadableException extends RuntimeException {

    private final List<String> warnings;

    public PdfTextUnreadableException(String message, List<String> warnings) {
        super(message);
        this.warnings = warnings != null ? List.copyOf(warnings) : List.of();
    }

    public List<String> getWarnings() {
        return warnings;
    }
}
