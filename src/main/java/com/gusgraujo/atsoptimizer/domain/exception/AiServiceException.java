package com.gusgraujo.atsoptimizer.domain.exception;

public class AiServiceException extends RuntimeException {

    private final String model;
    private final String promptType;
    private final Integer httpStatus;

    public AiServiceException(String model, String promptType, String message) {
        super(String.format("AI service error [model=%s, prompt=%s]: %s", model, promptType, message));
        this.model = model;
        this.promptType = promptType;
        this.httpStatus = null;
    }

    public AiServiceException(String model, String promptType, Integer httpStatus, String message, Throwable cause) {
        super(String.format("AI service error [model=%s, prompt=%s, status=%d]: %s", model, promptType, httpStatus, message), cause);
        this.model = model;
        this.promptType = promptType;
        this.httpStatus = httpStatus;
    }

    public String getModel() { return model; }
    public String getPromptType() { return promptType; }
    public Integer getHttpStatus() { return httpStatus; }
}
