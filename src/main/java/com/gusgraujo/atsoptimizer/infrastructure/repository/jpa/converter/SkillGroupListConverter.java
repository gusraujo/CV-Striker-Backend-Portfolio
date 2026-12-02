package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

import java.util.List;

@Converter
@Component
public class SkillGroupListConverter implements AttributeConverter<List<SkillGroup>, String> {

    private final ObjectMapper objectMapper;

    public SkillGroupListConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String convertToDatabaseColumn(List<SkillGroup> attribute) {
        if (attribute == null) return "[]";
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize skill groups", e);
        }
    }

    @Override
    public List<SkillGroup> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) return List.of();
        try {
            return objectMapper.readValue(dbData, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}
