package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.Project;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.domain.resume.SkillGroup;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.EducationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ExperienceRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.ProjectRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillGroupRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillGroupResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeCreateRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeListItemResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.resume.ResumeUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface ResumeApiMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "pdfImportedAt", ignore = true)
    @Mapping(target = "skillGroups", ignore = true)
    Resume toDomain(ResumeCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "pdfImportedAt", ignore = true)
    Resume toDomain(ResumeUpdateRequest request);

    ResumeResponse toResponse(Resume resume);

    ResumeListItemResponse toListItemResponse(Resume resume);

    Skills toDomain(SkillsRequest request);

    SkillGroup toDomain(SkillGroupRequest request);

    SkillGroupResponse toResponse(SkillGroup skillGroup);

    Experience toDomain(ExperienceRequest request);

    Education toDomain(EducationRequest request);

    Project toDomain(ProjectRequest request);

    Language toDomain(LanguageRequest request);

    LanguageResponse toResponse(Language language);
}
