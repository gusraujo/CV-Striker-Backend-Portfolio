package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.application.service.CvProfileFreshnessService;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileDerivationType;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileStatus;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.cvprofile.CvProfileResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class CvProfileApiMapperTest {

    private final CvProfileApiMapper mapper = new CvProfileApiMapper(mock(CvProfileFreshnessService.class));

    @Test
    void responseShouldExposeTranslatedDerivationType() {
        CvProfile profile = new CvProfile(
            "variant", "user", CvProfileType.VARIANT, "base", CvProfileStatus.ACTIVE,
            CvProfileDerivationType.TRANSLATED, null, 1, 1, "CV EN", "Backend Engineer",
            "Tecnologia", "Senior", List.of(), false, "ats", null, "EN",
            null, null, null, null, null
        );

        CvProfileResponse response = mapper.toResponse(profile);

        assertThat(response.derivationType()).isEqualTo(CvProfileDerivationType.TRANSLATED);
    }
}
