package com.example.usermanagement.user.controller;

import com.example.usermanagement.shared.dto.ApiResponse;
import com.example.usermanagement.shared.dto.PageResponse;
import com.example.usermanagement.user.dto.PasswordChangeRequestDto;
import com.example.usermanagement.user.dto.UserRequestDto;
import com.example.usermanagement.user.dto.UserResponseDto;
import com.example.usermanagement.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for User Management endpoints.
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get all users with pagination, sorting and searching.
     * Accessible only by ADMIN.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDto>>> getAllUsers(
            @RequestParam(value = "keyword", required = false, defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "id") String sortBy,
            @RequestParam(value = "sortDir", defaultValue = "asc") String sortDir
    ) {
        PageResponse<UserResponseDto> users = userService.getAllUsers(keyword, page, size, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(users, "Fetched users successfully"));
    }

    /**
     * Get user by ID.
     * Accessible by ADMIN or the owner of the account.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(@PathVariable Long id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user, "Fetched user successfully"));
    }

    /**
     * Get current user profile.
     * Accessible by any authenticated user.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> getCurrentUserProfile() {
        UserResponseDto user = userService.getCurrentUserProfile();
        return ResponseEntity.ok(ApiResponse.success(user, "Fetched current profile successfully"));
    }

    /**
     * Update user by ID.
     * Accessible by ADMIN or owner.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto updatedUser = userService.updateUser(id, userRequestDto);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "User updated successfully"));
    }

    /**
     * Update current user profile.
     * Accessible by any authenticated user.
     */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateCurrentUserProfile(
            @Valid @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto updatedUser = userService.updateCurrentUserProfile(userRequestDto);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "Profile updated successfully"));
    }

    /**
     * Delete user by ID.
     * Accessible only by ADMIN.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", "User deleted successfully"));
    }

    /**
     * Change user password.
     * Accessible by ADMIN or owner.
     */
    @PutMapping("/{id}/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @PathVariable Long id,
            @Valid @RequestBody PasswordChangeRequestDto passwordDto) {
        userService.changePassword(id, passwordDto);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", "Password changed successfully"));
    }
}
