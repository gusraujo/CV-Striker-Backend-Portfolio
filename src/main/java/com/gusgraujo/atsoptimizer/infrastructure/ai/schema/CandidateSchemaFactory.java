package com.gusgraujo.atsoptimizer.infrastructure.ai.schema;

import java.util.List;
import java.util.Map;

public class CandidateSchemaFactory {

    public static Map<String, Object> build() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "personalInfo", personalInfo(),
                        "summary", string(),
                        "skills", skills(),
                        "experiences", experiences(),
                        "education", education(),
                        "certifications", stringArray(),
                        "awards", stringArray(),
                        "languages", languages(),
                        "projects", projects()
                ),
                "required", List.of(
                        "personalInfo",
                        "summary",
                        "skills",
                        "experiences",
                        "education",
                        "certifications",
                        "awards",
                        "languages",
                        "projects"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> personalInfo() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "name", string(),
                        "email", string(),
                        "phone", string(),
                        "location", string(),
                        "linkedin", string(),
                        "github", string()
                ),
                "required", List.of(
                        "name",
                        "email",
                        "phone",
                        "location",
                        "linkedin",
                        "github"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> skills() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "technical", stringArray(),
                        "soft", stringArray()
                ),
                "required", List.of("technical", "soft"),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> experiences() {
        return Map.of(
                "type", "array",
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "company", string(),
                                "role", string(),
                                "startMonth", string(),
                                "startYear", string(),
                                "endMonth", string(),
                                "endYear", string(),
                                "description", stringArray(),
                                "technologies", stringArray()
                        ),
                        "required", List.of(
                                "company",
                                "role",
                                "startMonth",
                                "startYear",
                                "endMonth",
                                "endYear",
                                "description",
                                "technologies"
                        ),
                        "additionalProperties", false
                )
        );
    }

    private static Map<String, Object> education() {
        return Map.of(
                "type", "array",
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "institution", string(),
                                "degree", string(),
                                "fieldOfStudy", string(),
                                "startMonth", string(),
                                "startYear", string(),
                                "endMonth", string(),
                                "endYear", string()
                        ),
                        "required", List.of(
                                "institution",
                                "degree",
                                "fieldOfStudy",
                                "startMonth",
                                "startYear",
                                "endMonth",
                                "endYear"
                        ),
                        "additionalProperties", false
                )
        );
    }

    private static Map<String, Object> projects() {
        return Map.of(
                "type", "array",
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "name", string(),
                                "description", string()
                        ),
                        "required", List.of(
                                "name",
                                "description"
                        ),
                        "additionalProperties", false
                )
        );
    }

    private static Map<String, Object> languages() {
        return Map.of(
                "type", "array",
                "items", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "name", string(),
                                "level", Map.of("type", "string", "enum",
                                        List.of("BASICO", "INTERMEDIARIO", "AVANCADO", "FLUENTE", "NATIVO"))
                        ),
                        "required", List.of("name"),
                        "additionalProperties", false
                )
        );
    }

    private static Map<String, Object> string() {
        return SchemaHelper.string();
    }

    private static Map<String, Object> stringArray() {
        return SchemaHelper.stringArray();
    }
}