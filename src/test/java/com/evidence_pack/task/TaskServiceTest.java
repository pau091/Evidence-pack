package com.evidence_pack.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for TaskService: no Spring context, repository mocked, fixed clock.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    /** Has sub-millisecond precision on purpose, to verify truncation to milliseconds (decision D3). */
    private static final Instant NOW = Instant.parse("2026-01-15T10:15:30.123456789Z");
    private static final Instant NOW_MILLIS = Instant.parse("2026-01-15T10:15:30.123Z");

    @Mock
    private TaskRepository taskRepository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    /** Simulates the database assigning an ID on save. */
    private void repositoryAssignsId(long id) {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            ReflectionTestUtils.setField(task, "id", id);
            return task;
        });
    }

    private Task capturedSavedTask() {
        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("Missing status defaults to PENDING")
    void create_withoutStatus_defaultsToPending() {
        repositoryAssignsId(1L);

        TaskResponse response = taskService.create(new CreateTaskRequest("Buy milk", null, null));

        assertThat(capturedSavedTask().getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(response.status()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    @DisplayName("Explicit status provided by the client is kept")
    void create_withExplicitStatus_keepsIt() {
        repositoryAssignsId(1L);

        TaskResponse response = taskService.create(
                new CreateTaskRequest("Buy milk", null, TaskStatus.COMPLETED));

        assertThat(capturedSavedTask().getStatus()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(response.status()).isEqualTo(TaskStatus.COMPLETED);
    }

    @Test
    @DisplayName("createdAt comes from the clock, truncated to milliseconds")
    void create_setsCreatedAtFromClockTruncatedToMillis() {
        repositoryAssignsId(1L);

        TaskResponse response = taskService.create(new CreateTaskRequest("Buy milk", null, null));

        assertThat(capturedSavedTask().getCreatedAt()).isEqualTo(NOW_MILLIS);
        assertThat(response.createdAt()).isEqualTo(NOW_MILLIS);
    }

    @Test
    @DisplayName("Response maps the saved entity: server-generated id plus client fields")
    void create_mapsSavedEntityToResponse() {
        repositoryAssignsId(42L);

        TaskResponse response = taskService.create(
                new CreateTaskRequest("Buy milk", "2 liters", TaskStatus.IN_PROGRESS));

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.title()).isEqualTo("Buy milk");
        assertThat(response.description()).isEqualTo("2 liters");
        assertThat(response.status()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Repository failure propagates; the service does not swallow it")
    void create_whenRepositoryFails_propagatesException() {
        when(taskRepository.save(any(Task.class)))
                .thenThrow(new DataAccessResourceFailureException("Database unavailable"));

        assertThatThrownBy(() -> taskService.create(new CreateTaskRequest("Buy milk", null, null)))
                .isInstanceOf(DataAccessResourceFailureException.class);
    }
}
