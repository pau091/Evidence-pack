# Human judgment and decision log

All decisions below were made by the developer. AI output was treated as advisory.

## Requirements (Interaction 1)
| Decision | Detail |
|---|---|
| Field limits | Title required, max 120; description optional, max 1000 |
| Status | Optional, defaults to `PENDING`; any of the 3 values allowed on create; invalid → 400 |
| Title normalization | Trimmed before validation and storage; whitespace-only rejected |
| Unknown JSON fields | **Rejected with 400.** This overrode the AI's recommendation to ignore them, to make the "client cannot set id/createdAt" rule explicit and testable |
| Scope | Create (and later get-by-id) only; update, delete and listing out of scope |

## Design review (Interaction 2)
| Decision | Detail |
|---|---|
| Corrections C1–C7 | Accepted conditionally (must fit requirements, improve quality, add no unnecessary complexity); AI summarized each before approval |
| NBSP | Whitespace-only titles including NBSP rejected; NBSP inside a title allowed; tested |
| Timestamp precision | Milliseconds, consistent between response and storage |

## Implementation review (Interaction 3)
| Decision | Detail |
|---|---|
| Location header | Human correction: `fromCurrentRequest()` → `fromCurrentRequestUri()` so query parameters are not copied (commit `e718559`) |
| `@Bean` visibility | Human correction: removed `public` from `ClockConfig.clock()` (IDE hint) |
| Supporting files | Accepted `ClockConfig` and `GlobalExceptionHandler` beyond the 7 requested file types, because they implement approved decisions |

## Testing (Interaction 4)
| Decision | Detail |
|---|---|
| Test effectiveness | Ran a deliberate fault check (M2) to prove a test can fail before trusting an all-green first run |
| Mockito self-attach warning | **Documented, not fixed.** No effect on results; relevant only for a future JDK that blocks dynamic agent loading |

## Dependencies and platform
| Decision | Detail |
|---|---|
| Dependencies | None added beyond the Spring Boot starters (web, validation, data-jpa, test) and H2 |
| Spring Boot 3.5.16 | Kept because the exercise requires Spring Boot 3. The IDE warns that OSS support for 3.5.x ended on 2026-06-30; a real project would move to a supported version |

## Security
- Synthetic data only. No client data, credentials, tokens or proprietary code were shared with the AI.
- Error responses expose no internals (verified by test).

## Known risks and limitations (accepted for this scope)
- No authentication or authorization; sequential IDs are enumerable.
- Zero-width characters (e.g. U+200B) are not removed from titles.
- Non-string title values (e.g. `123`) are coerced to text by Jackson; not decided or tested.
- `GET /api/tasks/{id}` and the POST → GET integration test are not implemented yet; the `Location` header points to that future endpoint.
- Tests use MockMvc and mocks; no test ran against a live server or real database.

## Acceptance
AI suggestions were advisory. The developer reviewed the diffs, ran the build and tests locally, and accepted the result.
