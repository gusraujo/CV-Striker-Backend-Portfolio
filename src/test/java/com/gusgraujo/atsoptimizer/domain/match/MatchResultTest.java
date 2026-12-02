package com.gusgraujo.atsoptimizer.domain.match;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class MatchResultTest {
  @Test
  void deserializesLegacyJsonWithoutExecutiveDiagnosis() throws Exception {
    String legacy = """
      {"overallScore":80,"atsScore":70,
       "skills":{"score":80,"matched":[],"missing":[]},
       "experience":{"score":80,"matched":[],"missing":[]},
       "education":{"score":100,"matched":[],"missing":[]},
       "languages":{"score":100,"matched":[],"missing":[]},
       "mustHave":{"score":80,"matched":[],"missing":[]},
       "dealBreakers":[],"suggestions":[],"verdict":"x","keywordGaps":[],
       "parseabilityScore":90,"completenessScore":90,
       "contentQuality":{"score":80,"hasQuantifiedAchievements":true,"usesActionVerbs":true,"improvements":[]},
       "seniorityMatch":{"score":80,"requiredYears":3,"estimatedYears":3,"level":"Adequado"}}
      """;
    var m = new ObjectMapper().readValue(legacy, MatchResult.class);
    assertThat(m.executiveDiagnosis()).isEmpty();
  }
}
