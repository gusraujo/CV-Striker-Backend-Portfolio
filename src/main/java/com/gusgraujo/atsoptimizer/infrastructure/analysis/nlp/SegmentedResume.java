package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import java.util.List;

public record SegmentedResume(
        String summarySection,
        List<String> experienceBlocks,
        List<String> educationBlocks,
        String skillsSection,
        List<String> projectBlocks,
        String certificationsSection,
        String languagesSection,
        String rawText
) {}
