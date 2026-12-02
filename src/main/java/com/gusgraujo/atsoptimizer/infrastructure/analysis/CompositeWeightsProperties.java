package com.gusgraujo.atsoptimizer.infrastructure.analysis;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ats.weights")
public record CompositeWeightsProperties(
        // qualityScore formula
        double achievementWeight,
        double actionVerbWeight,
        double parseabilityWeight,
        double completenessWeight,
        // overallScore blending
        double llmBlendWeight,
        double atsBlendWeight,
        double semanticBlendWeight,
        double qualityBlendWeight,
        // semantic match thresholds
        double semanticSkillsThreshold,
        double semanticNiceToHaveThreshold,
        double semanticExperienceThreshold,
        double semanticEducationThreshold,
        double semanticExactMatchThreshold
) {}
