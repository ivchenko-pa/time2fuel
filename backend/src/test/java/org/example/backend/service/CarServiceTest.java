package org.example.backend.service;

import org.example.backend.exception.GeminiServiceUnavailableException;
import org.example.backend.exception.GeminiTechSpecsNotOkResponseException;
import org.example.backend.exception.MobileDeException;
import org.example.backend.exception.MobileDeUnavailableException;
import org.example.backend.model.Car;
import org.example.backend.model.MobileDeEntity;
import org.example.backend.model.TechSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CarServiceTest {

    private static final String MOBILE_DE_URL = "https://services.mobile.de/refdata/classes/Car/makes";
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";
    private static final Car CAR = Car.builder().brand("BMW").model("320").yearOfProduction("2014").build();

    private MockRestServiceServer server;
    private CarService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();

        ObjectMapper objectMapper = JsonMapper.builder().build();

        service = new CarService(builder, objectMapper, "test-key");
    }

    @Test
    void getMobileDeEntities_shouldReturnBrands_whenQueryIsEmpty() {
        //GIVEN
        server.expect(requestTo(MOBILE_DE_URL))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Accept", "application/vnd.de.mobile.api+json"))
                .andRespond(withSuccess("""
                        {"values": [{"name": "BMW", "description": "BMW", "url": "bmw-url"}]}
                        """, MediaType.APPLICATION_JSON));

        //WHEN
        List<MobileDeEntity> actual = service.getMobileDeEntities("");

        //THEN
        assertEquals(List.of(new MobileDeEntity("BMW", "BMW", "bmw-url")), actual);
        server.verify();
    }

    @Test
    void getMobileDeEntities_shouldReturnModels_whenBrandIsGiven() {
        //GIVEN
        server.expect(requestTo(MOBILE_DE_URL + "/BMW/models"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"values": [{"name": "320", "description": "320", "url": "320-url"}]}
                        """, MediaType.APPLICATION_JSON));

        //WHEN
        List<MobileDeEntity> actual = service.getMobileDeEntities("BMW");

        //THEN
        assertEquals(List.of(new MobileDeEntity("320", "320", "320-url")), actual);
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{\"values\": []}"})
    void getMobileDeEntities_shouldThrowMobileDeException_whenResponseHasNoValues(String body) {
        //GIVEN
        server.expect(requestTo(MOBILE_DE_URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        //WHEN
        try {
            service.getMobileDeEntities("");

            //THEN
            fail("Expected Exception not thrown, even though mobile.de returned no brands or models.");
        } catch (MobileDeException e) {
            assertEquals("Mobile.de returned no brands or models", e.getMessage());
        }
    }

    @Test
    void getTechSpecs_shouldReturnSpecs_whenGeminiAnswersOk() {
        //GIVEN
        server.expect(requestTo(GEMINI_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-key"))
                .andExpect(jsonPath("$.contents[0].parts[0].text", containsString("Brand: BMW")))
                .andExpect(jsonPath("$.contents[0].parts[0].text", containsString("Model: 320")))
                .andExpect(jsonPath("$.contents[0].parts[0].text", containsString("Year: 2014")))
                .andExpect(jsonPath("$.generationConfig.responseMimeType").value("application/json"))
                .andRespond(withSuccess("""
                        {"candidates": [{"content": {"parts": [{"text":
                        "{\\"status\\":\\"ok\\",\\"specs\\":[{\\"engine\\":\\"320d / Diesel\\",\\"fuelType\\":\\"DIESEL\\",\\"tankVolume\\":57,\\"consumption\\":5.8}]}"
                        }]}}]}
                        """, MediaType.APPLICATION_JSON));

        //WHEN
        List<TechSpec> actual = service.getTechSpecs(CAR);

        //THEN
        assertEquals(List.of(new TechSpec("320d / Diesel", "DIESEL", "57", "5.8")), actual);
        server.verify();
    }

    @Test
    void getTechSpecs_shouldThrowNotOkException_whenGeminiAnswersNotOk() {
        //GIVEN
        server.expect(requestTo(GEMINI_URL)).andRespond(withSuccess("""
                {"candidates": [{"content": {"parts": [{"text":
                "{\\"status\\":\\"not_ok\\",\\"message\\":\\"Model was not produced in this year\\"}"
                }]}}]}
                """, MediaType.APPLICATION_JSON));

        //WHEN
        try {
            service.getTechSpecs(CAR);

            //THEN
            fail("Expected Exception not thrown, even though Gemini answered with status \"not_ok\".");
        } catch (GeminiTechSpecsNotOkResponseException e) {
            assertEquals("Model was not produced in this year", e.getMessage());
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 429, 500, 503})
    void getTechSpecs_shouldThrowUnavailableException_whenGeminiReturnsErrorStatus(int status) {
        //GIVEN
        server.expect(requestTo(GEMINI_URL)).andRespond(withStatus(HttpStatus.valueOf(status)));

        //WHEN
        try {
            service.getTechSpecs(CAR);

            //THEN
            fail("Expected Exception not thrown, even though Gemini returned status " + status + ".");
        } catch (GeminiServiceUnavailableException e) {
            assertTrue(e.getMessage().contains(String.valueOf(status)));
        }
    }

    @Test
    void getTechSpecs_shouldThrowUnavailableException_whenGeminiIsNotReachable() {
        //GIVEN
        server.expect(requestTo(GEMINI_URL)).andRespond(withException(new IOException("Connection refused")));

        //WHEN
        try {
            service.getTechSpecs(CAR);

            //THEN
            fail("Expected Exception not thrown, even though Gemini is not reachable.");
        } catch (GeminiServiceUnavailableException e) {
            assertTrue(e.getMessage().contains("Connection refused"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{}", "{\"candidates\": []}"})
    void getTechSpecs_shouldThrowUnavailableException_whenGeminiReturnsNoCandidates(String body) {
        //GIVEN
        server.expect(requestTo(GEMINI_URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        //WHEN
        try {
            service.getTechSpecs(CAR);

            //THEN
            fail("Expected Exception not thrown, even though Gemini returned no candidates.");
        } catch (GeminiServiceUnavailableException e) {
            assertEquals("Gemini returned no candidates", e.getMessage());
        }
    }

    @Test
    void getMobileDeEntities_shouldThrowUnavailableException_whenMobileDeIsDown() {
        //GIVEN
        server.expect(requestTo(MOBILE_DE_URL)).andRespond(withServerError());

        //WHEN
        try {
            service.getMobileDeEntities("");

            //THEN
            fail("Expected Exception not thrown, even though mobile.de is down.");
        } catch (MobileDeUnavailableException e) {
            assertTrue(e.getMessage().contains("500"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"../../secret", "..", "BMW/..", "BMW?x=1", "BMW#", "BMW%2F.."})
    void getMobileDeEntities_shouldThrowBadRequestAndNotCallMobileDe_whenBrandIsInvalid(String brand) {
        //GIVEN
        server.expect(never(), anything());

        //WHEN
        try {
            service.getMobileDeEntities(brand);

            //THEN
            fail("Expected Exception not thrown, even though brand \"" + brand + "\" is invalid.");
        } catch (ResponseStatusException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        }
    }

    @Test
    void getMobileDeEntities_shouldEncodeBrand_whenBrandContainsSpace() {
        //GIVEN
        server.expect(requestTo(MOBILE_DE_URL + "/ALFA%20ROMEO/models"))
                .andRespond(withSuccess("""
                        {"values": [{"name": "Giulia", "description": "Giulia", "url": "giulia-url"}]}
                        """, MediaType.APPLICATION_JSON));

        //WHEN
        List<MobileDeEntity> actual = service.getMobileDeEntities("ALFA ROMEO");

        //THEN
        assertEquals(List.of(new MobileDeEntity("Giulia", "Giulia", "giulia-url")), actual);
        server.verify();
    }
}
