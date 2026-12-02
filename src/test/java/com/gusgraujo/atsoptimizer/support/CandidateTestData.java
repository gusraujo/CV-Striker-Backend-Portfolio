package com.gusgraujo.atsoptimizer.support;

import com.gusgraujo.atsoptimizer.domain.candidate.*;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.CandidateExtractionResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.LanguageResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.PersonalInfoResponse;
import com.gusgraujo.atsoptimizer.infrastructure.api.dto.candidate.SkillsResponse;

import java.util.List;
import java.util.UUID;

public final class CandidateTestData {

    private CandidateTestData() {
    }

    public static final String CANDIDATE_FULL_NAME = "John Doe";
    public static final String CANDIDATE_EMAIL = "john@email.com";
    public static final String CANDIDATE_PHONE = "123456";
    public static final String CANDIDATE_LOCATION = "Brazil";
    public static final String CANDIDATE_LINKEDIN_URL = "linkedin.com/john";
    public static final String CANDIDATE_GITHUB_URL = "github.com/john";
    public static final String CANDIDATE_SUMMARY = "Senior Backend Developer with strong Java experience";
    public static final List<String> CANDIDATE_TECHNICAL_SKILLS = List.of("Java", "Spring");
    public static final List<String> CANDIDATE_SOFT_SKILLS = List.of("Leadership", "Communication");
    public static final String CANDIDATE_COMPANY_NAME = "Tech Company";
    public static final String CANDIDATE_JOB_TITLE = "Backend Developer";
    public static final List<String> CANDIDATE_EXPERIENCE_DESCRIPTION = List.of("Built REST APIs", "Improved system performance");
    public static final List<String> CANDIDATE_EXPERIENCE_TECHNOLOGIES = List.of("Java", "Spring Boot");
    public static final String CANDIDATE_UNIVERSITY = "Federal University";
    public static final String CANDIDATE_DEGREE = "Bachelor";
    public static final String CANDIDATE_FIELD_OF_STUDY = "Computer Science";
    public static final List<String> CANDIDATE_CERTIFICATIONS = List.of("AWS Certified Developer");
    public static final List<String> CANDIDATE_AWARDS = List.of("Best Developer 2022");
    public static final List<Language> CANDIDATE_LANGUAGES = List.of(new Language("English", null));
    public static final List<LanguageResponse> CANDIDATE_LANGUAGES_RESPONSE = List.of(new LanguageResponse("English", null));
    public static final List<String> CANDIDATE_PROJECT_TECHNOLOGIES = List.of("Java", "OpenAI API");

    public static final PersonalInfo SAMPLE_CANDIDATE_PERSONAL_INFO = new PersonalInfo(
            CANDIDATE_FULL_NAME, CANDIDATE_EMAIL, CANDIDATE_PHONE, CANDIDATE_LOCATION,
            CANDIDATE_LINKEDIN_URL, CANDIDATE_GITHUB_URL);

    public static final Skills SAMPLE_CANDIDATE_SKILLS = new Skills(
            CANDIDATE_TECHNICAL_SKILLS, CANDIDATE_SOFT_SKILLS);

    public static final Experience SAMPLE_CANDIDATE_EXPERIENCE = new Experience(
            CANDIDATE_COMPANY_NAME, CANDIDATE_JOB_TITLE, "01", "2020", "12", "2022",
            CANDIDATE_EXPERIENCE_DESCRIPTION, CANDIDATE_EXPERIENCE_TECHNOLOGIES);

    public static final Education SAMPLE_CANDIDATE_EDUCATION = new Education(
            CANDIDATE_UNIVERSITY, CANDIDATE_DEGREE, CANDIDATE_FIELD_OF_STUDY,
            "01", "2015", "12", "2019");

    public static final Project SAMPLE_CANDIDATE_PROJECT = new Project(
            "ATS Optimizer", "AI-powered resume optimizer", List.of("Java", "Spring Boot"));

    public static final Candidate SAMPLE_CANDIDATE_DOMAIN = new Candidate(
            UUID.randomUUID().toString(),
            SAMPLE_CANDIDATE_PERSONAL_INFO,
            CANDIDATE_SUMMARY,
            SAMPLE_CANDIDATE_SKILLS,
            List.of(SAMPLE_CANDIDATE_EXPERIENCE),
            List.of(SAMPLE_CANDIDATE_EDUCATION),
            CANDIDATE_CERTIFICATIONS,
            CANDIDATE_AWARDS,
            CANDIDATE_LANGUAGES,
            List.of(SAMPLE_CANDIDATE_PROJECT),
            null,  // userId
            null,  // createdAt
            null,  // updatedAt
            null,  // rawCvText
            null   // label
    );

    public static final PersonalInfoResponse SAMPLE_CANDIDATE_PERSONAL_INFO_RESPONSE = new PersonalInfoResponse(
            CANDIDATE_FULL_NAME, CANDIDATE_EMAIL, CANDIDATE_PHONE, CANDIDATE_LOCATION,
            CANDIDATE_LINKEDIN_URL, CANDIDATE_GITHUB_URL);

    public static final SkillsResponse SAMPLE_CANDIDATE_SKILLS_RESPONSE = new SkillsResponse(
            CANDIDATE_TECHNICAL_SKILLS, CANDIDATE_SOFT_SKILLS);

    public static final CandidateExtractionResponse SAMPLE_CANDIDATE_RESPONSE = new CandidateExtractionResponse(
            UUID.randomUUID().toString(),
            SAMPLE_CANDIDATE_PERSONAL_INFO_RESPONSE,
            CANDIDATE_SUMMARY,
            SAMPLE_CANDIDATE_SKILLS_RESPONSE,
            List.of(), List.of(),
            CANDIDATE_CERTIFICATIONS, CANDIDATE_AWARDS, CANDIDATE_LANGUAGES_RESPONSE,
            List.of(),
            null,  // userId
            null,  // createdAt
            null,  // updatedAt
            null,  // rawCvText
            null,  // cvParseabilityHints
            null   // label
    );

    public static Candidate sampleDomainCandidate() {
        return SAMPLE_CANDIDATE_DOMAIN;
    }

    public static CandidateExtractionResponse sampleResponse() {
        return SAMPLE_CANDIDATE_RESPONSE;
    }
}