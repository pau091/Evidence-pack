1. **Title and description limits:** Yes, I accept a maximum of 120 characters for the title and 1,000 characters for the description. The title is required, while the description is optional.

2. **Task status:** The status should default to `PENDING` when it is not provided. A task can be created with any of the three valid statuses: PENDING, IN_PROGRESS, or COMPLETED. Invalid status values must return an HTTP 400 response.

3. **Title trimming:** Yes, the title should be trimmed before validation and storage. A title containing only whitespace must be rejected.

4. **Unknown JSON fields:** Unknown JSON fields should be rejected with an HTTP 400 response. This ensures a strict API contract and prevents clients from supplying server-controlled fields such as id and createdAt.

5. **Project scope:** Yes, the scope is limited to creating tasks and retrieving them by ID for this implementation slice. Update, delete, and additional endpoints are out of scope for now.

Please keep the implementation simple, maintainable, and aligned with the evidence pack requirements. Do not introduce unnecessary dependencies or additional functionality.