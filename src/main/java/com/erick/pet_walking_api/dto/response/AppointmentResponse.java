package com.erick.pet_walking_api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.erick.pet_walking_api.entity.Appointment;
import com.erick.pet_walking_api.entity.AppointmentStatus;
import com.erick.pet_walking_api.entity.ServiceType;

public record AppointmentResponse(
        Long id,
        Long petId,
        String petName,
        Long ownerId,
        Long walkerId,
        String walkerName,
        ServiceType serviceType,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Integer durationMinutes,
        BigDecimal totalPrice,
        AppointmentStatus status,
        String notes,
        LocalDateTime createdAt) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getPet().getId(),
                a.getPet().getName(),
                a.getOwner().getId(),
                a.getWalker().getId(),
                a.getWalker().getUser().getFirstName() + " " + a.getWalker().getUser().getLastName(),
                a.getServiceType(),
                a.getStartAt(),
                a.getEndAt(),
                a.getDurationMinutes(),
                a.getTotalPrice(),
                a.getStatus(),
                a.getNotes(),
                a.getCreatedAt());
    }

}
