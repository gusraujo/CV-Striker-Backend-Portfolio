package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.job.Job;

public interface JobExtractionPort {
    Job extract(String rawText);
}
