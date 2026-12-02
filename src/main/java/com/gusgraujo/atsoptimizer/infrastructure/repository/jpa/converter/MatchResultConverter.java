package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

@Converter
@Component
public class MatchResultConverter implements AttributeConverter<MatchResult, String> {

    private final ObjectMapper objectMapper;

    public MatchResultConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String convertToDatabaseColumn(MatchResult attribute) {
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize MatchResult", e);
        }
    }

    @Override
    public MatchResult convertToEntityAttribute(String dbData) {
        try {
            return objectMapper.readValue(dbData, MatchResult.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize MatchResult", e);
        }
    }
}