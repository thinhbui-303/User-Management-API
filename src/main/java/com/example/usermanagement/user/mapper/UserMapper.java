package com.example.usermanagement.user.mapper;

import com.example.usermanagement.user.dto.UserRequestDto;
import com.example.usermanagement.user.dto.UserResponseDto;
import com.example.usermanagement.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Mapper for converting between User entity and DTOs using MapStruct.
 */
@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true))
public interface UserMapper {

    /**
     * Maps User entity to UserResponseDto.
     * @param user the entity
     * @return the DTO
     */
    UserResponseDto toDto(User user);

    /**
     * Maps UserRequestDto to User entity.
     * Ignore ID, audit fields, and password.
     * @param dto the request DTO
     * @return the entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    User toEntity(UserRequestDto dto);

    /**
     * Updates an existing User entity from a DTO.
     * @param dto the request DTO
     * @param user the entity to update
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromDto(UserRequestDto dto, @MappingTarget User user);
}
