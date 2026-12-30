# GradePath

A GPA calculator that turns a university result sheet into a verified academic record and helps students plan their next semester.

## First release

Start with one university, one degree programme and one text-based result PDF layout. Keep manual entry available throughout. A student should be able to answer three questions in one session.

1. What is my GPA, and which courses count?
2. Did the app read my results correctly?
3. What grades would put my target within reach?

### Student journey

1. **Import** — Drop a PDF or enter courses manually. Show the supported format and explain how the file is handled. Let the student choose the semester if the document omits it.
2. **Review** — Show the original page alongside editable rows for semester, course code, title, credits and grade. On mobile, switch between the page and the table. Highlight missing credits, unknown grades, potential repeats and duplicate rows. Allow adding a missed course or excluding a non-course row with a reason.
3. **Confirm** — Show how many rows were detected, which will count and which need attention. Block final calculation for unresolved entries. Reimporting the same semester should offer a comparison before making changes.
4. **Explore** — Display semester GPA, cumulative GPA, counted credits and a breakdown of grade points per course. Let students expand the calculation. If the sheet prints a GPA, flag any mismatch and explain when previous semesters are missing.
5. **Plan** — Enter a target cumulative GPA and remaining credits. Show the average needed and let students try different grades in a separate scenario. Never overwrite confirmed results with predictions.

### Example dashboard

Illustrative data on a 4.0 scale, assuming ordinary credit weighting.

> **Cumulative GPA 3.20** across 60 counted credits
>
> **Goal 3.30** after 15 more credits
>
> You need a **3.70 average** next semester.
>
> [Try different grades] [View calculation]

## Calculation rules

Confirm the university's grade scale, rounding, excluded courses, failed attempts, repeat policy and any year weighting before treating a result as official. Keep the policy version with each calculation. For a standard credit-weighted policy use the following formulas.

- Course quality points = credits × grade points.
- GPA = total included quality points ÷ total included credits.
- Required average = (target GPA × (current credits + new credits) − current quality points) ÷ new credits.

Use unrounded totals for cumulative GPA and projections. Apply the institution's rounding rule at the required stage. Show an unavailable state for zero counted credits. Require positive new credits for a forecast. If the required average exceeds the scale, show the highest reachable GPA. If a repeat replaces an old attempt, recalculate the affected totals before forecasting.

## Features worth adding

| Feature | Student benefit | Priority |
| --- | --- | --- |
| Grade simulator | Move a course from B to A and see the exact change in cumulative GPA. | First release |
| Credit impact ranking | See which upcoming courses have the largest effect for the same grade improvement. | Next |
| Semester timeline | Compare semester and cumulative GPAs with an accessible table alongside the chart. | Next |
| Repeat planner | Compare a retake with a new course using the confirmed repeat policy. | Next |
| Shareable summary | Export a clean report with names and student IDs hidden by default. | Next |
| Degree progress | Track compulsory modules, electives and credits still needed against a verified curriculum. | Later |
| Scanned sheets | Add OCR with row-by-row review if real result sheets require it. | Based on samples |

## Suggested implementation

Use a responsive React and TypeScript interface. Start with PDF.js in the browser for preview and text extraction. Group text by page position and column headings, then map it to course rows using a parser for the supported layout. Keep page references so students can check each row. If extraction fails, show a clear explanation and offer manual entry. Never assume a missing grade is a fail or guess missing credits.

Use a Spring Boot REST API for validation, grading policies and calculations. Keep the GPA engine in plain Java with BigDecimal and test it independently of HTTP. Controllers accept course attempts and a policy identifier. The service resolves grade points from the policy and returns totals, per-course contributions and exclusion reasons. Use the same engine for projections.

| Endpoint | Purpose |
| --- | --- |
| GET /api/grading-policies | List supported scales and rules for review. |
| POST /api/gpa/calculate | Validate attempts and return semester and cumulative results. |
| POST /api/gpa/project | Compare confirmed results with proposed courses and a target. |

Keep the first version session-only. Explain that refreshing clears the record and offer a local JSON export and reimport for repeat visits. Validate imported JSON like manual input. Keep the original PDF in the browser, limit file size and page count, send only calculation fields to the API and avoid logging academic records. Add PostgreSQL and authenticated accounts when cross-device history is needed.

## Build order and acceptance checks

1. **Verify the inputs.** Collect a redacted sample PDF and the applicable grading handbook. Check whether the PDF contains selectable text, credits, semester labels and repeat indicators. If credits are absent, support manual entry or a verified course catalogue.
2. **Build the calculator.** Implement manual entry and the Java engine. Test that 3 credits at 4.0 and 1 credit at 2.0 produce 3.50. Cover unequal semester loads, zero credits, invalid grades, exclusions, repeats and rounding with JUnit.
3. **Add PDF review.** Test with anonymized fixtures for wrapped titles, repeated page headers, missing fields, duplicate imports and unsupported scans. Confirm that correcting a row updates totals and an unresolved row cannot silently change GPA.
4. **Add planning.** Verify the dashboard example, impossible targets and zero future credits. Test that scenario edits leave the confirmed record intact.
5. **Verify the full flow.** Import a sample, correct an error, calculate, export, reload and restore. Compare every included attempt and the final result with an independently calculated example. Check mobile layout and keyboard navigation.

## Inputs needed from the first university

- One representative result PDF with personal details, barcodes and QR codes removed. Preserve column positions, course codes, grades and credits.
- The university, degree programme, intake year and applicable grading rules.
- Whether a single sheet covers one semester or the full academic history.
