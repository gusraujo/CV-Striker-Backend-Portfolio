package com.gusgraujo.atsoptimizer.infrastructure.ai.schema;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AtsMatchSchemaFactoryTest {
    @Test
    @SuppressWarnings("unchecked")
    void schemaIncludesExecutiveDiagnosis() {
        Map<String, Object> schema = AtsMatchSchemaFactory.build();
        Map<String, Object> props = (Map<String, Object>) schema.get("properties");
        assertThat(props).containsKey("executiveDiagnosis");
        assertThat(props).doesNotContainKeys(
                "sectionAnalysis", "experienceBreakdown", "recruiterSummary", "nextStepNudge"
        );
        List<String> required = (List<String>) schema.get("required");
        assertThat(required).contains("executiveDiagnosis");
    }
}
