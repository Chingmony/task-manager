package com.example.taskmanager.dto;

import com.example.taskmanager.entity.TaskPriority;
import com.example.taskmanager.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Input contract for create and update. A record is an immutable data carrier: ideal for DTOs. */
public record TaskRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 100, message = "title must be at most 100 characters")
        String title,

        @Size(max = 500, message = "description must be at most 500 characters")
        String description,

        @NotNull(message = "status is required (TODO, IN_PROGRESS, COMPLETED)")
        TaskStatus status,

        @NotNull(message = "priority is required (LOW, MEDIUM, HIGH)")
        TaskPriority priority
) {
}
