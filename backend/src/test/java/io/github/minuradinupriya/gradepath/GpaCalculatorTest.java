package io.github.minuradinupriya.gradepath;

import io.github.minuradinupriya.gradepath.GpaCalculator.Course;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GpaCalculatorTest {
    private final GpaCalculator calculator = new GpaCalculator();

    @Test
    void weightsByCreditsAcrossUnequalSemesters() {
        var report = calculator.calculate(List.of(
                new Course("S1", "CS101", BigDecimal.valueOf(3), "A"),
                new Course("S1", "CS102", BigDecimal.ONE, "C"),
                new Course("S2", "CS201", BigDecimal.valueOf(6), "B")));

        assertEquals(new BigDecimal("12"), report.courses().get(0).qualityPoints());
        assertEquals(new BigDecimal("3.50"), report.semesters().get("S1").gpa().orElseThrow());
        assertEquals(new BigDecimal("3.00"), report.semesters().get("S2").gpa().orElseThrow());
        assertEquals(BigDecimal.TEN, report.cumulative().countedCredits());
        assertEquals(new BigDecimal("32"), report.cumulative().qualityPoints());
        assertEquals(new BigDecimal("3.20"), report.cumulative().gpa().orElseThrow());
    }

    @Test
    void distinguishesFailureFromAnExcludedPass() {
        var report = calculator.calculate(List.of(
                new Course("S1", "CS101", BigDecimal.ONE, "P"),
                new Course("S2", "CS201", BigDecimal.ONE, "F")));

        assertTrue(report.courses().get(0).exclusion().isPresent());
        assertTrue(report.semesters().get("S1").gpa().isEmpty());
        assertEquals(BigDecimal.ONE, report.cumulative().countedCredits());
        assertEquals(new BigDecimal("0.00"), report.cumulative().gpa().orElseThrow());
    }

    @Test
    void roundsOnlyTheFinalQuotient() {
        var report = calculator.calculate(List.of(
                new Course("S1", "A1", new BigDecimal("0.5"), "D"),
                new Course("S1", "A2", BigDecimal.ONE, "F"),
                new Course("S2", "B1", new BigDecimal("2.5"), "F")));
        assertEquals(new BigDecimal("0.33"), report.semesters().get("S1").gpa().orElseThrow());
        assertEquals(new BigDecimal("0.13"), report.cumulative().gpa().orElseThrow());
    }

    @Test
    void emptyRecordHasNoGpa() {
        assertTrue(calculator.calculate(List.of()).cumulative().gpa().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"S1", "S2"})
    void rejectsDuplicatesAndUnresolvedRepeats(String semester) {
        var courses = List.of(new Course("S1", "CS101", BigDecimal.ONE, "F"),
                new Course(semester, " cs101 ", BigDecimal.ONE, "A"));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(courses));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidCredits(int credits) {
        assertThrows(IllegalArgumentException.class,
                () -> new Course("S1", "CS101", BigDecimal.valueOf(credits), "A"));
    }

    @Test
    void rejectsUnknownGrade() {
        var course = new Course("S1", "CS101", BigDecimal.ONE, "X");
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(List.of(course)));
    }
}
