package com.erick.pet_walking_api.dto.request;

import com.erick.pet_walking_api.entity.Species;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePetRequest(
        @NotBlank @Size(max = 80) String name,
        @NotNull Species species,
        @Size(max = 80) String breed,
        @Past LocalDate birthDate,
        @Positive BigDecimal weightKg,
        @Size(max = 255) String notes) {
}
