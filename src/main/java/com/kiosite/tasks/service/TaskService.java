package com.kiosite.tasks.service;

import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.domain.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface TaskService {
    Task create(String title, String description, Status status);
    Task get(UUID id);
    Task update(UUID id, String title, String description, Status status);
    void delete(UUID id);
    Page<Task> list(Status status, Pageable pageable);
}
