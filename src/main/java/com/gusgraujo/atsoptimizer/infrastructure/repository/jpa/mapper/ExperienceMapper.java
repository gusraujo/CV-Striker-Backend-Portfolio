package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.Experience;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ExperienceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "candidate", ignore = true)
    Experience toEntity(com.gusgraujo.atsoptimizer.domain.candidate.Experience exp);

    com.gusgraujo.atsoptimizer.domain.candidate.Experience toDomain(Experience entity);
}
