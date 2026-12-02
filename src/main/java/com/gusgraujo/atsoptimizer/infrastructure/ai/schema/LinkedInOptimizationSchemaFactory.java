package com.gusgraujo.atsoptimizer.infrastructure.ai.schema;

import java.util.List;
import java.util.Map;

public class LinkedInOptimizationSchemaFactory {

    public static Map<String, Object> build() {
        return Map.of(
                "type", "object",
                "properties", Map.ofEntries(
                        // scores
                        Map.entry("overallScore", integerSchema()),
                        Map.entry("discoverabilityScore", integerSchema()),
                        Map.entry("positioningScore", integerSchema()),
                        Map.entry("completenessScore", integerSchema()),
                        // section analysis
                        Map.entry("headlineAnalysis", SchemaHelper.string()),
                        Map.entry("aboutAnalysis", SchemaHelper.string()),
                        Map.entry("experienceAnalysis", SchemaHelper.string()),
                        Map.entry("skillsAnalysis", SchemaHelper.string()),
                        // rewrites
                        Map.entry("rewrittenHeadline", SchemaHelper.string()),
                        Map.entry("rewrittenAbout", SchemaHelper.string()),
                        Map.entry("rewrittenExperienceBullets", SchemaHelper.stringArray()),
                        Map.entry("recommendedSkills", SchemaHelper.stringArray()),
                        // recommendations
                        Map.entry("strengths", SchemaHelper.stringArray()),
                        Map.entry("weaknesses", SchemaHelper.stringArray()),
                        Map.entry("priorityActions", SchemaHelper.stringArray()),
                        Map.entry("keywordGaps", SchemaHelper.stringArray()),
                        Map.entry("recruiterSummary", SchemaHelper.string()),
                        // deep analysis (new)
                        Map.entry("careerProgressionAnalysis", SchemaHelper.string()),
                        Map.entry("narrativeConsistency", SchemaHelper.string()),
                        Map.entry("targetRoleSignal", SchemaHelper.string()),
                        Map.entry("senioritySignals", SchemaHelper.stringArray()),
                        Map.entry("authorityIndicators", SchemaHelper.stringArray()),
                        Map.entry("experienceBreakdown", experienceBreakdownArraySchema())
                ),
                "required", List.of(
                        "overallScore", "discoverabilityScore", "positioningScore", "completenessScore",
                        "headlineAnalysis", "aboutAnalysis", "experienceAnalysis", "skillsAnalysis",
                        "rewrittenHeadline", "rewrittenAbout", "rewrittenExperienceBullets", "recommendedSkills",
                        "strengths", "weaknesses", "priorityActions", "keywordGaps", "recruiterSummary",
                        "careerProgressionAnalysis", "narrativeConsistency", "targetRoleSignal",
                        "senioritySignals", "authorityIndicators", "experienceBreakdown"
                ),
                "additionalProperties", false
        );
    }

    private static Map<String, Object> integerSchema() {
        return Map.of("type", "integer", "minimum", 0, "maximum", 100);
    }

    private static Map<String, Object> experienceBreakdownArraySchema() {
        Map<String, Object> itemSchema = Map.of(
                "type", "object",
                "properties", Map.of(
                        "company", SchemaHelper.string(),
                        "role", SchemaHelper.string(),
                        "seniorityPerceived", SchemaHelper.string(),
                        "impactLevel", Map.of("type", "string", "enum", List.of("FRACO", "MÉDIO", "FORTE")),
                        "hasMetrics", Map.of("type", "boolean"),
                        "improvements", SchemaHelper.stringArray(),
                        "rewrittenSummary", SchemaHelper.string()
                ),
                "required", List.of("company", "role", "seniorityPerceived", "impactLevel",
                        "hasMetrics", "improvements", "rewrittenSummary"),
                "additionalProperties", false
        );
        return Map.of("type", "array", "items", itemSchema);
    }
}
