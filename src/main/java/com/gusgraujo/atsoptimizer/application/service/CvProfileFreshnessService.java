package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class CvProfileFreshnessService {

    public boolean isOutdated(CvProfile profile, CvProfile base) {
        return profile.variant()
            && base != null
            && profile.syncedBaseVersion() < base.baseVersion();
    }

    public List<String> outdatedFields(CvProfile profile, CvProfile base) {
        if (!isOutdated(profile, base)) {
            return List.of();
        }

        ResumeVariantData variant = profile.resumeData();
        ResumeVariantData source = base.resumeData();
        if (variant == null || source == null) {
            return List.of("resumeData");
        }

        List<String> fields = new ArrayList<>();
        addIfChanged(fields, "summary", variant.summary(), source.summary());
        addIfChanged(fields, "skills", variant.skills(), source.skills());
        addIfChanged(fields, "experiences", variant.experiences(), source.experiences());
        addIfChanged(fields, "education", variant.education(), source.education());
        addIfChanged(fields, "certifications", variant.certifications(), source.certifications());
        addIfChanged(fields, "awards", variant.awards(), source.awards());
        addIfChanged(fields, "languages", variant.languages(), source.languages());
        addIfChanged(fields, "projects", variant.projects(), source.projects());
        return List.copyOf(fields);
    }

    private void addIfChanged(List<String> fields, String field, Object variantValue, Object baseValue) {
        if (!Objects.equals(variantValue, baseValue)) {
            fields.add(field);
        }
    }
}
