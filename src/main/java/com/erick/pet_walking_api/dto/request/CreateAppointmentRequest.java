package com.erick.pet_walking_api.dto.request;

import java.time.LocalDateTime;

import com.erick.pet_walking_api.entity.ServiceType;
import jakarta.validation.constraints.*;

public record CreateAppointmentRequest(
        @NotNull Long petId,
        @NotNull Long walkerId,
        @NotNull ServiceType serviceType,
        @NotNull @Future LocalDateTime startAt,
        @NotNull @Min(30) @Max(480) Integer durationMinutes,   // entre 30 min y 8 horas
        @Size(max = 255) String notes
) {}
