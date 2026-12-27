package org.example.backend.dto;

import lombok.Builder;
import lombok.With;
import org.example.backend.model.Car;

@Builder
@With
public record MongoUserDto(
        String email,
        String name,
        String password,
        Car car,
        String longitude,
        String latitude
) {}
