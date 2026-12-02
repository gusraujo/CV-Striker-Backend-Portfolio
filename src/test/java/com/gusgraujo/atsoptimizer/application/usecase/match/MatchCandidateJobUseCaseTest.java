package com.gusgraujo.atsoptimizer.application.usecase.match;

import com.gusgraujo.atsoptimizer.application.port.AtsMatchPort;
import com.gusgraujo.atsoptimizer.application.port.CreditTransactionRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.JobExtractionPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeVariantRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.Project;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.job.Role;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.match.SemanticMatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.user.User;
import com.gusgraujo.atsoptimizer.domain.user.UserRole;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.CompositeScoreEngine;
import com.gusgraujo.atsoptimizer.application.usecase.match.MatchPersistenceService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.PipelineVersionService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.ResumeTextAssembler;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.SemanticMatchService;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static com.gusgraujo.atsoptimizer.support.MatchTestData.SAMPLE_MATCH_RECORD;
import static com.gusgraujo.atsoptimizer.support.MatchTestData.SAMPLE_MATCH_RESULT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchCandidateJobUseCaseTest {

    @Mock private ResumeRepositoryPort resumeRepository;
    @Mock private UserProfileRepositoryPort userProfileRepository;
    @Mock private JobExtractionPort jobExtractionPort;
    @Mock private AtsMatchPort atsMatchPort;
    @Mock private MatchRecordRepositoryPort matchRecordRepository;
    @Mock private ResumeVariantRepositoryPort variantRepository;
    @Mock private UserRepositoryPort userRepository;
    @Mock private CreditTransactionRepositoryPort creditTransactionRepository;
    @Mock private MetricsService metricsService;
    @Mock private PipelineVersionService pipelineVersionService;
    @Mock private MatchPersistenceService matchPersistenceService;
    @Mock private NlpEnrichmentService nlpEnrichmentService;
    @Mock private CompositeScoreEngine compositeScoreEngine;
    @Mock private SemanticMatchService semanticMatchService;
    @Mock private ResumeTextAssembler resumeTextAssembler;
    @Mock private CvProfileOwnershipService cvProfileOwnershipService;

    @InjectMocks
    private MatchCandidateJobUseCase useCase;

    // ── cache hit ────────────────────────────────────────────────────────────────

    @Test
    void execute_shouldReturnCachedMatchWithoutConsumingCredits_whenSameResumeAndJobAreReanalyzed() {
        String resumeId = "resume-123";
        String jobDescription = "Senior Java Developer role";
        MatchRecord cachedRecord = SAMPLE_MATCH_RECORD;
        Resume ownedResume = new Resume(
                resumeId, "user-123", "Cached Resume", null, "",
                new Skills(List.of(), List.of()), List.of(), List.of(), List.of(), List.of(), List.of(),
                Instant.now(), Instant.now(), null
        );

        when(resumeRepository.findById(resumeId)).thenReturn(Optional.of(ownedResume));
        when(matchRecordRepository.findCachedMatchByResumeId(eq(resumeId), any(), any(Instant.class), any()))
                .thenReturn(Optional.of(cachedRecord));

        MatchRecord result = useCase.execute("user-123", resumeId, jobDescription);

        assertThat(result).isSameAs(cachedRecord);
        verify(resumeRepository).findById(resumeId);
        verify(matchRecordRepository).findCachedMatchByResumeId(eq(resumeId), any(), any(Instant.class), any());
        verifyNoInteractions(
                userRepository,
                userProfileRepository,
                jobExtractionPort,
                atsMatchPort,
                creditTransactionRepository,
                metricsService,
                nlpEnrichmentService,
                compositeScoreEngine,
                semanticMatchService,
                resumeTextAssembler,
                variantRepository
        );
    }

    // ── regression: resume with education + languages + projects ────────────────

    /**
     * Regression test for: UnsupportedOperationException in
     * CollectionJavaType.extractHashCode / PersistentBag.equalsSnapshot.
     *
     * Root cause: Hibernate 6 uses PersistentBag for List<@Embeddable>
     * @ElementCollection fields without @OrderColumn. PersistentBag.equalsSnapshot()
     * calls CollectionJavaType.extractHashCode() on each element's component type.
     * The Project.technologies field (List<String> + @Convert) causes Hibernate to
     * resolve CollectionJavaType, which throws UnsupportedOperationException.
     *
     * The bug only triggers when the resume has non-empty 'projects', because
     * autoflush of ResumeEntity happens during the userProfileRepository.findByUserId()
     * call inside the same @Transactional boundary.
     *
     * Fix: @OrderColumn on education, languages, projects in ResumeEntity converts
     * PersistentBag -> PersistentList, whose dirty-check is positional and does NOT
     * call extractHashCode.
     *
     * This unit test verifies the full execute() path completes without exception
     * when the resume contains all three populated collections (the scenario that
     * was causing the production 500).
     */
    @Test
    void execute_shouldCompleteWithoutException_whenResumeHasEducationLanguagesAndProjects() {
        String userId = "user-abc";
        String resumeId = "resume-abc";
        String jobDescription = "Senior Java Backend Engineer at Acme Corp";

        Resume resumeWithAllCollections = new Resume(
                resumeId, userId, "My Resume", null,
                "Experienced backend developer",
                new Skills(List.of("Java", "Spring Boot", "PostgreSQL"), List.of("Leadership")),
                List.of(),
                List.of(
                        new Education("MIT", "BSc", "Computer Science", "01", "2018", "12", "2022"),
                        new Education("USP", "MSc", "Software Engineering", "01", "2023", "12", "2024")
                ),
                List.of("AWS Certified Developer"),
                List.of(
                        new Language("English", "Fluent"),
                        new Language("Portuguese", "Native")
                ),
                List.of(
                        new Project("ATS Optimizer", "AI-powered resume tool",
                                List.of("Java", "Spring Boot", "OpenAI")),
                        new Project("E-Commerce Platform", "B2B marketplace",
                                List.of("React", "Node.js", "PostgreSQL"))
                ),
                Instant.now(), Instant.now(), null
        );

        User user = new User(userId, userId, "user@example.com", "User Name",
                UserRole.USER, true, Instant.now(), Instant.now(), null, null, 5);

        NlpEnrichment enrichment = new NlpEnrichment(null, null, null, null, 80, 75);

        when(matchRecordRepository.findCachedMatchByResumeId(eq(resumeId), any(), any(Instant.class), any()))
                .thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(resumeRepository.findById(resumeId)).thenReturn(Optional.of(resumeWithAllCollections));
        when(userProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
        Job job = new Job(null, new Role("Backend Engineer", null, null, null, null, null, null), null, null);
        when(jobExtractionPort.extract(any())).thenReturn(job);
        when(nlpEnrichmentService.enrich(any(Resume.class))).thenReturn(enrichment);
        when(atsMatchPort.matchResume(any(), any(), any(), any())).thenReturn(SAMPLE_MATCH_RESULT);
        when(compositeScoreEngine.compute(any())).thenReturn(null);
        when(semanticMatchService.match(any(), any()))
                .thenReturn(new SemanticMatchResult(0.9, 0.85, 0.7, null, null, null));
        when(compositeScoreEngine.applyTo(any(), any(), any())).thenReturn(SAMPLE_MATCH_RESULT);
        when(matchPersistenceService.persist(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(SAMPLE_MATCH_RECORD);

        MatchRecord result = useCase.execute(userId, resumeId, jobDescription);

        assertThat(result).isNotNull();
        verify(resumeRepository).findById(resumeId);
        verify(userProfileRepository).findByUserId(userId);
    }
}
