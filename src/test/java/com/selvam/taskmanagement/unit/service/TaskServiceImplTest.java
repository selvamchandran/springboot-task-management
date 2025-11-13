package com.selvam.taskmanagement.unit.service;

import com.selvam.taskmanagement.dto.request.TaskRequest;
import com.selvam.taskmanagement.dto.response.StatsResponseDto;
import com.selvam.taskmanagement.dto.response.TaskResponse;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.Task;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.enums.TaskStatus;
import com.selvam.taskmanagement.exceptions.ResourceNotFoundException;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.TaskRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import com.selvam.taskmanagement.service.TaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@Tag("unit")
@ActiveProfiles("test-old")
class TaskServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;


    private User user;
    private Category category;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        category = new Category();
        category.setId(1L);
        category.setName("Work");
        category.setUser(user);

        // Mock SecurityContext with authenticated user
        Authentication auth = new UsernamePasswordAuthenticationToken("test@example.com", null);
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(auth);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testCreateTask_Success() {
        // given
        TaskRequest request = new TaskRequest(
                "New Task",
                "Task Description",
                LocalDate.now().plusDays(1),
                1L
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndUserId(1L, user.getId()))
                .thenReturn(Optional.of(category));

        Task savedTask = new Task();
        savedTask.setId(1L);
        savedTask.setTitle(request.title());
        savedTask.setDescription(request.description());
        savedTask.setDueDate(request.dueDate());
        savedTask.setStatus(TaskStatus.PENDING);
        savedTask.setUser(user);
        savedTask.setCategory(category);

        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        // Act
        TaskResponse response = taskService.createTask(request);

        // then
//        assertThat(response).isNotNull();
//        assertThat(response.title()).isEqualTo("Task Title");
//        assertThat(response.status()).isEqualTo(TaskStatus.PENDING);
//        assertThat(response.categoryName()).isEqualTo("Work");

        // Assert
        assertNotNull(response);
        assertEquals("New Task", response.title());
        assertEquals(TaskStatus.PENDING, response.status());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testCreateTask_CategoryNotFound() {
        TaskRequest request = new TaskRequest(
                "New Task",
                "Task Description",
                LocalDate.now().plusDays(1),
                999L
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(categoryRepository.findByIdAndUserId(999L, user.getId()))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.createTask(request));

        verify(taskRepository, never()).save(any(Task.class));
    }

/*
    @Test
    void testGetAllTasks_ReturnsTasks() {
        Task task = Task.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Desc")
                .status(TaskStatus.PENDING)
                .dueDate(LocalDate.now().plusDays(1))
                .user(user)
                .category(category)
                .build();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(taskRepository.findByUserId(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(task)));

        Page<TaskResponse> result = taskService.getAllTasks(Pageable.unpaged());

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).title()).isEqualTo("Test Task");
    }
*/

    @Test
    void testGetAllTasks_Success() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        Task task1 = new Task();
        task1.setId(1L);
        task1.setTitle("Task A");
        task1.setStatus(TaskStatus.PENDING);
        task1.setUser(user);

        Task task2 = new Task();
        task2.setId(2L);
        task2.setTitle("Task B");
        task2.setStatus(TaskStatus.COMPLETED);
        task2.setUser(user);

        List<Task> taskList = List.of(task1, task2);
        Page<Task> page = new PageImpl<>(taskList);

        Pageable pageable = PageRequest
                .of(0, 10, Sort.by("title")
                        .ascending());
        when(taskRepository.findByUserId(user.getId(), pageable)).thenReturn(page);

        // Act
        Page<TaskResponse> result = taskService.getAllTasks(pageable);

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals("Task A", result.getContent().get(0).title());
        assertEquals("Task B", result.getContent().get(1).title());
        verify(taskRepository, times(1)).findByUserId(user.getId(), pageable);
    }

    @Test
    void testGetTaskById_Success() {

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setDescription("Task description");
        task.setDueDate(LocalDate.now().plusDays(3));
        task.setStatus(TaskStatus.PENDING);
        task.setUser(user);
        task.setCategory(category);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        // Act
        TaskResponse response = taskService.getTaskById(1L);

        // Assert
        assertNotNull(response);
        assertEquals("Test Task", response.title());
        assertEquals(TaskStatus.PENDING, response.status());
        assertEquals("Work", response.categoryName());
        verify(taskRepository).findById(1L);
    }

    /* @Test
     void testUpdateTask_Success() {
         // Arrange
         when(userRepository.findByEmail("test@example.com"))
                 .thenReturn(Optional.of(user));

         when(categoryRepository.findByIdAndUserId(1L, user.getId()))
                 .thenReturn(Optional.of(category));

         Task existingTask = new Task();
         existingTask.setId(1L);
         existingTask.setTitle("Old Title");
         existingTask.setDescription("Old Description");
         existingTask.setStatus(TaskStatus.PENDING);
         existingTask.setUser(user);

         when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));

         TaskRequest updateRequest = new TaskRequest(
                 "New Title",
                 "New Description",
                 LocalDate.now().plusDays(5),
 //                TaskStatus.COMPLETED,
                 1L // categoryId
         );

         when(taskRepository.save(any(Task.class)))
                 .thenAnswer(invocation -> invocation.getArgument(0));

         // Act
         TaskResponse response = taskService.updateTask(1L, updateRequest);

         // Assert
         assertNotNull(response);
         assertEquals("New Title", response.title());
 //        assertEquals(TaskStatus.COMPLETED, response.status());
         verify(taskRepository, times(1)).save(any(Task.class));
     }
 */
    @Test
    void testGetTaskById_NotFound() {
        // Arrange
        //String email = "user@example.com";
        //setAuthentication(email);
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(new User()));
        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L));
        verify(taskRepository).findById(99L);
    }

    @Test
    void testUpdateTask_Success() {
        // Arrange

        Category oldCategory = new Category();
        oldCategory.setId(1L);
        oldCategory.setName("Work");
        oldCategory.setUser(user);

        Category newCategory = new Category();
        newCategory.setId(2L);
        newCategory.setName("Personal");
        newCategory.setUser(user);

        Task task = new Task();
        task.setId(1L);
        task.setTitle("Old Title");
        task.setDescription("Old Description");
        task.setDueDate(LocalDate.now().plusDays(2));
        task.setCategory(oldCategory);
        task.setUser(user);

        TaskRequest updateRequest = new TaskRequest(
                "New Title",
                "Updated Description",
                LocalDate.now().plusDays(5),
                2L
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(categoryRepository.findByIdAndUserId(2L, user.getId()))
                .thenReturn(Optional.of(newCategory));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        // Act
        TaskResponse response = taskService.updateTask(1L, updateRequest);

        // Assert
        assertNotNull(response);
        assertEquals("New Title", response.title());
        assertEquals("Personal", response.categoryName());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testUpdateTask_InvalidCategory() {
        Task task = new Task();
        task.setId(1L);
        task.setUser(user);

        TaskRequest updateRequest = new TaskRequest(
                "Test Task",
                "Description",
                LocalDate.now().plusDays(1),
                99L // invalid category ID
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(categoryRepository.findByIdAndUserId(99L, user.getId()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.updateTask(1L, updateRequest));
    }


    //Success Case – testUpdateTaskStatus_Success
    @Test
    void testUpdateTaskStatus_Success() {

        Task task = new Task();
        task.setId(1L);
        task.setUser(user);
        task.setStatus(TaskStatus.PENDING);


        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        // Act
        TaskResponse response = taskService.updateTaskStatus(1L, TaskStatus.COMPLETED);

        // Assert
        assertNotNull(response);
        assertEquals(TaskStatus.COMPLETED, response.status());
        verify(taskRepository).save(task);
    }

    //    Invalid Status Case – testUpdateTaskStatus_TaskNotFound
    @Test
    void testUpdateTaskStatus_TaskNotFound() {

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L))
                .thenReturn(Optional.empty());


        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.updateTaskStatus(1L, TaskStatus.COMPLETED));
    }

    //testDeleteTask_Success
    @Test
    void testDeleteTask_Success() {

        Task task = new Task();
        task.setId(1L);
        task.setUser(user);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        // Act
        taskService.deleteTask(1L);

        // Assert
        verify(taskRepository).delete(task);
    }

    //    testDeleteTask_TaskNotFound
    @Test
    void testDeleteTask_TaskNotFound() {

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(1L));
    }

    /*****Tests for getTasksByStatus()*******/

    // Success Case – testGetTasksByStatus_Success
    @Test
    void testGetTasksByStatus_Success() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        Task task1 = new Task();
        task1.setId(1L);
        task1.setUser(user);
        task1.setStatus(TaskStatus.PENDING);

        Task task2 = new Task();
        task2.setId(2L);
        task2.setUser(user);
        task2.setStatus(TaskStatus.PENDING);

        List<Task> mockTasks = List.of(task1, task2);

        when(taskRepository.findByUserIdAndStatus(user.getId(), TaskStatus.PENDING))
                .thenReturn(mockTasks);

        // Act
        List<TaskResponse> result = taskService.getTasksByStatus(TaskStatus.PENDING);

        // Assert
        assertEquals(2, result.size());
        assertEquals(TaskStatus.PENDING, result.get(0).status());
        assertEquals(TaskStatus.PENDING, result.get(1).status());
        verify(taskRepository).findByUserIdAndStatus(user.getId(), TaskStatus.PENDING);
    }

    // User Not Found Case – testGetTasksByStatus_UserNotFound
    @Test
    void testGetTasksByStatus_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTasksByStatus(TaskStatus.PENDING));
    }


    /*****Tests for getTasksByDueDate()*******/

    //  Success Case – testGetTasksByDueDate_Success
    @Test
    void testGetTasksByDueDate_Success() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        LocalDate start = LocalDate.of(2025, 10, 1);
        LocalDate end = LocalDate.of(2025, 10, 31);

        Task task1 = new Task();
        task1.setId(1L);
        task1.setUser(user);
        task1.setTitle("Task 1");
        task1.setDueDate(LocalDate.of(2025, 10, 10));

        Task task2 = new Task();
        task2.setId(2L);
        task2.setUser(user);
        task2.setTitle("Task 2");
        task2.setDueDate(LocalDate.of(2025, 10, 20));

        List<Task> mockTasks = List.of(task1, task2);

        when(taskRepository.findByUserIdAndDueDateBetween(user.getId(), start, end))
                .thenReturn(mockTasks);

        // Act
        List<TaskResponse> result = taskService.getTasksByDueDate(start, end);

        // Assert
        assertEquals(2, result.size());
        assertEquals("Task 1", result.get(0).title());
        assertEquals("Task 2", result.get(1).title());
        verify(taskRepository).findByUserIdAndDueDateBetween(user.getId(), start, end);
    }

    //  User Not Found Case – testGetTasksByDueDate_UserNotFound
    @Test
    void testGetTasksByDueDate_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTasksByDueDate(
                        LocalDate.of(2025, 10, 1),
                        LocalDate.of(2025, 10, 31)
                ));
    }

    /*****Tests for searchTasks()*******/

    // Success Case – testSearchTasks_Success
    @Test
    void testSearchTasks_Success() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        Task task1 = new Task();
        task1.setId(1L);
        task1.setUser(user);
        task1.setTitle("Meeting preparation");

        Task task2 = new Task();
        task2.setId(2L);
        task2.setUser(user);
        task2.setTitle("Prepare report");

        List<Task> mockTasks = List.of(task1, task2);

        when(taskRepository.searchTasks(user.getId(), "prepare"))
                .thenReturn(mockTasks);

        // Act
        List<TaskResponse> result = taskService.searchTasks("prepare");

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.get(0).title().toLowerCase().contains("prepar"));
        verify(taskRepository).searchTasks(user.getId(), "prepare");
    }


    // User Not Found Case – testSearchTasks_UserNotFound
    @Test
    void testSearchTasks_UserNotFound() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.searchTasks("meeting"));
    }

    /*****Tests for getTasksByCreatedAtRange()*******/

    // Success Case – testGetTasksByCreatedAtRange_Success
    @Test
    void testGetTasksByCreatedAtRange_Success() {
        // Arrange
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 12, 31);
        Pageable pageable = PageRequest.of(0, 10);

        Task task1 = new Task();
        task1.setId(1L);
        task1.setTitle("Prepare project");
        task1.setUser(user);
        task1.setCreatedAt(LocalDateTime.of(2025, 5, 10, 10, 0));

        Task task2 = new Task();
        task2.setId(2L);
        task2.setTitle("Review documentation");
        task2.setUser(user);
        task2.setCreatedAt(LocalDateTime.of(2025, 6, 20, 12, 0));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findByUserIdAndCreatedAtBetween(
                eq(user.getId()), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(task1, task2)));

        // Act
        Page<TaskResponse> result = taskService.getTasksByCreatedAtRange(start, end, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertTrue(result.getContent().get(0).title().toLowerCase().contains("prepare"));
        verify(taskRepository).findByUserIdAndCreatedAtBetween(
                eq(user.getId()), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable));
    }

    // No Tasks Case – testGetTasksByCreatedAtRange_Empty
    @Test
    void testGetTasksByCreatedAtRange_Empty() {
        // Arrange
        LocalDate start = LocalDate.of(2025, 1, 1);
        LocalDate end = LocalDate.of(2025, 12, 31);
        Pageable pageable = PageRequest.of(0, 10);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.findByUserIdAndCreatedAtBetween(
                eq(user.getId()), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of()));

        // Act
        Page<TaskResponse> result = taskService.getTasksByCreatedAtRange(start, end, pageable);

        // Assert
        assertTrue(result.isEmpty());
        verify(taskRepository).findByUserIdAndCreatedAtBetween(
                eq(user.getId()), any(LocalDateTime.class), any(LocalDateTime.class), eq(pageable));
    }


    /*****Tests for getTaskStats()*******/
    // Success Case – testGetTaskStats_Success
    @Test
    void testGetTaskStats_Success() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(taskRepository.countByUserId(user.getId()))
                .thenReturn(10L);
        when(taskRepository.countByUserIdAndStatus(user.getId(), TaskStatus.COMPLETED))
                .thenReturn(4L);
        when(taskRepository.countByUserIdAndStatus(user.getId(), TaskStatus.PENDING))
                .thenReturn(6L);

        // Act
        StatsResponseDto stats = taskService.getTaskStats();

        // Assert
        assertNotNull(stats);
        assertEquals(10L, stats.totalTasks());
        assertEquals(4L, stats.completedTasks());
        assertEquals(6L, stats.pendingTasks());
        verify(taskRepository, times(1)).countByUserId(user.getId());
        verify(taskRepository, times(1)).countByUserIdAndStatus(user.getId(), TaskStatus.COMPLETED);
    }


    // User Not Found Case – testGetTaskStats_UserNotFound
    @Test
    void testGetTaskStats_UserNotFound() {
        // Arrange
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskStats());

        // Verify no repository calls are made after user not found
        verify(taskRepository, never()).countByUserId(anyLong());
        verify(taskRepository, never()).countByUserIdAndStatus(anyLong(), any());
    }


}
