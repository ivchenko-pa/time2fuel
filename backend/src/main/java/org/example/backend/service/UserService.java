package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.MongoUserDto;
import org.example.backend.model.MongoUser;
import org.example.backend.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;

    public MongoUserDto getProfile(String email) throws UsernameNotFoundException {
        MongoUser mongoUser = repo.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                String.format("User with %s could not be found.", email)
                        )
                );

        return MongoUserDto.builder()
                .name(mongoUser.name())
                .email(mongoUser.email())
                .latitude(mongoUser.latitude())
                .longitude(mongoUser.longitude())
                .car(mongoUser.car())
                .consumption(mongoUser.consumption())
                .build();
    }

    public void updateProfile(String id, MongoUserDto mongoUserDto) throws UsernameNotFoundException {
        MongoUser mongoUser = repo.findById(id)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                String.format("User with id %s could not be found.", id)
                        )
                );

        repo.save(mongoUser
                .withName(mongoUserDto.name())
                .withLatitude(mongoUserDto.latitude())
                .withLongitude(mongoUserDto.longitude())
                .withCar(mongoUserDto.car())
                .withConsumption(mongoUserDto.consumption()));

    }
}
