package com.gusgraujo.atsoptimizer.application.usecase.job;

import com.gusgraujo.atsoptimizer.application.port.JobExtractionPort;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import org.springframework.stereotype.Service;

@Service
public class ExtractJobUseCase {

    private final JobExtractionPort extractionPort;

    public ExtractJobUseCase(JobExtractionPort extractionPort) {
        this.extractionPort = extractionPort;
    }

    public Job execute(String rawJobDescription) {

        return extractionPort.extract(rawJobDescription);
    }
}
