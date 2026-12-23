package com.erick.pet_walking_api.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.erick.pet_walking_api.entity.Appointment;
import com.erick.pet_walking_api.entity.AppointmentStatus;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // ¿El paseador tiene alguna cita activa que se cruce con [start, end)?
    boolean existsByWalkerIdAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
            Long walkerId,
            Collection<AppointmentStatus> statuses,
            LocalDateTime end,
            LocalDateTime start);

    // Tu turno: las dos consultas para listar (sección 4.1)

    //Citas de un dueño, la más reciente primero
    List<Appointment> findByOwnerIdOrderByStartAtDesc(Long ownerId);

    //Agenda de un paseador, la más próxima primero
    List<Appointment> findByWalkerIdOrderByStartAtAsc(Long walkerId);

    

}
