package com.example.usermanagement.user.dto;

import com.example.usermanagement.user.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating or updating a user.
 */
@Data
public class UserRequestDto {

    @NotBlank(message = "Username is required")
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "Username must be 3-20 chars, alphanumeric and underscore only")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @Size(max = 100, message = "Full name must be at most 100 characters")
    private String fullName;

    private Role role;
}
