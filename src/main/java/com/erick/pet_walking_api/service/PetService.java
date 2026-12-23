package com.erick.pet_walking_api.service;

import com.erick.pet_walking_api.dto.request.CreatePetRequest;
import com.erick.pet_walking_api.dto.response.PetResponse;
import com.erick.pet_walking_api.entity.Pet;
import com.erick.pet_walking_api.entity.User;
import com.erick.pet_walking_api.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final UserService userService;

    @Transactional
    public PetResponse create(Long userId, CreatePetRequest request) {
        User owner = userService.getUserOrThrow(userId); // 404 si no existe

        Pet pet = new Pet();
        pet.setName(request.name().trim());
        pet.setSpecies(request.species());
        pet.setBreed(request.breed());
        pet.setBirthDate(request.birthDate());
        pet.setWeightKg(request.weightKg());
        pet.setNotes(request.notes());
        pet.setOwner(owner);

        // Regla de negocio: registrar una mascota te convierte en dueño.
        // roles es un Set: si ya era OWNER, no se duplica.
        owner.becomeOwner();

        return PetResponse.from(petRepository.save(pet));
    }

    @Transactional(readOnly = true)
    public List<PetResponse> findByOwner(Long userId) {
        // 1. Verificar que el usuario exista
        userService.getUserOrThrow(userId);

        // 2. Buscar y transformar sus mascotas
        return petRepository.findByOwnerId(userId)
                .stream()
                .map(PetResponse::from)
                .toList();
    }
}
