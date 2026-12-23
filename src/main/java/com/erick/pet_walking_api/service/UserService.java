package com.erick.pet_walking_api.service;

import com.erick.pet_walking_api.dto.request.CreateUserRequest;
import com.erick.pet_walking_api.dto.request.UpdateUserRequest;
import com.erick.pet_walking_api.dto.response.UserResponse;
import com.erick.pet_walking_api.entity.User;
import com.erick.pet_walking_api.exception.BusinessException;
import com.erick.pet_walking_api.exception.ResourceNotFoundException;
import com.erick.pet_walking_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor // Lombok crea el constructor -> inyección de dependencias
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // el bean está en SecurityConfig

    @Transactional
    public UserResponse register(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();

        Optional<User> existente = userRepository.findByEmail(email);

        if (existente.isPresent()) {
            if (existente.get().isDeleted()) {
                throw new BusinessException("El email " + email + " pertenece a una cuenta eliminada");
            }
            throw new BusinessException("Ya existe un usuario con el email " + email);
        }

        User user = new User();

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(email);
        user.setPhone(request.phone());
        user.setAddress(request.address());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAllByDeletedAtIsNull().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(getUserOrThrow(id));
    }

    // Método reutilizable: lo usarán otros services (mascotas, citas)
    @Transactional(readOnly = true)
    public User getUserOrThrow(Long id) {
        return userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario " + id + " no encontrado"));
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        // buscar el usuario con el id getUserOrThrow
        User user = getUserOrThrow(id);

        // comenzar a mappear la respuesta con UpdateUserRequest
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setAddress(request.address());

        // grabar con save
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        User user = getUserOrThrow(id); // 404 si no existe o si ya estaba borrado
        user.delete(); // pone deletedAt y deja el perfil de paseador como no disponible
        // sin save(): el dirty checking hace el UPDATE al terminar la transacción
    }
}
