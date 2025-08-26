package com.kiosite.tasks.controller;

import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.domain.Task;
import com.kiosite.tasks.dto.*;
import com.kiosite.tasks.mapper.TaskMapper;
import com.kiosite.tasks.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;

@RestController
@RequestMapping(TaskController.BASE_PATH)
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Tasks", description = "Tasks Operations")
public class TaskController {

    public static final String BASE_PATH = "/tasks";

    private final TaskService service;

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<PageResponse<TaskResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Status status
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Task> taskPage = service.list(status, pageable);

        PageResponse<TaskResponse> response = PageResponse.<TaskResponse>builder()
                .content(taskPage.getContent().stream().map(TaskMapper::toResponse).toList())
                .page(taskPage.getNumber())
                .size(taskPage.getSize())
                .totalElements(taskPage.getTotalElements())
                .totalPages(taskPage.getTotalPages())
                .build();

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(@PathVariable UUID id) {
        Task task = service.get(id);
        return ResponseEntity.ok(TaskMapper.toResponse(task));
    }

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        Task created = service.create(request.getTitle(), request.getDescription(), request.getStatus());
        URI location = URI.create(BASE_PATH + "/" + created.getId());
        return ResponseEntity.created(location).body(TaskMapper.toResponse(created));
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(@PathVariable UUID id,
                                               @Valid @RequestBody UpdateTaskRequest request) {
        Task updated = service.update(id, request.getTitle(), request.getDescription(), request.getStatus());
        return ResponseEntity.ok(TaskMapper.toResponse(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
