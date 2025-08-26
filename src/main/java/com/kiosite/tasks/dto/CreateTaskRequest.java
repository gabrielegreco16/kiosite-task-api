package com.kiosite.tasks.dto;

import com.kiosite.tasks.domain.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTaskRequest {
    @NotBlank(message = "title must not be blank")
    @Size(max = 100, message = "title must be at most 100 characters")
    private String title;
    private String description;
    private Status status = Status.PENDING;
}
