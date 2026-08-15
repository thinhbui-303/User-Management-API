package com.example.usermanagement.user.dto;

import com.example.usermanagement.user.entity.Role;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for returning user details.
 */
@Data
public class UserResponseDto {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Role role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
