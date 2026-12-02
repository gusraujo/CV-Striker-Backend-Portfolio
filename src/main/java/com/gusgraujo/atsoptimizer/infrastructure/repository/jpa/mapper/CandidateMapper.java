package com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.infrastructure.repository.jpa.entity.CandidateEntity;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {ExperienceMapper.class, LanguageEntryMapper.class}
)
public interface CandidateMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CandidateEntity toEntity(Candidate candidate);

    @Mapping(target = "withRawCvText", ignore = true)
    @Mapping(target = "withLabel", ignore = true)
    @Mapping(target = "personalInfo", qualifiedByName = "nullSafePersonalInfo")
    Candidate toDomain(CandidateEntity entity);

    @Named("nullSafePersonalInfo")
    default PersonalInfo nullSafePersonalInfo(PersonalInfo pi) {
        return pi != null ? pi : new PersonalInfo(null, null, null, null, null, null);
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "label", ignore = true)
    @Mapping(target = "rawCvText", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDomain(
            Candidate candidate,
            @MappingTarget CandidateEntity entity
    );
}
