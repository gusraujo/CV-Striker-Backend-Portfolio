package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class NlpSectionSegmenter {

    private enum Section { NONE, SUMMARY, EXPERIENCE, EDUCATION, SKILLS, PROJECTS, CERTIFICATIONS, LANGUAGES }

    private static final Pattern SUMMARY_HEADER = Pattern.compile(
            "^(RESUMO|OBJETIVO|PERFIL|SOBRE|SUMMARY|OBJECTIVE|PROFILE|ABOUT)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern EXPERIENCE_HEADER = Pattern.compile(
            "^(EXPERI[EÊ]NCIA|EXPERI[EÊ]NCIA PROFISSIONAL|EXPERIENCE|WORK HISTORY|PROFESSIONAL EXPERIENCE)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern EDUCATION_HEADER = Pattern.compile(
            "^(EDUCA[CÇ][AÃ]O|FORMA[CÇ][AÃ]O|EDUCATION|ACADEMIC BACKGROUND)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern SKILLS_HEADER = Pattern.compile(
            "^(HABILIDADES|COMPET[EÊ]NCIAS|SKILLS|TECHNICAL SKILLS)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern PROJECTS_HEADER = Pattern.compile(
            "^(PROJETOS|PROJECTS|PORTFOLIO|PORTF[OÓ]LIO)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern CERTIFICATIONS_HEADER = Pattern.compile(
            "^(CERTIFICA[CÇ][ÕOOE]ES|CERTIFICATIONS)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern LANGUAGES_HEADER = Pattern.compile(
            "^(IDIOMAS|LANGUAGES)[\\s:;.]*$",
            Pattern.CASE_INSENSITIVE);

    // Matches a date range on a line — used to split individual jobs inside experience section
    private static final Pattern JOB_DATE_RANGE = Pattern.compile(
            "(?:jan|fev|mar|abr|mai|jun|jul|ago|set|out|nov|dez|" +
            "jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)\\.?\\s*\\d{4}" +
            "|\\d{4}\\s*(?:–|-|até|to)\\s*(?:\\d{4}|presente|atual|current|present)",
            Pattern.CASE_INSENSITIVE);

    // Fallback: detects any date-like token for experience block detection without headers
    private static final Pattern DATE_ANCHOR = Pattern.compile(
            "(?:jan|fev|mar|abr|mai|jun|jul|ago|set|out|nov|dez|" +
            "jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)\\.?\\s*\\d{4}" +
            "|\\d{4}\\s*(?:–|-|até|to)\\s*(?:\\d{4}|presente|atual|current|present)",
            Pattern.CASE_INSENSITIVE);

    public SegmentedResume segment(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return emptyWithRaw(rawText);
        }

        String[] lines = rawText.split("\\r?\\n");

        String summarySection = null;
        String skillsSection = null;
        String certificationsSection = null;
        String languagesSection = null;
        List<String> experienceBlocks = new ArrayList<>();
        List<String> educationBlocks = new ArrayList<>();
        List<String> projectBlocks = new ArrayList<>();

        Section currentSection = Section.NONE;
        StringBuilder currentBuffer = new StringBuilder();

        for (String line : lines) {
            String trimmed = line.trim();
            Section detected = detectHeader(trimmed);

            if (detected != null) {
                // Flush current buffer into the current section before switching
                SectionAccumulator acc = new SectionAccumulator(
                        summarySection, skillsSection, certificationsSection, languagesSection,
                        experienceBlocks, educationBlocks, projectBlocks);
                acc.flush(currentSection, currentBuffer.toString().trim());
                summarySection = acc.summarySection;
                skillsSection = acc.skillsSection;
                certificationsSection = acc.certificationsSection;
                languagesSection = acc.languagesSection;

                currentSection = detected;
                currentBuffer = new StringBuilder();
            } else {
                if (currentBuffer.length() > 0) currentBuffer.append("\n");
                currentBuffer.append(line);
            }
        }

        // Flush last section
        SectionAccumulator acc = new SectionAccumulator(
                summarySection, skillsSection, certificationsSection, languagesSection,
                experienceBlocks, educationBlocks, projectBlocks);
        acc.flush(currentSection, currentBuffer.toString().trim());
        summarySection = acc.summarySection;
        skillsSection = acc.skillsSection;
        certificationsSection = acc.certificationsSection;
        languagesSection = acc.languagesSection;

        // Fallback: if experience blocks are still empty, try date-anchored detection
        if (experienceBlocks.isEmpty()) {
            experienceBlocks.addAll(detectExperienceByDateAnchors(rawText));
        }

        int populated = countPopulated(summarySection, experienceBlocks, educationBlocks,
                skillsSection, projectBlocks, certificationsSection, languagesSection);

        if (populated < 2) {
            return emptyWithRaw(rawText);
        }

        return new SegmentedResume(summarySection, experienceBlocks, educationBlocks,
                skillsSection, projectBlocks, certificationsSection, languagesSection, rawText);
    }

    private Section detectHeader(String trimmedLine) {
        if (SUMMARY_HEADER.matcher(trimmedLine).matches()) return Section.SUMMARY;
        if (EXPERIENCE_HEADER.matcher(trimmedLine).matches()) return Section.EXPERIENCE;
        if (EDUCATION_HEADER.matcher(trimmedLine).matches()) return Section.EDUCATION;
        if (SKILLS_HEADER.matcher(trimmedLine).matches()) return Section.SKILLS;
        if (PROJECTS_HEADER.matcher(trimmedLine).matches()) return Section.PROJECTS;
        if (CERTIFICATIONS_HEADER.matcher(trimmedLine).matches()) return Section.CERTIFICATIONS;
        if (LANGUAGES_HEADER.matcher(trimmedLine).matches()) return Section.LANGUAGES;
        return null;
    }

    private List<String> splitExperienceIntoBlocks(String sectionText) {
        List<String> blocks = new ArrayList<>();
        if (sectionText == null || sectionText.isBlank()) return blocks;

        String[] lines = sectionText.split("\\r?\\n");
        StringBuilder current = new StringBuilder();

        for (String line : lines) {
            // A line with a date range and non-empty buffer means a new job starts
            if (JOB_DATE_RANGE.matcher(line).find() && current.length() > 0) {
                String block = current.toString().trim();
                if (!block.isBlank()) blocks.add(block);
                current = new StringBuilder();
            }
            if (current.length() > 0) current.append("\n");
            current.append(line);
        }
        String last = current.toString().trim();
        if (!last.isBlank()) blocks.add(last);

        if (blocks.isEmpty() && !sectionText.isBlank()) {
            blocks.add(sectionText.trim());
        }
        return blocks;
    }

    private List<String> detectExperienceByDateAnchors(String rawText) {
        List<String> blocks = new ArrayList<>();
        String[] lines = rawText.split("\\r?\\n");
        StringBuilder current = new StringBuilder();
        boolean capturing = false;

        for (String line : lines) {
            if (DATE_ANCHOR.matcher(line).find()) {
                if (capturing && current.length() > 0) {
                    blocks.add(current.toString().trim());
                    current = new StringBuilder();
                }
                capturing = true;
            }
            if (capturing) {
                if (current.length() > 0) current.append("\n");
                current.append(line);
            }
        }
        if (capturing && current.length() > 0) {
            blocks.add(current.toString().trim());
        }
        return blocks;
    }

    private int countPopulated(String summarySection, List<String> experienceBlocks,
                                List<String> educationBlocks, String skillsSection,
                                List<String> projectBlocks, String certificationsSection,
                                String languagesSection) {
        int count = 0;
        if (summarySection != null && !summarySection.isBlank()) count++;
        if (!experienceBlocks.isEmpty()) count++;
        if (!educationBlocks.isEmpty()) count++;
        if (skillsSection != null && !skillsSection.isBlank()) count++;
        if (!projectBlocks.isEmpty()) count++;
        if (certificationsSection != null && !certificationsSection.isBlank()) count++;
        if (languagesSection != null && !languagesSection.isBlank()) count++;
        return count;
    }

    private SegmentedResume emptyWithRaw(String rawText) {
        return new SegmentedResume(null, List.of(), List.of(), null, List.of(), null, null, rawText);
    }

    // Mutable accumulator to carry state out of flush calls without returning multiple values
    private class SectionAccumulator {
        String summarySection;
        String skillsSection;
        String certificationsSection;
        String languagesSection;
        final List<String> experienceBlocks;
        final List<String> educationBlocks;
        final List<String> projectBlocks;

        SectionAccumulator(String summarySection, String skillsSection, String certificationsSection,
                           String languagesSection, List<String> experienceBlocks,
                           List<String> educationBlocks, List<String> projectBlocks) {
            this.summarySection = summarySection;
            this.skillsSection = skillsSection;
            this.certificationsSection = certificationsSection;
            this.languagesSection = languagesSection;
            this.experienceBlocks = experienceBlocks;
            this.educationBlocks = educationBlocks;
            this.projectBlocks = projectBlocks;
        }

        void flush(Section section, String content) {
            if (content.isBlank()) return;
            switch (section) {
                case SUMMARY -> { if (summarySection == null) summarySection = content; }
                case EXPERIENCE -> experienceBlocks.addAll(splitExperienceIntoBlocks(content));
                case EDUCATION -> educationBlocks.add(content);
                case SKILLS -> { if (skillsSection == null) skillsSection = content; }
                case PROJECTS -> projectBlocks.add(content);
                case CERTIFICATIONS -> { if (certificationsSection == null) certificationsSection = content; }
                case LANGUAGES -> { if (languagesSection == null) languagesSection = content; }
                case NONE -> { /* discard pre-header content */ }
            }
        }
    }
}
