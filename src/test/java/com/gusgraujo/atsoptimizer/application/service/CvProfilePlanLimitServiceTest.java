package com.gusgraujo.atsoptimizer.application.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.VariantLimitReachedException;
import org.junit.jupiter.api.Test;

class CvProfilePlanLimitServiceTest {

    private final CvProfileRepositoryPort cvProfileRepository = mock(CvProfileRepositoryPort.class);
    private final UserRepositoryPort userRepository = mock(UserRepositoryPort.class);
    private final CvProfilePlanLimitService service = new CvProfilePlanLimitService(
        cvProfileRepository,
        userRepository
    );

    @Test
    void shouldRejectWhenActiveVariantsReachPlanLimit() {
        when(userRepository.getCvVariantLimit("user-1")).thenReturn(4);
        when(cvProfileRepository.countActiveByUserIdAndType("user-1", CvProfileType.VARIANT)).thenReturn(4L);

        assertThatThrownBy(() -> service.ensureCanCreateVariant("user-1"))
            .isInstanceOf(VariantLimitReachedException.class)
            .extracting("variantsLimit")
            .isEqualTo(4);
    }

    @Test
    void shouldAllowWhenPlanStillHasCapacity() {
        when(userRepository.getCvVariantLimit("user-1")).thenReturn(4);
        when(cvProfileRepository.countActiveByUserIdAndType("user-1", CvProfileType.VARIANT)).thenReturn(3L);

        assertThatCode(() -> service.ensureCanCreateVariant("user-1"))
            .doesNotThrowAnyException();
    }
}
