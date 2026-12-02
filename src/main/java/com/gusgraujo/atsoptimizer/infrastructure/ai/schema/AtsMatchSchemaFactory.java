package com.gusgraujo.atsoptimizer.infrastructure.ai.schema;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AtsMatchSchemaFactory {

    public static Map<String, Object> build() {
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("overallScore", integerField());
        props.put("atsScore", integerField());
        props.put("skills", categoryScore());
        props.put("experience", categoryScore());
        props.put("education", categoryScore());
        props.put("languages", categoryScore());
        props.put("mustHave", categoryScore());
        props.put("dealBreakers", array());
        props.put("suggestions", array());
        props.put("verdict", stringField());
        props.put("keywordGaps", array());
        props.put("parseabilityScore", integerField());
        props.put("completenessScore", integerField());
        props.put("contentQuality", contentQuality());
        props.put("seniorityMatch", seniorityMatch());
        props.put("executiveDiagnosis", stringField());

        return Map.of(
                "type", "object",
                "properties", props,
                "required", List.of(
                        "overallScore", "atsScore", "skills", "experience",
                        "education", "languages", "mustHave", "dealBreakers",
                        "suggestions", "verdict", "keywordGaps",
                        "parseabilityScore", "completenessScore",
                        "contentQuality", "seniorityMatch",
                        "executiveDiagnosis"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> categoryScore() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "score", integerField(),
                        "matched", array(),
                        "missing", array()
                ),
                "required", List.of("score", "matched", "missing"),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> contentQuality() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "score", integerField(),
                        "hasQuantifiedAchievements", booleanField(),
                        "usesActionVerbs", booleanField(),
                        "improvements", array()
                ),
                "required", List.of("score", "hasQuantifiedAchievements", "usesActionVerbs", "improvements"),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> seniorityMatch() {
        return Map.of(
                "type", "object",
                "properties", Map.of(
                        "score", integerField(),
                        "requiredYears", integerField(),
                        "estimatedYears", integerField(),
                        "level", stringField()
                ),
                "required", List.of("score", "requiredYears", "estimatedYears", "level"),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> integerField() {
        return SchemaHelper.integer();
    }

    private static Map<String, Object> stringField() {
        return SchemaHelper.string();
    }

    private static Map<String, Object> booleanField() {
        return SchemaHelper.booleanType();
    }

    private static Map<String, Object> array() {
        return SchemaHelper.stringArray();
    }
}
