package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;

public interface LinkedInOptimizationPort {
    LinkedInAnalysisResult analyze(String profileText);
}
