package com.kiosite.tasks.repository;

import com.kiosite.tasks.domain.Status;
import com.kiosite.tasks.domain.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {
    Page<Task> findAllByStatus(Status status, Pageable pageable);
}
