package com.selvam.taskmanagement.dto.response;


public record StatsResponseDto(
        long totalTasks,
        long completedTasks,
        long pendingTasks
) { }