package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.job.EvaluationCriteria;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.job.Requirements;
import com.gusgraujo.atsoptimizer.domain.match.SemanticMatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.CompositeWeightsProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SemanticMatchServiceTest {

    @Mock
    private EmbeddingCacheService embeddingCache;

    private SemanticMatchService service;

    @BeforeEach
    void setUp() {
        CompositeWeightsProperties weights = new CompositeWeightsProperties(
                0.40, 0.30, 0.20, 0.10,
                0.40, 0.25, 0.25, 0.10,
                0.75, 0.70, 0.65, 0.70, 0.95);
        service = new SemanticMatchService(embeddingCache, weights);
    }

    // Vetor unitário no eixo X → similaridade cosseno = 1.0 (exact match)
    private static final List<Double> UNIT_X = List.of(1.0, 0.0, 0.0);
    // Vetor ortogonal ao UNIT_X → similaridade cosseno = 0.0
    private static final List<Double> UNIT_Y = List.of(0.0, 1.0, 0.0);

    private Resume resumeWithSkill(String skill) {
        return new Resume(null, null, "Test", null, null,
                new Skills(List.of(skill), List.of()),
                List.of(), List.of(), List.of(), List.of(), List.of(), null, null, null);
    }

    private Job jobWithRequiredSkill(String skill) {
        Requirements reqs = new Requirements(
                List.of(), List.of(skill), List.of(), List.of(), List.of(), List.of(), List.of());
        return new Job(null, null, reqs, new EvaluationCriteria(List.of(), List.of(), List.of()));
    }

    private Job jobWithNoRequirements() {
        return new Job(null, null, null, null);
    }

    @Test
    void skills_identicas_sao_exact_match_e_vao_para_matchedSkills() {
        // Mesmo vetor para CV e requisito → similaridade = 1.0 >= EXACT_MATCH_THRESHOLD (0.95)
        when(embeddingCache.getOrCompute(anyString())).thenReturn(UNIT_X);

        Resume resume = resumeWithSkill("java");
        Job job = jobWithRequiredSkill("java");

        SemanticMatchResult result = service.match(resume, job);

        assertThat(result.matchedSkills()).hasSize(1);
        assertThat(result.matchedSkills().get(0).isExactMatch()).isTrue();
        assertThat(result.matchedSkills().get(0).similarity()).isGreaterThanOrEqualTo(0.95);
        assertThat(result.unmatchedRequiredSkills()).isEmpty();
    }

    @Test
    void skills_ortogonais_vao_para_unmatchedRequiredSkills() {
        // CV com "java" → UNIT_X; requisito "python" → UNIT_Y → cosine = 0.0 < SKILLS_THRESHOLD (0.75)
        when(embeddingCache.getOrCompute("java")).thenReturn(UNIT_X);
        when(embeddingCache.getOrCompute("python")).thenReturn(UNIT_Y);

        Resume resume = resumeWithSkill("java");
        Job job = jobWithRequiredSkill("python");

        SemanticMatchResult result = service.match(resume, job);

        assertThat(result.matchedSkills()).isEmpty();
        assertThat(result.unmatchedRequiredSkills()).containsExactly("python");
    }

    @Test
    void job_sem_requirements_retorna_skillsSemanticScore_1() {
        Resume resume = resumeWithSkill("java");
        Job job = jobWithNoRequirements();

        SemanticMatchResult result = service.match(resume, job);

        assertThat(result.skillsSemanticScore()).isEqualTo(1.0);
        assertThat(result.matchedSkills()).isEmpty();
        assertThat(result.unmatchedRequiredSkills()).isEmpty();
    }
}
