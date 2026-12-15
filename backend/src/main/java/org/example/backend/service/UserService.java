package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import org.example.backend.dto.MongoUserDto;
import org.example.backend.exception.MongoUserAlreadyExist;
import org.example.backend.model.MongoUser;
import org.example.backend.repository.UserRepository;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    @Override
    @NullMarked
    public MongoUser loadUserByUsername(String email) throws UsernameNotFoundException {
        return repo.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                String.format("User with email %s could not be found.", email)
                        )
                );
    }

    public void createNewUser(MongoUserDto mongoUserDto) {
        if (repo.existsMongoUserByEmail(mongoUserDto.email())) {
            throw new MongoUserAlreadyExist(
                    String.format("User with email: %s already exist.", mongoUserDto.email())
            );
        }
        MongoUser mongoUser = MongoUser.builder()
                .email(mongoUserDto.email())
                .name(mongoUserDto.name())
                .password(encoder.encode(mongoUserDto.password()))
                .latitude(mongoUserDto.latitude())
                .longitude(mongoUserDto.longitude())
                .car(mongoUserDto.car())
                .consumption(mongoUserDto.consumption())
                .build();
        repo.save(mongoUser);
    }


    public MongoUserDto getProfile(String email) {

        MongoUser mongoUser = loadUserByUsername(email);
        return MongoUserDto.builder()
                .name(mongoUser.name())
                .email(mongoUser.email())
                .latitude(mongoUser.latitude())
                .longitude(mongoUser.longitude())
                .car(mongoUser.car())
                .consumption(mongoUser.consumption())
                .build();
    }

    public void updateProfile(String email, MongoUserDto mongoUserDto) {
        MongoUser mongoUser = loadUserByUsername(email);

        repo.save(mongoUser
                .withName(mongoUserDto.name())
                .withLatitude(mongoUserDto.latitude())
                .withLongitude(mongoUserDto.longitude())
                .withCar(mongoUserDto.car())
                .withConsumption(mongoUserDto.consumption()));
    }

}
