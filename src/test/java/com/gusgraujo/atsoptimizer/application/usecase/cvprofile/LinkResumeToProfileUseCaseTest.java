package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import com.gusgraujo.atsoptimizer.domain.exception.ForbiddenException;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LinkResumeToProfileUseCaseTest {

    private static final String USER_ID = "user-1";
    private static final String CV_ID = "cv-1";

    @Test
    void shouldReturnExistingResumeIdWhenAlreadyLinked() {
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);

        CvProfile profile = cvProfile(CV_ID, USER_ID, "resume-existing", resumeData());
        when(cvProfileRepo.findById(CV_ID)).thenReturn(Optional.of(profile));

        String result = new LinkResumeToProfileUseCase(cvProfileRepo, resumeRepo).execute(USER_ID, CV_ID);

        assertThat(result).isEqualTo("resume-existing");
        verify(resumeRepo, never()).save(any());
        verify(cvProfileRepo, never()).update(any());
    }

    @Test
    void shouldCreateResumeAndLinkWhenSourceResumeIdIsNull() {
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);

        CvProfile profile = cvProfile(CV_ID, USER_ID, null, resumeData());
        Resume savedResume = new Resume("resume-new", USER_ID, "Meu Perfil", null, "", new Skills(List.of(), List.of()),
            List.of(), List.of(), List.of(), List.of(), List.of(), null, null, null);

        when(cvProfileRepo.findById(CV_ID)).thenReturn(Optional.of(profile));
        when(resumeRepo.save(any())).thenReturn(savedResume);
        when(cvProfileRepo.update(any())).thenAnswer(inv -> inv.getArgument(0));

        String result = new LinkResumeToProfileUseCase(cvProfileRepo, resumeRepo).execute(USER_ID, CV_ID);

        assertThat(result).isEqualTo("resume-new");
        verify(resumeRepo).save(any());
        verify(cvProfileRepo).update(any());
    }

    @Test
    void shouldThrowWhenResumeDataIsNullAndNoSourceLinked() {
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);

        CvProfile profile = cvProfile(CV_ID, USER_ID, null, null);
        when(cvProfileRepo.findById(CV_ID)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> new LinkResumeToProfileUseCase(cvProfileRepo, resumeRepo).execute(USER_ID, CV_ID))
            .isInstanceOf(CvProfileBusinessException.class);
    }

    @Test
    void shouldThrowWhenProfileBelongsToDifferentUser() {
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);

        CvProfile profile = cvProfile(CV_ID, "other-user", null, resumeData());
        when(cvProfileRepo.findById(CV_ID)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> new LinkResumeToProfileUseCase(cvProfileRepo, resumeRepo).execute(USER_ID, CV_ID))
            .isInstanceOf(ForbiddenException.class);
    }

    private CvProfile cvProfile(String id, String userId, String sourceResumeId, ResumeVariantData data) {
        return new CvProfile(
            id, userId, CvProfileType.BASE, null, CvProfileStatus.ACTIVE, sourceResumeId,
            1, 1, "Meu Perfil", "Dev Backend", "Tecnologia", "Sênior", List.of(), true,
            null, null, "PT_BR", data, null, null, null, null
        );
    }

    private ResumeVariantData resumeData() {
        return new ResumeVariantData("summary", new Skills(List.of(), List.of()), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
    }
}
