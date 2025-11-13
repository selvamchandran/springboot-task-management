package com.selvam.taskmanagement.dto;

import com.selvam.taskmanagement.dto.response.CategoryResponse;
import com.selvam.taskmanagement.dto.response.TaskResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@Data
public class ApiResponseDto {
   /* private String message;
    private Object data;
    private int statusCode;
    private LocalDateTime timestamp;*/

    @Schema(description = "Response message", example = "Task created successfully")
    private String message;

    @Schema(description = "Response payload", oneOf = { TaskResponse.class, CategoryResponse.class })
    private Object data;

    @Schema(description = "HTTP status code", example = "201")
    private int statusCode;

    @Schema(description = "Response timestamp")
    private LocalDateTime timestamp;

    public ApiResponseDto(String message, Object data) {
        this.message = message;
        this.data = data;
        this.statusCode = HttpStatus.OK.value();
        this.timestamp = LocalDateTime.now();
    }

    public ApiResponseDto(String message, Object data, HttpStatus status) {
        this.message = message;
        this.data = data;
        this.statusCode = status.value();
        this.timestamp = LocalDateTime.now();
    }
}
