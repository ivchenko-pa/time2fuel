package org.example.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.test.autoconfigure.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadGateway;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
class SearchStationsControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private MockRestServiceServer mockRestServiceServer;

    @Value("${tankerkoenig.api.key}")
    private String apiKey;

    @Test
    void getStationsAround_shouldReturnListOfOneStation_whenCalled() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo("https://creativecommons.tankerkoenig.de/json/list.php?lat=48.6787&lng=9.011&rad=25&sort=dist&type=all&apikey=" + apiKey))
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
        mockRestServiceServer.expect(requestTo("https://creativecommons.tankerkoenig.de/json/list.php?lat=48.6787&lng=9.011&rad=25&sort=dist&type=all&apikey=" + apiKey))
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
        ;
    }

    @Test
    void getStationsAround_shouldReturnErrorMessage_whenTankerkoenigReturnNotOk() throws Exception {
        //GIVEN
        mockRestServiceServer.expect(requestTo("https://creativecommons.tankerkoenig.de/json/list.php?lat=48.6787&lng=9.011&rad=25&sort=dist&type=all&apikey=" + apiKey))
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
}



