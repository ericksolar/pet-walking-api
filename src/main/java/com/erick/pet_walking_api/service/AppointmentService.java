package com.erick.pet_walking_api.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.erick.pet_walking_api.dto.request.CreateAppointmentRequest;
import com.erick.pet_walking_api.dto.response.AppointmentResponse;
import com.erick.pet_walking_api.entity.*;
import com.erick.pet_walking_api.exception.BusinessException;
import com.erick.pet_walking_api.exception.ResourceNotFoundException;
import com.erick.pet_walking_api.pricing.PriceCalculator;
import com.erick.pet_walking_api.repository.AppointmentRepository;
import com.erick.pet_walking_api.repository.PetRepository;
import com.erick.pet_walking_api.repository.WalkerProfileRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    // Estados que "ocupan" la agenda del paseador
    private static final List<AppointmentStatus> ACTIVE = List.of(AppointmentStatus.PENDING,
            AppointmentStatus.CONFIRMED);

    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final WalkerProfileRepository walkerProfileRepository;
    private final UserService userService;
    private final List<PriceCalculator> priceCalculators;

    @Transactional
    public AppointmentResponse create(Long userId, CreateAppointmentRequest request) {
        // 1. Dueño
        User owner = userService.getUserOrThrow(userId);

        // 2. Mascota de ESE dueño (si es de otro, para él "no existe")
        Pet pet = petRepository.findByIdAndOwnerId(request.petId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Mascota " + request.petId() + " no encontrada para el usuario " + userId));

        // 3. Paseador
        WalkerProfile walker = getWalkerOrThrow(request.walkerId());
        if (!walker.isAvailable()) {
            throw new BusinessException("El paseador no está disponible");
        }

        // 4. No reservarse a uno mismo
        if (walker.getUser().getId().equals(owner.getId())) {
            throw new BusinessException("No puedes reservarte a ti mismo");
        }

        // 5. ¿Ofrece ese servicio?
        ServiceType type = request.serviceType();
        if (type == ServiceType.BOTH) {
            throw new BusinessException("Elige WALKING o PET_SITTING para la cita");
        }
        if (walker.getServiceType() != ServiceType.BOTH && walker.getServiceType() != type) {
            throw new BusinessException("El paseador no ofrece " + type);
        }

        // 6. Choque de horario
        LocalDateTime start = request.startAt();
        LocalDateTime end = start.plusMinutes(request.durationMinutes());
        boolean busy = appointmentRepository
                .existsByWalkerIdAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
                        walker.getId(), ACTIVE, end, start);
        if (busy) {
            throw new BusinessException("El paseador ya tiene una cita en ese horario");
        }

        // 7. Precio (polimorfismo: no sabemos ni nos importa qué clase concreta
        // calcula)
        var price = calculatorFor(type).calculate(walker.getPricePerHour(), request.durationMinutes());

        Appointment appointment = new Appointment();
        appointment.setPet(pet);
        appointment.setOwner(owner);
        appointment.setWalker(walker);
        appointment.setServiceType(type);
        appointment.setStartAt(start);
        appointment.setEndAt(end);
        appointment.setDurationMinutes(request.durationMinutes());
        appointment.setTotalPrice(price);
        appointment.setNotes(request.notes());

        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse confirm(Long appointmentId) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        appointment.confirm(); // la entidad valida la transición
        return AppointmentResponse.from(appointment); // sin save(): dirty checking
    }

    // ---- Tu turno ----
    // cancel(Long appointmentId) → igual que confirm()
    @Transactional
    public AppointmentResponse cancel(Long appointmentId) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        appointment.cancel(); // la entidad valida la transición
        return AppointmentResponse.from(appointment); // sin save(): dirty checking
    }

    // complete(Long appointmentId) → igual que confirm()
    @Transactional
    public AppointmentResponse complete(Long appointmentId) {
        Appointment appointment = getAppointmentOrThrow(appointmentId);
        appointment.complete(); // la entidad valida la transición
        return AppointmentResponse.from(appointment); // sin save(): dirty checking
    }

    // findByOwner(Long userId) → getUserOrThrow +
    // findByOwnerIdOrderByStartAtDesc,readOnly
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findByOwner(Long userId) {
        userService.getUserOrThrow(userId); // 404 si no existe
        return appointmentRepository.findByOwnerIdOrderByStartAtDesc(userId)
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    // findByWalker(Long walkerId) → getWalkerOrThrow +
    // findByWalkerIdOrderByStartAtAsc, readOnly
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findByWalker(Long walkerId) {
        getWalkerOrThrow(walkerId); // 404 si no existe
        return appointmentRepository.findByWalkerIdOrderByStartAtAsc(walkerId)
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    // ---- Helpers ----

    private Appointment getAppointmentOrThrow(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita " + id + " no encontrada"));
    }

    private WalkerProfile getWalkerOrThrow(Long id) {
        return walkerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paseador " + id + " no encontrado"));
    }

    private PriceCalculator calculatorFor(ServiceType type) {
        return priceCalculators.stream()
                .filter(c -> c.supports() == type)
                .findFirst()
                .orElseThrow(() -> new BusinessException("Servicio no soportado: " + type));
    }
}
