package com.erick.pet_walking_api.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.erick.pet_walking_api.dto.request.*;
import com.erick.pet_walking_api.entity.ServiceType;
import com.erick.pet_walking_api.entity.Species;

// SIN @Transactional: cada hilo necesita su PROPIA transacción, como en la vida real
@SpringBootTest
public class AppointmentConcurrencyTest {

    @Autowired
    UserService userService;
    @Autowired
    PetService petService;
    @Autowired
    WalkerService walkerService;
    @Autowired
    AppointmentService appointmentService;

    @Test
    void diezReservasSimultaneas_soloUnaGana() throws Exception {
        // Arrange: un dueño con mascota y un paseador (emails únicos para poder repetir
        // el test)
        String tag = UUID.randomUUID().toString().substring(0, 8);
        
        Long ownerId = userService.register(new CreateUserRequest(
                "Ana", "Test", "ana-" + tag + "@test.cl", "password123", null, null)).id();

        Long petId = petService.create(ownerId,
                new CreatePetRequest("Firulais", Species.DOG, null, null, null, null)).id();

        Long walkerUserId = userService.register(new CreateUserRequest(
                "Pedro", "Test", "pedro-" + tag + "@test.cl", "password123", null, null)).id();
                
        Long walkerId = walkerService.createWalkerProfile(walkerUserId,
                new CreateWalkerProfileRequest(null, new BigDecimal("5000"), ServiceType.BOTH)).id();

        var request = new CreateAppointmentRequest(petId, walkerId, ServiceType.WALKING,
                LocalDateTime.now().plusDays(1).withNano(0), 60, null);

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> results = new ArrayList<>();

        // Act: los 10 hilos esperan la "puerta" y reservan a la vez
        for (int i = 0; i < threads; i++) {
            results.add(pool.submit(() -> {
                start.await();
                return appointmentService.create(ownerId, request);
            }));
        }
        start.countDown(); // ¡abre la puerta!

        int ok = 0;
        for (Future<?> f : results) {
            try {
                f.get(10, TimeUnit.SECONDS);
                ok++;
            } catch (ExecutionException e) {
                // esperado: BusinessException "ya tiene una cita en ese horario"
            }
        }
        pool.shutdown();

        // Assert
        assertThat(ok).isEqualTo(1);
    }
}
