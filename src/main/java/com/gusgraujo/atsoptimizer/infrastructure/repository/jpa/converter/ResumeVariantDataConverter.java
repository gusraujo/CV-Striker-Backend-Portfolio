package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

@Component
@Converter
public class ResumeVariantDataConverter implements AttributeConverter<ResumeVariantData, String> {

    private final ObjectMapper objectMapper;

    public ResumeVariantDataConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String convertToDatabaseColumn(ResumeVariantData data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize ResumeVariantData", e);
        }
    }

    @Override
    public ResumeVariantData convertToEntityAttribute(String json) {
        if (json == null || json.isBlank()) {
            return new ResumeVariantData(null, null, null, null, null, null, null, null);
        }
        try {
            return objectMapper.readValue(json, ResumeVariantData.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize ResumeVariantData", e);
        }
    }
}
