package com.gusgraujo.atsoptimizer.application.usecase.cvprofile;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListCvProfilesUseCase {

    private final CvProfileRepositoryPort repository;

    public List<CvProfile> execute(String userId, boolean includeArchived) {
        return repository.findAllByUserId(userId, includeArchived);
    }
}
