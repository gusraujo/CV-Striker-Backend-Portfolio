package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;

public interface CvProfileTranslationPort {

    ResumeVariantData translateProfile(ResumeVariantData current, String targetLanguage);
}
