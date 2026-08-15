package com.example.usermanagement.auth.service;

import com.example.usermanagement.auth.dto.AuthResponseDto;
import com.example.usermanagement.auth.dto.LoginRequestDto;
import com.example.usermanagement.auth.dto.RegisterRequestDto;

/**
 * Service interface for authentication operations.
 */
public interface AuthService {

    /**
     * Registers a new user.
     * @param registerRequestDto the registration details
     * @return a success message
     */
    String register(RegisterRequestDto registerRequestDto);

    /**
     * Authenticates a user and returns a JWT token.
     * @param loginRequestDto the login credentials
     * @return AuthResponseDto containing the JWT
     */
    AuthResponseDto login(LoginRequestDto loginRequestDto);

    /**
     * Handles user logout.
     * @return a success message
     */
    String logout();
}
