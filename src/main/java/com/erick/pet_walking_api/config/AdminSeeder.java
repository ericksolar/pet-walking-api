package com.erick.pet_walking_api.config;

import com.erick.pet_walking_api.entity.User;
import com.erick.pet_walking_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nadie puede volverse ADMIN por la API. Este runner crea uno al arrancar,
 * solo si existen PETWALK_ADMIN_EMAIL y PETWALK_ADMIN_PASSWORD y ese email aún no está registrado.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()) {
            return; // sin variables → no hace nada
        }
        String normalized = email.trim().toLowerCase();
        if (userRepository.findByEmail(normalized).isPresent()) {
            return; // ya existe: no lo tocamos
        }

        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("Pet Walking");
        admin.setEmail(normalized);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.grantAdmin();
        userRepository.save(admin);

        log.info("Usuario ADMIN creado: {}", normalized);
    }
}
