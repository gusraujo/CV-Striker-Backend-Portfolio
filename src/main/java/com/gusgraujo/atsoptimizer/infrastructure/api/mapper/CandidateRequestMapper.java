package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.*;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface CandidateRequestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "label", ignore = true)
    @Mapping(target = "withRawCvText", ignore = true)
    @Mapping(target = "withLabel", ignore = true)
    Candidate toDomain(CandidateUpdateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "rawCvText", ignore = true)
    @Mapping(target = "label", ignore = true)
    @Mapping(target = "withRawCvText", ignore = true)
    @Mapping(target = "withLabel", ignore = true)
    Candidate toDomain(CandidateCreateRequest request);

    PersonalInfo toDomain(PersonalInfoRequest request);

    PersonalInfo toDomain(PersonalInfoCreateRequest request);

    Skills toDomain(SkillsRequest request);

    Experience toDomain(ExperienceRequest request);

    Experience toDomain(ExperienceCreateRequest request);

    Education toDomain(EducationRequest request);

    Education toDomain(EducationCreateRequest request);

    Project toDomain(ProjectRequest request);

    Language toDomain(LanguageRequest request);
}
