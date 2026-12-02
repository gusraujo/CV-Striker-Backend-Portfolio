package com.gusgraujo.atsoptimizer.application.usecase.resume;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.ResumeToCvProfileDataMapper;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UpdateResumeUseCaseTest {

    private static final String USER_ID = "user-1";
    private static final String RESUME_ID = "resume-1";

    @Test
    void shouldSyncLinkedCvProfileResumeDataOnUpdate() {
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeToCvProfileDataMapper mapper = mock(ResumeToCvProfileDataMapper.class);

        Resume existing = resume(RESUME_ID, USER_ID);
        Resume updated = resume(RESUME_ID, USER_ID);
        CvProfile linkedProfile = cvProfile("cv-1", USER_ID, RESUME_ID);
        ResumeVariantData newData = new ResumeVariantData("new summary", new Skills(List.of(), List.of()), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());

        when(resumeRepo.findById(RESUME_ID)).thenReturn(Optional.of(existing));
        when(resumeRepo.update(eq(RESUME_ID), any())).thenReturn(updated);
        when(cvProfileRepo.findBySourceResumeId(RESUME_ID)).thenReturn(Optional.of(linkedProfile));
        when(mapper.map(updated)).thenReturn(newData);

        new UpdateResumeUseCase(resumeRepo, cvProfileRepo, mapper).execute(RESUME_ID, USER_ID, updated);

        verify(cvProfileRepo).update(any(CvProfile.class));
    }

    @Test
    void shouldNotSyncCvProfileWhenNoProfileLinked() {
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeToCvProfileDataMapper mapper = mock(ResumeToCvProfileDataMapper.class);

        Resume existing = resume(RESUME_ID, USER_ID);
        Resume updated = resume(RESUME_ID, USER_ID);

        when(resumeRepo.findById(RESUME_ID)).thenReturn(Optional.of(existing));
        when(resumeRepo.update(eq(RESUME_ID), any())).thenReturn(updated);
        when(cvProfileRepo.findBySourceResumeId(RESUME_ID)).thenReturn(Optional.empty());

        new UpdateResumeUseCase(resumeRepo, cvProfileRepo, mapper).execute(RESUME_ID, USER_ID, updated);

        verify(cvProfileRepo, never()).update(any());
        verify(mapper, never()).map(any());
    }

    @Test
    void shouldNotSyncCvProfileOwnedByDifferentUser() {
        ResumeRepositoryPort resumeRepo = mock(ResumeRepositoryPort.class);
        CvProfileRepositoryPort cvProfileRepo = mock(CvProfileRepositoryPort.class);
        ResumeToCvProfileDataMapper mapper = mock(ResumeToCvProfileDataMapper.class);

        Resume existing = resume(RESUME_ID, USER_ID);
        Resume updated = resume(RESUME_ID, USER_ID);
        CvProfile otherUserProfile = cvProfile("cv-2", "other-user", RESUME_ID);

        when(resumeRepo.findById(RESUME_ID)).thenReturn(Optional.of(existing));
        when(resumeRepo.update(eq(RESUME_ID), any())).thenReturn(updated);
        when(cvProfileRepo.findBySourceResumeId(RESUME_ID)).thenReturn(Optional.of(otherUserProfile));

        new UpdateResumeUseCase(resumeRepo, cvProfileRepo, mapper).execute(RESUME_ID, USER_ID, updated);

        verify(cvProfileRepo, never()).update(any());
    }

    private Resume resume(String id, String userId) {
        return new Resume(id, userId, "Meu CV", null, "", new Skills(List.of(), List.of()),
            List.of(), List.of(), List.of(), List.of(), List.of(), null, null, null);
    }

    private CvProfile cvProfile(String id, String userId, String sourceResumeId) {
        return new CvProfile(
            id, userId, CvProfileType.BASE, null, CvProfileStatus.ACTIVE, sourceResumeId,
            1, 1, "Meu Perfil", "Dev", "Tecnologia", "Pleno", List.of(), true,
            null, null, "PT_BR", null, null, null, null, null
        );
    }
}
