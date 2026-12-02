package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.ResumeEntity;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {ResumeExperienceMapper.class, LanguageEntryMapper.class}
)
public interface ResumeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "pdfImportedAt", ignore = true)
    @Mapping(target = "technicalSkills", source = "skills.technical")
    @Mapping(target = "softSkills", source = "skills.soft")
    @Mapping(target = "skillGroups", source = "skillGroups")
    ResumeEntity toEntity(Resume resume);

    @Mapping(target = "skills", expression = "java(new com.gusgraujo.atsoptimizer.domain.candidate.Skills(new java.util.ArrayList<>(entity.getTechnicalSkills()), new java.util.ArrayList<>(entity.getSoftSkills())))")
    @Mapping(target = "skillGroups", source = "skillGroups")
    Resume toDomain(ResumeEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "pdfImportedAt", ignore = true)
    @Mapping(target = "technicalSkills", source = "skills.technical")
    @Mapping(target = "softSkills", source = "skills.soft")
    @Mapping(target = "skillGroups", source = "skillGroups")
    void updateEntityFromDomain(Resume resume, @MappingTarget ResumeEntity entity);
}
