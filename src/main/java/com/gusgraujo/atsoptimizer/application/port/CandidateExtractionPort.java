package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;

public interface CandidateExtractionPort {
    Candidate extractFromText(String rawText);
}
