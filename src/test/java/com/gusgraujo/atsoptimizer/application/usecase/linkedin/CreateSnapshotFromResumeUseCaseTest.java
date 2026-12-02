package com.gusgraujo.atsoptimizer.application.usecase.linkedin;

import com.gusgraujo.atsoptimizer.application.port.LinkedInProfileSnapshotRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot;
import com.gusgraujo.atsoptimizer.domain.linkedin.LinkedInProfileSnapshot.SnapshotSource;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.ResumeTextAssembler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateSnapshotFromResumeUseCaseTest {

    @Mock private ResumeRepositoryPort resumeRepository;
    @Mock private LinkedInProfileSnapshotRepositoryPort snapshotRepository;
    @Mock private ResumeTextAssembler resumeTextAssembler;

    @InjectMocks
    private CreateSnapshotFromResumeUseCase useCase;

    private static final String USER_ID   = "user-uuid";
    private static final String RESUME_ID = "resume-uuid";

    private static final Resume SAMPLE_RESUME = new Resume(
            RESUME_ID, USER_ID, "Meu Currículo", null,
            "Engenheiro de software sênior com 8 anos de experiência.",
            new Skills(List.of("Java", "Spring Boot"), List.of("Liderança")),
            List.of(), List.of(), List.of(), List.of(), List.of(),
            Instant.now(), Instant.now(), null
    );

    @Test
    void execute_shouldCreateSnapshotWithSourceResume() {
        when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(SAMPLE_RESUME));
        when(resumeTextAssembler.toLinkedInProfileText(SAMPLE_RESUME)).thenReturn("Profile text from resume");
        LinkedInProfileSnapshot saved = new LinkedInProfileSnapshot(
                "snap-uuid", USER_ID, null, "Profile text from resume", SnapshotSource.RESUME,
                Instant.now(), Instant.now()
        );
        when(snapshotRepository.save(any())).thenReturn(saved);

        LinkedInProfileSnapshot result = useCase.execute(USER_ID, RESUME_ID);

        assertThat(result.source()).isEqualTo(SnapshotSource.RESUME);
        assertThat(result.profileUrl()).isNull();

        ArgumentCaptor<LinkedInProfileSnapshot> captor = ArgumentCaptor.forClass(LinkedInProfileSnapshot.class);
        verify(snapshotRepository).save(captor.capture());
        assertThat(captor.getValue().rawText()).isEqualTo("Profile text from resume");
        assertThat(captor.getValue().source()).isEqualTo(SnapshotSource.RESUME);
    }

    @Test
    void execute_shouldThrowResumeNotFoundException_whenResumeDoesNotExist() {
        when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(USER_ID, RESUME_ID))
                .isInstanceOf(ResumeNotFoundException.class);

        verifyNoInteractions(snapshotRepository, resumeTextAssembler);
    }

    @Test
    void execute_shouldThrow403_whenResumeDoesNotBelongToUser() {
        Resume otherUserResume = new Resume(
                RESUME_ID, "other-user", "CV", null, null,
                null, List.of(), List.of(), List.of(), List.of(), List.of(),
                Instant.now(), Instant.now(), null
        );
        when(resumeRepository.findById(RESUME_ID)).thenReturn(Optional.of(otherUserResume));

        assertThatThrownBy(() -> useCase.execute(USER_ID, RESUME_ID))
                .isInstanceOf(ResponseStatusException.class);

        verifyNoInteractions(snapshotRepository, resumeTextAssembler);
    }
}
