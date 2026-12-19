package com.evidence_pack.task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        TaskStatus status = request.status() != null ? request.status() : TaskStatus.PENDING;
        // Millisecond precision so the value returned now equals the value read from the database later.
        Instant createdAt = Instant.now(clock).truncatedTo(ChronoUnit.MILLIS);

        Task task = new Task(request.title(), request.description(), status, createdAt);
        return TaskResponse.from(taskRepository.save(task));
    }
}
