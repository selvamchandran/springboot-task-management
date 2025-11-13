package com.selvam.taskmanagement.controller;

import com.selvam.taskmanagement.dto.ApiResponseDto;
import com.selvam.taskmanagement.dto.request.TaskRequest;
import com.selvam.taskmanagement.dto.response.TaskResponse;
import com.selvam.taskmanagement.enums.TaskStatus;
import com.selvam.taskmanagement.exceptions.InvalidFieldException;
import com.selvam.taskmanagement.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/tasks")
@SecurityRequirement(name = "bearerAuth") // applies JWT auth requirement to all methods
public class TaskController {
    private final TaskService taskService;

    //Allowed fields for sorting
    private static final List<String> ALLOWED_SORT_FIELDS
            = Arrays.asList("title", "dueDate", "status","createdAt","updatedAt" );

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    /*
    Create Task
    Get all Tasks
    Get Task by ID
    Update Task
    Delete Task
     */

    //Add or create a task
    @Operation(
            summary = "Create a new task",
            description = "Creates a new task for the authenticated user. Requires a valid categoryId."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Task created successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized – JWT missing or invalid", content = @Content)
    })
    @PostMapping("/add")
    public ResponseEntity<ApiResponseDto> createTask(@Valid @RequestBody TaskRequest taskRequest) {
        TaskResponse task = taskService.createTask(taskRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseDto("Task created successfully", task, HttpStatus.CREATED));
    }

    // New pageable endpoint (default endpoint)
   /* @GetMapping
    public ResponseEntity<ApiResponseDto> getTasks(Pageable pageable) {
        Page<TaskResponse> tasksPage = taskService.getTasks(pageable);
        Map<String, Object> response = new HashMap<>();
        response.put("employees", tasksPage.getContent());
        response.put("currentPage", tasksPage.getNumber());
        response.put("totalItems", tasksPage.getTotalElements());
        response.put("totalPages", tasksPage.getTotalPages());
        return ResponseEntity.ok(new ApiResponseDto("Success!", response, HttpStatus.OK));
    }*/

    // Optional legacy endpoint to return all tasks as list
    //Get all Tasks
   /* @GetMapping
    public ResponseEntity<ApiResponseDto> getAllTasks() {
        List<TaskResponse> allTasks = taskService.getAllTasks();
        return ResponseEntity.ok(new ApiResponseDto("Success", allTasks));
    }*/


    //Retrieve all tasks
    @GetMapping
    @Operation(
            summary = "Get all tasks (paginated & sorted)",
            description = "Fetches tasks belonging to the authenticated user with pagination and sorting support."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid sort field", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<ApiResponseDto> getAllTasks(
            @Parameter(description = "Page number (0-based index)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort by field (allowed: title, dueDate, status, createdAt, updatedAt)", example = "dueDate")
            @RequestParam(defaultValue = "dueDate") String sortBy,

            @Parameter(description = "Sort direction: asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {

        // Validate sort field
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidFieldException("Invalid sort field: " + sortBy +
                    ". Allowed values: " + ALLOWED_SORT_FIELDS);
        }

        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page,size,sort);

        return ResponseEntity.ok(new ApiResponseDto("Tasks retrieved successfully",taskService.getAllTasks(pageable)));
    }

    //Retrieve Tasks by Created Date
//    GET /api/v1/tasks/created-date?start=2025-09-01&end=2025-09-25&page=0&size=5&sortBy=createdAt&direction=desc

    @GetMapping("/created-date")
    @Operation(
            summary = "Get tasks by created date range (paginated & sorted)",
            description = "Fetches tasks belonging to the authenticated user, filtered by created date range. Supports pagination and sorting."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid sort field", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<ApiResponseDto> getTasksByCreatedDate(
            @Parameter(
                    description = "Start date (inclusive) of the created date range filter. Format: yyyy-MM-dd",
                    example = "2025-09-01"
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,

            @Parameter(
                    description = "End date (inclusive) of the created date range filter. Format: yyyy-MM-dd",
                    example = "2025-09-25"
            )
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,

            @Parameter(description = "Page number (0-based index)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort by field (allowed: title, dueDate, status, createdAt, updatedAt)", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Sort direction: asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidFieldException("Invalid sort field: " + sortBy +
                    ". Allowed values: " + ALLOWED_SORT_FIELDS);
        }

        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page,size,sort);

        return ResponseEntity.ok(new ApiResponseDto(
                "Tasks retrieved successfully",
                taskService.getTasksByCreatedAtRange(start, end, pageable)));

    }

    //Get Task by ID
    @Operation(summary = "Get task by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Task retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto> getTask(@PathVariable Long id) {
        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(new ApiResponseDto("Task retrieved successfully", task, HttpStatus.OK));
    }

    //Delete Task
    @Operation(summary = "Delete a task")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Task deleted successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized – JWT missing or invalid", content = @Content)
    })
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponseDto> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(new ApiResponseDto("Task deleted successfully", null, HttpStatus.NO_CONTENT));
    }

    //Update Task
    @Operation(summary = "Update a task")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Task updated successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponseDto> updateTask(@PathVariable Long id, @Valid
    @RequestBody TaskRequest updateTaskRequest) {
        TaskResponse updatedTask = taskService.updateTask(id, updateTaskRequest);
        return ResponseEntity.ok(new ApiResponseDto("Success!", updatedTask, HttpStatus.OK));
    }

    //Update Task Status
    @Operation(summary = "Update only task status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Task status updated successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "Task not found", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid status", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PatchMapping("update/{taskId}/status")
    public ResponseEntity<ApiResponseDto> updateTaskStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status) {
        TaskResponse updatedTask = taskService.updateTaskStatus(taskId, status);
        return ResponseEntity.ok(new ApiResponseDto("Success!", updatedTask,HttpStatus.OK));
    }


    // Filter by status
    @Operation(summary = "Filter tasks by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponseDto> getTasksByStatus(@PathVariable TaskStatus status) {
        List<TaskResponse> tasksByStatus = taskService.getTasksByStatus(status);
        return ResponseEntity.ok(new ApiResponseDto("Success!", tasksByStatus));
    }


    // Filter by due date range
    @Operation(summary = "Filter tasks by due date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/due-date")
    public ResponseEntity<ApiResponseDto> getTasksByDueDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<TaskResponse> tasksByDueDate = taskService.getTasksByDueDate(start, end);
        return ResponseEntity.ok(new ApiResponseDto("Success!", tasksByDueDate));
    }

    //  Search by keyword
    @Operation(summary = "Search tasks by keyword")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tasks retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDto> searchTasks(
            @RequestParam String keyword) {
        List<TaskResponse> taskResponses = taskService.searchTasks(keyword);
        return ResponseEntity.ok(new ApiResponseDto("Success!", taskResponses));
    }

    @GetMapping("/stats")
    /*@Operation(
            summary = "Get task completion statistics",
            description = "Fetches the count of completed and pending tasks for the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class),
                            examples = {
                                    @ExampleObject(
                                            name = "Task Stats Example",
                                            value = "{ \"message\": \"Task stats retrieved successfully!\", " +
                                                    "\"data\": { \"completed\": 15, \"pending\": 6 }, " +
                                                    "\"status\": \"OK\" }"
                                    )
                            })),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })*/
    @Operation(
            summary = "Get task statistics",
            description = "Returns the count of completed and pending tasks for the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = ApiResponseDto.class)
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<ApiResponseDto> getTaskStats()
    {
        return ResponseEntity.ok(new ApiResponseDto("Task stats retrieved successfully!",
                taskService.getTaskStats()));
    }
    /*@GetMapping("/admin-only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDto> adminOnlyEndpoint() {
        return ResponseEntity.ok(new ApiResponseDto("You are an admin!", null, HttpStatus.OK));
    }*/
}

/*
GET /api/tasks/status/PENDING → all pending tasks.

GET /api/tasks/due-date?start=2025-09-01&end=2025-09-30 → tasks due in September.

GET /api/tasks/search?keyword=meeting → tasks containing “meeting” in title or description.
 */

/*
Full Update (PUT)

PUT /api/tasks/10
Content-Type: application/json

{
  "title": "Finish project report",
  "description": "Complete all sections",
  "status": "IN_PROGRESS",
  "priority": "HIGH",
  "dueDate": "2025-09-30"
}


Partial Update (PATCH)

PATCH /api/tasks/10/status?status=COMPLETED

 */