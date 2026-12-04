package org.example.backend.service;

import org.example.backend.exception.TankerkoenigNotOkResponseException;
import org.example.backend.model.Station;
import org.example.backend.model.StationsListResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;


@Service
public class SearchStationsService {

    public SearchStationsService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl("https://creativecommons.tankerkoenig.de/json/list.php")
                .build();
    }

    private final RestClient restClient;

    @Value("${tankerkoenig.api.key}")
    private String apiKey;

    public List<Station> getStationsAround(Double latitude, Double longitude){

            StationsListResponse stationsListResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("lat", latitude)
                            .queryParam("lng", longitude)
                            .queryParam("rad", 25)
                            .queryParam("sort", "dist")
                            .queryParam("type", "all")
                            .queryParam("apikey", apiKey)
                            .build())
                    .retrieve()
                    .body(StationsListResponse.class);

            if (Objects.isNull(stationsListResponse) || !Boolean.TRUE.equals(stationsListResponse.ok())) {
                String errorMessage = (Objects.isNull(stationsListResponse) || Objects.isNull(stationsListResponse.message()) || stationsListResponse.message().equals("")) ?
                        "Tankerkoenig API returned no data" : stationsListResponse.message();
                throw new TankerkoenigNotOkResponseException(errorMessage);
            }
            return stationsListResponse.stations();
    }
}
