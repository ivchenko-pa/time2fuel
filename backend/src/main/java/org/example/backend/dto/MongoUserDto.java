package org.example.backend.dto;

import lombok.Builder;

@Builder
public record MongoUserDto(
        String email,
        String name,
        String password,
        String car,
        String consumption,
        String longitude,
        String latitude
) {}
