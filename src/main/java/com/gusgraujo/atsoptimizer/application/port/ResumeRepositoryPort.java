package com.gusgraujo.atsoptimizer.application.port;

import com.gusgraujo.atsoptimizer.domain.resume.Resume;

import java.util.List;
import java.util.Optional;

public interface ResumeRepositoryPort {

    List<Resume> findAllByUserId(String userId);

    Optional<Resume> findById(String id);

    Resume save(Resume resume);

    Resume update(String id, Resume resume);

    void deleteById(String id);
}
