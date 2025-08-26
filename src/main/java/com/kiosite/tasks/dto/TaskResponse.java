package com.kiosite.tasks.dto;

import com.kiosite.tasks.domain.Status;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Value
@Builder
public class TaskResponse {
    UUID id;
    String title;
    String description;
    Status status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
}
