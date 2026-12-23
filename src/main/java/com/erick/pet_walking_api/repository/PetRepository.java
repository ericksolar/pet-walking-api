package com.erick.pet_walking_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.erick.pet_walking_api.entity.Pet;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByOwnerId(Long ownerId); // buscar por dueño

    // la mascota es de ese dueño
    Optional<Pet> findByIdAndOwnerId(Long id, Long ownerId);

}
