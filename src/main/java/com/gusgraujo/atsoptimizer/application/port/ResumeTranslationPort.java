package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;

public interface ResumeTranslationPort {

    ResumeVariantData translate(ResumeVariantData current, MatchRecord matchRecord, String targetLanguage);
}
