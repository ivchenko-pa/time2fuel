package org.example.backend.model;

public record Station(
        String id,
        String name,
        String brand,
        String street,
        String place,
        Double lat,
        Double lng,
        Double dist,
        Double diesel,
        Double e5,
        Double e10,
        Boolean isOpen,
        String houseNumber,
        Integer postCode
) {
}
