package com.selvam.taskmanagement.service;

import com.selvam.taskmanagement.dto.request.TaskRequest;
import com.selvam.taskmanagement.dto.response.StatsResponseDto;
import com.selvam.taskmanagement.dto.response.TaskResponse;
import com.selvam.taskmanagement.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TaskService {
//    List<TaskResponse> getAllTasks(); // optional: keep legacy
//    Page<TaskResponse> getTasks(Pageable pageable);  // NEW

    TaskResponse createTask(TaskRequest taskRequest);

    Page<TaskResponse> getAllTasks(Pageable pageable);

    TaskResponse getTaskById(Long id);
    void deleteTask(Long id);
    List<TaskResponse> getTasksByStatus(TaskStatus status);

    List<TaskResponse> getTasksByDueDate(LocalDate start, LocalDate end);

    List<TaskResponse> searchTasks(String keyword);

    TaskResponse updateTask(Long taskId, TaskRequest updateTaskRequest);

//    TaskResponse updateTaskStatus(Long userId, Long taskId, String status);
    TaskResponse updateTaskStatus(Long taskId, TaskStatus status);

    Page<TaskResponse> getTasksByCreatedAtRange(LocalDate start, LocalDate end, Pageable pageable);

    StatsResponseDto getTaskStats();

/*
    Page<TaskResponse> getAllTasks(Long userId, Pageable pageable);
    TaskResponse createTask(Long userId, TaskRequest request);
    TaskResponse updateTask(Long userId, Long taskId, TaskRequest request);
*/

}
