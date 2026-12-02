package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.MatchRecordEntity;
import org.springframework.stereotype.Component;

@Component
public class MatchRecordEntityMapper {

    public MatchRecordEntity toEntity(MatchRecord record) {
        MatchRecordEntity entity = new MatchRecordEntity();
        entity.setCandidateId(record.candidateId());
        entity.setResumeId(record.resumeId());
        entity.setCvProfileId(record.cvProfileId());
        entity.setJobDescription(record.jobDescription());
        entity.setJobDescriptionHash(record.jobDescriptionHash());
        entity.setJobTitle(record.jobTitle());
        entity.setCompanyName(record.companyName());
        entity.setMatchResult(record.result());
        entity.setOverallScore(record.result() != null ? record.result().overallScore() : 0);
        entity.setStatus(record.status());
        entity.setPipelineVersion(record.pipelineVersion());
        return entity;
    }

    public MatchRecord toDomain(MatchRecordEntity entity) {
        return new MatchRecord(
                entity.getId(),
                entity.getCandidateId(),
                entity.getResumeId(),
                entity.getCvProfileId(),
                entity.getJobDescription(),
                entity.getJobDescriptionHash(),
                entity.getJobTitle(),
                entity.getCompanyName(),
                entity.getMatchResult(),
                entity.getStatus(),
                entity.isKeywordsAdded(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getPipelineVersion()
        );
    }

    public void updateEntityFromDomain(MatchRecord record, MatchRecordEntity entity) {
        entity.setMatchResult(record.result());
        entity.setOverallScore(record.result() != null ? record.result().overallScore() : 0);
        entity.setStatus(record.status());
        entity.setJobTitle(record.jobTitle());
        entity.setCompanyName(record.companyName());
        entity.setCvProfileId(record.cvProfileId());
        entity.setKeywordsAdded(record.keywordsAdded());
        entity.setPipelineVersion(record.pipelineVersion());
    }
}
