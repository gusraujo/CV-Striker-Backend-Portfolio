package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.service.PlanEntitlementService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.AnalyzeLinkedInProfileUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.CreateSnapshotFromResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.GetLinkedInAnalysisUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.GetLinkedInSnapshotUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.ListLinkedInAnalysesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.ReevaluateLinkedInAnalysisUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.linkedin.SaveLinkedInSnapshotUseCase;
import com.gusgraujo.atsoptimizer.domain.exception.InsufficientCreditsException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInAnalysisNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.LinkedInProfileNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysis;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInAnalysisResult;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot.SnapshotSource;
import com.gusgraujo.atsoptimizer.infrastructure.api.GlobalExceptionHandler;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.LinkedInResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.ai.LinkedInTextImprovementService;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.linkedin.LinkedInFetchException;
import com.gusgraujo.atsoptimizer.infrastructure.linkedin.LinkedInProfileFetcher;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfTextExtractor;
import com.gusgraujo.atsoptimizer.infrastructure.security.JwtAuthConverter;
import com.gusgraujo.atsoptimizer.infrastructure.security.SecurityConfig;
import com.gusgraujo.atsoptimizer.support.CandidateTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LinkedInController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthConverter.class})
class LinkedInControllerTest {

    private static final String PARSEABLE_PDF_TEXT = """
            SOBRE
            Profissional com experiencia em engenharia de software, desenvolvimento backend, APIs REST e integracoes em nuvem.

            EXPERIENCIA
            Engenheiro de Software na Empresa Y entre 2021 e 2025, liderando servicos Java, Spring Boot, Docker e observabilidade.

            EDUCACAO
            Bacharelado em Ciencia da Computacao com estudos complementares em arquitetura de software.

            SKILLS
            Java, Spring Boot, APIs REST, Docker, PostgreSQL, observabilidade, Git, microsservicos.
            """;

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean JwtDecoder jwtDecoder;
    @MockBean UserService userService;
    @MockBean LinkedInProfileFetcher linkedInProfileFetcher;
    @MockBean SaveLinkedInSnapshotUseCase saveSnapshotUseCase;
    @MockBean CreateSnapshotFromResumeUseCase createSnapshotFromResumeUseCase;
    @MockBean GetLinkedInSnapshotUseCase getSnapshotUseCase;
    @MockBean AnalyzeLinkedInProfileUseCase analyzeUseCase;
    @MockBean ReevaluateLinkedInAnalysisUseCase reevaluateUseCase;
    @MockBean GetLinkedInAnalysisUseCase getAnalysisUseCase;
    @MockBean ListLinkedInAnalysesUseCase listAnalysesUseCase;
    @MockBean LinkedInResponseMapper responseMapper;
    @MockBean PdfTextExtractor pdfTextExtractor;
    @MockBean CandidateExtractionPort candidateExtractionPort;
    @MockBean ActivityTrackingService activityTrackingService;
    @MockBean MetricsService metricsService;
    @MockBean LinkedInTextImprovementService linkedInTextImprovementService;
    @MockBean PlanEntitlementService planEntitlementService;

    private static final String SNAPSHOT_ID = "snap-uuid";
    private static final String ANALYSIS_ID = "analysis-uuid";

    private static final LinkedInProfileSnapshot SAMPLE_SNAPSHOT = new LinkedInProfileSnapshot(
            SNAPSHOT_ID, "user-uuid", "https://linkedin.com/in/test",
            "Profile text", SnapshotSource.SCRAPING, Instant.now(), Instant.now()
    );

    private static final LinkedInAnalysisResult SAMPLE_RESULT = new LinkedInAnalysisResult(
            72, 68, 75, 74,
            "h", "a", "e", "s",
            List.of("strength"), List.of("weakness"), List.of("action"), List.of("keyword"),
            "Headline", "About", List.of("Bullet"), List.of("Skill"), "Recruiter summary",
            null, null, null, null, null, null
    );

    private static final LinkedInAnalysis SAMPLE_ANALYSIS = new LinkedInAnalysis(
            ANALYSIS_ID, "user-uuid", SNAPSHOT_ID, null, SAMPLE_RESULT, "tx-uuid", Instant.now()
    );

    @BeforeEach
    void setUp() {
        when(jwtDecoder.decode(anyString())).thenReturn(testJwt());
        when(userService.getOrCreate(anyString(), anyString(), any())).thenReturn(TEST_USER);
    }

    // ── snapshot ─────────────────────────────────────────────────────────────────

    @Test
    void importFromUrl_shouldReturn201_whenUrlIsValid() throws Exception {
        when(linkedInProfileFetcher.fetchProfileText(anyString())).thenReturn("Profile text");
        when(saveSnapshotUseCase.execute(anyString(), anyString(), anyString(), any())).thenReturn(SAMPLE_SNAPSHOT);
        when(responseMapper.toSnapshotResponse(any())).thenReturn(
                new com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInSnapshotResponse(
                        SNAPSHOT_ID, "https://linkedin.com/in/test", "SCRAPING", 12, null, Instant.now(), Instant.now())
        );

        mockMvc.perform(post("/api/linkedin/me/snapshot/import-url")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://linkedin.com/in/test\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(SNAPSHOT_ID))
                .andExpect(jsonPath("$.source").value("SCRAPING"));
    }

    @Test
    void importFromUrl_shouldReturn422_whenLinkedInIsBlocked() throws Exception {
        when(linkedInProfileFetcher.fetchProfileText(anyString()))
                .thenThrow(new LinkedInFetchException("Perfil bloqueado."));

        mockMvc.perform(post("/api/linkedin/me/snapshot/import-url")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://linkedin.com/in/test\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void importFromUrl_shouldReturn400_whenUrlIsInvalid() throws Exception {
        mockMvc.perform(post("/api/linkedin/me/snapshot/import-url")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://evil.com/inject\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void importFromResume_shouldReturn201_withSourceResume() throws Exception {
        when(createSnapshotFromResumeUseCase.execute(anyString(), anyString())).thenReturn(SAMPLE_SNAPSHOT);
        when(responseMapper.toSnapshotResponse(any())).thenReturn(
                new com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInSnapshotResponse(
                        SNAPSHOT_ID, null, "RESUME", 12, null, Instant.now(), Instant.now())
        );

        mockMvc.perform(post("/api/linkedin/me/snapshot/import-resume/{resumeId}", "resume-uuid")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("RESUME"))
                .andExpect(jsonPath("$.profileUrl").doesNotExist());
    }

    @Test
    void importFromResume_shouldReturn404_whenResumeNotFound() throws Exception {
        when(createSnapshotFromResumeUseCase.execute(anyString(), anyString()))
                .thenThrow(new com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException("resume-uuid"));

        mockMvc.perform(post("/api/linkedin/me/snapshot/import-resume/{resumeId}", "resume-uuid")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getSnapshot_shouldReturn404_whenNoSnapshotExists() throws Exception {
        when(getSnapshotUseCase.execute(anyString()))
                .thenThrow(new LinkedInProfileNotFoundException("user-uuid"));

        mockMvc.perform(get("/api/linkedin/me/snapshot")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    // ── analyze ──────────────────────────────────────────────────────────────────

    @Test
    void analyze_shouldReturn201_withAnalysisResult() throws Exception {
        when(analyzeUseCase.execute(anyString())).thenReturn(SAMPLE_ANALYSIS);
        when(responseMapper.toAnalysisResponse(any())).thenReturn(
                new com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInAnalysisResponse(
                        ANALYSIS_ID, SNAPSHOT_ID, null, false, SAMPLE_RESULT, Instant.now())
        );

        mockMvc.perform(post("/api/linkedin/me/analyze")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ANALYSIS_ID))
                .andExpect(jsonPath("$.result.overallScore").value(72))
                .andExpect(jsonPath("$.isReevaluation").value(false));
    }

    @Test
    void analyze_shouldReturn402_whenInsufficientCredits() throws Exception {
        when(analyzeUseCase.execute(anyString())).thenThrow(new InsufficientCreditsException());

        mockMvc.perform(post("/api/linkedin/me/analyze")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isPaymentRequired());
    }

    @Test
    void analyze_shouldReturn404_whenNoSnapshotExists() throws Exception {
        when(analyzeUseCase.execute(anyString()))
                .thenThrow(new LinkedInProfileNotFoundException("user-uuid"));

        mockMvc.perform(post("/api/linkedin/me/analyze")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    // ── reevaluate ───────────────────────────────────────────────────────────────

    @Test
    void reevaluate_shouldReturn201_withReevaluationResult() throws Exception {
        LinkedInAnalysis reeval = new LinkedInAnalysis(
                "reeval-uuid", "user-uuid", SNAPSHOT_ID, ANALYSIS_ID, SAMPLE_RESULT, "tx-uuid", Instant.now()
        );
        when(reevaluateUseCase.execute(anyString())).thenReturn(reeval);
        when(responseMapper.toAnalysisResponse(any())).thenReturn(
                new com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInAnalysisResponse(
                        "reeval-uuid", SNAPSHOT_ID, ANALYSIS_ID, true, SAMPLE_RESULT, Instant.now())
        );

        mockMvc.perform(post("/api/linkedin/me/analyses/reevaluate")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isReevaluation").value(true))
                .andExpect(jsonPath("$.parentAnalysisId").value(ANALYSIS_ID));
    }

    @Test
    void reevaluate_shouldReturn404_whenNoAnalysisExists() throws Exception {
        when(reevaluateUseCase.execute(anyString()))
                .thenThrow(new LinkedInAnalysisNotFoundException("Nenhuma análise encontrada"));

        mockMvc.perform(post("/api/linkedin/me/analyses/reevaluate")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reevaluate_shouldReturn402_whenInsufficientCredits() throws Exception {
        when(reevaluateUseCase.execute(anyString()))
                .thenThrow(new com.gusgraujo.atsoptimizer.domain.exception.InsufficientCreditsException());

        mockMvc.perform(post("/api/linkedin/me/analyses/reevaluate")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isPaymentRequired());
    }

    // ── history ──────────────────────────────────────────────────────────────────

    @Test
    void listAnalyses_shouldReturn200_withEmptyList() throws Exception {
        when(listAnalysesUseCase.execute(anyString())).thenReturn(List.of());

        mockMvc.perform(get("/api/linkedin/me/analyses")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getLatestAnalysis_shouldReturn404_whenNoAnalysisExists() throws Exception {
        when(getAnalysisUseCase.executeLatest(anyString()))
                .thenThrow(new LinkedInAnalysisNotFoundException("latest for user user-uuid"));

        mockMvc.perform(get("/api/linkedin/me/analyses/latest")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    // ── snapshot/import-pdf (cria snapshot a partir de PDF) ──────────────────────

    @Test
    void importSnapshotFromPdf_shouldReturn201_whenValidPdf() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "linkedin-profile.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf-content".getBytes());
        when(pdfTextExtractor.extract(any())).thenReturn(PARSEABLE_PDF_TEXT);
        when(saveSnapshotUseCase.execute(anyString(), anyString(), any(), any())).thenReturn(SAMPLE_SNAPSHOT);
        when(responseMapper.toSnapshotResponse(any())).thenReturn(
                new com.gusgraujo.atsoptimizer.infrastructure.api.dto.linkedin.LinkedInSnapshotResponse(
                        SNAPSHOT_ID, null, "EXPORT", 25, null, java.time.Instant.now(), java.time.Instant.now())
        );

        mockMvc.perform(multipart("/api/linkedin/me/snapshot/import-pdf")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(SNAPSHOT_ID))
                .andExpect(jsonPath("$.source").value("EXPORT"));
    }

    @Test
    void importSnapshotFromPdf_shouldReturn400_whenFileIsNotPdf() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "linkedin-export.csv", MediaType.TEXT_PLAIN_VALUE, "csv-content".getBytes());

        mockMvc.perform(multipart("/api/linkedin/me/snapshot/import-pdf")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/errors/illegal-argument"))
                .andExpect(jsonPath("$.detail").value("Envie o perfil do LinkedIn exportado em formato PDF."));
    }

    @Test
    void importSnapshotFromPdf_shouldReturn400_whenFileIsEmpty() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "linkedin-profile.pdf", MediaType.APPLICATION_PDF_VALUE, new byte[0]);

        mockMvc.perform(multipart("/api/linkedin/me/snapshot/import-pdf")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/errors/illegal-argument"))
                .andExpect(jsonPath("$.detail").value("Arquivo PDF é obrigatório."));
    }

    // ── snapshot/extract-pdf (extrai dados para preenchimento de currículo) ───────

    @Test
    void extractResumeFromPdf_shouldReturn200_whenValidPdf() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "linkedin-profile.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf-content".getBytes());
        when(pdfTextExtractor.extract(any())).thenReturn(PARSEABLE_PDF_TEXT);
        when(candidateExtractionPort.extractFromText(any())).thenReturn(CandidateTestData.SAMPLE_CANDIDATE_DOMAIN);

        mockMvc.perform(multipart("/api/linkedin/me/snapshot/extract-pdf")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value(CandidateTestData.CANDIDATE_SUMMARY))
                .andExpect(jsonPath("$.skills.technical[0]").value("Java"))
                .andExpect(jsonPath("$.experiences[0].company").value(CandidateTestData.CANDIDATE_COMPANY_NAME))
                .andExpect(jsonPath("$.education[0].institution").value(CandidateTestData.CANDIDATE_UNIVERSITY));
    }
}
