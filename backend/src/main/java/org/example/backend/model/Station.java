package org.example.backend.model;

import lombok.Builder;
import lombok.With;

@Builder
@With
public record Station(
        String id,
        String name,
        String brand,
        String street,
        String place,
        Double lat,
        Double lng,
        Double dist,
        Double drivingDist,
        Double drivingDuration,
        Double diesel,
        Double e5,
        Double e10,
        Boolean isOpen,
        String houseNumber,
        Integer postCode
) {
}
