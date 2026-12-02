package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.application.usecase.cvprofile.CvProfileRankResult;
import com.gusgraujo.atsoptimizer.domain.cvprofile.CvProfile;
import java.util.List;

public interface CvProfileRankingPort {

    List<CvProfileRankResult> rank(String jobDescription, List<CvProfile> profiles);
}
