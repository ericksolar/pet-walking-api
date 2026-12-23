package com.erick.pet_walking_api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.erick.pet_walking_api.entity.Pet;
import com.erick.pet_walking_api.entity.Species;

public record PetResponse(
        Long id,
        String name,
        Species species,
        String breed,
        LocalDate birthDate,
        String notes,
        BigDecimal weightKg,
        Long ownerId,
        LocalDateTime createdAt) {
    public static PetResponse from(Pet pet) {
        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.getNotes(),
                pet.getWeightKg(),
                pet.getOwner().getId(),
                pet.getCreatedAt());
    }
}
