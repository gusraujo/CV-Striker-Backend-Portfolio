package com.gusgraujo.atsoptimizer.infrastructure.analysis;

import com.gusgraujo.atsoptimizer.domain.resume.Resume;
import org.springframework.stereotype.Component;

@Component
public class ResumeTextAssembler {

    public String toSearchableText(Resume resume) {
        StringBuilder sb = new StringBuilder();

        if (resume.summary() != null) {
            sb.append(resume.summary()).append(" ");
        }
        if (resume.skills() != null) {
            if (resume.skills().technical() != null) {
                resume.skills().technical().forEach(skill -> sb.append(skill).append(" "));
            }
            if (resume.skills().soft() != null) {
                resume.skills().soft().forEach(skill -> sb.append(skill).append(" "));
            }
        }
        if (resume.certifications() != null) {
            resume.certifications().forEach(certification -> sb.append(certification).append(" "));
        }
        if (resume.languages() != null) {
            resume.languages().forEach(language -> sb.append(language.name()).append(" "));
        }
        if (resume.experiences() != null) {
            for (var exp : resume.experiences()) {
                if (exp.role() != null) sb.append(exp.role()).append(" ");
                if (exp.company() != null) sb.append(exp.company()).append(" ");
                // Format dates so ExperienceDurationCalculator regex can match them
                if (exp.startYear() != null && !exp.startYear().isBlank()) {
                    String startPart = formatDatePart(exp.startMonth(), exp.startYear());
                    String endPart = (exp.endYear() != null && !exp.endYear().isBlank())
                            ? formatDatePart(exp.endMonth(), exp.endYear())
                            : "present";
                    sb.append(startPart).append(" – ").append(endPart).append(" ");
                }
                if (exp.description() != null) {
                    exp.description().forEach(d -> sb.append(d).append(" "));
                }
            }
        }
        if (resume.projects() != null) {
            for (var proj : resume.projects()) {
                if (proj.name() != null) sb.append(proj.name()).append(" ");
                if (proj.description() != null) sb.append(proj.description()).append(" ");
                if (proj.technologies() != null) {
                    proj.technologies().forEach(t -> sb.append(t).append(" "));
                }
            }
        }

        return sb.toString().trim();
    }

    public String toLinkedInProfileText(Resume resume) {
        StringBuilder sb = new StringBuilder();

        if (resume.summary() != null && !resume.summary().isBlank()) {
            sb.append("SOBRE\n").append(resume.summary()).append("\n\n");
        }

        if (resume.skills() != null) {
            sb.append("COMPETÊNCIAS\n");
            if (resume.skills().technical() != null && !resume.skills().technical().isEmpty()) {
                sb.append("Técnicas: ").append(String.join(", ", resume.skills().technical())).append("\n");
            }
            if (resume.skills().soft() != null && !resume.skills().soft().isEmpty()) {
                sb.append("Comportamentais: ").append(String.join(", ", resume.skills().soft())).append("\n");
            }
            sb.append("\n");
        }

        if (resume.experiences() != null && !resume.experiences().isEmpty()) {
            sb.append("EXPERIÊNCIA\n");
            for (var exp : resume.experiences()) {
                if (exp.role() != null) sb.append(exp.role());
                if (exp.company() != null) sb.append(" | ").append(exp.company());
                if (exp.startYear() != null) {
                    sb.append(" | ").append(formatDatePart(exp.startMonth(), exp.startYear()));
                    sb.append(" – ");
                    sb.append(exp.endYear() != null && !exp.endYear().isBlank()
                            ? formatDatePart(exp.endMonth(), exp.endYear()) : "atual");
                }
                sb.append("\n");
                if (exp.description() != null) {
                    exp.description().forEach(d -> sb.append("• ").append(d).append("\n"));
                }
                sb.append("\n");
            }
        }

        if (resume.education() != null && !resume.education().isEmpty()) {
            sb.append("FORMAÇÃO\n");
            for (var edu : resume.education()) {
                if (edu.institution() != null) sb.append(edu.institution());
                if (edu.degree() != null) sb.append(" | ").append(edu.degree());
                if (edu.fieldOfStudy() != null) sb.append(" em ").append(edu.fieldOfStudy());
                if (edu.startYear() != null) {
                    sb.append(" | ").append(formatDatePart(edu.startMonth(), edu.startYear()));
                    if (edu.endYear() != null && !edu.endYear().isBlank()) {
                        sb.append(" – ").append(formatDatePart(edu.endMonth(), edu.endYear()));
                    }
                }
                sb.append("\n");
            }
            sb.append("\n");
        }

        if (resume.certifications() != null && !resume.certifications().isEmpty()) {
            sb.append("CERTIFICAÇÕES\n");
            resume.certifications().forEach(c -> sb.append("• ").append(c).append("\n"));
            sb.append("\n");
        }

        if (resume.projects() != null && !resume.projects().isEmpty()) {
            sb.append("PROJETOS\n");
            for (var proj : resume.projects()) {
                if (proj.name() != null) sb.append(proj.name()).append("\n");
                if (proj.description() != null) sb.append(proj.description()).append("\n");
                if (proj.technologies() != null && !proj.technologies().isEmpty()) {
                    sb.append("Tecnologias: ").append(String.join(", ", proj.technologies())).append("\n");
                }
                sb.append("\n");
            }
        }

        if (resume.languages() != null && !resume.languages().isEmpty()) {
            sb.append("IDIOMAS\n");
            resume.languages().forEach(l -> {
                sb.append(l.name());
                if (l.level() != null) sb.append(" – ").append(l.level());
                sb.append("\n");
            });
        }

        return sb.toString().trim();
    }

    private String formatDatePart(String month, String year) {
        if (month == null || month.isBlank()) return year;
        return monthNumberToName(month) + " " + year;
    }

    private String monthNumberToName(String monthNum) {
        return switch (monthNum.trim()) {
            case "01" -> "Jan";
            case "02" -> "Feb";
            case "03" -> "Mar";
            case "04" -> "Apr";
            case "05" -> "May";
            case "06" -> "Jun";
            case "07" -> "Jul";
            case "08" -> "Aug";
            case "09" -> "Sep";
            case "10" -> "Oct";
            case "11" -> "Nov";
            case "12" -> "Dec";
            default -> monthNum;
        };
    }
}
