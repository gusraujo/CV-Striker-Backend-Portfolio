package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchRequest;
import com.gusgraujo.atsoptimizer.domain.jobsearch.JobSearchResponse;

public interface JobHunterSearchPort {
    JobSearchResponse search(JobSearchRequest request);
}
