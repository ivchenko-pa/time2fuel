package org.example.backend.controller;

import org.example.backend.service.SearchStationsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class CarControllerTest {

    private static final String MOBILE_DE_URL = "https://services.mobile.de/refdata/classes/Car/makes";
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";
    private static final String CAR_JSON = """
            {
                "brand": "BMW",
                "model": "320",
                "yearOfProduction": "2014"
            }
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MockRestServiceServer mockRestServiceServer;
    @MockitoBean
    private SearchStationsService searchStationsService;

    @Test
    void getBrands_shouldReturnBrands_whenMobileDeIsOk() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(MOBILE_DE_URL))
                .andRespond(withSuccess("""
                        {"values": [{"name": "BMW", "description": "BMW", "url": "bmw-url"}]}
                        """, MediaType.APPLICATION_JSON));
        //WHEN
        mockMvc.perform(get("/api/car/brands"))
                //THEN
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                            {
                                "name": "BMW",
                                "description": "BMW",
                                "url": "bmw-url"
                            }
                        ]
                        """));
    }

    @Test
    void getModels_shouldReturnModelsOfBrand_whenMobileDeIsOk() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(MOBILE_DE_URL + "/BMW/models"))
                .andRespond(withSuccess("""
                        {"values": [{"name": "320", "description": "320", "url": "320-url"}]}
                        """, MediaType.APPLICATION_JSON));
        //WHEN
        mockMvc.perform(get("/api/car/models").param("q", "BMW"))
                //THEN
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                            {
                                "name": "320",
                                "description": "320",
                                "url": "320-url"
                            }
                        ]
                        """));
    }

    @Test
    void getBrands_shouldReturnServiceUnavailable_whenMobileDeIsDown() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(MOBILE_DE_URL)).andRespond(withServerError());
        //WHEN
        mockMvc.perform(get("/api/car/brands"))
                //THEN
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Brands/Models provider is currently unavailable"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void getBrands_shouldReturnBadGateway_whenMobileDeReturnsNoBrands() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(MOBILE_DE_URL))
                .andRespond(withSuccess("{\"values\": []}", MediaType.APPLICATION_JSON));
        //WHEN
        mockMvc.perform(get("/api/car/brands"))
                //THEN
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Brands/Models provider returned invalid response"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void getTechSpecs_shouldReturnUnauthorizedAndNotCallGemini_whenUserNotLoggedIn() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(never(), requestTo(GEMINI_URL));
        //WHEN
        mockMvc.perform(post("/api/car/techSpecs").contentType(MediaType.APPLICATION_JSON).content(CAR_JSON))
                //THEN
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void getTechSpecs_shouldReturnSpecs_whenUserLoggedInAndGeminiIsOk() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(GEMINI_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"candidates": [{"content": {"parts": [{"text":
                        "{\\"status\\":\\"ok\\",\\"specs\\":[{\\"engine\\":\\"320d / Diesel\\",\\"fuelType\\":\\"DIESEL\\",\\"tankVolume\\":57,\\"consumption\\":5.8}]}"
                        }]}}]}
                        """, MediaType.APPLICATION_JSON));
        //WHEN
        mockMvc.perform(post("/api/car/techSpecs").contentType(MediaType.APPLICATION_JSON).content(CAR_JSON))
                //THEN
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                            {
                                "engine": "320d / Diesel",
                                "fuelType": "DIESEL",
                                "tankVolume": "57",
                                "consumption": "5.8"
                            }
                        ]
                        """));
    }

    @Test
    @WithMockUser
    void getTechSpecs_shouldReturnBadRequestWithReason_whenGeminiAnswersNotOk() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(GEMINI_URL)).andRespond(withSuccess("""
                {"candidates": [{"content": {"parts": [{"text":
                "{\\"status\\":\\"not_ok\\",\\"message\\":\\"Model was not produced in this year\\"}"
                }]}}]}
                """, MediaType.APPLICATION_JSON));
        //WHEN
        mockMvc.perform(post("/api/car/techSpecs").contentType(MediaType.APPLICATION_JSON).content(CAR_JSON))
                //THEN
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Model was not produced in this year"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    @WithMockUser
    void getTechSpecs_shouldReturnServiceUnavailable_whenGeminiIsDown() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(GEMINI_URL)).andRespond(withServerError());
        //WHEN
        mockMvc.perform(post("/api/car/techSpecs").contentType(MediaType.APPLICATION_JSON).content(CAR_JSON))
                //THEN
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message")
                        .value("AI assistant is struggling currently to provide valid response."))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }
}
