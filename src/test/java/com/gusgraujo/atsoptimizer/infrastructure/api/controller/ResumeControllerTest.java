package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.application.port.SkillOrganizationPort;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.resume.CreateResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.DeleteResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.GetResumeUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.ListResumesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.resume.UpdateResumeUseCase;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.api.GlobalExceptionHandler;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.ResumeApiMapper;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.PdfTextExtractor;
import com.gusgraujo.atsoptimizer.infrastructure.security.JwtAuthConverter;
import com.gusgraujo.atsoptimizer.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.TEST_USER;
import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.testJwt;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de regressão para:
 *   NullPointerException em Map.of("templateId", resume.templateId())
 *
 * Root cause: Map.of() não aceita valores null. Quando templateId é null,
 * o controller explodia em 500 antes de retornar a resposta ao cliente.
 *
 * Fix: substituído por Map condicional — Map.of("templateId", value) só quando
 * value != null, caso contrário Map.of() vazio.
 */
@WebMvcTest(ResumeController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthConverter.class})
class ResumeControllerTest {

    private static final String PARSEABLE_PDF_TEXT = """
            RESUMO PROFISSIONAL
            Profissional com experiencia em operacoes, atendimento e rotinas administrativas, com dominio de Excel, CRM e organizacao de processos.

            EXPERIENCIA
            Assistente administrativo na Empresa X entre 2022 e 2024, com apoio a relatorios, indicadores, atualizacao de sistemas internos e atendimento ao publico.

            EDUCACAO
            Graduacao em Administracao e cursos complementares em logistica, controle e analise de dados.

            SKILLS
            Excel, CRM, atendimento, rotinas administrativas, organizacao de processos, relatorios, analise de dados.
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean private JwtDecoder jwtDecoder;
    @MockBean private UserService userService;
    @MockBean private ListResumesUseCase listResumesUseCase;
    @MockBean private GetResumeUseCase getResumeUseCase;
    @MockBean private CreateResumeUseCase createResumeUseCase;
    @MockBean private UpdateResumeUseCase updateResumeUseCase;
    @MockBean private DeleteResumeUseCase deleteResumeUseCase;
    @MockBean private ResumeApiMapper resumeApiMapper;
    @MockBean private PdfTextExtractor pdfTextExtractor;
    @MockBean private CandidateExtractionPort candidateExtractionPort;
    @MockBean private SkillOrganizationPort skillOrganizationPort;
    @MockBean private ActivityTrackingService activityTrackingService;
    @MockBean private MetricsService metricsService;

    // Resume com templateId null — o cenário que causava NPE
    private static final Resume RESUME_NULL_TEMPLATE = new Resume(
            "resume-1", "user-uuid", "My Resume",
            null,   // ← templateId null
            "Summary",
            new Skills(List.of("Java"), List.of()),
            List.of(), List.of(), List.of(), List.of(), List.of(),
            Instant.now(), Instant.now(), null
    );

    // Resume com templateId preenchido
    private static final Resume RESUME_WITH_TEMPLATE = new Resume(
            "resume-1", "user-uuid", "My Resume",
            "modern",
            "Summary",
            new Skills(List.of("Java"), List.of()),
            List.of(), List.of(), List.of(), List.of(), List.of(),
            Instant.now(), Instant.now(), null
    );

    private static final ResumeResponse RESUME_RESPONSE = new ResumeResponse(
            "resume-1", "user-uuid", "My Resume", null, "Summary",
            null, List.of(), List.of(), List.of(), List.of(), List.of(),
            Instant.now(), Instant.now(), null
    );

    @BeforeEach
    void setUp() {
        when(jwtDecoder.decode("test-token")).thenReturn(testJwt());
        when(userService.getOrCreate(anyString(), anyString(), any())).thenReturn(TEST_USER);
        when(resumeApiMapper.toResponse(any(Resume.class))).thenReturn(RESUME_RESPONSE);
    }

    // ── POST /api/resumes ─────────────────────────────────────────────────────────

    /**
     * Regressão: templateId null em createResume causava NPE no Map.of().
     */
    @Test
    void createResume_shouldReturn201_whenTemplateIdIsNull() throws Exception {
        when(resumeApiMapper.toDomain(any(
                com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeCreateRequest.class
        ))).thenReturn(RESUME_NULL_TEMPLATE);
        when(createResumeUseCase.execute(anyString(), any())).thenReturn(RESUME_NULL_TEMPLATE);

        mockMvc.perform(post("/api/resumes")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "My Resume"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void createResume_shouldReturn201_whenTemplateIdIsPresent() throws Exception {
        when(resumeApiMapper.toDomain(any(
                com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeCreateRequest.class
        ))).thenReturn(RESUME_WITH_TEMPLATE);
        when(createResumeUseCase.execute(anyString(), any())).thenReturn(RESUME_WITH_TEMPLATE);

        mockMvc.perform(post("/api/resumes")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "My Resume", "templateId": "modern"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("resume-1"));
    }

    // ── PUT /api/resumes/{id} ─────────────────────────────────────────────────────

    /**
     * Regressão: templateId null em updateResume causava NPE no Map.of().
     */
    @Test
    void updateResume_shouldReturn200_whenTemplateIdIsNull() throws Exception {
        when(resumeApiMapper.toDomain(any(
                com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeUpdateRequest.class
        ))).thenReturn(RESUME_NULL_TEMPLATE);
        when(updateResumeUseCase.execute(anyString(), anyString(), any()))
                .thenReturn(RESUME_NULL_TEMPLATE);

        mockMvc.perform(put("/api/resumes/{id}", "resume-1")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "My Resume"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void updateResume_shouldReturn200_whenTemplateIdIsPresent() throws Exception {
        when(resumeApiMapper.toDomain(any(
                com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeUpdateRequest.class
        ))).thenReturn(RESUME_WITH_TEMPLATE);
        when(updateResumeUseCase.execute(anyString(), anyString(), any()))
                .thenReturn(RESUME_WITH_TEMPLATE);

        mockMvc.perform(put("/api/resumes/{id}", "resume-1")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "My Resume", "templateId": "modern"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("resume-1"));
    }

    @Test
    void importPdf_shouldReturnEmptyCollections_whenAiServiceOmitsOptionalCandidateFields() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf".getBytes());
        Candidate partialCandidate = new Candidate(
                null,
                new PersonalInfo(null, null, null, null, null, null),
                "Resumo importado",
                null,
                null, null, null, null, null, null,
                "user-uuid", null, null, null, null
        );

        when(getResumeUseCase.execute("resume-1", TEST_USER.id())).thenReturn(RESUME_NULL_TEMPLATE);
        when(pdfTextExtractor.extract(any())).thenReturn(PARSEABLE_PDF_TEXT);
        when(candidateExtractionPort.extractFromText(PARSEABLE_PDF_TEXT)).thenReturn(partialCandidate);

        mockMvc.perform(multipart("/api/resumes/{id}/import-pdf", "resume-1")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Resumo importado"))
                .andExpect(jsonPath("$.skills.technical").isArray())
                .andExpect(jsonPath("$.skills.technical").isEmpty())
                .andExpect(jsonPath("$.experiences").isEmpty())
                .andExpect(jsonPath("$.education").isEmpty())
                .andExpect(jsonPath("$.certifications").isEmpty())
                .andExpect(jsonPath("$.languages").isEmpty())
                .andExpect(jsonPath("$.projects").isEmpty());
    }

    @Test
    void importPdf_shouldReturn422_whenExtractedPdfTextIsUnreadable() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf".getBytes());

        when(getResumeUseCase.execute("resume-1", TEST_USER.id())).thenReturn(RESUME_NULL_TEMPLATE);
        when(pdfTextExtractor.extract(any())).thenReturn("");

        mockMvc.perform(multipart("/api/resumes/{id}/import-pdf", "resume-1")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("/errors/pdf-text-unreadable"))
                .andExpect(jsonPath("$.warnings").isArray());
    }

    @Test
    void importPdf_shouldReturn422_whenCandidateExtractionReturnsNoUsableContent() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", MediaType.APPLICATION_PDF_VALUE, "pdf".getBytes());
        Candidate emptyCandidate = new Candidate(
                null,
                new PersonalInfo(null, null, null, null, null, null),
                "   ",
                new Skills(List.of(), List.of()),
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                "user-uuid", null, null, null, null
        );

        when(getResumeUseCase.execute("resume-1", TEST_USER.id())).thenReturn(RESUME_NULL_TEMPLATE);
        when(pdfTextExtractor.extract(any())).thenReturn(PARSEABLE_PDF_TEXT);
        when(candidateExtractionPort.extractFromText(PARSEABLE_PDF_TEXT)).thenReturn(emptyCandidate);

        mockMvc.perform(multipart("/api/resumes/{id}/import-pdf", "resume-1")
                        .file(file)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("/errors/pdf-text-unreadable"))
                .andExpect(jsonPath("$.warnings[0]").value(org.hamcrest.Matchers.containsString("Nao foi possivel identificar resumo")));
    }
}
