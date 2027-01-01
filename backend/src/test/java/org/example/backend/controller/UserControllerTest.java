package org.example.backend.controller;

import org.example.backend.model.Car;
import org.example.backend.model.MongoUser;
import org.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository repo;

    @Test
    @DirtiesContext
    void getUser_returnsAnonymousUser_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/user")
                )
                .andExpect(status().isOk())
                .andExpect(content().string("anonymousUser"));
    }

    @Test
    @DirtiesContext
    @WithMockUser("testUser")
    void getUser_returnsUserName_whenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/user"))
                .andExpect(status().isOk())
                .andExpect(content().string("testUser"));
    }

    @Test
    @DirtiesContext
    @WithMockUser("testUser")
    void logout_returnsOk_whenLogout() throws Exception {
        mockMvc.perform(get("/api/user/logout"))
                .andExpect(status().isOk());
    }

    @Test
    @DirtiesContext
    void createNewUser_returnsOk_whenNoUserExist() throws Exception {
        mockMvc.perform(post("/api/user/createNew")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "abc@gmail.com",
                                    "password": "123",
                                    "name": "Alex",
                                    "car": {"brand": "BMW", "consumption": "8"},
                                    "longitude": "9",
                                    "latitude": "40"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    @DirtiesContext
    void createNewUser_returnsError_whenUserExist() throws Exception {
        MongoUser existingMngoUser = MongoUser.builder()
                .email("abc@gmail.com")
                .name("Alex")
                .password("123")
                .car(Car.builder().brand("BMW").consumption("6.2").build())
                .longitude("9")
                .latitude("40")
                .build();
        repo.save(existingMngoUser);
        mockMvc.perform(post("/api/user/createNew")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "abc@gmail.com",
                                    "password": "123",
                                    "name": "Alex",
                                    "car": {"brand": "BMW", "consumption": "6.2"},
                                    "longitude": "9",
                                    "latitude": "40"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User with email: abc@gmail.com already exist."))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @DirtiesContext
    void updateProfile_savesProfileWithCar_whenAuthenticated() throws Exception {
        MongoUser mongoUser = MongoUser.builder()
                .email("abc@gmail.com")
                .password("123")
                .build();
        repo.save(mongoUser);

        mockMvc.perform(post("/api/user/profile")
                        .with(user(mongoUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Alex",
                                    "car": {
                                        "brand": "BMW",
                                        "model": "320",
                                        "yearOfProduction": "2014",
                                        "engine": "320d / Diesel",
                                        "tankVolume": "57",
                                        "fuelType": "DIESEL",
                                        "consumption": "5.8"
                                    },
                                    "longitude": "9",
                                    "latitude": "40"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/user/profile").with(user(mongoUser)))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "email": "abc@gmail.com",
                            "name": "Alex",
                            "password": null,
                            "car": {
                                "brand": "BMW",
                                "model": "320",
                                "yearOfProduction": "2014",
                                "engine": "320d / Diesel",
                                "tankVolume": 57.0,
                                "fuelType": "DIESEL",
                                "consumption": "5.8"
                            },
                            "longitude": "9",
                            "latitude": "40"
                        }
                        """));
    }
}
