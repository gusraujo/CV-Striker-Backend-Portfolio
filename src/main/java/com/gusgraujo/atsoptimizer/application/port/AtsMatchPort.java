package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.job.Job;
import com.gusgraujo.atsoptimizer.domain.match.MatchResult;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp.NlpEnrichmentService.NlpEnrichment;

public interface AtsMatchPort {

    MatchResult match(Candidate candidate, Job job);
    MatchResult matchResume(Resume resume, PersonalInfo personalInfo, Job job, NlpEnrichment enrichment);
}
