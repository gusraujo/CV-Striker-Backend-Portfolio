package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileFreshnessService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileKeywordRanker;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.util.List;
import org.junit.jupiter.api.Test;

class RankCvProfilesUseCaseTest {

    @Test
    void shouldRecommendBestProfileAndReuseCache() {
        CvProfileRepositoryPort repository = mock(CvProfileRepositoryPort.class);
        RankCvProfilesUseCase useCase = new RankCvProfilesUseCase(
            repository,
            new CvProfileKeywordRanker(),
            new CvProfileFreshnessService(),
            new CvProfileRankCache()
        );

        CvProfile javaProfile = profile(
            "java-profile",
            "Backend Java",
            "Desenvolvedor Backend Java",
            List.of("Java", "Spring Boot", "AWS", "PostgreSQL"),
            List.of("Java", "Spring Boot", "AWS", "PostgreSQL", "Docker", "REST APIs")
        );
        CvProfile marketingProfile = profile(
            "marketing-profile",
            "Marketing",
            "Analista de Marketing",
            List.of("CRM", "Marketing digital"),
            List.of("HubSpot", "SEO", "Social media")
        );
        when(repository.findTop10ActiveByUserId("user-1"))
            .thenReturn(List.of(marketingProfile, javaProfile));

        String job = "Buscamos Desenvolvedor Backend Java pleno com Spring Boot, AWS, PostgreSQL, "
            + "Docker, APIs REST e experiencia com microservices.";

        RankCvProfilesUseCase.Result first = useCase.execute("user-1", job);
        RankCvProfilesUseCase.Result second = useCase.execute("user-1", job);

        assertThat(first.cached()).isFalse();
        assertThat(first.results()).isNotEmpty();
        assertThat(first.results().getFirst().cvProfileId()).isEqualTo("java-profile");
        assertThat(first.results().getFirst().score())
            .isGreaterThan(first.results().getLast().score());
        assertThat(first.results().getFirst().matchedKeywords())
            .contains("Java", "Spring Boot", "AWS", "PostgreSQL");
        assertThat(second.cached()).isTrue();
        verify(repository, times(1)).findTop10ActiveByUserId("user-1");
    }

    private CvProfile profile(
        String id,
        String name,
        String targetRole,
        List<String> priorityKeywords,
        List<String> skills
    ) {
        ResumeVariantData resumeData = new ResumeVariantData(
            "",
            new Skills(skills, List.of()),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            List.of()
        );

        return new CvProfile(
            id,
            "user-1",
            name,
            targetRole,
            "Tecnologia",
            "Pleno",
            priorityKeywords,
            false,
            "ats",
            "coral",
            "pt-BR",
            resumeData,
            null,
            null,
            null,
            null
        );
    }
}
