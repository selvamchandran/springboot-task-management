package com.selvam.taskmanagement.controller;

import com.selvam.taskmanagement.dto.ApiResponseDto;
import com.selvam.taskmanagement.dto.request.LoginRequest;
import com.selvam.taskmanagement.dto.request.TokenRefreshRequest;
import com.selvam.taskmanagement.dto.request.UserRequest;
import com.selvam.taskmanagement.dto.response.AuthResponse;
import com.selvam.taskmanagement.entity.User;
import com.selvam.taskmanagement.repository.UserRepository;
import com.selvam.taskmanagement.security.jwt.JwtUtil;
import com.selvam.taskmanagement.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("${api.prefix}/auth")
public class AuthController {

    // private final UserRepository userRepository;
    //private final PasswordEncoder passwordEncoder;
//    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    private final AuthService authService;


    private final UserRepository userRepository;

    //Register new user
    @Operation(summary = "Register a new user", description = "Registers a new account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid registration details"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto> register(@Valid @RequestBody UserRequest request) {
        User user = authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseDto("User registered successfully", user, HttpStatus.CREATED));

    }

   /* @PostMapping("/register")
    public ResponseEntity<ApiResponseDto> register(@RequestBody User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseDto("User registered successfully", user, HttpStatus.CREATED));
    }*/


    //Login user
    @PostMapping("/login")
    @Operation(
            summary = "User Login",
            description = "Authenticates user credentials and returns both Access and Refresh tokens."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
    })
    public ResponseEntity<ApiResponseDto> login(@RequestBody LoginRequest loginRequest) {
        try {
            AuthResponse response = authService.login(loginRequest);
            return ResponseEntity.ok(new ApiResponseDto("Login successful", response));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponseDto("Invalid credentials", null, HttpStatus.UNAUTHORIZED));
        }

        /*try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.email(), loginRequest.password()));

            User user = userRepository.findByEmail(loginRequest.email())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            String accessToken = jwtUtil.generateToken(loginRequest.email());

            String refreshToken = jwtUtil.generateRefreshToken(loginRequest.email());

            // save refresh token to DB
            user.setRefreshToken(refreshToken);
            userRepository.save(user);

            AuthResponse authResponse = new AuthResponse(accessToken, refreshToken);
            return ResponseEntity.ok(new ApiResponseDto("Login successful", authResponse));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponseDto("Invalid credentials", null, HttpStatus.UNAUTHORIZED));
        }*/
    }

    /*@PostMapping("/login")
    public ResponseEntity<ApiResponseDto> login(@RequestBody User user) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getEmail(), user.getPassword()));
            String token = jwtUtil.generateToken(user.getEmail());

         /*   // Retrieve user details
            User user = userService.getUserByEmail(loginRequest.getEmail());

            // Create login response
            LoginResponse loginResponse = new LoginResponse(
                    user.getId(),
                    user.getEmail(),
                    token,
                    user.getRole()
            );*/

      /*      return ResponseEntity.ok(new ApiResponseDto("Login successful", token));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponseDto("Invalid credentials", null, HttpStatus.UNAUTHORIZED));
        }
    }*/

    //Refresh token
    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh Access Token",
            description = "Generates a new Access Token using a valid Refresh Token. "
                    + "Use this when the current Access Token expires."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token", content = @Content)
    })
    public ResponseEntity<ApiResponseDto> refreshAccessToken(@RequestBody TokenRefreshRequest request) {
        try {
            AuthResponse response = authService.refreshToken(request.refreshToken());
            return ResponseEntity.ok(new ApiResponseDto("Token refreshed", response));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponseDto("Invalid or expired refresh token", null, HttpStatus.UNAUTHORIZED));
        }
        /*String refreshToken = request.refreshToken();

        User user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid refresh token"));


        //Validate token
        String email = jwtUtil.extractUsername(refreshToken);
        if (!user.getEmail().equals(email)) {
            throw new InvalidFieldException("Invalid refresh token");
        }

        String newAccessToken = jwtUtil.generateToken(email);
        AuthResponse authResponse = new AuthResponse(newAccessToken, refreshToken);
        return ResponseEntity.ok(new ApiResponseDto("Refresh Token Success!", authResponse));*/
    }
}
