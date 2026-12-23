package com.erick.pet_walking_api.pricing;

import java.math.BigDecimal;

import com.erick.pet_walking_api.entity.ServiceType;

public interface PriceCalculator {

    ServiceType supports();

    BigDecimal calculate(BigDecimal pricePerHour, int minutes);
}