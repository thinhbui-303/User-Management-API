package com.example.usermanagement.auth.service;

import com.example.usermanagement.auth.dto.AuthResponseDto;
import com.example.usermanagement.auth.dto.LoginRequestDto;
import com.example.usermanagement.auth.dto.RegisterRequestDto;
import com.example.usermanagement.shared.exception.BadRequestException;
import com.example.usermanagement.shared.security.JwtTokenProvider;
import com.example.usermanagement.user.entity.Role;
import com.example.usermanagement.user.entity.User;
import com.example.usermanagement.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of AuthService.
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    // Constructor injection
    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    @Transactional
    public String register(RegisterRequestDto registerRequestDto) {
        log.info("Registering new user with username: {}", registerRequestDto.getUsername());

        // Check if username exists
        if (userRepository.existsByUsername(registerRequestDto.getUsername())) {
            log.error("Username already exists: {}", registerRequestDto.getUsername());
            throw new BadRequestException("Username is already taken!");
        }

        // Check if email exists
        if (userRepository.existsByEmail(registerRequestDto.getEmail())) {
            log.error("Email already exists: {}", registerRequestDto.getEmail());
            throw new BadRequestException("Email is already in use!");
        }

        // Create new user
        User user = User.builder()
                .username(registerRequestDto.getUsername())
                .email(registerRequestDto.getEmail())
                .password(passwordEncoder.encode(registerRequestDto.getPassword()))
                .fullName(registerRequestDto.getFullName())
                .role(Role.USER) // Default role
                .build();

        userRepository.save(user);
        log.info("User registered successfully: {}", user.getUsername());

        return "User registered successfully!";
    }

    @Override
    public AuthResponseDto login(LoginRequestDto loginRequestDto) {
        log.info("Authenticating user: {}", loginRequestDto.getUsername());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getUsername(),
                        loginRequestDto.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);

        User user = userRepository.findByUsername(loginRequestDto.getUsername())
                .orElseThrow(() -> new BadRequestException("User not found"));

        log.info("User authenticated successfully, JWT generated for: {}", user.getUsername());

        return AuthResponseDto.builder()
                .accessToken(jwt)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Override
    public String logout() {
        // Since we are using stateless JWT authentication, the server does not hold session state.
        // Logout is primarily handled on the client side by discarding the JWT token.
        // We can just return a success message here or potentially blacklist tokens if a cache/DB was used.
        log.info("Logout requested (stateless JWT).");
        return "Logged out successfully. Please remove the token on the client side.";
    }
}
