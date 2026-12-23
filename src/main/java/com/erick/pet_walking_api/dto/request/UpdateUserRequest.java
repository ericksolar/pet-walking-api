package com.erick.pet_walking_api.dto.request;

import jakarta.validation.constraints.*;


public record UpdateUserRequest (
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 20) String phone,
        @Size(max = 255) String address
){}
