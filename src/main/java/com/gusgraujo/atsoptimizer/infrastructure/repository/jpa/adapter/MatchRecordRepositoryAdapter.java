package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.MatchRecordRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.exception.MatchRecordNotFoundException;
import com.gusgraujo.atsoptimizer.domain.match.MatchRecord;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.MatchRecordJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.MatchRecordEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.MatchRecordEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MatchRecordRepositoryAdapter implements MatchRecordRepositoryPort {

    private final MatchRecordJpaRepository jpaRepository;
    private final MatchRecordEntityMapper mapper;

    @Override
    public MatchRecord save(MatchRecord record) {
        MatchRecordEntity entity = mapper.toEntity(record);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public MatchRecord update(MatchRecord record) {
        MatchRecordEntity entity = jpaRepository.findById(record.id())
                .orElseThrow(() -> new MatchRecordNotFoundException(record.id()));
        mapper.updateEntityFromDomain(record, entity);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MatchRecord> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchRecord> findByCandidateId(String candidateId) {
        return jpaRepository.findByCandidateId(candidateId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchRecord> findAllByUserId(String userId) {
        return jpaRepository.findAllByUserId(userId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchRecord> findByCvProfileId(String cvProfileId, int page, int size) {
        return jpaRepository.findByCvProfileIdOrderByCreatedAtDesc(cvProfileId, PageRequest.of(page, size)).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void markAllStaleForCandidate(String candidateId) {
        jpaRepository.markAllStaleForCandidate(candidateId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MatchRecord> findCachedMatchByResumeId(String resumeId, String jobDescriptionHash, Instant since, String pipelineVersion) {
        return jpaRepository.findCachedMatchByResumeId(resumeId, jobDescriptionHash, since, pipelineVersion)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MatchRecord> findCachedMatchByCvProfileId(String cvProfileId, String jobDescriptionHash, Instant since, String pipelineVersion) {
        return jpaRepository.findCachedMatchByCvProfileId(cvProfileId, jobDescriptionHash, since, pipelineVersion)
                .map(mapper::toDomain);
    }

    @Override
    public long countAll() {
        return jpaRepository.count();
    }

    @Override
    public long countByCandidateId(String candidateId) {
        return jpaRepository.countByCandidateId(candidateId);
    }

    @Override
    public long countByUserId(String userId) {
        return jpaRepository.countByUserId(userId);
    }

    @Override
    public long countAfterDate(java.time.Instant date) {
        return jpaRepository.countByCreatedAtAfter(date);
    }

    @Override
    public double averageOverallScore() {
        return jpaRepository.averageOverallScore();
    }
}
