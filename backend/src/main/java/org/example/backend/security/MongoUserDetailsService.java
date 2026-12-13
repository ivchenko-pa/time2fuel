package org.example.backend.security;

import lombok.AllArgsConstructor;
import org.example.backend.dto.MongoUserDto;
import org.example.backend.model.MongoUser;
import org.example.backend.repository.UserRepository;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class MongoUserDetailsService implements UserDetailsService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return repo.findByEmail(email)
                .orElseThrow(()->
                        new UsernameNotFoundException(
                                String.format("User with email %s could not be found.", email)
                        )
                );
    }

    public MongoUser createNewUser(MongoUserDto mongoUserDto) {
        MongoUser mongoUser = MongoUser.builder()
                .id(UUID.randomUUID().toString())
                .email(mongoUserDto.email())
                .name(mongoUserDto.name())
                .password(encoder.encode(mongoUserDto.password()))
                .latitude(mongoUserDto.latitude())
                .longitude(mongoUserDto.longitude())
                .car(mongoUserDto.car())
                .consumption(mongoUserDto.consumption())
                .build();
        repo.save(mongoUser);
        return mongoUser;
    }
}
