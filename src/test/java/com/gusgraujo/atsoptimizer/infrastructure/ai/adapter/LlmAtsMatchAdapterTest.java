package com.gusgraujo.atsoptimizer.infrastructure.ai.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.ai.AiClient;
import com.gusgraujo.atsoptimizer.infrastructure.ai.prompt.AtsMatchPrompt;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Testes de regressão para:
 *   MismatchedInputException: Cannot deserialize value of type String from Object value
 *
 * Root cause: o Gemini retorna objetos JSON onde o schema espera strings em arrays
 * (matched, missing, dealBreakers, suggestions, keywordGaps, improvements).
 * Ex.: "matched": [{"skill": "Java"}] em vez de ["Java"].
 *
 * Fix: FlexibleStringListDeserializer + @JsonDeserialize nos campos List<String>
 * de CategoryScore, ContentQualityScore e MatchResult.
 *
 * Os testes de deserialização usam ObjectMapper diretamente para focar no contrato
 * de parsing; o teste de exceção usa matchResume() para cobrir o caminho completo.
 */
@ExtendWith(MockitoExtension.class)
class LlmAtsMatchAdapterTest {

    @Mock
    private AiClient client;

    @Mock
    private AtsMatchPrompt prompt;

    private LlmAtsMatchAdapter adapter;
    private ObjectMapper objectMapper;

    // objetos mínimos não-nulos para usar no matchResume()
    private Resume minimalResume;
    private PersonalInfo minimalPersonalInfo;
    private Job minimalJob;
    private NlpEnrichment minimalEnrichment;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        adapter = new LlmAtsMatchAdapter(client, prompt, objectMapper);

        minimalResume = new Resume(
                "r1", "u1", "Resume", null, null,
                new Skills(List.of(), List.of()),
                List.of(), List.of(), List.of(), List.of(), List.of(),
                Instant.now(), Instant.now(), null
        );
        minimalPersonalInfo = new PersonalInfo("Name", "email@test.com", null, null, null, null);
        minimalJob = new Job(null, null, null, null);
        minimalEnrichment = new NlpEnrichment(null, null, null, null, 80, 75);
    }

    // ── deserialização com resposta válida ───────────────────────────────────────

    @Test
    void deserialize_shouldParseValidMatchResultJson() throws Exception {
        MatchResult result = objectMapper.readValue(validMatchJson(), MatchResult.class);

        assertThat(result.overallScore()).isEqualTo(82);
        assertThat(result.atsScore()).isEqualTo(78);
        assertThat(result.verdict()).isEqualTo("GOOD_FIT");
        assertThat(result.skills().matched()).containsExactly("Java", "Spring Boot");
        assertThat(result.skills().missing()).containsExactly("Kubernetes");
        assertThat(result.dealBreakers()).isEmpty();
        assertThat(result.suggestions()).containsExactly("Add Kubernetes to skills section");
        assertThat(result.keywordGaps()).containsExactly("Kubernetes");
    }

    // ── o bug de produção: objetos em arrays de string ───────────────────────────

    /**
     * Gemini retorna objetos em "matched"/"missing" em vez de strings simples.
     * Antes da correção: MismatchedInputException → HTTP 500.
     * Depois da correção: o primeiro campo string de cada objeto é extraído.
     */
    @Test
    void deserialize_shouldHandleObjectsInMatchedAndMissingArrays() throws Exception {
        String json = """
                {
                  "overallScore": 75, "atsScore": 70, "verdict": "GOOD_FIT",
                  "parseabilityScore": 80, "completenessScore": 70,
                  "skills": {
                    "score": 80,
                    "matched": [{"skill": "Java", "confidence": 0.95}, {"skill": "Spring Boot"}],
                    "missing": [{"skill": "Kubernetes", "required": true}]
                  },
                  "experience": {"score": 70, "matched": [], "missing": []},
                  "education":  {"score": 90, "matched": [], "missing": []},
                  "languages":  {"score": 85, "matched": [], "missing": []},
                  "mustHave":   {"score": 80, "matched": [], "missing": []},
                  "dealBreakers": [], "suggestions": [], "keywordGaps": [],
                  "contentQuality": {
                    "score": 75, "hasQuantifiedAchievements": true,
                    "usesActionVerbs": true, "improvements": []
                  },
                  "seniorityMatch": {
                    "score": 80, "requiredYears": 3, "estimatedYears": 4, "level": "Senior"
                  }
                }
                """;

        MatchResult result = objectMapper.readValue(json, MatchResult.class);

        assertThat(result.skills().matched()).containsExactly("Java", "Spring Boot");
        assertThat(result.skills().missing()).containsExactly("Kubernetes");
    }

    /**
     * "dealBreakers", "suggestions", "keywordGaps" e "improvements" retornados
     * como lista de objetos com campo "issue", "text", "keyword", "text".
     */
    @Test
    void deserialize_shouldHandleObjectsInAllStringArrayFields() throws Exception {
        String json = """
                {
                  "overallScore": 40, "atsScore": 35, "verdict": "POOR_FIT",
                  "parseabilityScore": 60, "completenessScore": 50,
                  "skills":     {"score": 40, "matched": [], "missing": []},
                  "experience": {"score": 40, "matched": [], "missing": []},
                  "education":  {"score": 80, "matched": [], "missing": []},
                  "languages":  {"score": 90, "matched": [], "missing": []},
                  "mustHave":   {"score": 30, "matched": [], "missing": []},
                  "dealBreakers": [
                    {"issue": "No Java experience", "severity": "critical"},
                    {"issue": "Missing required certification"}
                  ],
                  "suggestions": [{"text": "Learn Java"}, {"text": "Get certified"}],
                  "keywordGaps": [{"keyword": "Docker"}, {"keyword": "Kubernetes"}],
                  "contentQuality": {
                    "score": 60, "hasQuantifiedAchievements": false,
                    "usesActionVerbs": false,
                    "improvements": [{"text": "Add metrics"}, {"text": "Use action verbs"}]
                  },
                  "seniorityMatch": {
                    "score": 40, "requiredYears": 5, "estimatedYears": 1, "level": "Junior"
                  }
                }
                """;

        MatchResult result = objectMapper.readValue(json, MatchResult.class);

        assertThat(result.dealBreakers()).containsExactly("No Java experience", "Missing required certification");
        assertThat(result.suggestions()).containsExactly("Learn Java", "Get certified");
        assertThat(result.keywordGaps()).containsExactly("Docker", "Kubernetes");
        assertThat(result.contentQuality().improvements()).containsExactly("Add metrics", "Use action verbs");
    }

    /**
     * Campos extras desconhecidos em objetos aninhados não devem quebrar o parse.
     */
    @Test
    void deserialize_shouldIgnoreUnknownFieldsInNestedObjects() throws Exception {
        String json = """
                {
                  "overallScore": 82, "atsScore": 78, "verdict": "GOOD_FIT",
                  "parseabilityScore": 85, "completenessScore": 80,
                  "unknownTopLevel": "ignored",
                  "skills": {
                    "score": 85, "matched": ["Java"], "missing": [],
                    "extraField": "also ignored"
                  },
                  "experience": {"score": 75, "matched": [], "missing": []},
                  "education":  {"score": 90, "matched": [], "missing": []},
                  "languages":  {"score": 85, "matched": [], "missing": []},
                  "mustHave":   {"score": 80, "matched": [], "missing": []},
                  "dealBreakers": [], "suggestions": [], "keywordGaps": [],
                  "contentQuality": {
                    "score": 75, "hasQuantifiedAchievements": true,
                    "usesActionVerbs": true, "improvements": [], "newField": 99
                  },
                  "seniorityMatch": {
                    "score": 80, "requiredYears": 3, "estimatedYears": 4,
                    "level": "Senior", "newFlag": true
                  }
                }
                """;

        MatchResult result = objectMapper.readValue(json, MatchResult.class);

        assertThat(result.overallScore()).isEqualTo(82);
        assertThat(result.skills().matched()).containsExactly("Java");
    }

    // ── comportamento do adapter ─────────────────────────────────────────────────

    /**
     * JSON completamente inválido deve lançar RuntimeException com mensagem clara,
     * não uma exceção opaca de Jackson.
     */
    @Test
    void matchResume_shouldThrowRuntimeExceptionForCompletelyInvalidJson() {
        when(prompt.nlpContext(any())).thenReturn("context");
        when(client.executeStructured(any(), any())).thenReturn("NOT_JSON_AT_ALL");

        assertThatThrownBy(() -> adapter.matchResume(
                minimalResume, minimalPersonalInfo, minimalJob, minimalEnrichment))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to parse MatchResult JSON");
    }

    // ── helper ───────────────────────────────────────────────────────────────────

    private String validMatchJson() {
        return """
                {
                  "overallScore": 82, "atsScore": 78, "verdict": "GOOD_FIT",
                  "parseabilityScore": 85, "completenessScore": 80,
                  "skills":     {"score": 85, "matched": ["Java", "Spring Boot"], "missing": ["Kubernetes"]},
                  "experience": {"score": 75, "matched": ["Backend 2+ years"], "missing": []},
                  "education":  {"score": 90, "matched": ["Bachelor CS"], "missing": []},
                  "languages":  {"score": 85, "matched": ["English"], "missing": []},
                  "mustHave":   {"score": 80, "matched": ["Java"], "missing": []},
                  "dealBreakers": [],
                  "suggestions": ["Add Kubernetes to skills section"],
                  "keywordGaps": ["Kubernetes"],
                  "contentQuality": {
                    "score": 75, "hasQuantifiedAchievements": true,
                    "usesActionVerbs": true, "improvements": []
                  },
                  "seniorityMatch": {
                    "score": 80, "requiredYears": 3, "estimatedYears": 4, "level": "Senior"
                  }
                }
                """;
    }
}
