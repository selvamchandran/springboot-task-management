package com.selvam.taskmanagement.service;

import com.selvam.taskmanagement.dto.request.LoginRequest;
import com.selvam.taskmanagement.dto.request.UserRequest;
import com.selvam.taskmanagement.dto.response.AuthResponse;
import com.selvam.taskmanagement.entity.User;

public interface AuthService {

    User registerUser(UserRequest request);

    AuthResponse login(LoginRequest loginRequest);

    AuthResponse refreshToken(String refreshToken);
}
