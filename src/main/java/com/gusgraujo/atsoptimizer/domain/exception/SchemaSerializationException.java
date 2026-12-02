package com.gusgraujo.atsoptimizer.domain.exception;

public class SchemaSerializationException extends RuntimeException {

    private final String schemaClass;
    private final String targetFormat;

    public SchemaSerializationException(String schemaClass, String targetFormat, Throwable cause) {
        super(String.format("Failed to serialize schema '%s' to %s: %s", schemaClass, targetFormat, cause.getMessage()), cause);
        this.schemaClass = schemaClass;
        this.targetFormat = targetFormat;
    }

    public String getSchemaClass() { return schemaClass; }
    public String getTargetFormat() { return targetFormat; }
}
