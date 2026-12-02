package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

@Converter
@Component
public class LinkedInAnalysisResultConverter implements AttributeConverter<LinkedInAnalysisResult, String> {

    private final ObjectMapper objectMapper;

    public LinkedInAnalysisResultConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String convertToDatabaseColumn(LinkedInAnalysisResult attribute) {
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize LinkedInAnalysisResult", e);
        }
    }

    @Override
    public LinkedInAnalysisResult convertToEntityAttribute(String dbData) {
        try {
            return objectMapper.readValue(dbData, LinkedInAnalysisResult.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize LinkedInAnalysisResult", e);
        }
    }
}
