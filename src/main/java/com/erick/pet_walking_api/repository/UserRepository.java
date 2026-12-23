package com.erick.pet_walking_api.repository;

import com.erick.pet_walking_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Incluye borrados A PROPÓSITO: el email de una cuenta borrada sigue ocupado
    // boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);

    // Solo activos
    List<User> findAllByDeletedAtIsNull();

    Optional<User> findByIdAndDeletedAtIsNull(Long id);
}