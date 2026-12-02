package com.gusgraujo.atsoptimizer.infrastructure.aiservice.adapter;

import com.gusgraujo.atsoptimizer.domain.candidate.Candidate;
import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.PersonalInfo;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;
import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiEducationRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiOptimizeResumeResponse.AiOptimizedSection;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiResumeRequest;
import com.gusgraujo.atsoptimizer.infrastructure.aiservice.dto.AiWorkExperienceRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component("aiServiceResumeVariantMapper")
public class ResumeVariantMapper {

    public AiResumeRequest toAiRequest(Candidate candidate) {
        PersonalInfo info = candidate.personalInfo();
        return new AiResumeRequest(
                candidate.id() != null ? candidate.id() : "candidate",
                candidate.userId() != null ? candidate.userId() : "unknown",
                info != null ? nullToEmpty(info.name()) : "",
                nullToEmpty(candidate.summary()),
                mapExperiences(candidate.experiences()),
                mapEducation(candidate.education()),
                flattenSkills(candidate.skills()),
                candidate.certifications() != null ? candidate.certifications() : List.of(),
                mapLanguages(candidate.languages())
        );
    }

    public AiResumeRequest toAiRequest(Resume resume, PersonalInfo personalInfo) {
        return new AiResumeRequest(
                resume.id() != null ? resume.id() : "resume",
                resume.userId() != null ? resume.userId() : "unknown",
                personalInfo != null ? nullToEmpty(personalInfo.name()) : "",
                nullToEmpty(resume.summary()),
                mapExperiences(resume.experiences()),
                mapEducation(resume.education()),
                flattenSkills(resume.skills()),
                resume.certifications() != null ? resume.certifications() : List.of(),
                mapLanguages(resume.languages())
        );
    }

    public AiResumeRequest toAiRequest(ResumeVariantData data, String userId) {
        return new AiResumeRequest(
                "variant",
                userId != null ? userId : "unknown",
                "",
                data.summary(),
                mapExperiences(data.experiences()),
                mapEducation(data.education()),
                flattenSkills(data.skills()),
                data.certifications() != null ? data.certifications() : List.of(),
                mapLanguages(data.languages())
        );
    }

    public ResumeVariantData fromVariant(AiResumeRequest ai, ResumeVariantData original) {
        if (ai == null) return original;

        String summary = ai.professionalSummary() != null && !ai.professionalSummary().isBlank()
                ? ai.professionalSummary() : original.summary();

        Skills skills = buildSkillsFromList(ai.skills(), original.skills());

        List<Experience> experiences = ai.workExperiences() != null && !ai.workExperiences().isEmpty()
                ? buildExperiencesFromAi(ai.workExperiences(), original.experiences())
                : original.experiences();

        List<Education> education = ai.education() != null && !ai.education().isEmpty()
                ? buildEducationFromAi(ai.education())
                : original.education();

        List<String> certifications = ai.certifications() != null && !ai.certifications().isEmpty()
                ? ai.certifications() : original.certifications();

        return new ResumeVariantData(
                summary, skills, experiences,
                education, certifications,
                original.awards(), original.languages(), original.projects()
        );
    }

    private Skills buildSkillsFromList(List<String> aiSkills, Skills original) {
        if (aiSkills == null || aiSkills.isEmpty()) return original;
        List<String> soft = original != null && original.soft() != null ? original.soft() : List.of();
        return new Skills(aiSkills, soft);
    }

    private List<Experience> buildExperiencesFromAi(List<AiWorkExperienceRequest> aiExps,
                                                      List<Experience> originals) {
        List<Experience> result = new ArrayList<>();
        for (int i = 0; i < aiExps.size(); i++) {
            AiWorkExperienceRequest ai = aiExps.get(i);
            Experience orig = (originals != null && i < originals.size()) ? originals.get(i) : null;
            String[] start = splitDate(ai.startDate());
            String[] end = splitDate(ai.endDate());
            result.add(new Experience(
                    ai.company(),
                    ai.title(),
                    start[1], start[0],
                    end[1], end[0],
                    ai.description() != null ? ai.description() : (orig != null ? orig.description() : List.of()),
                    ai.technologies() != null ? ai.technologies() : (orig != null ? orig.technologies() : List.of())
            ));
        }
        return result;
    }

    private List<Education> buildEducationFromAi(List<AiEducationRequest> aiEdus) {
        return aiEdus.stream()
                .map(e -> new Education(
                        e.institution(),
                        e.degree(),
                        e.field(),
                        null,
                        null,
                        null,
                        e.graduationYear() != null ? String.valueOf(e.graduationYear()) : null
                ))
                .collect(Collectors.toList());
    }

    private String[] splitDate(String date) {
        // returns [year, month] — month may be null
        if (date == null || date.isBlank()) return new String[]{null, null};
        String[] parts = date.split("-");
        String year = parts[0].trim();
        String month = parts.length > 1 ? parts[1].trim() : null;
        return new String[]{year, month};
    }

    public ResumeVariantData applyOptimizations(ResumeVariantData original,
                                                List<AiOptimizedSection> sections) {
        if (sections == null || sections.isEmpty()) return original;

        Map<String, String> sectionMap = sections.stream()
                .filter(s -> s.section() != null && s.optimized() != null)
                .collect(Collectors.toMap(
                        s -> s.section().toLowerCase(),
                        AiOptimizedSection::optimized,
                        (a, b) -> a
                ));

        String summary = sectionMap.getOrDefault("summary", original.summary());
        Skills skills = buildSkills(sectionMap, original.skills());
        List<Experience> experiences = buildExperiences(original.experiences(), sectionMap);

        return new ResumeVariantData(
                summary, skills, experiences,
                original.education(), original.certifications(),
                original.awards(), original.languages(), original.projects()
        );
    }

    private List<AiWorkExperienceRequest> mapExperiences(List<Experience> experiences) {
        if (experiences == null) return List.of();
        return experiences.stream()
                .map(e -> new AiWorkExperienceRequest(
                        e.company(), e.role(),
                        formatDate(e.startYear(), e.startMonth()),
                        formatDate(e.endYear(), e.endMonth()),
                        e.description() != null ? e.description() : List.of(),
                        e.technologies() != null ? e.technologies() : List.of()
                ))
                .toList();
    }

    private List<AiEducationRequest> mapEducation(List<Education> education) {
        if (education == null) return List.of();
        return education.stream()
                .map(e -> new AiEducationRequest(
                        e.institution(), e.degree(), e.fieldOfStudy(), parseYear(e.endYear())
                ))
                .toList();
    }

    private List<String> flattenSkills(Skills skills) {
        if (skills == null) return List.of();
        return Stream.of(
                        skills.technical() != null ? skills.technical() : List.<String>of(),
                        skills.soft() != null ? skills.soft() : List.<String>of()
                )
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<String> mapLanguages(List<Language> languages) {
        if (languages == null) return List.of();
        return languages.stream()
                .map(l -> l.level() != null ? l.name() + " - " + l.level() : l.name())
                .toList();
    }

    private Skills buildSkills(Map<String, String> sectionMap, Skills original) {
        String optimized = sectionMap.get("skills");
        if (optimized == null || optimized.isBlank()) return original;

        List<String> parsed = Arrays.stream(optimized.split("[,\n]"))
                .map(String::trim)
                .map(s -> s.replaceAll("^[-•*]\\s*", ""))
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();

        if (parsed.isEmpty()) return original;
        List<String> soft = original != null && original.soft() != null ? original.soft() : List.of();
        return new Skills(parsed, soft);
    }

    private List<Experience> buildExperiences(List<Experience> originals,
                                               Map<String, String> sectionMap) {
        if (originals == null) return List.of();
        return originals.stream()
                .map(exp -> {
                    String key = findExperienceKey(exp.company(), sectionMap);
                    if (key == null) return exp;
                    List<String> bullets = parseBullets(sectionMap.get(key));
                    if (bullets.isEmpty()) return exp;
                    return new Experience(
                            exp.company(), exp.role(),
                            exp.startMonth(), exp.startYear(),
                            exp.endMonth(), exp.endYear(),
                            bullets, exp.technologies()
                    );
                })
                .toList();
    }

    private String findExperienceKey(String company, Map<String, String> sectionMap) {
        if (company == null) return null;
        String companyNorm = company.toLowerCase().replaceAll("[^a-z0-9]", "");
        return sectionMap.keySet().stream()
                .filter(k -> k.startsWith("experience"))
                .filter(k -> {
                    String kNorm = k.replace("experience_", "").replaceAll("[^a-z0-9]", "");
                    return kNorm.contains(companyNorm) || companyNorm.contains(kNorm);
                })
                .findFirst()
                .orElse(null);
    }

    private List<String> parseBullets(String text) {
        if (text == null || text.isBlank()) return List.of();
        return Arrays.stream(text.split("\n"))
                .map(String::trim)
                .map(s -> s.replaceAll("^[-•*]\\s*", ""))
                .filter(s -> !s.isBlank())
                .toList();
    }

    private String nullToEmpty(String value) {
        return value != null ? value : "";
    }

    private String formatDate(String year, String month) {
        if (year == null || year.isBlank()) return null;
        if (month == null || month.isBlank()) return year;
        return year + "-" + month;
    }

    private Integer parseYear(String year) {
        if (year == null || year.isBlank()) return null;
        try { return Integer.parseInt(year.trim()); } catch (NumberFormatException e) { return null; }
    }
}
