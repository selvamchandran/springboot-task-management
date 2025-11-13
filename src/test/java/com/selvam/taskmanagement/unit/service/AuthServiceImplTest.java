package com.selvam.taskmanagement.unit.service;

import com.selvam.taskmanagement.dto.request.LoginRequest;
import com.selvam.taskmanagement.dto.request.UserRequest;
import com.selvam.taskmanagement.dto.response.AuthResponse;
import com.selvam.taskmanagement.entity.Category;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.exceptions.DuplicateResourceException;
import com.selvam.taskmanagement.exceptions.ResourceNotFoundException;
import com.selvam.taskmanagement.repository.CategoryRepository;
import com.selvam.taskmanagement.repository.UserRepository;
import com.selvam.taskmanagement.security.jwt.JwtUtil;
import com.selvam.taskmanagement.service.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Tag("unit")
@ActiveProfiles("test-old")
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private AuthenticationManager authenticationManager;
    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    //  registerUser() Tests
//  Case 1 — Successful registration
    @Test
    void registerUser_shouldCreateUserAndDefaultCategory() {
        //Arrange
        UserRequest request = new UserRequest("John", "john@example.com", "password123");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        // Act
        User result = authService.registerUser(request);

        // Assert
        assertNotNull(result);
        assertEquals("john@example.com", result.getEmail());
        verify(categoryRepository, times(1)).save(any(Category.class));
        verify(userRepository, times(1)).save(any(User.class));
    }

    //    Case 2 — Duplicate email
    @Test
    void registerUser_shouldThrowDuplicateResourceException_whenEmailExists() {
        //Arrange
        UserRequest request = new UserRequest("John", "john@example.com", "password123");
        when(userRepository.existsByEmail(request.email())).thenReturn(true);

        //Act and Assert
        assertThrows(DuplicateResourceException.class, () -> authService.registerUser(request));

        verify(userRepository, never()).save(any(User.class));
    }

    //  login() Tests
    //  Case 1 — Successful login
    @Test
    void login_shouldReturnAuthResponse_whenCredentialsValid() {
        //Arrange
        LoginRequest request = new LoginRequest("john@example.com", "password123");
        User user = new User();
        user.setEmail(request.email());

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(request.email())).thenReturn("accessToken");
        when(jwtUtil.generateRefreshToken(request.email())).thenReturn("refreshToken");

        //Act
        AuthResponse response = authService.login(request);

        //Assert
        assertNotNull(response);
        assertEquals("accessToken", response.accessToken());
        assertEquals("refreshToken", response.refreshToken());
        verify(userRepository).save(user);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    //Case 2 — User not found
    @Test
    void login_shouldThrowException_whenUserNotFound() {
        LoginRequest request = new LoginRequest("unknown@example.com", "password123");

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));

        assertThrows(ResourceNotFoundException.class, () -> authService.login(request));
    }

    //Case 3 - Invalid Credentials
    @Test
    void login_shouldThrowException_whenInvalidCredentials() {
        // Arrange
        LoginRequest request = new LoginRequest("user@example.com", "wrongpassword");

        // Simulate authentication failure
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Act & Assert
        AuthenticationException exception = assertThrows(
                AuthenticationException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid credentials", exception.getMessage());
    }


    //refreshToken() Tests
    // Case 1 — Valid refresh token
    @Test
    void refreshToken_shouldReturnNewAccessToken_whenValid(){
        //Arrange
        String refreshToken = "validRefreshToken";
        String email = "john@example.com";
        User user = new User();
        user.setEmail(email);
        user.setRefreshToken(refreshToken);

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.extractUsername(refreshToken)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(email)).thenReturn("newAccessToken");

        //Act
        AuthResponse response = authService.refreshToken(refreshToken);

        assertEquals("newAccessToken", response.accessToken());
        assertEquals(refreshToken, response.refreshToken());
    }

    //Case 2 — Invalid or expired token
    @Test
    void refreshToken_shouldThrowException_whenTokenInvalid() {
        String invalidToken = "invalidToken";
        when(jwtUtil.validateToken(invalidToken)).thenReturn(false);

        assertThrows(AuthenticationException.class, () -> authService.refreshToken(invalidToken));
    }

    //Case 3 — Token mismatch
    @Test
    void refreshToken_shouldThrowException_whenTokenMismatch() {
        //Arrange
        String token = "oldToken";
        String email = "john@example.com";
        User user = new User();
        user.setEmail(email);
        user.setRefreshToken("differentToken");

        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.extractUsername(token)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        //Act and Assert
        assertThrows(AuthenticationException.class, () -> authService.refreshToken(token));
    }

}