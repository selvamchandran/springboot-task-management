package com.selvam.taskmanagement.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/*@Data
public class TaskRequest {
    private String title;
    private String description;
    private String status;
    private LocalDate dueDate;
    private Long userId;
}*/
public record TaskRequest(
        @NotBlank(message = "Title is required")
        String title,

        @Size(max = 255, message = "Description cannot exceed 255 characters")
        String description,

      /*  @NotBlank(message = "Status is required")
        String status,*/

        @FutureOrPresent(message = "Due date cannot be in the past")
        LocalDate dueDate,

        Long categoryId // optional


        /*@NotNull(message = "User ID is required")
        Long userId*/
) {}
