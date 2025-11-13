package com.selvam.taskmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/*@Data
@AllArgsConstructor
public class LoginResponse {
    private Long userId;
    private String email;
    private String token;
    private String role;
}*/

public record LoginResponse(
    Long userId,
    String email,
    String token
){}

