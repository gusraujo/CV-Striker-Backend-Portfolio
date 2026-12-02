package com.gusgraujo.atsoptimizer.application.service;

import com.gusgraujo.atsoptimizer.domain.candidate.Education;
import com.gusgraujo.atsoptimizer.domain.candidate.Experience;
import com.gusgraujo.atsoptimizer.domain.candidate.Language;
import com.gusgraujo.atsoptimizer.domain.candidate.Project;
import com.gusgraujo.atsoptimizer.domain.candidate.ResumeVariantData;
import com.gusgraujo.atsoptimizer.domain.candidate.Skills;

import java.util.List;
import java.util.function.Function;

public final class ResumeVariantMarkdownSanitizer {

    private ResumeVariantMarkdownSanitizer() {}

    public static ResumeVariantData sanitize(ResumeVariantData data) {
        if (data == null) {
            return null;
        }

        return new ResumeVariantData(
                clean(data.summary()),
                sanitize(data.skills()),
                map(data.experiences(), ResumeVariantMarkdownSanitizer::sanitize),
                map(data.education(), ResumeVariantMarkdownSanitizer::sanitize),
                map(data.certifications(), ResumeVariantMarkdownSanitizer::clean),
                map(data.awards(), ResumeVariantMarkdownSanitizer::clean),
                map(data.languages(), ResumeVariantMarkdownSanitizer::sanitize),
                map(data.projects(), ResumeVariantMarkdownSanitizer::sanitize)
        );
    }

    private static Skills sanitize(Skills skills) {
        if (skills == null) {
            return null;
        }

        return new Skills(
                map(skills.technical(), ResumeVariantMarkdownSanitizer::clean),
                map(skills.soft(), ResumeVariantMarkdownSanitizer::clean)
        );
    }

    private static Experience sanitize(Experience experience) {
        if (experience == null) {
            return null;
        }

        return new Experience(
                clean(experience.company()),
                clean(experience.role()),
                clean(experience.startMonth()),
                clean(experience.startYear()),
                clean(experience.endMonth()),
                clean(experience.endYear()),
                map(experience.description(), ResumeVariantMarkdownSanitizer::clean),
                map(experience.technologies(), ResumeVariantMarkdownSanitizer::clean)
        );
    }

    private static Education sanitize(Education education) {
        if (education == null) {
            return null;
        }

        return new Education(
                clean(education.institution()),
                clean(education.degree()),
                clean(education.fieldOfStudy()),
                clean(education.startMonth()),
                clean(education.startYear()),
                clean(education.endMonth()),
                clean(education.endYear())
        );
    }

    private static Language sanitize(Language language) {
        if (language == null) {
            return null;
        }

        return new Language(clean(language.name()), clean(language.level()));
    }

    private static Project sanitize(Project project) {
        if (project == null) {
            return null;
        }

        return new Project(
                clean(project.name()),
                clean(project.description()),
                map(project.technologies(), ResumeVariantMarkdownSanitizer::clean)
        );
    }

    private static String clean(String value) {
        if (value == null) {
            return null;
        }

        return value
                .replace("**", "")
                .replace("__", "")
                .replace("`", "");
    }

    private static <T, R> List<R> map(List<T> values, Function<T, R> mapper) {
        if (values == null) {
            return null;
        }

        return values.stream().map(mapper).toList();
    }
}
