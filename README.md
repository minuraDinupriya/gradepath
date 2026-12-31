# GradePath

GradePath is a planned GPA calculator for students who want to import university results, verify each course and explore how future grades could affect their cumulative GPA.

## Project status

The first implementation is a Java library for semester and cumulative GPA. The web interface, REST API and PDF import are planned. See the [project plan](PROJECT_PLAN.md) for the full workflow.

## Build and test

Use Maven 3.9 and JDK 17 or newer. Check the Java version reported by Maven and run the following from the repository root.

```sh
mvn -version
mvn -f backend/pom.xml verify
```

## Example grading rules

The calculator uses a synthetic scale pending confirmation of university rules. A, B, C, D and F earn 4, 3, 2, 1 and 0 points respectively. P is excluded. Unknown grades and repeated course codes require resolution before calculation.

| Semester | Courses | Quality points | Counted credits | GPA |
| --- | --- | ---: | ---: | ---: |
| S1 | 3 credits of A and 1 of C | 14 | 4 | 3.50 |
| S2 | 6 credits of B | 18 | 6 | 3.00 |
| Overall | All three courses | 32 | 10 | 3.20 |

The calculator divides total quality points by counted credits and rounds half up to two decimal places. With no counted credits the GPA is unavailable.

## First milestone

Confirm one university's grading policy and build a tested calculator with manual course entry. Use the same calculation engine for reviewed PDF imports and future grade scenarios.

## Working with academic records

Keep real transcripts, screenshots and exported records out of Git and public issues. Use synthetic data for examples and tests.
