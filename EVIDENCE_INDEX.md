# AI Fluency Level 4 — Evidence Pack: AI-assisted backend development workflow

Personal practice exercise. Synthetic data only: no client data, credentials or proprietary code.
Project: Task Management API — Java 17 target (JDK 21), Spring Boot 3.5.16, Spring Web, Validation, Data JPA, H2, JUnit 5.

## Submission summary

This evidence pack documents an iterative AI-assisted backend development workflow on a small Java/Spring Boot task-management API (create-task slice). AI was used for requirement analysis, design exploration, a critical review of its own design, implementation drafting, test generation, analysis of real test output, and a reusable workflow checklist. The developer made every decision: answering open requirements, rejecting an AI recommendation (unknown JSON fields are rejected rather than ignored), accepting design corrections conditionally, correcting the generated code by hand, running every build and test locally, injecting a deliberate fault to prove a test can fail, and accepting the final result.

Results from real execution: **31 tests, 0 failures** in the final run (`evidencias/logs/04-test-run-final.txt`). The deliberate fault check produced 1 expected failure, which cleared after the fix was restored. The git history separates unedited AI output from human corrections.

## Evidence map (evidence pack section 2)

| Dimension | Where to find it |
|---|---|
| **Interaction**: requirements → design → implementation → review | Screenshots of the five stages in `evidencias/01-…` to `evidencias/05-…`; prompts in each `NN-01-prompt.md` |
| **Evaluation**: DTOs, validation, enums, errors, tests | `02-evaluacion-critica/02-02-critica-*.png` (corrections C1–C7 to the first design); `04-tests-refinamiento/04-04-*`, `04-07-*` (analysis of real test output) |
| **Refinement**: changes after review | Git: `554dcb7` (AI code, unedited) → `e718559` (human corrections); `03-implementacion/03-04-mis-ediciones-*.png`; `logs/03-mis-ediciones.diff` |
| **Operationalization**: reusable assets | `05-checklist-reutilizable/05-03-checklist-spring-boot-endpoints.md` (checklist, stop conditions, AI boundaries) |
| **Judgment**: human decisions | `06-cierre/06-02-decision-log.md`; `01-…/01-03-mis-decisiones.md`; `02-…/02-03-mis-decisiones.md`; `05-…/05-04-revision-humana.md` |

## Required attachments (evidence pack section 9)

| Required | Location |
|---|---|
| Conversation screenshots of the five interaction stages | `evidencias/01-requisitos-diseno` … `evidencias/05-checklist-reutilizable` |
| Source code of the final implementation | `src/`, `pom.xml` |
| Build and test commands with unedited output | `evidencias/logs/` (`00-setup-compile.txt`, `03-compile.txt`, `03-compile-2.txt`, `04-test-run-1.txt`, `04-test-run-final.txt`) and screenshots `00-02`, `03-05`, `03-06`, `04-03`, `04-05`, `04-06` |
| Before/after examples of human corrections | `03-implementacion/03-03-commit-ia.png`, `03-04-mis-ediciones-01..02.png`, `logs/03-mis-ediciones.diff` |
| Completed validation table with real outcomes | `evidencias/06-cierre/06-01-validation-table.md` |
| Reusable workflow / checklist / prompt asset | `evidencias/05-checklist-reutilizable/05-03-checklist-spring-boot-endpoints.md` |
| Value note supported by facts | `evidencias/06-cierre/06-03-value-note.md` |
| Revision history | `evidencias/logs/06-git-log.txt`, `06-cierre/06-04-git-log.png` |

## Folder structure

```
EVIDENCE_INDEX.md                 this file
pom.xml, src/                     final source code and tests
evidencias/
  README.md                       capture checklist used during the work (Spanish)
  00-setup/                       environment versions, first build
  01-requisitos-diseno/           Interaction 1: requirements and design
  02-evaluacion-critica/          Interaction 2: critical review of the design
  03-implementacion/              Interaction 3: AI code, human edits, compile
  04-tests-refinamiento/          Interaction 4: tests, real runs, failure analysis
  05-checklist-reutilizable/      Interaction 5: reusable checklist + human review
  06-cierre/                      validation table, decision log, value note, git log
  logs/                           unedited console output and diffs
```

File naming: `NN-MM-description` (NN = interaction, MM = order within it). Notes to the developer in the conversation screenshots are in Spanish; evidence content is in English.

## Known limitations (see the decision log)

- Slice covers `POST /api/tasks` only; `GET /api/tasks/{id}` and the POST → GET integration test are pending.
- Tests use MockMvc and mocks; no test ran against a live server or a real database.
- No authentication or authorization (practice scope).
- One raw text log (the deliberate failure run) was overwritten by the passing rerun; that failure is preserved in screenshot `04-05` and in the conversation screenshots `04-07`.
