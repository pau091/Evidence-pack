package com.evidence_pack.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.regex.Pattern;

/**
 * Client-controlled fields only. There is no id or createdAt here: those are server-owned,
 * and unknown JSON properties are rejected (see application.properties).
 */
public record CreateTaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 120, message = "Title must be at most 120 characters")
        String title,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        TaskStatus status
) {

    /** Leading/trailing Java whitespace (\s) or Unicode separators (\p{Z}, includes NBSP and U+3000). */
    private static final Pattern EDGE_WHITESPACE = Pattern.compile("^[\\s\\p{Z}]+|[\\s\\p{Z}]+$");

    /** Runs before Bean Validation, so @NotBlank and @Size see the normalized title. */
    public CreateTaskRequest {
        if (title != null) {
            title = EDGE_WHITESPACE.matcher(title).replaceAll("");
        }
    }
}
