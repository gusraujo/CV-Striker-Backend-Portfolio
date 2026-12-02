package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.CandidateRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.exception.CandidateNotFoundException;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.CandidateJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CandidateEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.CandidateMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class CandidateRepositoryAdapter implements CandidateRepositoryPort {

    private final CandidateJpaRepository jpaRepository;
    private final CandidateMapper mapper;

    public CandidateRepositoryAdapter(
            CandidateJpaRepository jpaRepository,
            CandidateMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Candidate save(Candidate candidate) {
        CandidateEntity entity = mapper.toEntity(candidate);
        if (entity.getExperiences() != null) {
            entity.getExperiences().forEach(exp -> exp.setCandidate(entity));
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Candidate> findById(String id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Candidate> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .collect(Collectors.toMap(
                        Candidate::id,
                        c -> c
                ));
    }

    @Override
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Candidate update(String id, Candidate candidate) {
        CandidateEntity existing = jpaRepository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));

        mapper.updateEntityFromDomain(candidate, existing);
        if (existing.getExperiences() != null) {
            existing.getExperiences().forEach(exp -> exp.setCandidate(existing));
        }

        return mapper.toDomain(jpaRepository.save(existing));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Candidate> findAllByUserId(String userId) {
        return jpaRepository.findAllByUserId(userId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countAll() {
        return jpaRepository.count();
    }
}