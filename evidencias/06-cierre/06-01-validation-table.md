# Validation plan — actual results (evidence pack section 5)

Final run: `mvn test` on 2026-12-19 01:29:33 (-05:00) → **Tests run: 31, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**.
Raw output: `logs/04-test-run-final.txt`, screenshot `04-tests-refinamiento/04-06-mvn-test-final.png`.

Scope note: web-layer cases run through MockMvc (`@WebMvcTest`) with the service mocked; service cases run as unit tests with the repository mocked and a fixed clock. No test ran against a live server or a real database in this slice (the POST → GET integration test is pending until GET is implemented).

| Case | Expected behavior | Actual result | Tests | Status |
|---|---|---|---|---|
| Valid title and description | Create task; server assigns ID and timestamp | 201, `Location: .../api/tasks/1`, body has `id` and `createdAt`; service assigns `createdAt` from the clock truncated to milliseconds | `validInput_returns201`, `create_mapsSavedEntityToResponse`, `create_setsCreatedAtFromClockTruncatedToMillis` | ✅ Pass |
| Blank or missing title | 400 validation response | 400 with `errors[0].field = "title"` for missing, `""`, `"   "`, NBSP-only and mixed Unicode whitespace; service never called | `missingTitle_returns400`, `blankTitle_returns400` ×4 | ✅ Pass |
| Title over 120 chars | 400 validation response | 121 chars → 400 naming `title`; 120 chars → 201 (boundary) | `title121_returns400`, `title120_isAccepted`, `title120WithEdgeNbsp_isAccepted` | ✅ Pass |
| Description over 1000 chars | 400 validation response | 1001 chars → 400 naming `description`; 1000 chars → 201 (boundary) | `description1001_returns400`, `description1000_isAccepted` | ✅ Pass |
| Unknown enum value | Clear 400; no 500 | `"DONE"` and `"pending"` → 400, detail lists `[PENDING, IN_PROGRESS, COMPLETED]`; numeric `1` → 400 | `invalidEnumText_returns400` ×2, `numericStatus_returns400` | ✅ Pass |
| Client attempts to set ID/timestamp | Fields not accepted as writable | Body with `id` or `createdAt` → 400 "Unknown property"; service never called | `unknownField_returns400` ×3 | ✅ Pass |
| Repository/service failure | Controlled error; no internals exposed | Service propagates the exception; HTTP 500 with "An unexpected error occurred"; body contains no `jdbc`, `DataAccess` or `Connection refused` (details only in the server log) | `create_whenRepositoryFails_propagatesException`, `repositoryFailure_returns500WithoutInternals` | ✅ Pass |

## Additional cases covered

| Case | Actual result | Status |
|---|---|---|
| Missing / explicit `null` status | Defaults to `PENDING` | ✅ Pass |
| NBSP inside a title | Preserved; NBSP at the edges removed | ✅ Pass |
| Malformed JSON | 400 "Malformed JSON request body" | ✅ Pass |
| Unsupported `Content-Type` | 415 (not 500) | ✅ Pass |
| `Location` with query parameters | No query string copied | ✅ Pass |

## Test effectiveness check (deliberate fault)

The human correction `fromCurrentRequest()` → `fromCurrentRequestUri()` was reverted by hand. Result: **31 run, 1 failure** (`location_ignoresQueryParameters`: expected `.../api/tasks/1`, was `.../api/tasks/1?x=1`). After restoring the fix: 31/31 pass. Evidence: `04-05-fallo-m2.png`, `04-06-mvn-test-final.png`, `04-07-analisis-m2-*.png`.
