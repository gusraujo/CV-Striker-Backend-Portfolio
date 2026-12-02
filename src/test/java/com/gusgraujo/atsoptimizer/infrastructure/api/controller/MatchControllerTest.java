package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.UserService;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.usecase.match.ImproveResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.AtsPreAnalyzer;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.ResumeTextAssembler;
import com.gusgraujo.atsoptimizer.application.usecase.match.GetMatchRecordUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.GetResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.MatchCandidateJobUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.TranslateResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.match.UpdateResumeVariantUseCase;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeTranslation;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariant;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.gusgraujo.atsoptimizer.infrastructure.api.GlobalExceptionHandler;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.MatchRecordResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.ResumeVariantMapper;
import com.gusgraujo.atsoptimizer.infrastructure.config.MetricsService;
import com.gusgraujo.atsoptimizer.infrastructure.security.JwtAuthConverter;
import com.gusgraujo.atsoptimizer.infrastructure.security.MatchAuthorizationService;
import com.gusgraujo.atsoptimizer.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.gusgraujo.atsoptimizer.support.MatchTestData.*;
import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MatchController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthConverter.class})
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private MatchCandidateJobUseCase matchUseCase;

    @MockBean
    private GetMatchRecordUseCase getMatchRecordUseCase;

    @MockBean
    private MatchRecordResponseMapper mapper;

    @MockBean
    private UserService userService;

    @MockBean
    private GetResumeVariantUseCase getResumeVariantUseCase;

    @MockBean
    private UpdateResumeVariantUseCase updateResumeVariantUseCase;

    @MockBean
    private ResumeVariantMapper resumeVariantMapper;

    @MockBean
    private MatchAuthorizationService matchAuthorizationService;

    @MockBean
    private CandidateRepositoryPort candidateRepository;

    @MockBean
    private MatchRecordRepositoryPort matchRecordRepository;

    @MockBean
    private ResumeRepositoryPort resumeRepository;

    @MockBean
    private ImproveResumeVariantUseCase improveResumeVariantUseCase;

    @MockBean
    private com.gusgraujo.atsoptimizer.application.usecase.match.RewriteResumeVariantUseCase rewriteResumeVariantUseCase;

    @MockBean
    private TranslateResumeVariantUseCase translateResumeVariantUseCase;

    @MockBean
    private com.gusgraujo.atsoptimizer.application.usecase.match.AddKeywordsToMatchUseCase addKeywordsToMatchUseCase;

    @MockBean
    private com.gusgraujo.atsoptimizer.application.usecase.match.UpdateImprovedResumeVariantUseCase updateImprovedResumeVariantUseCase;

    @MockBean
    private AtsPreAnalyzer atsPreAnalyzer;

    @MockBean
    private ResumeTextAssembler resumeTextAssembler;

    @MockBean
    private ActivityTrackingService activityTrackingService;

    @MockBean
    private MetricsService metricsService;

    @BeforeEach
    void setUp() {
        when(jwtDecoder.decode(anyString())).thenReturn(testJwt());
        when(userService.getOrCreate(anyString(), anyString(), any())).thenReturn(TEST_USER);
        when(matchAuthorizationService.canAccessMatch(anyString(), any())).thenReturn(true);
        when(matchAuthorizationService.canAccessCandidate(anyString(), any())).thenReturn(true);
    }

    @Test
    void shouldReturnMatchRecordSuccessfully() throws Exception {
        when(matchUseCase.execute(anyString(), anyString(), anyString())).thenReturn(SAMPLE_MATCH_RECORD);
        when(mapper.toResponse(SAMPLE_MATCH_RECORD)).thenReturn(SAMPLE_MATCH_RECORD_RESPONSE);

        MatchRequest request = new MatchRequest("resume-test-uuid", "Java Backend Developer role...", null);

        mockMvc.perform(post("/api/match")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchId").value("match-uuid-123"))
                .andExpect(jsonPath("$.status").value("CURRENT"))
                .andExpect(jsonPath("$.result.overallScore").value(82));
    }

    @Test
    void shouldReturn403WhenResumeDoesNotBelongToUser() throws Exception {
        when(matchUseCase.execute(anyString(), anyString(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Resume does not belong to this user"));

        MatchRequest request = new MatchRequest("resume-test-uuid", "Java Backend Developer role...", null);

        mockMvc.perform(post("/api/match")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn404WhenResumeNotFound() throws Exception {
        when(matchUseCase.execute(anyString(), anyString(), anyString()))
                .thenThrow(new ResumeNotFoundException("unknown-id"));

        MatchRequest request = new MatchRequest("resume-test-uuid", "Some job description", null);

        mockMvc.perform(post("/api/match")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenRequestBodyIsInvalid() throws Exception {
        String invalidJson = """
                {"jobDescription": ""}
                """;

        mockMvc.perform(post("/api/match")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnMatchHistory() throws Exception {
        when(matchRecordRepository.findAllByUserId(anyString())).thenReturn(List.of(SAMPLE_MATCH_RECORD));
        when(mapper.toSummaryList(any())).thenReturn(List.of());

        mockMvc.perform(get("/api/match/history")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnMatchRecordById() throws Exception {
        when(getMatchRecordUseCase.execute(anyString())).thenReturn(SAMPLE_MATCH_RECORD);
        when(mapper.toResponse(SAMPLE_MATCH_RECORD)).thenReturn(SAMPLE_MATCH_RECORD_RESPONSE);

        mockMvc.perform(get("/api/match/{matchId}", "match-uuid-123")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matchId").value("match-uuid-123"));
    }

    @Test
    void shouldReturn404WhenMatchRecordNotFound() throws Exception {
        when(getMatchRecordUseCase.execute(anyString()))
                .thenThrow(new MatchRecordNotFoundException("unknown-match"));

        mockMvc.perform(get("/api/match/{matchId}", "unknown-match")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldTranslateResumeSuccessfully() throws Exception {
        ResumeVariantData translatedData = new ResumeVariantData(
                "Experienced backend developer.",
                new Skills(List.of("Java"), List.of("Problem solving")),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
        ResumeVariant variant = new ResumeVariant(
                "variant-123",
                "match-uuid-123",
                null,
                translatedData,
                null,
                null,
                null,
                null
        );
        ResumeTranslation translation = new ResumeTranslation(
                "translation-123",
                "match-uuid-123",
                "EN",
                translatedData,
                null,
                null
        );
        ResumeVariantResponse response = new ResumeVariantResponse(
                "variant-123",
                "match-uuid-123",
                null,
                "Experienced backend developer.",
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                null,
                null,
                null,
                null
        );

        when(translateResumeVariantUseCase.execute(anyString(), anyString(), anyBoolean(), any()))
                .thenReturn(translation);
        when(getResumeVariantUseCase.execute(anyString()))
                .thenReturn(new GetResumeVariantUseCase.Result(variant, null));
        when(resumeVariantMapper.toResponse(any(ResumeVariant.class), any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/match/{matchId}/resume/translate", "match-uuid-123")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetLanguage":"EN","regenerate":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary").value("Experienced backend developer."));
    }

}
