package com.gusgraujo.atsoptimizer.domain.match;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class SectionAnalysisTest {
  @Test
  void nullStringsBecomeEmpty() {
    var s = new SectionAnalysis(null, null, null, null);
    assertThat(s.skills()).isEmpty();
    assertThat(s.experience()).isEmpty();
    assertThat(s.format()).isEmpty();
    assertThat(s.narrative()).isEmpty();
  }
}
