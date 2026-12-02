package com.gusgraujo.atsoptimizer.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.util.List;
import org.junit.jupiter.api.Test;

class CvProfileSanitizerTest {

    private final CvProfileSanitizer sanitizer = new CvProfileSanitizer();

    @Test
    void forCreateBaseTruncatesFieldsToPersistenceLimits() {
        CvProfile draft = new CvProfile(
            null,
            "user-1",
            "Curriculo Estrategico Do Executor Ao Arquiteto Com Nome Muito Maior Que Sessenta Caracteres",
            "Engenheiro de Software Backend Senior com foco em arquitetura distribuida, cloud, lideranca tecnica e plataforma",
            "Tecnologia da Informacao, Engenharia de Software, Plataforma e Cloud",
            "Senior Principal Staff Specialist",
            List.of("Java"),
            true,
            "template-with-a-very-long-identifier-that-exceeds-the-limit",
            "color-with-a-very-long-identifier-that-exceeds-the-limit",
            "PT_BR",
            null,
            null,
            null,
            null,
            null
        );

        CvProfile result = sanitizer.forCreateBase("user-1", draft);

        assertThat(result.name()).hasSizeLessThanOrEqualTo(60);
        assertThat(result.targetRole()).hasSizeLessThanOrEqualTo(120);
        assertThat(result.area()).hasSizeLessThanOrEqualTo(50);
        assertThat(result.seniority()).hasSizeLessThanOrEqualTo(30);
        assertThat(result.templateId()).hasSizeLessThanOrEqualTo(50);
        assertThat(result.colorId()).hasSizeLessThanOrEqualTo(50);
        assertThat(result.lang()).hasSizeLessThanOrEqualTo(10);
    }
}
