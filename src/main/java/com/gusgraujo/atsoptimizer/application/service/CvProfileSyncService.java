package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class CvProfileSyncService {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
        "summary",
        "skills",
        "experiences",
        "education",
        "certifications",
        "awards",
        "languages",
        "projects"
    );

    public ResumeVariantData merge(ResumeVariantData variant, ResumeVariantData base, List<String> requestedFields) {
        if (base == null) {
            throw new CvProfileBusinessException("base_resume_data_missing", "O Currículo Base não possui dados para sincronizar.");
        }

        ResumeVariantData current = variant != null
            ? variant
            : new ResumeVariantData(null, null, List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        Set<String> fields = normalize(requestedFields);

        return new ResumeVariantData(
            fields.contains("summary") ? base.summary() : current.summary(),
            fields.contains("skills") ? base.skills() : current.skills(),
            fields.contains("experiences") ? base.experiences() : current.experiences(),
            fields.contains("education") ? base.education() : current.education(),
            fields.contains("certifications") ? base.certifications() : current.certifications(),
            fields.contains("awards") ? base.awards() : current.awards(),
            fields.contains("languages") ? base.languages() : current.languages(),
            fields.contains("projects") ? base.projects() : current.projects()
        );
    }

    private Set<String> normalize(List<String> requestedFields) {
        if (requestedFields == null || requestedFields.isEmpty()) {
            throw new CvProfileBusinessException("sync_fields_required", "Selecione ao menos um campo para sincronizar.");
        }
        Set<String> fields = new LinkedHashSet<>(requestedFields);
        if (!ALLOWED_FIELDS.containsAll(fields)) {
            throw new CvProfileBusinessException("invalid_sync_fields", "A sincronização contém campos não suportados.");
        }
        return fields;
    }
}
