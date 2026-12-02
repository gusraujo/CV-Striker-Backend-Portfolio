package com.gusgraujo.atsoptimizer.infrastructure.analysis.nlp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class ExperienceDurationCalculator {

    public record ExperienceSummary(int totalMonths, int totalYears, List<EmploymentGap> gaps) {}

    public record EmploymentGap(YearMonth start, YearMonth end, int durationMonths) {}

    // Captures: (month? year) separator (month? year | presente/atual/current/present)
    private static final Pattern DATE_RANGE = Pattern.compile(
            "(?:" +
            // Optional month name (PT-BR or EN) followed by year
            "(?:(jan(?:eiro)?|fev(?:ereiro)?|mar(?:ço|co)?|abr(?:il)?|mai(?:o)?|jun(?:ho)?|" +
            "jul(?:ho)?|ago(?:sto)?|set(?:embro)?|out(?:ubro)?|nov(?:embro)?|dez(?:embro)?|" +
            "jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|" +
            "aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)" +
            "\\.?\\s*)??" +
            "(\\d{4})" +
            ")" +
            // Separator
            "\\s*(?:–|-|até|to)\\s*" +
            // End date: (optional month) year OR present keyword
            "(?:" +
            "(?:(jan(?:eiro)?|fev(?:ereiro)?|mar(?:ço|co)?|abr(?:il)?|mai(?:o)?|jun(?:ho)?|" +
            "jul(?:ho)?|ago(?:sto)?|set(?:embro)?|out(?:ubro)?|nov(?:embro)?|dez(?:embro)?|" +
            "jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|" +
            "aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)" +
            "\\.?\\s*)?" +
            "(\\d{4})" +
            "|" +
            "(presente|atual|current|present)" +
            ")",
            Pattern.CASE_INSENSITIVE);

    // Also match standalone "month year" format with optional just-year
    private static final Pattern SINGLE_DATE = Pattern.compile(
            "(?:(jan(?:eiro)?|fev(?:ereiro)?|mar(?:ço|co)?|abr(?:il)?|mai(?:o)?|jun(?:ho)?|" +
            "jul(?:ho)?|ago(?:sto)?|set(?:embro)?|out(?:ubro)?|nov(?:embro)?|dez(?:embro)?|" +
            "jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|" +
            "aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)" +
            "\\.?\\s*)?" +
            "(\\d{4})",
            Pattern.CASE_INSENSITIVE);

    public ExperienceSummary calculate(String text) {
        if (text == null || text.isBlank()) {
            return new ExperienceSummary(0, 0, List.of());
        }

        List<YearMonth[]> periods = extractPeriods(text);
        if (periods.isEmpty()) {
            log.warn("ExperienceDurationCalculator: no date ranges found. Text sample: [{}]",
                    text.substring(0, Math.min(300, text.length())));
            return new ExperienceSummary(0, 0, List.of());
        }
        log.debug("ExperienceDurationCalculator: found {} period(s)", periods.size());

        // Sort periods by start date
        periods.sort((a, b) -> a[0].compareTo(b[0]));

        // Merge overlapping periods and count total months
        List<YearMonth[]> merged = mergePeriods(periods);
        int totalMonths = merged.stream()
                .mapToInt(p -> (int) p[0].until(p[1], java.time.temporal.ChronoUnit.MONTHS))
                .sum();

        // Detect gaps > 6 months between merged periods
        List<EmploymentGap> gaps = detectGaps(merged);

        return new ExperienceSummary(totalMonths, totalMonths / 12, gaps);
    }

    private List<YearMonth[]> extractPeriods(String text) {
        List<YearMonth[]> periods = new ArrayList<>();
        Matcher m = DATE_RANGE.matcher(text);

        while (m.find()) {
            String startMonth = m.group(1);
            String startYear = m.group(2);
            String endMonth = m.group(3);
            String endYear = m.group(4);
            String presentKeyword = m.group(5);

            YearMonth start = parseYearMonth(startMonth, startYear);
            YearMonth end;

            if (presentKeyword != null) {
                end = YearMonth.now();
            } else {
                end = parseYearMonth(endMonth, endYear);
            }

            if (start != null && end != null && !end.isBefore(start)) {
                periods.add(new YearMonth[]{start, end});
            }
        }
        return periods;
    }

    private YearMonth parseYearMonth(String monthName, String yearStr) {
        if (yearStr == null) return null;
        try {
            int year = Integer.parseInt(yearStr.trim());
            int month = monthName != null ? parseMonth(monthName.trim()) : 1;
            return YearMonth.of(year, month);
        } catch (Exception e) {
            return null;
        }
    }

    private int parseMonth(String name) {
        return switch (name.toLowerCase().replaceAll("[^a-záéíóúãõâêîôûç]", "").substring(0, Math.min(3, name.length()))) {
            case "jan" -> 1;
            case "fev", "feb" -> 2;
            case "mar" -> 3;
            case "abr", "apr" -> 4;
            case "mai", "may" -> 5;
            case "jun" -> 6;
            case "jul" -> 7;
            case "ago", "aug" -> 8;
            case "set", "sep" -> 9;
            case "out", "oct" -> 10;
            case "nov" -> 11;
            case "dez", "dec" -> 12;
            default -> 1;
        };
    }

    private List<YearMonth[]> mergePeriods(List<YearMonth[]> sorted) {
        List<YearMonth[]> merged = new ArrayList<>();
        YearMonth[] current = sorted.get(0).clone();

        for (int i = 1; i < sorted.size(); i++) {
            YearMonth[] next = sorted.get(i);
            if (!next[0].isAfter(current[1])) {
                // Overlap — extend end if needed
                if (next[1].isAfter(current[1])) {
                    current[1] = next[1];
                }
            } else {
                merged.add(current);
                current = next.clone();
            }
        }
        merged.add(current);
        return merged;
    }

    private List<EmploymentGap> detectGaps(List<YearMonth[]> mergedPeriods) {
        List<EmploymentGap> gaps = new ArrayList<>();
        for (int i = 1; i < mergedPeriods.size(); i++) {
            YearMonth prevEnd = mergedPeriods.get(i - 1)[1];
            YearMonth nextStart = mergedPeriods.get(i)[0];
            int gapMonths = (int) prevEnd.until(nextStart, java.time.temporal.ChronoUnit.MONTHS);
            if (gapMonths > 6) {
                gaps.add(new EmploymentGap(prevEnd, nextStart, gapMonths));
            }
        }
        return gaps;
    }
}
