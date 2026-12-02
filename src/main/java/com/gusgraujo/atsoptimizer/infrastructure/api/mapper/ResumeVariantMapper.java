package com.gusgraujo.atsoptimizer.infrastructure.api.mapper;

import com.gusgraujo.atsoptimizer.domain.candidate.*;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.*;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageRequest;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.match.ResumeVariantUpdateRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("apiResumeVariantMapper")
public class ResumeVariantMapper {

    public ResumeVariantData toData(ResumeVariantUpdateRequest request) {
        return new ResumeVariantData(
                request.summary(),
                toSkills(request.skills()),
                request.experiences() == null ? List.of() : request.experiences().stream().map(this::toExperience).toList(),
                request.education() == null ? List.of() : request.education().stream().map(this::toEducation).toList(),
                request.certifications(),
                request.awards(),
                request.languages() == null ? List.of() : request.languages().stream().map(this::toLanguage).toList(),
                request.projects() == null ? List.of() : request.projects().stream().map(this::toProject).toList()
        );
    }

    public ResumeVariantResponse toResponse(ResumeVariant variant, PersonalInfo personalInfo) {
        ResumeVariantData data = variant.data();
        return new ResumeVariantResponse(
                variant.id(),
                variant.matchId(),
                toPersonalInfoResponse(personalInfo),
                data.summary(),
                toSkillsResponse(data.skills()),
                data.experiences() == null ? List.of() : data.experiences().stream().map(this::toExperienceResponse).toList(),
                data.education() == null ? List.of() : data.education().stream().map(this::toEducationResponse).toList(),
                data.certifications(),
                data.awards(),
                data.languages() == null ? List.of() : data.languages().stream().map(this::toLanguageResponse).toList(),
                data.projects() == null ? List.of() : data.projects().stream().map(this::toProjectResponse).toList(),
                toImprovedDataResponse(variant.improvedData()),
                variant.improvedAt(),
                variant.createdAt(),
                variant.updatedAt()
        );
    }

    private ResumeVariantResponse.ResumeVariantDataResponse toImprovedDataResponse(ResumeVariantData data) {
        if (data == null) return null;
        return new ResumeVariantResponse.ResumeVariantDataResponse(
                data.summary(),
                toSkillsResponse(data.skills()),
                data.experiences() == null ? List.of() : data.experiences().stream().map(this::toExperienceResponse).toList(),
                data.education() == null ? List.of() : data.education().stream().map(this::toEducationResponse).toList(),
                data.certifications(),
                data.awards(),
                data.languages() == null ? List.of() : data.languages().stream().map(this::toLanguageResponse).toList(),
                data.projects() == null ? List.of() : data.projects().stream().map(this::toProjectResponse).toList()
        );
    }

    private PersonalInfoResponse toPersonalInfoResponse(PersonalInfo personalInfo) {
        if (personalInfo == null) return null;
        return new PersonalInfoResponse(
                personalInfo.name(),
                personalInfo.email(),
                personalInfo.phone(),
                personalInfo.location(),
                personalInfo.linkedin(),
                personalInfo.github()
        );
    }

    private Skills toSkills(SkillsRequest request) {
        if (request == null) return null;
        return new Skills(request.technical(), request.soft());
    }

    private Experience toExperience(ExperienceRequest request) {
        if (request == null) return null;
        return new Experience(
                request.company(),
                request.role(),
                request.startMonth() == null ? null : String.valueOf(request.startMonth()),
                request.startYear() == null ? null : String.valueOf(request.startYear()),
                request.endMonth() == null ? null : String.valueOf(request.endMonth()),
                request.endYear() == null ? null : String.valueOf(request.endYear()),
                request.description(),
                request.technologies()
        );
    }

    private Education toEducation(EducationRequest request) {
        if (request == null) return null;
        return new Education(
                request.institution(),
                request.degree(),
                request.fieldOfStudy(),
                request.startMonth() == null ? null : String.valueOf(request.startMonth()),
                request.startYear() == null ? null : String.valueOf(request.startYear()),
                request.endMonth() == null ? null : String.valueOf(request.endMonth()),
                request.endYear() == null ? null : String.valueOf(request.endYear())
        );
    }

    private Project toProject(ProjectRequest request) {
        if (request == null) return null;
        return new Project(request.name(), request.description(), request.technologies());
    }

    private SkillsResponse toSkillsResponse(Skills skills) {
        if (skills == null) return null;
        return new SkillsResponse(skills.technical(), skills.soft());
    }

    private ExperienceResponse toExperienceResponse(Experience experience) {
        if (experience == null) return null;
        return new ExperienceResponse(
                experience.company(),
                experience.role(),
                experience.startMonth(),
                experience.startYear(),
                experience.endMonth(),
                experience.endYear(),
                experience.description(),
                experience.technologies()
        );
    }

    private EducationResponse toEducationResponse(Education education) {
        if (education == null) return null;
        return new EducationResponse(
                education.institution(),
                education.degree(),
                education.fieldOfStudy(),
                education.startMonth(),
                education.startYear(),
                education.endMonth(),
                education.endYear()
        );
    }

    private ProjectResponse toProjectResponse(Project project) {
        if (project == null) return null;
        return new ProjectResponse(project.name(), project.description(), project.technologies());
    }

    private Language toLanguage(LanguageRequest request) {
        if (request == null) return null;
        return new Language(request.name(), request.level());
    }

    private LanguageResponse toLanguageResponse(Language language) {
        if (language == null) return null;
        return new LanguageResponse(language.name(), language.level());
    }
}
