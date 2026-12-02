package com.gusgraujo.atsoptimizer.domain.match;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ExperienceMatchBreakdownTest {
  @Test
  void nullCollectionsBecomeEmpty() {
    var e = new ExperienceMatchBreakdown(null, null, null, null, null, null);
    assertThat(e.role()).isEmpty();
    assertThat(e.company()).isEmpty();
    assertThat(e.whatToImprove()).isEmpty();
    assertThat(e.suggestedRewrite()).isEmpty();
    assertThat(e.relevanceToJob()).isEmpty();
    assertThat(e.impactLevel()).isEqualTo("MEDIO");
  }
}
