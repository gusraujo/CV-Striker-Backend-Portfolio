package com.gusgraujo.atsoptimizer.domain.exception;

public class AiResponseParsingException extends RuntimeException {

    private final String targetType;

    public AiResponseParsingException(String targetType, Throwable cause) {
        super(String.format("Failed to parse AI response into %s", targetType), cause);
        this.targetType = targetType;
    }

    public String getTargetType() { return targetType; }
}
