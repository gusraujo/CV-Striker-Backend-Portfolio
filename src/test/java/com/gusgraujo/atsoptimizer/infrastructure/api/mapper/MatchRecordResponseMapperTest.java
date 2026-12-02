package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.match.MatchStatus;
import com.gusgraujo.atsoptimizer.domain.match.RagMetadata;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.MatchRecordResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MatchRecordResponseMapperTest {

    private final MatchRecordResponseMapper mapper = new MatchRecordResponseMapper();

    @Test
    void toResponse_shouldHandleMissingCategoryScoresFromAiService() {
        MatchResult result = new MatchResult(
                12,
                10,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                List.of("Add more measurable achievements"),
                "poor",
                List.of("Java"),
                80,
                70,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                75,
                List.of(),
                "Profile needs stronger alignment.",
                "",
                ""
        );
        MatchRecord record = new MatchRecord(
                "match-1",
                "candidate-1",
                null,
                null,
                "Job description",
                null,
                "Backend Engineer",
                "Acme",
                result,
                MatchStatus.CURRENT,
                false,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z"),
                "test"
        );

        MatchRecordResponse response = mapper.toResponse(record);

        assertThat(response.result().skills().score()).isZero();
        assertThat(response.result().skills().matched()).isEmpty();
        assertThat(response.result().experience().score()).isZero();
        assertThat(response.result().mustHave().missing()).isEmpty();
    }

    @Test
    void toResponse_shouldExposeRagMetadata() {
        MatchResult result = new MatchResult(
                70,
                65,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                "ok",
                List.of(),
                80,
                70,
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                75,
                List.of(),
                "",
                "",
                "",
                new RagMetadata(true, List.of("recruiter_rubrics"), List.of("rubric:java-backend"), 2, 35, "gemini:embedding")
        );
        MatchRecord record = new MatchRecord(
                "match-2",
                "candidate-1",
                null,
                null,
                "Job description",
                null,
                "Backend Engineer",
                "Acme",
                result,
                MatchStatus.CURRENT,
                false,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z"),
                "test"
        );

        MatchRecordResponse response = mapper.toResponse(record);

        assertThat(response.result().ragMetadata().used()).isTrue();
        assertThat(response.result().ragMetadata().collections()).containsExactly("recruiter_rubrics");
        assertThat(response.result().ragMetadata().sources()).containsExactly("rubric:java-backend");
        assertThat(response.result().ragMetadata().retrievedChunks()).isEqualTo(2);
        assertThat(response.result().ragMetadata().retrievalLatencyMs()).isEqualTo(35);
        assertThat(response.result().ragMetadata().embeddingModel()).isEqualTo("gemini:embedding");
    }
}
