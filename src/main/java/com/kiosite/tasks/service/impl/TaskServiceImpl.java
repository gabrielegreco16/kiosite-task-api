package com.kiosite.tasks.service.impl;

import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.domain.Task;
import com.kiosite.tasks.repository.TaskRepository;
import com.kiosite.tasks.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;

    @Override
    public Task create(String title, String description, Status status) {
        Status resolvedStatus = Objects.requireNonNullElse(status, Status.PENDING);

        Task task = Task.builder()
                .title(title)
                .description(description)
                .status(resolvedStatus)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Task saved = repository.save(task);
        log.info("Created task with ID {} and status {}", saved.getId(), saved.getStatus());
        return saved;
    }

    @Override
    public Task get(UUID id) {
        Task task = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Task with ID {} not found", id);
                    return new NoSuchElementException("Task with ID " + id + " not found");
                });

        log.info("Retrieved task with ID {}", id);
        return task;
    }

    @Override
    public Task update(UUID id, String title, String description, Status status) {
        Task existing = get(id);

        if (status != null) {
            validateStatusTransition(existing.getStatus(), status);
            existing.setStatus(status);
        }

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setCreatedAt(LocalDateTime.now());

        Task updated = repository.save(existing);
        log.info("Updated task with ID {} to status {}", updated.getId(), updated.getStatus());
        return updated;
    }

    @Override
    public void delete(UUID id) {
        Task existing = get(id);
        repository.delete(existing);
        log.info("Deleted task with ID {}", id);
    }

    @Override
    public Page<Task> list(Status status, Pageable pageable) {
        Page<Task> result = (status != null)
                ? repository.findAllByStatus(status, pageable)
                : repository.findAll(pageable);

        log.info("Listed {} tasks (status filter: {})", result.getTotalElements(), status);
        return result;
    }

    private void validateStatusTransition(Status current, Status target) {
        if (current == Status.IN_PROGRESS && target == Status.DONE) {
            log.warn("Invalid status transition: IN_PROGRESS → DONE");
            throw new IllegalStateException("A task cannot be marked as DONE if it's still IN_PROGRESS.");
        }
    }
}
