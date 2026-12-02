package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.adapter;

import com.gusgraujo.atsoptimizer.application.port.ResumeRepositoryPort;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.exception.ResumeNotFoundException;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.ResumeJpaRepository;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeEntity;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper.ResumeMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class ResumeRepositoryAdapter implements ResumeRepositoryPort {

    private final ResumeJpaRepository jpaRepository;
    private final ResumeMapper mapper;

    public ResumeRepositoryAdapter(
            ResumeJpaRepository jpaRepository,
            ResumeMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Resume> findAllByUserId(String userId) {
        return jpaRepository.findAllByUserId(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Resume> findById(String id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Resume save(Resume resume) {
        ResumeEntity entity = mapper.toEntity(resume);
        if (entity.getExperiences() != null) {
            entity.getExperiences().forEach(exp -> exp.setResume(entity));
        }
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional
    public Resume update(String id, Resume resume) {
        ResumeEntity existing = jpaRepository.findById(id)
                .orElseThrow(() -> new ResumeNotFoundException(id));

        mapper.updateEntityFromDomain(resume, existing);
        if (existing.getExperiences() != null) {
            existing.getExperiences().forEach(exp -> exp.setResume(existing));
        }

        return mapper.toDomain(jpaRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }
}
