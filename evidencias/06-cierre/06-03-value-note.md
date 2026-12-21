# Value gained — facts only

No time savings or productivity metrics are claimed; they were not measured.

**Defects caught before any code was written**
- The AI's critical review of its own first design (Interaction 2) found 7 issues (C1–C7). Examples: a catch-all exception handler that would have turned 415/405/404 responses into 500, and `trim()` missing Unicode whitespace.

**Defects caught during implementation and review**
- Jackson accepts numeric enum values by position by default (`"status": 1` → `IN_PROGRESS`). Found while implementing (Interaction 3) and blocked with one configuration line.
- Human review of the generated code found that the `Location` header copied query parameters. Fixed by hand (commit `e718559`).

**Test coverage**
- 31 test executions (26 web-layer, 5 service) covering every case in the validation plan, plus boundaries, NBSP handling, malformed JSON and unsupported media type.
- A deliberate fault check proved that the test guarding the human correction fails when the defect is reintroduced (1 of 31 failed, for the right reason).

**Consistency and repeatability**
- Every stage followed the same pattern: AI proposal → human decision → recorded evidence.
- The git history separates unedited AI output (`554dcb7`, `4d8f398`) from human corrections (`e718559`).
- The process was turned into a reusable checklist with stop conditions and AI boundaries (`05-checklist-reutilizable/05-03-checklist-spring-boot-endpoints.md`).

**Process lessons recorded**
- Use a unique log file name for each test run (one failure log was overwritten).
- Use `mvn clean test` for evidence runs to avoid stale compiled classes.
