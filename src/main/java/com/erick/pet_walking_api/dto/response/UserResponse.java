package com.erick.pet_walking_api.dto.response;

import com.erick.pet_walking_api.entity.Role;
import com.erick.pet_walking_api.entity.User;

import java.time.LocalDateTime;
import java.util.Set;

public record UserResponse (
            Long id,
            String firstName,
            String lastName,
            String email,
            String phone,
            String address,
            Set<Role> roles,
            LocalDateTime createdAt
    ) {
    // Convierte Entity -> DTO en un solo lugar
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                Set.copyOf(user.getRoles()),
                user.getCreatedAt()
            );
        }
    }
