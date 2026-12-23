package com.erick.pet_walking_api.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.erick.pet_walking_api.entity.ServiceType;

@Component
public class PetSittingPriceCalculator implements PriceCalculator {

    @Override
    public ServiceType supports() {
        return ServiceType.PET_SITTING;
    }

    @Override
    public BigDecimal calculate(BigDecimal pricePerHour, int minutes) {
        // Primero multiplicar y DESPUÉS dividir: 50/60 = 0,8333... no es exacto en
        // BigDecimal
        return pricePerHour
                .multiply(BigDecimal.valueOf(Math.max(minutes, 120)))
                .divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP); // 0 decimales: pesos
    }

}
