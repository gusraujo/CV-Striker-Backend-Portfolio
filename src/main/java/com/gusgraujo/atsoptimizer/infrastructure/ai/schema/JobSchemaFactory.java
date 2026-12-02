package com.gusgraujo.atsoptimizer.infrastructure.ai.schema;

import java.util.List;
import java.util.Map;

public class JobSchemaFactory {

    public static Map<String, Object> build() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "company", company(),
                        "role", role(),
                        "requirements", requirements(),
                        "evaluationCriteria", evaluationCriteria()
                ),
                "required", List.of("company", "role", "requirements", "evaluationCriteria"),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> evaluationCriteria() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "mustHave", array(),
                        "strongPlus", array(),
                        "dealBreakers", array()
                ),
                "required", List.of("mustHave", "strongPlus", "dealBreakers"),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> company() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "name", string(),
                        "industry", string(),
                        "companySize", string(),
                        "companyStage", string(),
                        "cultureKeywords", array(),
                        "coreValues", array(),
                        "techStack", array(),
                        "productType", string()
                ),
                "required", List.of(
                        "name","industry","companySize","companyStage",
                        "cultureKeywords","coreValues","techStack","productType"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> role() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "jobTitle", string(),
                        "department", string(),
                        "seniority", string(),
                        "yearsExperience", string(),
                        "employmentType", string(),
                        "location", string(),
                        "remotePolicy", string()
                ),
                "required", List.of(
                        "jobTitle","department","seniority",
                        "yearsExperience","employmentType",
                        "location","remotePolicy"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> requirements() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "responsibilities", array(),
                        "requiredSkills", array(),
                        "niceToHaveSkills", array(),
                        "technologies", array(),
                        "educationRequirements", array(),
                        "languages", array(),
                        "experienceRequirements", Map.of(
                                "type", "array",
                                "items", Map.of(
                                        "type", "object",
                                        "properties", Map.of(
                                                "role", string(),
                                                "requiredYears", Map.of("type", "integer")
                                        ),
                                        "required", List.of("role","requiredYears"),
                                        "additionalProperties", false
                                )
                        )
                ),
                "required", List.of(
                        "responsibilities","requiredSkills","niceToHaveSkills",
                        "technologies","educationRequirements","languages",
                        "experienceRequirements"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> string() {
        return SchemaHelper.string();
    }

    private static Map<String, Object> array() {
        return SchemaHelper.stringArray();
    }
}