package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiOptimizeResumeResponse.AiOptimizedSection;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiResumeRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ResumeVariantMapperTest {

    private final ResumeVariantMapper mapper = new ResumeVariantMapper();

    // ── toAiRequest ────────────────────────────────────────────────────────────

    @Test
    void toAiRequest_shouldFlattenTechnicalAndSoftSkills() {
        ResumeVariantData data = new ResumeVariantData(
                "Summary",
                new Skills(List.of("Java", "Spring"), List.of("Communication", "Leadership")),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
        );

        AiResumeRequest request = mapper.toAiRequest(data, "user-1");

        assertThat(request.skills()).containsExactlyInAnyOrder("Java", "Spring", "Communication", "Leadership");
    }

    @Test
    void toAiRequest_shouldHandleNullSkillsGracefully() {
        ResumeVariantData data = new ResumeVariantData(
                "Summary", null, List.of(), List.of(), List.of(), List.of(), List.of(), List.of());

        AiResumeRequest request = mapper.toAiRequest(data, "user-1");

        assertThat(request.skills()).isEmpty();
    }

    @Test
    void toAiRequest_shouldMapExperienceFieldsCorrectly() {
        Experience exp = new Experience("TechCo", "Backend Dev", "01", "2022", "12", "2023",
                List.of("Built API", "Improved performance"), List.of("Java", "Postgres"));
        ResumeVariantData data = new ResumeVariantData(
                "Summary", new Skills(List.of(), List.of()),
                List.of(exp), List.of(), List.of(), List.of(), List.of(), List.of());

        AiResumeRequest request = mapper.toAiRequest(data, "user-1");

        assertThat(request.workExperiences()).hasSize(1);
        assertThat(request.workExperiences().get(0).company()).isEqualTo("TechCo");
        assertThat(request.workExperiences().get(0).title()).isEqualTo("Backend Dev");
        assertThat(request.workExperiences().get(0).startDate()).isEqualTo("2022-01");
        assertThat(request.workExperiences().get(0).endDate()).isEqualTo("2023-12");
        assertThat(request.workExperiences().get(0).description()).containsExactly("Built API", "Improved performance");
    }

    // ── applyOptimizations ─────────────────────────────────────────────────────

    @Test
    void applyOptimizations_shouldReturnOriginalWhenSectionsEmpty() {
        ResumeVariantData original = sampleVariant("Original");

        ResumeVariantData result = mapper.applyOptimizations(original, List.of());

        assertThat(result).isSameAs(original);
    }

    @Test
    void applyOptimizations_shouldReturnOriginalWhenSectionsNull() {
        ResumeVariantData original = sampleVariant("Original");

        ResumeVariantData result = mapper.applyOptimizations(original, null);

        assertThat(result).isSameAs(original);
    }

    @Test
    void applyOptimizations_shouldReplaceSummarySection() {
        ResumeVariantData original = sampleVariant("Old summary");
        List<AiOptimizedSection> sections = List.of(
                new AiOptimizedSection("summary", "Old summary", "New improved summary")
        );

        ResumeVariantData result = mapper.applyOptimizations(original, sections);

        assertThat(result.summary()).isEqualTo("New improved summary");
        assertThat(result.skills()).isEqualTo(original.skills());
    }

    @Test
    void applyOptimizations_shouldParseSkillsFromCommaAndNewline() {
        ResumeVariantData original = sampleVariant("Summary");
        List<AiOptimizedSection> sections = List.of(
                new AiOptimizedSection("skills", "Java", "Python, FastAPI\nDocker")
        );

        ResumeVariantData result = mapper.applyOptimizations(original, sections);

        assertThat(result.skills().technical()).containsExactlyInAnyOrder("Python", "FastAPI", "Docker");
    }

    @Test
    void applyOptimizations_shouldStripBulletPrefixesFromSkills() {
        ResumeVariantData original = sampleVariant("Summary");
        List<AiOptimizedSection> sections = List.of(
                new AiOptimizedSection("skills", "", "- Python\n• FastAPI\n* Docker")
        );

        ResumeVariantData result = mapper.applyOptimizations(original, sections);

        assertThat(result.skills().technical()).containsExactlyInAnyOrder("Python", "FastAPI", "Docker");
    }

    @Test
    void applyOptimizations_shouldMatchExperienceSectionByCompanyName() {
        Experience exp = new Experience("ACME Corporation", "Dev", "01", "2022", null, null,
                List.of("Old bullet"), List.of());
        ResumeVariantData original = new ResumeVariantData(
                "Summary", new Skills(List.of(), List.of()),
                List.of(exp), List.of(), List.of(), List.of(), List.of(), List.of());

        List<AiOptimizedSection> sections = List.of(
                new AiOptimizedSection("experience_acmecorporation", "", "- New bullet A\n- New bullet B")
        );

        ResumeVariantData result = mapper.applyOptimizations(original, sections);

        assertThat(result.experiences().get(0).description())
                .containsExactly("New bullet A", "New bullet B");
    }

    @Test
    void applyOptimizations_shouldNotModifyExperienceWhenNoMatchingSection() {
        Experience exp = new Experience("No Match Corp", "Dev", "01", "2022", null, null,
                List.of("Original bullet"), List.of());
        ResumeVariantData original = new ResumeVariantData(
                "Summary", new Skills(List.of(), List.of()),
                List.of(exp), List.of(), List.of(), List.of(), List.of(), List.of());

        List<AiOptimizedSection> sections = List.of(
                new AiOptimizedSection("summary", "", "New summary only")
        );

        ResumeVariantData result = mapper.applyOptimizations(original, sections);

        assertThat(result.experiences().get(0).description()).containsExactly("Original bullet");
    }

    private ResumeVariantData sampleVariant(String summary) {
        return new ResumeVariantData(
                summary,
                new Skills(List.of("Java"), List.of("Leadership")),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
        );
    }
}
