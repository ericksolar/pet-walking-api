package com.erick.pet_walking_api.dto.request;

import com.erick.pet_walking_api.entity.ServiceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateWalkerProfileRequest(
        @Size(max = 255) String bio,
        @NotNull @Positive BigDecimal pricePerHour,
        @NotNull ServiceType serviceType
) {

}
