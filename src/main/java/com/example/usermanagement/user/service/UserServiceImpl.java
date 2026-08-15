package com.example.usermanagement.user.service;

import com.example.usermanagement.shared.dto.PageResponse;
import com.example.usermanagement.shared.exception.BadRequestException;
import com.example.usermanagement.shared.exception.ResourceNotFoundException;
import com.example.usermanagement.user.dto.PasswordChangeRequestDto;
import com.example.usermanagement.user.dto.UserRequestDto;
import com.example.usermanagement.user.dto.UserResponseDto;
import com.example.usermanagement.user.entity.Role;
import com.example.usermanagement.user.entity.User;
import com.example.usermanagement.user.mapper.UserMapper;
import com.example.usermanagement.user.repository.UserRepository;
import com.example.usermanagement.user.repository.UserSpecification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of UserService.
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResponse<UserResponseDto> getAllUsers(String keyword, int page, int size, String sortBy, String sortDir) {
        log.info("Fetching all users with keyword: {}, page: {}, size: {}", keyword, page, size);

        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<User> userPage = userRepository.findAll(UserSpecification.searchByKeyword(keyword), pageable);

        List<UserResponseDto> content = userPage.getContent().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());

        return PageResponse.<UserResponseDto>builder()
                .content(content)
                .pageNumber(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .build();
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        log.info("Fetching user by id: {}", id);
        User user = findUserEntityById(id);
        
        // Security check: only ADMIN or the owner can access this profile
        checkOwnershipOrAdmin(user.getUsername());
        
        return userMapper.toDto(user);
    }

    @Override
    public UserResponseDto getCurrentUserProfile() {
        String currentUsername = getCurrentUsername();
        log.info("Fetching profile for current user: {}", currentUsername);
        
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto userRequestDto) {
        log.info("Updating user with id: {}", id);
        User user = findUserEntityById(id);

        // Security check
        checkOwnershipOrAdmin(user.getUsername());

        // Validate uniqueness if username or email changes
        if (!user.getUsername().equals(userRequestDto.getUsername()) && userRepository.existsByUsername(userRequestDto.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }
        if (!user.getEmail().equals(userRequestDto.getEmail()) && userRepository.existsByEmail(userRequestDto.getEmail())) {
            throw new BadRequestException("Email is already in use");
        }

        userMapper.updateEntityFromDto(userRequestDto, user);

        // Only ADMIN can change roles
        if (isAdmin() && userRequestDto.getRole() != null) {
            user.setRole(userRequestDto.getRole());
        }

        user = userRepository.save(user);
        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public UserResponseDto updateCurrentUserProfile(UserRequestDto userRequestDto) {
        String currentUsername = getCurrentUsername();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return updateUser(user.getId(), userRequestDto);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);
        User user = findUserEntityById(id);
        
        // Only ADMIN can delete, checked at controller level via @PreAuthorize, but safety check here
        if (!isAdmin()) {
            throw new AccessDeniedException("Only ADMIN can delete users");
        }
        
        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void changePassword(Long id, PasswordChangeRequestDto passwordDto) {
        log.info("Changing password for user id: {}", id);
        User user = findUserEntityById(id);

        // Security check
        checkOwnershipOrAdmin(user.getUsername());

        if (!passwordEncoder.matches(passwordDto.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid old password");
        }

        user.setPassword(passwordEncoder.encode(passwordDto.getNewPassword()));
        userRepository.save(user);
    }

    private User findUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User not authenticated");
        }
        return authentication.getName();
    }

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + Role.ADMIN.name()));
    }

    private void checkOwnershipOrAdmin(String targetUsername) {
        String currentUsername = getCurrentUsername();
        if (!currentUsername.equals(targetUsername) && !isAdmin()) {
            log.error("Access denied. User {} attempted to modify/access resource of {}", currentUsername, targetUsername);
            throw new AccessDeniedException("You don't have permission to perform this action");
        }
    }
}
