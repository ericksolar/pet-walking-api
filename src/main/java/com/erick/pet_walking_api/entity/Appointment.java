package com.erick.pet_walking_api.entity;

import com.erick.pet_walking_api.exception.BusinessException;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "walker_id", nullable = false)
    private WalkerProfile walker;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceType serviceType; // WALKING o PET_SITTING (nunca BOTH)

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private LocalDateTime endAt; // startAt + duración: facilita buscar choques de horario

    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false, precision = 10, scale = 0) // CLP, sin decimales
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Setter(AccessLevel.NONE) // el estado solo cambia con los métodos de abajo
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Column(length = 255)
    private String notes;

    @Column(nullable = false, updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ---- Comportamiento: la cita protege sus propias transiciones de estado ----

    public void confirm() {
        if (status != AppointmentStatus.PENDING) {
            throw new BusinessException("Solo se puede confirmar una cita PENDING (actual: " + status + ")");
        }
        status = AppointmentStatus.CONFIRMED;
    }

    // Tu turno: cancel() y complete()

    public void cancel() {
        if (status != AppointmentStatus.PENDING && status != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Solo se puede cancelar  (actual: " + status + ")");
        }
        status = AppointmentStatus.CANCELLED;
    }

    public void complete() {
        if (status != AppointmentStatus.CONFIRMED) {
            throw new BusinessException("Solo se puede completar una cita  (actual: " + status + ")");
        }
        status = AppointmentStatus.COMPLETED;
    }
}