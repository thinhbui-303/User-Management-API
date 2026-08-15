package com.example.usermanagement.user.service;

import com.example.usermanagement.shared.dto.PageResponse;
import com.example.usermanagement.user.dto.PasswordChangeRequestDto;
import com.example.usermanagement.user.dto.UserRequestDto;
import com.example.usermanagement.user.dto.UserResponseDto;

/**
 * Service interface for user management operations.
 */
public interface UserService {

    /**
     * Get paginated and sorted list of users, with optional keyword search.
     * @param keyword search term
     * @param page page number (0-based)
     * @param size page size
     * @param sortBy sort field
     * @param sortDir sort direction (asc, desc)
     * @return PageResponse containing UserResponseDto list
     */
    PageResponse<UserResponseDto> getAllUsers(String keyword, int page, int size, String sortBy, String sortDir);

    /**
     * Get user by ID.
     * @param id user ID
     * @return UserResponseDto
     */
    UserResponseDto getUserById(Long id);

    /**
     * Get currently authenticated user profile.
     * @return UserResponseDto
     */
    UserResponseDto getCurrentUserProfile();

    /**
     * Update an existing user.
     * @param id user ID
     * @param userRequestDto update details
     * @return updated UserResponseDto
     */
    UserResponseDto updateUser(Long id, UserRequestDto userRequestDto);

    /**
     * Update current user profile.
     * @param userRequestDto update details
     * @return updated UserResponseDto
     */
    UserResponseDto updateCurrentUserProfile(UserRequestDto userRequestDto);

    /**
     * Delete a user by ID.
     * @param id user ID
     */
    void deleteUser(Long id);

    /**
     * Change user password.
     * @param id user ID
     * @param passwordDto password change request payload
     */
    void changePassword(Long id, PasswordChangeRequestDto passwordDto);
}
