package com.selvam.taskmanagement.service;

import com.selvam.taskmanagement.dto.request.TaskRequest;
import com.selvam.taskmanagement.dto.response.StatsResponseDto;
import com.selvam.taskmanagement.dto.response.TaskResponse;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.Task;
import com.selvam.taskmanagement.enums.TaskStatus;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.exceptions.ResourceNotFoundException;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.TaskRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository, CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public String getCurrentUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername(); //email
        }
        return principal.toString();
    }

    @Override
    public TaskResponse createTask(TaskRequest taskRequest) {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

       /* Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setStatus(taskRequest.getStatus());
        task.setDueDate(taskRequest.getDueDate());
        task.setUserId(taskRequest.getUserId());
        taskRepository.save(task);
        return task;*/

        Category category;
        if (taskRequest.categoryId() != null) {
            category = categoryRepository.findByIdAndUserId(taskRequest.categoryId(), user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        } else {
            category = categoryRepository.findByNameAndUserId("Uncategorized", user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Default category not found"));
        }

/*

        Category category = categoryRepository.findByIdAndUserId(taskRequest.categoryId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
*/

        Task task = Task.builder()
                .title(taskRequest.title())
                .description(taskRequest.description())
                .status(TaskStatus.PENDING)
                .dueDate(taskRequest.dueDate())
                .user(user)
                .category(category)
                .build();
        Task saved = taskRepository.save(task);
        return mapToResponse(saved);
    }

    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate(),
                task.getCategory() != null ? task.getCategory().getName() : null,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    // keep getAllTasks() if you want legacy non-paged endpoint
   /* @Override
    public List<TaskResponse> getAllTasks() {
        String email = getCurrentUserEmail();
        return taskRepository.findByUserEmail(email).stream()
                .map(this::mapToResponse)
                .toList();
    }*/

    //Pagination
    /*@Override
    public Page<TaskResponse> getTasks(Pageable pageable) {
        String email = getCurrentUserEmail();
        Page<Task> tasksPage = taskRepository.findByUserEmail(email, pageable);
        return tasksPage.map(this::mapToResponse);
    }*/

    @Override
    public Page<TaskResponse> getAllTasks(Pageable pageable) {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return taskRepository.findByUserId(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    @Override
    public TaskResponse getTaskById(Long id) {
        String email = getCurrentUserEmail();
        Task task = taskRepository.findById(id)
                .filter(t -> t.getUser().getEmail().equals(email))
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return mapToResponse(task);
    }

    @Override
    public void deleteTask(Long id) {
        String email = getCurrentUserEmail();
        Task task = taskRepository.findById(id)
                .filter(t -> t.getUser().getEmail().equals(email))
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    @Override
    public List<TaskResponse> getTasksByStatus(TaskStatus status) {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return taskRepository.findByUserIdAndStatus(user.getId(), status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<TaskResponse> getTasksByDueDate(LocalDate start, LocalDate end) {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return taskRepository.findByUserIdAndDueDateBetween(user.getId(), start, end)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<TaskResponse> searchTasks(String keyword) {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        return taskRepository.searchTasks(user.getId(), keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public TaskResponse updateTask(Long taskId, TaskRequest updateTaskRequest) {
        String email = getCurrentUserEmail();
        Task task = taskRepository.findById(taskId)
                .filter(t -> t.getUser().getEmail().equals(email))
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        // Look up category
        Category category = categoryRepository.findByIdAndUserId(updateTaskRequest.categoryId(), task.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Update fields
        task.setTitle(updateTaskRequest.title());
        task.setDescription(updateTaskRequest.description());
        task.setDueDate(updateTaskRequest.dueDate());
        task.setCategory(category);

        return mapToResponse(taskRepository.save(task));
    }

    @Override
    public TaskResponse updateTaskStatus(Long taskId, TaskStatus status) {
        String email = getCurrentUserEmail();
        Task task = taskRepository.findById(taskId)
                .filter(t -> t.getUser().getEmail().equals(email))
                .orElseThrow(() -> new ResourceNotFoundException("Task not found or not yours"  + taskId));

        task.setStatus(status);
        return mapToResponse(taskRepository.save(task));
    }

    @Override
    public Page<TaskResponse> getTasksByCreatedAtRange(LocalDate start, LocalDate end, Pageable pageable) {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);

        return taskRepository.findByUserIdAndCreatedAtBetween(user.getId(),
                        startDateTime,
                        endDateTime,
                        pageable)
                .map(this::mapToResponse);
    }

    @Override
    public StatsResponseDto getTaskStats() {
        String email = getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));

        long total = taskRepository.countByUserId(user.getId());
        long completedCount = taskRepository.countByUserIdAndStatus(user.getId(), TaskStatus.COMPLETED);
        long pendingCount = taskRepository.countByUserIdAndStatus(user.getId(), TaskStatus.PENDING);

       /* Map<String,Long> stats = new HashMap<>();
        stats.put("completed",completedCount);
        stats.put("pending",pendingCount);*/

        return new StatsResponseDto(total,completedCount, pendingCount);

    }

}
