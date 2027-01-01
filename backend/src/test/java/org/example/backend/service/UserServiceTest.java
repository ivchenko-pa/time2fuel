package org.example.backend.service;

import org.example.backend.dto.MongoUserDto;
import org.example.backend.exception.MongoUserAlreadyExist;
import org.example.backend.model.Car;
import org.example.backend.model.FuelType;
import org.example.backend.model.MongoUser;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Test
    void loadUserByUsername_shouldReturnMongoUser_WhenMongoUserExist() {

        //GIVEN
        UserRepository mockRepo = mock(UserRepository.class);
        UserService service = new UserService(mockRepo, new BCryptPasswordEncoder());
        MongoUser expectedMongoUser = MongoUser.builder()
                .email("abc@gmail.com")
                .name("Alex")
                .password("abc")
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build();

        //WHEN
        when(mockRepo.findByEmail("abc@gmail.com")).thenReturn(Optional.of(MongoUser
                        .builder()
                        .email("abc@gmail.com")
                        .name("Alex")
                        .password("abc")
                        .car(Car.builder()
                                .brand("BMW")
                                .model("320")
                                .yearOfProduction("2014")
                                .tankVolume(40.0)
                                .fuelType(FuelType.DIESEL)
                                .consumption("6.2").build())
                        .longitude("9")
                        .latitude("40")
                        .build()
                )
        );
        MongoUser actualMongoUser = service.loadUserByUsername("abc@gmail.com");

        //THEN
        assertEquals(expectedMongoUser, actualMongoUser);
        verify(mockRepo, times(1)).findByEmail("abc@gmail.com");
    }

    @Test
    void loadUserByUsername_shouldBeException_WhenNoProfileExist() {

        //GIVEN
        UserRepository mockRepo = mock(UserRepository.class);
        UserService service = new UserService(mockRepo, new BCryptPasswordEncoder());

        //WHEN
        when(mockRepo.findByEmail("abc@gmail.com")).thenReturn(Optional.empty());
        try {
            service.loadUserByUsername("abc@gmail.com");

            //THEN
            fail("Expected Exception not thrown, even though profile with email: \"abc@gmail.com\", that does not exist.");
        } catch (UsernameNotFoundException e) {
            assertEquals("User with email abc@gmail.com could not be found.", e.getMessage());
        }
    }

    @Test
    void getProfile_shouldReturnDto_WhenMongoUserExist() {

        //GIVEN
        UserRepository mockRepo = mock(UserRepository.class);
        UserService service = new UserService(mockRepo, new BCryptPasswordEncoder());
        MongoUserDto expectedMongoUserDto = MongoUserDto.builder()
                .email("abc@gmail.com")
                .name("Alex")
                .password(null)
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build();

        //WHEN
        when(mockRepo.findByEmail("abc@gmail.com")).thenReturn(Optional.of(MongoUser
                        .builder()
                        .email("abc@gmail.com")
                        .name("Alex")
                        .password("abc")
                        .car(Car.builder()
                                .brand("BMW")
                                .model("320")
                                .yearOfProduction("2014")
                                .tankVolume(40.0)
                                .fuelType(FuelType.DIESEL)
                                .consumption("6.2").build())
                        .longitude("9")
                        .latitude("40")
                        .build()
                )
        );
        MongoUserDto actualMongoUserDto = service.getProfile("abc@gmail.com");

        //THEN
        assertEquals(expectedMongoUserDto, actualMongoUserDto);
    }

    @Test
    void updateProfile_shouldBeSaveMethodCallWithProperArgument_WhenOneExist() {

        //GIVEN
        UserRepository mockRepo = mock(UserRepository.class);
        UserService service = new UserService(mockRepo, new BCryptPasswordEncoder());
        MongoUserDto mongoUserDto = MongoUserDto.builder()
                .email("abc@gmail.com")
                .name("John")
                .password(null)
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build();

        //WHEN
        when(mockRepo.findByEmail("abc@gmail.com")).thenReturn(Optional.of(MongoUser
                .builder()
                .email("abc@gmail.com")
                .name("Alex")
                .password("abc")
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build()));
        service.updateProfile("abc@gmail.com", mongoUserDto);

        //THEN
        verify(mockRepo, times(1)).save(MongoUser
                .builder()
                .email("abc@gmail.com")
                .name("John")
                .password("abc")
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build());
    }

    @Test
    void createNewUser_shouldBeSaveMethodCallWithProperArgument_WhenMongoUserNotExist() {

        //GIVEN
        UserRepository mockRepo = mock(UserRepository.class);
        PasswordEncoder mockEncoder = mock(PasswordEncoder.class);
        UserService service = new UserService(mockRepo, mockEncoder);
        MongoUserDto mongoUserDto = MongoUserDto.builder()
                .email("abc@gmail.com")
                .name("John")
                .password("123")
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build();

        //WHEN
        when(mockEncoder.encode("123")).thenReturn("abc");
        when(mockRepo.existsMongoUserByEmail("abc@gmail.com")).thenReturn(false);
        service.createNewUser(mongoUserDto);

        //THEN
        verify(mockRepo, times(1)).save(MongoUser
                        .builder()
                        .email("abc@gmail.com")
                        .name("John")
                        .password(mockEncoder.encode("123"))
                        .car(Car.builder()
                                .brand("BMW")
                                .model("320")
                                .yearOfProduction("2014")
                                .tankVolume(40.0)
                                .fuelType(FuelType.DIESEL)
                                .consumption("6.2").build())
                        .longitude("9")
                        .latitude("40")
                        .build()
                );
    }

    @Test
    void createNewUser_shouldBeException_WhenProfileExist() {

        //GIVEN
        UserRepository mockRepo = mock(UserRepository.class);
        UserService service = new UserService(mockRepo, new BCryptPasswordEncoder());
        MongoUserDto mongoUserDto = MongoUserDto.builder()
                .email("abc@gmail.com")
                .name("John")
                .password("123")
                .car(Car.builder()
                        .brand("BMW")
                        .model("320")
                        .yearOfProduction("2014")
                        .tankVolume(40.0)
                        .fuelType(FuelType.DIESEL)
                        .consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build();

        //WHEN
        when(mockRepo.existsMongoUserByEmail("abc@gmail.com")).thenReturn(true);
        try {
            service.createNewUser(mongoUserDto);

            //THEN
            fail("Expected Exception not thrown, even though profile with email: \"abc@gmail.com\" already exists.");
        } catch (MongoUserAlreadyExist e) {
            assertEquals("User with email: abc@gmail.com already exist.", e.getMessage());
        }
    }
}