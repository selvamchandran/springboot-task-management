package com.selvam.taskmanagement.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.selvam.taskmanagement.dto.request.LoginRequest;
import com.selvam.taskmanagement.dto.request.TokenRefreshRequest;
import com.selvam.taskmanagement.dto.request.UserRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.MySQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test-container")
class AuthControllerIntegrationTest {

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

    private String refreshToken;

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
