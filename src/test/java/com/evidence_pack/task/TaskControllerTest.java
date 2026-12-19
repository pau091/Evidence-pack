package com.evidence_pack.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for POST /api/tasks. Loads the controller, GlobalExceptionHandler and the
 * Jackson settings from application.properties; the service is mocked.
 *
 * JSON bodies use JSON escapes (e.g. \\u00A0) so special characters reach Jackson exactly as a client would send them.
 */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final String URL = "/api/tasks";
    private static final Instant CREATED_AT = Instant.parse("2026-01-15T10:15:30.123Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private ResultActions postJson(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private void serviceReturns(TaskStatus status) {
        when(taskService.create(any(CreateTaskRequest.class)))
                .thenAnswer(inv -> {
                    CreateTaskRequest req = inv.getArgument(0);
                    return new TaskResponse(1L, req.title(), req.description(), status, CREATED_AT);
                });
    }

    private CreateTaskRequest capturedRequest() {
        ArgumentCaptor<CreateTaskRequest> captor = ArgumentCaptor.forClass(CreateTaskRequest.class);
        verify(taskService).create(captor.capture());
        return captor.getValue();
    }

    // ---------------------------------------------------------------- valid input

    @Test
    @DisplayName("Valid input returns 201 with Location header and server-generated fields")
    void validInput_returns201() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"Buy milk\",\"description\":\"2 liters\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/tasks/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Buy milk"))
                .andExpect(jsonPath("$.description").value("2 liters"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("Location header does not copy query parameters from the request")
    void location_ignoresQueryParameters() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        mockMvc.perform(post(URL + "?x=1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Buy milk\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/tasks/1")));
    }

    // ---------------------------------------------------------------- status default

    @Test
    @DisplayName("Missing status is passed as null to the service (which defaults it to PENDING)")
    void missingStatus_isNullInRequest() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"Buy milk\"}").andExpect(status().isCreated());

        assertThat(capturedRequest().status()).isNull();
    }

    @Test
    @DisplayName("Explicit \"status\": null is treated the same as missing (correction C6)")
    void explicitNullStatus_isNullInRequest() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"Buy milk\",\"status\":null}").andExpect(status().isCreated());

        assertThat(capturedRequest().status()).isNull();
    }

    @Test
    @DisplayName("Valid explicit status is accepted")
    void explicitStatus_isAccepted() throws Exception {
        serviceReturns(TaskStatus.COMPLETED);

        postJson("{\"title\":\"Buy milk\",\"status\":\"COMPLETED\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        assertThat(capturedRequest().status()).isEqualTo(TaskStatus.COMPLETED);
    }

    // ---------------------------------------------------------------- blank title

    @Test
    @DisplayName("Missing title returns 400 naming the title field")
    void missingTitle_returns400() throws Exception {
        postJson("{\"description\":\"no title\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));

        verify(taskService, never()).create(any());
    }

    @ParameterizedTest(name = "title JSON value = {0}")
    @ValueSource(strings = {
            "\"\"",                                // empty
            "\"   \"",                             // ASCII spaces
            "\"\\u00A0\\u00A0\"",                  // only NBSP (decision D2, T-NBSP-1)
            "\" \\u00A0\\t\\u3000 \""              // mixed whitespace (T-NBSP-2)
    })
    @DisplayName("Blank or whitespace-only title (including NBSP) returns 400")
    void blankTitle_returns400(String titleJson) throws Exception {
        postJson("{\"title\":" + titleJson + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));

        verify(taskService, never()).create(any());
    }

    @Test
    @DisplayName("NBSP inside a valid title is preserved (T-NBSP-3)")
    void nbspInsideTitle_isPreserved() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"Buy\\u00A0milk\"}").andExpect(status().isCreated());

        assertThat(capturedRequest().title()).isEqualTo("Buy\u00A0milk");
    }

    @Test
    @DisplayName("Whitespace and NBSP at the edges of the title are removed (T-NBSP-4)")
    void edgeWhitespace_isRemoved() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"\\u00A0  Buy milk \\u00A0\"}").andExpect(status().isCreated());

        assertThat(capturedRequest().title()).isEqualTo("Buy milk");
    }

    // ---------------------------------------------------------------- title length

    @Test
    @DisplayName("Title of exactly 120 characters is accepted (boundary)")
    void title120_isAccepted() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"" + "a".repeat(120) + "\"}").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Title of 121 characters returns 400 (boundary)")
    void title121_returns400() throws Exception {
        postJson("{\"title\":\"" + "a".repeat(121) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));

        verify(taskService, never()).create(any());
    }

    @Test
    @DisplayName("Length limit applies after normalization: 120 chars + NBSP edges is accepted (T-NBSP-5)")
    void title120WithEdgeNbsp_isAccepted() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"\\u00A0" + "a".repeat(120) + "\\u00A0\"}").andExpect(status().isCreated());

        assertThat(capturedRequest().title()).hasSize(120);
    }

    // ---------------------------------------------------------------- description length

    @Test
    @DisplayName("Description of exactly 1000 characters is accepted (boundary)")
    void description1000_isAccepted() throws Exception {
        serviceReturns(TaskStatus.PENDING);

        postJson("{\"title\":\"Buy milk\",\"description\":\"" + "d".repeat(1000) + "\"}")
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Description of 1001 characters returns 400 naming the description field")
    void description1001_returns400() throws Exception {
        postJson("{\"title\":\"Buy milk\",\"description\":\"" + "d".repeat(1001) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("description"));

        verify(taskService, never()).create(any());
    }

    // ---------------------------------------------------------------- invalid enum

    @ParameterizedTest(name = "status = {0}")
    @ValueSource(strings = {"DONE", "pending"})
    @DisplayName("Unknown or wrong-case status text returns 400 listing the allowed values")
    void invalidEnumText_returns400(String status) throws Exception {
        postJson("{\"title\":\"Buy milk\",\"status\":\"" + status + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("'status'")))
                .andExpect(jsonPath("$.detail").value(containsString("[PENDING, IN_PROGRESS, COMPLETED]")));

        verify(taskService, never()).create(any());
    }

    @Test
    @DisplayName("Numeric status (enum ordinal) returns 400 instead of mapping to IN_PROGRESS")
    void numericStatus_returns400() throws Exception {
        postJson("{\"title\":\"Buy milk\",\"status\":1}")
                .andExpect(status().isBadRequest());

        verify(taskService, never()).create(any());
    }

    // ---------------------------------------------------------------- server-owned / unknown fields

    @ParameterizedTest(name = "extra field = {0}")
    @ValueSource(strings = {
            "\"id\":99",
            "\"createdAt\":\"2000-01-01T00:00:00Z\"",
            "\"priority\":\"HIGH\""
    })
    @DisplayName("Server-owned or unknown fields return 400 (decision 4)")
    void unknownField_returns400(String extraField) throws Exception {
        postJson("{\"title\":\"Buy milk\"," + extraField + "}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("Unknown property")));

        verify(taskService, never()).create(any());
    }

    // ---------------------------------------------------------------- request shape

    @Test
    @DisplayName("Malformed JSON returns 400 with a generic message")
    void malformedJson_returns400() throws Exception {
        postJson("{\"title\": ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed JSON request body"));
    }

    @Test
    @DisplayName("Unsupported Content-Type returns 415, not 500 (correction C2)")
    void unsupportedContentType_returns415() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("Buy milk"))
                .andExpect(status().isUnsupportedMediaType());
    }

    // ---------------------------------------------------------------- repository failure

    @Test
    @DisplayName("Repository failure returns 500 with a generic message and no internal details")
    void repositoryFailure_returns500WithoutInternals() throws Exception {
        when(taskService.create(any(CreateTaskRequest.class)))
                .thenThrow(new DataAccessResourceFailureException("Connection refused: jdbc:h2:mem:tasksdb"));

        postJson("{\"title\":\"Buy milk\"}")
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"))
                .andExpect(content().string(not(containsString("jdbc"))))
                .andExpect(content().string(not(containsString("DataAccess"))))
                .andExpect(content().string(not(containsString("Connection refused"))));
    }
}
