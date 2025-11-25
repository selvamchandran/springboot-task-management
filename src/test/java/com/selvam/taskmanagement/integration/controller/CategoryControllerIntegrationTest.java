package com.selvam.taskmanagement.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import com.selvam.taskmanagement.dto.request.CategoryRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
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

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test-container")
@Testcontainers
public class CategoryControllerIntegrationTest {

//    private static final String BASE_URL = "/api/v1/categories";
    @Value("${api.prefix}/categories")
    private String categoriesURL;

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

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User testUser;

    @BeforeEach
    void setup() {
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User();
        testUser.setEmail("user@example.com");
        testUser.setPassword("password123");
        testUser.setName("Test User");
        userRepository.save(testUser);
    }


    // 1. Create Category - Success
    @Test
    @WithMockUser(username = "user@example.com")
    void testCreateCategory_Success() throws Exception {
        CategoryRequest request = new CategoryRequest("Work");

        mockMvc.perform(post("/" + categoriesURL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Category created successfully"))
                .andExpect(jsonPath("$.data.name").value("Work"));
    }

    // 2. Create Category - Duplicate
    @Test
    @WithMockUser(username = "user@example.com")
    void testCreateCategory_DuplicateName() throws Exception {
        Category existing = new Category();
        existing.setName("Work");
        existing.setUser(testUser);
        categoryRepository.save(existing);

        CategoryRequest request = new CategoryRequest("Work");

        mockMvc.perform(post("/"+categoriesURL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already")));
    }

    // 3. Get All Categories - Success
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetAllCategories_Success() throws Exception {
        categoryRepository.saveAll(List.of(
                new Category(null, "Work", testUser, null),
                new Category(null, "Personal", testUser, null)
        ));

        mockMvc.perform(get("/"+categoriesURL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Categories retrieved successfully"))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    // 4. Get All Categories - Empty
    @Test
    @WithMockUser(username = "user@example.com")
    void testGetAllCategories_Empty() throws Exception {
        mockMvc.perform(get("/"+categoriesURL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // 5. Delete Category - Success
    @Test
    @WithMockUser(username = "user@example.com")
    void testDeleteCategory_Success() throws Exception {
        Category category = new Category();
        category.setName("Work");
        category.setUser(testUser);
        categoryRepository.save(category);

        mockMvc.perform(delete("/"+categoriesURL + "/{id}", category.getId()))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.message").value("Category deleted successfully"));
    }

    // 6. Delete Category - Not Found
    @Test
    @WithMockUser(username = "user@example.com")
    void testDeleteCategory_NotFound() throws Exception {
        mockMvc.perform(delete("/"+categoriesURL + "/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category not found"));
    }

}
