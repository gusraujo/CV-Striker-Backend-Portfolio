package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.service.CvProfileOwnershipService;
import com.gusgraujo.atsoptimizer.application.service.CvProfileRankCache;
import com.gusgraujo.atsoptimizer.application.service.CvProfileSanitizer;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.CvProfileBusinessException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArchiveCvProfileUseCaseTest {

    @Test
    void shouldNotArchiveBaseProfile() {
        CvProfileRepositoryPort repository = mock(CvProfileRepositoryPort.class);
        CvProfileOwnershipService ownership = mock(CvProfileOwnershipService.class);
        CvProfile profile = profile();
        when(ownership.requireOwnedActive("cv-1", "user-1")).thenReturn(profile);

        ArchiveCvProfileUseCase useCase = new ArchiveCvProfileUseCase(
            repository,
            ownership,
            new CvProfileSanitizer(),
            new CvProfileRankCache()
        );

        assertThatThrownBy(() -> useCase.execute("user-1", "cv-1"))
            .isInstanceOf(CvProfileBusinessException.class)
            .extracting("reason")
            .isEqualTo("cannot_archive_base");
        verify(repository, never()).update(profile);
    }

    private CvProfile profile() {
        return new CvProfile(
            "cv-1",
            "user-1",
            CvProfileType.BASE,
            null,
            CvProfileStatus.ACTIVE,
            null,
            1,
            1,
            "Principal",
            "Backend Java",
            "Tecnologia",
            "Senior",
            List.of("Java"),
            true,
            null,
            null,
            "PT_BR",
            null,
            null,
            null,
            null,
            null
        );
    }
}
