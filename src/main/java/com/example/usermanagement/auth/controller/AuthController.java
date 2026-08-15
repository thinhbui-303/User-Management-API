package com.example.usermanagement.auth.controller;

import com.example.usermanagement.auth.dto.AuthResponseDto;
import com.example.usermanagement.auth.dto.LoginRequestDto;
import com.example.usermanagement.auth.dto.RegisterRequestDto;
import com.example.usermanagement.auth.service.AuthService;
import com.example.usermanagement.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for authentication endpoints.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    // Constructor injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user.
     * @param registerDto request body
     * @return response with success message
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequestDto registerDto) {
        String response = authService.register(registerDto);
        return new ResponseEntity<>(ApiResponse.success(response, "Registration successful"), HttpStatus.CREATED);
    }

    /**
     * Login an existing user and obtain a JWT.
     * @param loginDto request body
     * @return response with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(@Valid @RequestBody LoginRequestDto loginDto) {
        AuthResponseDto response = authService.login(loginDto);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    /**
     * Logout user.
     * Note: Stateless JWT logout requires the client to discard the token.
     * @return response with success message
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {
        String response = authService.logout();
        return ResponseEntity.ok(ApiResponse.success(response, "Logout successful"));
    }
}
