package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ResumeToCvProfileDataMapper {

    public ResumeVariantData map(Resume resume) {
        return new ResumeVariantData(
            resume.summary(),
            resume.skills(),
            safe(resume.experiences()),
            safe(resume.education()),
            safe(resume.certifications()),
            List.of(),
            safe(resume.languages()),
            safe(resume.projects())
        );
    }

    private <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }
}
