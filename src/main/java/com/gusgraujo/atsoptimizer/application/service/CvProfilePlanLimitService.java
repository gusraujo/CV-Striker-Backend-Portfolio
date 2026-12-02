package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.application.port.CvProfileRepositoryPort;
import com.gusgraujo.atsoptimizer.application.port.UserRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfileType;
import com.gusgraujo.atsoptimizer.domain.exception.VariantLimitReachedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CvProfilePlanLimitService {

    private final CvProfileRepositoryPort cvProfileRepository;
    private final UserRepositoryPort userRepository;

    public Usage usage(String userId) {
        long used = cvProfileRepository.countActiveByUserIdAndType(userId, CvProfileType.VARIANT);
        int limit = userRepository.getCvVariantLimit(userId);
        return new Usage(used, limit);
    }

    public void ensureCanCreateVariant(String userId) {
        Usage usage = usage(userId);
        if (!usage.unlimited() && usage.used() >= usage.limit()) {
            throw new VariantLimitReachedException(usage.used(), usage.limit());
        }
    }

    public record Usage(long used, int limit) {
        public boolean unlimited() {
            return limit < 0;
        }
    }
}
