package com.selvam.taskmanagement.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.selvam.taskmanagement.dto.request.TaskRequest;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.Task;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.enums.TaskStatus;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.TaskRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Tag;

@Tag("integration")
@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
//@ActiveProfiles("test")
public class TaskControllerIntegrationTest {

    // 🔹 Step 1: Define a reusable MySQL container
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    // 🔹 Step 2: Dynamically override Spring datasource properties
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    /*@Autowired
    private MockMvc mockMvc;

    @Value("${api.prefix}/tasks")
    private String tasksURL;

    @Test
    void testGetAllTasks_ShouldReturn200() throws Exception {
        mockMvc.perform(get("/" + tasksURL))
                .andExpect(status().isOk());
    }
*/
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private TaskRepository taskRepository;

    private User testUser;
    private Category category;

    @Value("${api.prefix}/tasks")
    private String tasksURL;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User();
        testUser.setEmail("user@example.com");
        testUser.setPassword("password123");
        testUser.setName("Test User");
        userRepository.save(testUser);

        category = new Category();
        category.setName("Work");
        category.setUser(testUser);
        categoryRepository.save(category);
    }

    // =============== Your Tests (Unchanged Below) ===============

    @Test
    @WithMockUser(username = "user@example.com")
    void testCreateTask_Success() throws Exception {
        TaskRequest request = new TaskRequest(
                "Integration Task",
                "Integration test description",
                LocalDate.now().plusDays(3),
                category.getId()
        );

        mockMvc.perform(post("/" + tasksURL + "/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Task created successfully"))
                .andExpect(jsonPath("$.data.title").value("Integration Task"))
                .andExpect(jsonPath("$.data.status").value(TaskStatus.PENDING.name()));
    }

    @Test
    @WithMockUser(username = "user@example.com")
    void testGetAllTasks_withPagination() throws Exception {
       // Task task1 = new Task("Task 1", "Description 1", LocalDate.now().plusDays(1), TaskStatus.PENDING, testUser, category);
        Task task1 = new Task();
        task1.setTitle("Task 1");
        task1.setDescription("Description 1");
        task1.setDueDate(LocalDate.now().plusDays(1));
        task1.setStatus(TaskStatus.PENDING);
        task1.setCreatedAt(LocalDateTime.now());
        task1.setUpdatedAt(LocalDateTime.now());
        task1.setUser(testUser);

        //Task task2 = new Task("Task 2", "Description 2", LocalDate.now().plusDays(2), TaskStatus.PENDING, testUser, category);
        //Task task3 = new Task("Task 3", "Description 3", LocalDate.now().plusDays(3), TaskStatus.PENDING, testUser, category);

        Task task2 = new Task();
        task2.setTitle("Task 2");
        task2.setDescription("Description 2");
        task2.setDueDate(LocalDate.now().plusDays(2));
        task2.setStatus(TaskStatus.PENDING);
        task2.setCreatedAt(LocalDateTime.now());
        task2.setUpdatedAt(LocalDateTime.now());
        task2.setUser(testUser);

        Task task3 = new Task();
        task3.setTitle("Task 3");
        task3.setDescription("Description 3");
        task3.setDueDate(LocalDate.now().plusDays(3));
        task3.setStatus(TaskStatus.PENDING);
        task3.setCreatedAt(LocalDateTime.now());
        task3.setUpdatedAt(LocalDateTime.now());
        task3.setUser(testUser);

        taskRepository.saveAll(List.of(task1, task2, task3));

        mockMvc.perform(get("/" + tasksURL)
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "dueDate")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Tasks retrieved successfully")))
                .andExpect(jsonPath("$.data.content", hasSize(2)));
    }

    //Get Task By Id
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTaskById_Success() throws Exception {
        Task task = new Task();
        task.setTitle("Sample Task");
        task.setDescription("Test description");
        task.setUser(testUser);
        task.setDueDate(LocalDate.now().plusDays(3));
        taskRepository.save(task);

        mockMvc.perform(get("/" + tasksURL + "/{id}", task.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Sample Task"))
                .andExpect(jsonPath("$.data.description").value("Test description"));
    }

    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTaskById_NotFound() throws Exception {
        mockMvc.perform(get("/" + tasksURL + "/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }

    //Update Task Success Test
    @Test
    @WithMockUser(username = "user@example.com")
    void testUpdateTask_Success() throws Exception {
        Task task = new Task();
        task.setTitle("Old Title");
        task.setDescription("Old Description");
        task.setDueDate(LocalDate.now().plusDays(3));
        task.setStatus(TaskStatus.PENDING);
        task.setCategory(category);
        task.setUser(testUser);
        taskRepository.save(task);


        // Prepare update request
        TaskRequest updateRequest = new TaskRequest(
                "New Title",
                "Updated Description",
                LocalDate.now().plusDays(5),
                category.getId()
        );

        // Act & Assert
        mockMvc.perform(put("/" + tasksURL + "/update/{id}", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(jsonPath("$.message").value("Success!"))
                .andExpect(jsonPath("$.data.title").value("New Title"))
                .andExpect(jsonPath("$.data.description").value("Updated Description"));
    }

    //Update Task Not Found test
    @Test
    @WithMockUser(username = "user@example.com")
    void testUpdateTask_TaskNotFound() throws Exception {
        // Prepare update request
        TaskRequest updateRequest = new TaskRequest(
                "Updated Title",
                "Updated Description",
                LocalDate.now().plusDays(5),
                null
        );

        mockMvc.perform(put("/" + tasksURL + "/update/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }

    //Delete Task Success
    @Test
    @WithMockUser(username = "user@example.com")
    void testDeleteTask_Success() throws Exception {
        // Arrange
        Task task = new Task();
        task.setTitle("Task to delete");
        task.setDescription("Will be deleted soon");
        task.setStatus(TaskStatus.PENDING);
        task.setUser(testUser);
        task.setDueDate(LocalDate.now().plusDays(1));
        task.setCreatedAt(LocalDateTime.now());
        taskRepository.save(task);

        // Act & Assert
        mockMvc.perform(delete("/" + tasksURL + "/delete/{id}", task.getId()))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.message").value("Task deleted successfully"));
    }

    //Delete task Not Found

    @Test
    @WithMockUser(username = "user@example.com")
    void testDeleteTask_NotFound() throws Exception {
        mockMvc.perform(delete("/" + tasksURL + "/delete/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }


    //Get Tasks By Status Success

    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTasksByStatus_Success() throws Exception {
        // Arrange
        Task task1 = new Task();
        task1.setTitle("Completed Task 1");
        task1.setDescription("Task 1 Description");
        task1.setStatus(TaskStatus.COMPLETED);
        task1.setUser(testUser);
        task1.setDueDate(LocalDate.now().plusDays(1));
        task1.setCreatedAt(LocalDateTime.now());

        Task task2 = new Task();
        task2.setTitle("Completed Task 2");
        task2.setDescription("Task 2 Description");
        task2.setStatus(TaskStatus.COMPLETED);
        task2.setUser(testUser);
        task2.setDueDate(LocalDate.now().plusDays(2));
        task2.setCreatedAt(LocalDateTime.now());

        taskRepository.saveAll(List.of(task1, task2));

        // Act & Assert
        mockMvc.perform(get("/" + tasksURL + "/status/{status}", TaskStatus.COMPLETED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Success!"))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].status").value("COMPLETED"));
    }


    //Get Empty Result Tasks By Status
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTasksByStatus_EmptyResult() throws Exception {
        mockMvc.perform(get("/" + tasksURL + "/status/{status}", TaskStatus.PENDING))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    // Get Tasks By Created Date Success
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTasksByCreatedDate_Success() throws Exception {
        // Arrange
        LocalDateTime now = LocalDateTime.now();

        Task task1 = new Task();
        task1.setTitle("Task 1");
        task1.setDescription("Task 1 Created Before 3 Days");
        task1.setUser(testUser);
        task1.setCreatedAt(now.minusDays(3));
        task1.setDueDate(LocalDate.now().plusDays(1));
        task1.setStatus(TaskStatus.PENDING);

        Task task2 = new Task();
        task2.setTitle("Task 2");
        task2.setDescription("Task 2 Created Before 1 Day");
        task2.setUser(testUser);
        task2.setCreatedAt(now.minusDays(1));
        task2.setDueDate(LocalDate.now().plusDays(2));
        task2.setStatus(TaskStatus.PENDING);

        taskRepository.saveAll(List.of(task1, task2));

        // Act & Assert
        mockMvc.perform(get("/" + tasksURL + "/created-date")
                        .param("start", now.minusDays(5).toLocalDate().toString())
                        .param("end", now.toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].title").value("Task 1"))
                .andExpect(jsonPath("$.data.content[0].description").value("Task 1 Created Before 3 Days"));
    }


    // Get Tasks By Created Date Empty Result
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTasksByCreatedDate_EmptyResult() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/" + tasksURL + "/created-date")
                        .param("start", "2025-01-01")
                        .param("end", "2025-01-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty());
    }


    // Get Task Stats Success
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTaskStats_Success() throws Exception {
        // Arrange
        Task pendingTask = new Task();
        pendingTask.setTitle("Pending Task");
        pendingTask.setDescription("This Task is Pending");
        pendingTask.setUser(testUser);
        pendingTask.setStatus(TaskStatus.PENDING);
        pendingTask.setDueDate(LocalDate.now().plusDays(2));

        Task completedTask = new Task();
        completedTask.setTitle("Completed Task");
        completedTask.setDescription("This Task is Completed");
        completedTask.setUser(testUser);
        completedTask.setStatus(TaskStatus.COMPLETED);
        completedTask.setDueDate(LocalDate.now().plusDays(1));

        taskRepository.saveAll(List.of(pendingTask, completedTask));

        // Act & Assert
        mockMvc.perform(get("/" + tasksURL + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingTasks").value(1))
                .andExpect(jsonPath("$.data.completedTasks").value(1));
    }

    // Get Task Stats Empty
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetTaskStats_Empty() throws Exception {
        mockMvc.perform(get("/" + tasksURL + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingTasks").value(0))
                .andExpect(jsonPath("$.data.completedTasks").value(0));
    }

}

