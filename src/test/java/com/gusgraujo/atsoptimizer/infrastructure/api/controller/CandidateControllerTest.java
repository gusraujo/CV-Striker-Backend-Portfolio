package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.gusgraujo.atsoptimizer.application.port.CandidateExtractionPort;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.CreateMyCandidateUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.DeleteMyCandidateUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.GetCandidateResumeVariantsUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.GetMyCandidateUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.ListMyCandidatesUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.candidate.UpdateCandidateUseCase;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantSummaryResponse;
import com.gusgraujo.atsoptimizer.infrastructure.pdf.AtsCvParseabilityAnalyzer;
import com.gusgraujo.atsoptimizer.infrastructure.api.CandidateInputResolver;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.CandidateRequestMapper;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.CandidateResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.linkedin.LinkedInProfileFetcher;
import com.gusgraujo.atsoptimizer.infrastructure.security.JwtAuthConverter;
import com.gusgraujo.atsoptimizer.infrastructure.security.SecurityConfig;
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

import static com.gusgraujo.atsoptimizer.support.CandidateTestData.SAMPLE_CANDIDATE_DOMAIN;
import static com.gusgraujo.atsoptimizer.support.CandidateTestData.SAMPLE_CANDIDATE_RESPONSE;
import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.TEST_CANDIDATE_ID;
import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.TEST_USER;
import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.testJwt;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

@WebMvcTest(CandidateMeController.class)
@Import({SecurityConfig.class, JwtAuthConverter.class})
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private UserService userService;

    @MockBean
    private CandidateExtractionPort extractionPort;

    @MockBean
    private CreateMyCandidateUseCase createMyCandidateUseCase;

    @MockBean
    private ListMyCandidatesUseCase listMyCandidatesUseCase;

    @MockBean
    private GetMyCandidateUseCase getMyCandidateUseCase;

    @MockBean
    private AtsCvParseabilityAnalyzer parseabilityAnalyzer;

    @MockBean
    private UpdateCandidateUseCase updateCandidateUseCase;

    @MockBean
    private DeleteMyCandidateUseCase deleteMyCandidateUseCase;

    @MockBean
    private GetCandidateResumeVariantsUseCase getCandidateResumeVariantsUseCase;

    @MockBean
    private CandidateResponseMapper responseMapper;

    @MockBean
    private CandidateRequestMapper requestMapper;

    @MockBean
    private CandidateInputResolver inputResolver;

    @MockBean
    private LinkedInProfileFetcher linkedInProfileFetcher;

    @BeforeEach
    void setUp() {
        when(jwtDecoder.decode(anyString())).thenReturn(testJwt());
        when(userService.getOrCreate(anyString(), anyString(), any())).thenReturn(TEST_USER);
    }

    @Test
    void shouldExtractFromPdfSuccessfully() throws Exception {
        MockMultipartFile pdf = new MockMultipartFile(
                "file", "cv.pdf", MediaType.APPLICATION_PDF_VALUE, "dummy pdf content".getBytes());

        when(inputResolver.resolve(any(), any())).thenReturn("parsed text");
        when(extractionPort.extractFromText(anyString())).thenReturn(SAMPLE_CANDIDATE_DOMAIN);
        when(responseMapper.toResponse(any(Candidate.class))).thenReturn(SAMPLE_CANDIDATE_RESPONSE);

        mockMvc.perform(multipart("/api/candidates/me/extract").file(pdf)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personalInfo.name").value("John Doe"));
    }

    @Test
    void shouldExtractFromJsonSuccessfully() throws Exception {
        String json = "My raw CV text";

        when(inputResolver.resolve(any(), any())).thenReturn(json);
        when(extractionPort.extractFromText(anyString())).thenReturn(SAMPLE_CANDIDATE_DOMAIN);
        when(responseMapper.toResponse(any(Candidate.class))).thenReturn(SAMPLE_CANDIDATE_RESPONSE);

        mockMvc.perform(post("/api/candidates/me/extract")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Senior Backend Developer with strong Java experience"));
    }

    @Test
    void shouldReturn415ForUnsupportedMediaType() throws Exception {
        mockMvc.perform(post("/api/candidates/me/extract")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("invalid"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldReturnResumeVariantsForOwnedCandidate() throws Exception {
        ResumeVariantSummaryResponse summary = new ResumeVariantSummaryResponse(
                "variant-1", "match-1", TEST_CANDIDATE_ID,
                "Senior Java Developer", "Acme Corp", 82, 78, Instant.parse("2024-01-01T00:00:00Z")
        );
        Candidate ownedCandidate = mock(Candidate.class);
        when(ownedCandidate.id()).thenReturn(TEST_CANDIDATE_ID);
        when(listMyCandidatesUseCase.execute(anyString())).thenReturn(List.of(ownedCandidate));
        when(getCandidateResumeVariantsUseCase.execute(eq(TEST_CANDIDATE_ID))).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/candidates/me/{candidateId}/resume-variants", TEST_CANDIDATE_ID)
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].variantId").value("variant-1"))
                .andExpect(jsonPath("$[0].jobTitle").value("Senior Java Developer"))
                .andExpect(jsonPath("$[0].overallScore").value(82));
    }

    @Test
    void shouldReturn403ForResumeVariantsOfUnownedCandidate() throws Exception {
        when(listMyCandidatesUseCase.execute(anyString())).thenReturn(List.of());

        mockMvc.perform(get("/api/candidates/me/{candidateId}/resume-variants", "other-candidate-id")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden());
    }
}
