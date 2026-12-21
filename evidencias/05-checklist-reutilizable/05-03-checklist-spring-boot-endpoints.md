# Reusable checklist — AI-assisted Spring Boot endpoint development

Derived from the Task API exercise (interactions 1–4). Each item notes the lesson it came from.
Roles: **H** = human developer (decides, approves). **AI** = assistant (proposes, drafts, reviews). The AI never approves its own output.

## 0. Before starting
- [ ] **H** Confirm the data is synthetic or approved for the AI tool. No client data, credentials, tokens or proprietary code.
- [ ] **H** State the feature, business rules, constraints (Java/Spring versions, approved dependencies) and acceptance criteria.

## 1. Requirement clarification
- [ ] **AI** Lists ambiguities, edge cases and open questions *before* any design. *(Interaction 1: limits, default status, trimming, unknown fields)*
- [ ] **H** Answers every open question explicitly and records each decision.
- [ ] **H** Fixes the scope of the slice (which endpoints are in and out).

## 2. Design before code
- [ ] **AI** Proposes a minimal layered design with tradeoffs. No code yet.
- [ ] **H** Rejects unnecessary layers, abstractions and dependencies.
- [ ] **AI** Critically reviews its own design and lists corrections. *(Interaction 2 found 7 real defects in the first design, e.g. a catch-all handler that would turn 415 into 500)*
- [ ] **H** Accepts or rejects each correction individually.

## 3. API contract and DTO validation
- [ ] Request and response DTOs; the persistence entity is never exposed or bound.
- [ ] Server-owned fields (id, timestamps, audit fields) are **absent** from the request DTO.
- [ ] Bean Validation on every client field: required, length, format. DTO limits match the entity column limits.
- [ ] Normalization (e.g. trimming) is defined, including Unicode whitespace. *(`trim()` misses NBSP/U+3000)*
- [ ] Unknown JSON fields: decision recorded (reject or ignore) and tested.
- [ ] Enums: strict values, case policy decided, **numeric ordinals rejected**. *(Interaction 3: Jackson maps `"status": 1` to an enum by ordinal by default)*
- [ ] Defaults for optional fields applied in the service and documented.

## 4. Authorization and security review (where applicable)
- [ ] Who may call the endpoint? Is authentication required?
- [ ] Can a caller read or change another user's data (ID enumeration, IDOR)?
- [ ] Mass assignment impossible (see section 3).
- [ ] Error bodies and logs reveal no secrets, SQL, stack traces or class names.
- [ ] Any risk accepted for the current scope is written down as a known risk. *(Task API: no authorization on GET, documented)*

## 5. Error handling
- [ ] One consistent error format (e.g. `ProblemDetail`).
- [ ] Global handler **extends `ResponseEntityExceptionHandler`**, so Spring's 4xx mappings (405, 415, 404) are kept.
- [ ] Validation errors name the field; enum errors list the allowed values; the rejected input is not echoed back.
- [ ] Unexpected exceptions → generic 500; full details only in the server log.

## 6. Implementation slice and dependency review
- [ ] **AI** Generates one small slice only, explains each file and lists assumptions.
- [ ] **H** Commits the AI output **unedited** before changing it (keeps a clear before/after).
- [ ] **H** Reviews imports, annotations, transaction boundaries (service layer), DTO ↔ entity mapping and exception paths.
- [ ] **H** Checks `pom.xml`: no new dependency without written justification. Version/support warnings recorded.
- [ ] **H** Compiles (`mvn clean compile`) before accepting. Edits are committed separately with the reason. *(Interaction 3: Location header copied query params; fixed by hand)*

## 7. Tests
- [ ] Service unit tests (mocked repository, fixed `Clock`) for business rules and failure propagation.
- [ ] Web-layer tests (`@WebMvcTest`) for every validation rule, boundaries (max, max+1), enum errors, unknown fields, malformed JSON, unsupported media type and generic 500.
- [ ] Every 4xx test also verifies the service was **never called**.
- [ ] Integration test (real database) where values must survive a round trip (e.g. timestamp precision).
- [ ] Each human correction is protected by a test.
- [ ] **Prove the tests can fail:** temporarily break the behavior, confirm the expected test fails, then revert. *(Interaction 4, check M2: 1 of 31 failed for the right reason)*

## 8. Execution and evidence
- [ ] **H** Runs `mvn clean test` (clean, to avoid stale classes) and keeps the unedited output.
- [ ] Unique log file name per run. *(One failure log was overwritten by reusing a name)*
- [ ] **H** Shares real output with the AI for analysis. The AI never claims a build or test result it hasn't seen.
- [ ] Every warning is classified: fixed, or documented as a known warning with the reason. *(Mockito self-attach warning: documented)*
- [ ] Re-run after every change.

## 9. Human approval (definition of done)
- [ ] All decisions, assumptions, known risks and limitations are documented.
- [ ] Build and all tests pass in a clean run; the output is attached.
- [ ] Diff reviewed line by line by the human developer.
- [ ] **H** gives explicit acceptance. AI suggestions are advisory only.

## Stop conditions — pause and escalate to the human

| Condition | Action |
|---|---|
| Requirement is ambiguous or contradictory | Stop. List the questions; generate no code until answered. |
| Sensitive data appears (personal data, client data, credentials, tokens, production config) | Stop immediately. Do not process or repeat it; ask for synthetic data. |
| Change touches authentication, authorization, payments, data deletion or migrations | Stop. Require explicit human design approval before generating anything. |
| A new dependency, plugin or version change seems needed | Stop. Justify it and wait for approval. |
| Tests fail and the cause is unclear, or a fix would weaken or delete a test | Stop. Analyze the real output with the human; never "fix" by relaxing assertions. |
| Scope grows beyond the agreed slice | Stop. Propose it as a separate slice. |
| The AI cannot verify a claim (build, test, framework behavior) | Say so explicitly and ask for real output. |

## Boundaries — what the AI must never do
- Merge, push to protected branches, or approve pull requests.
- Deploy, or change any production or shared environment.
- Access, request, store or print secrets, credentials or tokens.
- Modify CI/CD pipelines, security settings or access controls without explicit human instruction and review.
- Claim that code compiles or tests pass without real execution output.
