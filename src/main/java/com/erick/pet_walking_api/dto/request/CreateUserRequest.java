package com.erick.pet_walking_api.dto.request;

import jakarta.validation.constraints.*;

public record CreateUserRequest(
                @NotBlank @Size(max = 100) String firstName,
                @NotBlank @Size(max = 100) String lastName,
                @NotBlank @Email @Size(max = 150) String email,
                @NotBlank @Size(min = 8, max = 72) String password,
                @Size(max = 20) String phone,
                @Size(max = 255) String address) {
}
