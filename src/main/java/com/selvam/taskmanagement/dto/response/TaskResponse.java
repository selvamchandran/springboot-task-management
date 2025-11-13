package com.selvam.taskmanagement.dto.response;

import com.selvam.taskmanagement.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate,
        String categoryName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
