package com.selvam.taskmanagement.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.selvam.taskmanagement.dto.request.LoginRequest;
import com.selvam.taskmanagement.dto.request.TaskRequest;
import com.selvam.taskmanagement.dto.request.TokenRefreshRequest;
import com.selvam.taskmanagement.dto.request.UserRequest;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.Task;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.enums.TaskStatus;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.TaskRepository;
import com.selvam.taskmanagement.repository.UserRepository;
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
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test-normal-integration")
public class AuthControllerIT {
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

    @Value("${api.prefix}/auth")
    private String authURL;


    @BeforeEach
    void setUp() {

    }

    @Test
    void testRegisterUser_Success() throws Exception {
        UserRequest user = new UserRequest(
                "Test User",
                "testuser@example.com",
                "password123"
        );

        mockMvc.perform(post("/" + authURL + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.email").value("testuser@example.com"));
    }

    // Test for Duplicate Email
    @Test
    void testRegisterUser_DuplicateEmail() throws Exception {
        UserRequest user = new UserRequest(
                "Dup User",
                "duplicate@example.com",
                "password123"
        );

        // First registration succeeds
        mockMvc.perform(post("/" + authURL + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated());

        // Second registration fails
        mockMvc.perform(post("/" + authURL + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().is4xxClientError())
                .andExpect(jsonPath("$.message").value("Email already in use"));
    }

    //Test for User Login - Success
    @Test
    void testLoginUser_Success() throws Exception {
        // Register a user first
        UserRequest user = new UserRequest(
                "Login User",
                "loginuser@example.com",
                "password123"
                );
        mockMvc.perform(post("/" + authURL + "/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated());

        // Then login
        LoginRequest login = new LoginRequest(
                "loginuser@example.com",
                "password123"
        );

        mockMvc.perform(post("/" + authURL + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists());
    }

    @Test
    void testLoginUser_InvalidCredentials() throws Exception {
        LoginRequest login = new LoginRequest(
                "nonexistent@example.com",
                "wrongpass"
        );

        mockMvc.perform(post("/" + authURL + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }


    @Test
    void testRefreshToken_InvalidToken() throws Exception {
        TokenRefreshRequest refresh = new TokenRefreshRequest("invalid-token");

        mockMvc.perform(post("/" + authURL + "/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refresh)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid or expired refresh token"));
    }
}
