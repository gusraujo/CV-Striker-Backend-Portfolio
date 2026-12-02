package com.gusgraujo.atsoptimizer.infrastructure.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.application.service.ActivityTrackingService;
import com.gusgraujo.atsoptimizer.application.usecase.job.SearchJobsUseCase;
import com.gusgraujo.atsoptimizer.application.usecase.job.ExtractJobUseCase;
import com.gusgraujo.atsoptimizer.domain.exception.JobHunterUnavailableException;
import com.gusgraujo.atsoptimizer.domain.job.*;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobResult;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchProfile;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.GlobalExceptionHandler;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.CompanyDto;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.EvaluationCriteriaDto;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.ExtractedJobDataResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobResultDTO;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobSearchRequestDTO;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.JobSearchResponseDTO;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.RequirementDto;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.job.RoleDto;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.JobSearchResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.api.mapper.JobResponseMapper;
import com.gusgraujo.atsoptimizer.infrastructure.security.JwtAuthConverter;
import com.gusgraujo.atsoptimizer.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.gusgraujo.atsoptimizer.support.SecurityTestHelper.testJwt;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthConverter.class})
class JobControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtDecoder jwtDecoder;

    @MockBean
    private ExtractJobUseCase extractJob;

    @MockBean
    private SearchJobsUseCase searchJobsUseCase;

    @MockBean
    private JobResponseMapper jobResponseMapper;

    @MockBean
    private JobSearchResponseMapper jobSearchResponseMapper;

    @MockBean
    private ActivityTrackingService activityTrackingService;

    @Test
    @DisplayName("Should extract job and return 200 with mapped response")
    @WithMockUser
    void shouldReturnExtractedJobSuccessfully() throws Exception {

        // Arrange
        Job mockJob = buildMockJob();

        BDDMockito.given(extractJob.execute(BDDMockito.anyString()))
                .willReturn(mockJob);
        BDDMockito.given(jobResponseMapper.toResponse(mockJob))
                .willReturn(buildMockResponse());

        String jobDescription = "Senior Java Developer needed...";

        // Act & Assert
        mockMvc.perform(post("/api/jobs/extract")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(jobDescription))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company.name").value("Tech Corp"))
                .andExpect(jsonPath("$.role.jobTitle").value("Senior Java Developer"))
                .andExpect(jsonPath("$.requirements.requiredSkills[0]").value("Java"));
    }

    @Test
    @DisplayName("Should search jobs through use case")
    void shouldSearchJobsSuccessfully() throws Exception {
        BDDMockito.given(jwtDecoder.decode(BDDMockito.anyString())).willReturn(testJwt());

        JobSearchRequestDTO request = new JobSearchRequestDTO(
                "Assistente Administrativo",
                "junior",
                List.of("Excel", "CRM"),
                List.of("Porto Alegre"),
                "hybrid",
                List.of("pt"),
                10
        );
        JobSearchResponse domainResponse = new JobSearchResponse(
                List.of(new JobResult(
                        "Assistente Administrativo",
                        "Acme",
                        "Porto Alegre",
                        "https://example.com/job",
                        "remotive",
                        null,
                        "Rotinas administrativas e atendimento.",
                        "CLT",
                        "junior",
                        false,
                        87,
                        List.of("A vaga menciona Excel e CRM."),
                        List.of(),
                        "heuristic"
                )),
                1,
                List.of("remotive"),
                List.of(),
                false
        );
        JobSearchResponseDTO mappedResponse = new JobSearchResponseDTO(
                List.of(new JobResultDTO(
                        "Assistente Administrativo",
                        "Acme",
                        "Porto Alegre",
                        "https://example.com/job",
                        "remotive",
                        null,
                        "Rotinas administrativas e atendimento.",
                        "CLT",
                        "junior",
                        false,
                        87,
                        List.of("A vaga menciona Excel e CRM."),
                        List.of(),
                        "heuristic"
                )),
                1,
                List.of("remotive"),
                List.of(),
                false
        );

        BDDMockito.given(searchJobsUseCase.execute(eq("test-ext-id"), any(JobSearchProfile.class), eq(10)))
                .willReturn(domainResponse);
        BDDMockito.given(jobSearchResponseMapper.toResponse(domainResponse)).willReturn(mappedResponse);

        mockMvc.perform(post("/api/jobs/search")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobs[0].title").value("Assistente Administrativo"))
                .andExpect(jsonPath("$.jobs[0].matchScore").value(87))
                .andExpect(jsonPath("$.sourcesUsed[0]").value("remotive"));
    }

    @Test
    @DisplayName("Should return 503 when job hunter is unavailable")
    void shouldReturn503WhenJobHunterFails() throws Exception {
        BDDMockito.given(jwtDecoder.decode(BDDMockito.anyString())).willReturn(testJwt());
        JobSearchRequestDTO request = new JobSearchRequestDTO(
                "Assistente Administrativo",
                null,
                List.of("Excel"),
                List.of(),
                "any",
                List.of("pt"),
                10
        );
        BDDMockito.given(searchJobsUseCase.execute(eq("test-ext-id"), any(JobSearchProfile.class), eq(10)))
                .willThrow(new JobHunterUnavailableException("Busca de vagas indisponivel no momento."));

        mockMvc.perform(post("/api/jobs/search")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.type").value("/errors/job-hunter-unavailable"));
    }

    @Test
    @DisplayName("Should reject invalid remote preference")
    void shouldRejectInvalidRemotePreference() throws Exception {
        BDDMockito.given(jwtDecoder.decode(BDDMockito.anyString())).willReturn(testJwt());
        String invalidJson = """
                {
                  "targetTitle": "Assistente Administrativo",
                  "skills": ["Excel"],
                  "remotePreference": "beach",
                  "limit": 10
                }
                """;

        mockMvc.perform(post("/api/jobs/search")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    private Job buildMockJob() {
        return new Job(
                new Company(
                        "Tech Corp",
                        "Software",
                        "100-500",
                        "Scale-up",
                        List.of("Innovation"),
                        List.of("Ownership"),
                        List.of("Java", "Spring Boot"),
                        "SaaS"
                ),
                new Role(
                        "Senior Java Developer",
                        "Engineering",
                        "Senior",
                        "5+",
                        "Full-time",
                        "Remote",
                        "Hybrid"
                ),
                new Requirements(
                        List.of("Develop APIs"),
                        List.of("Java", "Spring"),
                        List.of("Kubernetes"),
                        List.of("Java", "Spring Boot"),
                        List.of("Bachelor's degree"),
                        List.of("English"),
                        List.of()
                ),
                new EvaluationCriteria(
                        List.of("Technical skills"),
                        List.of("Communication"),
                        List.of("Problem-solving")
                )
        );
    }

    private ExtractedJobDataResponse buildMockResponse() {
        return new ExtractedJobDataResponse(
                new CompanyDto(
                        "Tech Corp",
                        "Software",
                        "100-500",
                        "Scale-up",
                        List.of("Innovation"),
                        List.of("Ownership"),
                        List.of("Java", "Spring Boot"),
                        "SaaS"
                ),
                new RoleDto(
                        "Senior Java Developer",
                        "Engineering",
                        "Senior",
                        "5+",
                        "Full-time",
                        "Remote",
                        "Hybrid"
                ),
                new RequirementDto(
                        List.of("Develop APIs"),
                        List.of("Java", "Spring"),
                        List.of("Kubernetes"),
                        List.of("Java", "Spring Boot"),
                        List.of("Bachelor's degree"),
                        List.of("English"),
                        List.of()
                ),
                new EvaluationCriteriaDto(
                        List.of("Technical skills"),
                        List.of("Communication"),
                        List.of("Problem-solving")
                )
        );
    }
}
