package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeExperience;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ResumeExperienceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "resume", ignore = true)
    ResumeExperience toEntity(Experience exp);

    Experience toDomain(ResumeExperience entity);
}
