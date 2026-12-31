package io.github.minuradinupriya.gradepath;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Synthetic four-point scale for development until a university policy is confirmed. */
public final class GpaCalculator {
    private static final Map<String, Integer> POINTS = Map.of(
            "A", 4, "B", 3, "C", 2, "D", 1, "F", 0);

    public record Course(String semester, String code, BigDecimal credits, String grade) {
        public Course {
            semester = required(semester, "Semester");
            code = required(code, "Course code").toUpperCase(Locale.ROOT);
            grade = required(grade, "Grade").toUpperCase(Locale.ROOT);
            if (credits == null || credits.signum() <= 0) {
                throw new IllegalArgumentException("Credits must be positive");
            }
        }

        private static String required(String value, String field) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(field + " is required");
            }
            return value.strip();
        }
    }

    public record Contribution(Course course, BigDecimal qualityPoints, Optional<String> exclusion) {}

    public record Summary(BigDecimal countedCredits, BigDecimal qualityPoints) {
        public Optional<BigDecimal> gpa() {
            return countedCredits.signum() == 0 ? Optional.empty()
                    : Optional.of(qualityPoints.divide(countedCredits, 2, RoundingMode.HALF_UP));
        }
    }

    public record Report(List<Contribution> courses, Map<String, Summary> semesters, Summary cumulative) {}

    public Report calculate(List<Course> courses) {
        var codes = new HashSet<String>();
        var contributions = new ArrayList<Contribution>();
        for (Course course : courses) {
            if (!codes.add(course.code())) {
                throw new IllegalArgumentException("Resolve duplicate or repeated course " + course.code());
            }
            contributions.add(evaluate(course));
        }

        var semesters = contributions.stream().collect(Collectors.groupingBy(
                row -> row.course().semester(), LinkedHashMap::new,
                Collectors.collectingAndThen(Collectors.toList(), GpaCalculator::summarize)));
        // Sum the original rows so semester rounding never affects the cumulative GPA.
        return new Report(List.copyOf(contributions), java.util.Collections.unmodifiableMap(semesters),
                summarize(contributions));
    }

    private static Contribution evaluate(Course course) {
        if (course.grade().equals("P")) {
            return new Contribution(course, BigDecimal.ZERO, Optional.of("Pass without grade points"));
        }
        Integer points = POINTS.get(course.grade());
        if (points == null) {
            throw new IllegalArgumentException("Unknown grade for " + course.code());
        }
        return new Contribution(course, course.credits().multiply(BigDecimal.valueOf(points)), Optional.empty());
    }

    private static Summary summarize(List<Contribution> rows) {
        BigDecimal credits = BigDecimal.ZERO;
        BigDecimal points = BigDecimal.ZERO;
        for (Contribution row : rows) {
            if (row.exclusion().isEmpty()) {
                credits = credits.add(row.course().credits());
                points = points.add(row.qualityPoints());
            }
        }
        return new Summary(credits, points);
    }
}
