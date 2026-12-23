package com.erick.pet_walking_api.dto.response;

import com.erick.pet_walking_api.entity.ServiceType;
import com.erick.pet_walking_api.entity.WalkerProfile;

import java.math.BigDecimal;

public record WalkerProfileResponse(
        Long id,
        String firstName,
        String lastName,
        String bio,
        BigDecimal pricePerHour,
        ServiceType serviceType,
        boolean available) {
    // Convierte Entity -> DTO en un solo lugar
    public static WalkerProfileResponse from(WalkerProfile walker) {
        return new WalkerProfileResponse(
                walker.getId(),
                walker.getUser().getFirstName(),
                walker.getUser().getLastName(),
                walker.getBio(),
                walker.getPricePerHour(),
                walker.getServiceType(),
                walker.isAvailable());
    }
}
