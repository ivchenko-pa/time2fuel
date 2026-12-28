package org.example.backend.controller;

import org.example.backend.service.CarService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.io.IOException;

import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.client.ExpectedCount.never;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class SearchStationsControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MockRestServiceServer mockRestServiceServer;
    @MockitoBean
    private CarService carService;
    @Value("${tankerkoenig.api.key}")
    private String apiKey;
    private static final String TANKERKOENIG_URL =
            "https://creativecommons.tankerkoenig.de/json/list.php?lat=48.6787&lng=9.011&rad=25&sort=dist&type=all&apikey=";
    // user lng,lat ; station lng,lat
    private static final String OSRM_URL =
            "https://router.project-osrm.org/table/v1/driving/9.011,48.6787;9.01096,48.6787"
                    + "?annotations=distance,duration&sources=0&destinations=all";

    private void expectTankerkoenigReturnsOneStation() {
        mockRestServiceServer.expect(requestTo(TANKERKOENIG_URL + apiKey))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                            "ok": true,
                            "license": "CC BY 4.0 -  https://creativecommons.tankerkoenig.de",
                            "data": "MTS-K",
                            "status": "ok",
                            "stations": [
                                {
                                    "id": "51d4b6b5-a095-1aa0-e100-80009459e03a",
                                    "name": "JET BOEBLINGEN TUEBINGER STR. 61",
                                    "brand": "JET",
                                    "street": "TUEBINGER STR.",
                                    "place": "BOEBLINGEN",
                                    "lat": 48.6787,
                                    "lng": 9.01096,
                                    "dist": 0,
                                    "diesel": 2.079,
                                    "e5": 1.849,
                                    "e10": 1.789,
                                    "isOpen": false,
                                    "houseNumber": "61",
                                    "postCode": 71032
                                }
                            ]
                        }
                        """, MediaType.APPLICATION_JSON));
    }

    @Test
    void getStationsAround_shouldReturnListOfOneStationWithDrivingInfoNull_whenUserNotLoggedIn() throws Exception {
        //GIVEN
        expectTankerkoenigReturnsOneStation();
        mockRestServiceServer.expect(never(), requestTo(startsWith("https://router.project-osrm.org/")));
        //When
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //Then
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json("""
                        [{
                                     "id": "51d4b6b5-a095-1aa0-e100-80009459e03a",
                                     "name": "JET BOEBLINGEN TUEBINGER STR. 61",
                                     "brand": "JET",
                                     "street": "TUEBINGER STR.",
                                     "place": "BOEBLINGEN",
                                     "lat": 48.6787,
                                     "lng": 9.01096,
                                     "dist": 0.0,
                                     "drivingDist": null,
                                     "drivingDuration": null,
                                     "diesel": 2.079,
                                     "e5": 1.849,
                                     "e10": 1.789,
                                     "isOpen": false,
                                     "houseNumber": "61",
                                     "postCode": 71032
                                 }]
                        """));

        mockRestServiceServer.verify();
    }

    @Test
    @WithMockUser("testUser")
    void getStationsAround_shouldReturnListOfOneStationWithValidDrivingInfo_whenUserLoggedInAndOsrmOk() throws Exception {
        //GIVEN
        expectTankerkoenigReturnsOneStation();
        mockRestServiceServer.expect(requestTo(OSRM_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    { "code": "Ok", "distances": [[0, 1234.5]], "durations": [[0, 135.4]] }
                    """, MediaType.APPLICATION_JSON));

        //WHEN
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //THEN
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json("""
                        [{
                                     "id": "51d4b6b5-a095-1aa0-e100-80009459e03a",
                                     "name": "JET BOEBLINGEN TUEBINGER STR. 61",
                                     "brand": "JET",
                                     "street": "TUEBINGER STR.",
                                     "place": "BOEBLINGEN",
                                     "lat": 48.6787,
                                     "lng": 9.01096,
                                     "dist": 0.0,
                                     "drivingDist": 1234.5,
                                     "drivingDuration": 135.4,
                                     "diesel": 2.079,
                                     "e5": 1.849,
                                     "e10": 1.789,
                                     "isOpen": false,
                                     "houseNumber": "61",
                                     "postCode": 71032
                                 }]
                        """));
    }

    @Test
    void getStationsAround_shouldReturnErrorMessage_whenTankerkoenigIsDown() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(TANKERKOENIG_URL + apiKey))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withBadGateway());
        //When
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //Then
                .andExpect(MockMvcResultMatchers.status().isBadGateway())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message")
                        .value("Fuel price service is currently unavailable"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.timestamp")
                        .isNotEmpty());
    }

    @Test
    void getStationsAround_shouldReturnErrorMessage_whenTankerkoenigReturnNotOk() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(TANKERKOENIG_URL + apiKey))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {
                            "ok": false,
                            "license": "CC BY 4.0 -  https://creativecommons.tankerkoenig.de",
                            "data": "MTS-K",
                            "status": "ok",
                            "message": "Issue description"
                        }
                        """, MediaType.APPLICATION_JSON));
        //When
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //Then
                .andExpect(MockMvcResultMatchers.status().isBadGateway())
                .andExpect(MockMvcResultMatchers.jsonPath("$.message")
                        .value("Issue description"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.timestamp")
                        .isNotEmpty());
    }

    @Test
    @WithMockUser("testUser")
    void getStationsAround_shouldReturnStationsWithoutDrivingInfo_whenOsrmReturnsError() throws Exception {
        //GIVEN
        expectTankerkoenigReturnsOneStation();
        mockRestServiceServer.expect(requestTo(OSRM_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                          { "code": "InvalidQuery", "message": "Query string malformed close to position 18" }
                          """));

        //WHEN
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //THEN
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value("51d4b6b5-a095-1aa0-e100-80009459e03a"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].drivingDist").value(nullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].drivingDuration").value(nullValue()));

        mockRestServiceServer.verify();
    }

    @Test
    @WithMockUser("testUser")
    void getStationsAround_shouldReturnStationsWithoutDrivingInfo_whenOsrmResponseIncomplete() throws Exception {
        //GIVEN
        expectTankerkoenigReturnsOneStation();
        mockRestServiceServer.expect(requestTo(OSRM_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    {
                        "code": "Ok",
                        "distances": [[0, 1234.5]]
                    }
                    """, MediaType.APPLICATION_JSON));

        //WHEN
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //THEN
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value("51d4b6b5-a095-1aa0-e100-80009459e03a"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].drivingDist").value(nullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].drivingDuration").value(nullValue()));

        mockRestServiceServer.verify();
    }

    @Test
    @WithMockUser("testUser")
    void getStationsAround_shouldReturnStationsWithoutDrivingInfo_whenOsrmNotReachable() throws Exception {
        //GIVEN
        expectTankerkoenigReturnsOneStation();
        mockRestServiceServer.expect(requestTo(OSRM_URL))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withException(new IOException("connection reset")));

        //WHEN
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //THEN
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").value("51d4b6b5-a095-1aa0-e100-80009459e03a"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].drivingDist").value(nullValue()))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].drivingDuration").value(nullValue()));

        mockRestServiceServer.verify();
    }

    @Test
    @WithMockUser("testUser")
    void getStationsAround_shouldNotCallOsrm_whenNoStationsFound() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo(TANKERKOENIG_URL + apiKey))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    {
                        "ok": true,
                        "license": "CC BY 4.0 -  https://creativecommons.tankerkoenig.de",
                        "data": "MTS-K",
                        "status": "ok",
                        "stations": []
                    }
                    """, MediaType.APPLICATION_JSON));
        // must come after all expected calls: expectations are checked in order
        mockRestServiceServer.expect(never(), requestTo(startsWith("https://router.project-osrm.org/")));

        //WHEN
        mockMvc.perform(MockMvcRequestBuilders.get("/api/stations?latitude=48.6787&longitude=9.011"))
                //THEN
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().json("[]"));

        mockRestServiceServer.verify();
    }
}



