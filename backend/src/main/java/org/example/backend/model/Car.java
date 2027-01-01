package org.example.backend.model;

import lombok.Builder;

@Builder
public record Car(
        String brand,
        String model,
        String yearOfProduction,
        String engine,
        Double tankVolume,
        FuelType fuelType,
        String consumption
) {
}
