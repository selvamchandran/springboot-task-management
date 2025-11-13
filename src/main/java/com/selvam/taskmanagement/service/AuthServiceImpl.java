package com.selvam.taskmanagement.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Override
    public User registerUser(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already in use");
        }

        // create user
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        // set other fields like name, roles, etc.

        User savedUser = userRepository.save(user);

        // create default category for the new user
        Category uncategorized = Category.builder()
                .name("Uncategorized")
                .user(savedUser)
                .build();

        categoryRepository.save(uncategorized);

        return savedUser;
    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(), loginRequest.password()));

        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String accessToken = jwtUtil.generateToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        // Validate the refresh token
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new AuthenticationException("Invalid or expired refresh token") {};
        }

        String email = jwtUtil.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Ensure token matches what’s stored
        if (!refreshToken.equals(user.getRefreshToken())) {
            throw new AuthenticationException("Refresh token mismatch") {};
        }

        // Generate new access token
        String newAccessToken = jwtUtil.generateToken(email);

        return new AuthResponse(newAccessToken, refreshToken); // reuse existing refresh token
    }
}
