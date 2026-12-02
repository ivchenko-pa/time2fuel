package org.example.backend.service;

import org.example.backend.model.Station;
import org.example.backend.model.StationsList;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;


@Service
public class SearchStationsService {

    public SearchStationsService(RestClient.Builder restClientBuilder){
        this.restClient = restClientBuilder
                .baseUrl("https://creativecommons.tankerkoenig.de/json/list.php")
                .build();
    }

    private final RestClient restClient;

    @Value("${tankkoenig.api.key}")
    private String apiKey;

    public List<Station> getStationsAround(Double latitude, Double longitude ){

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("lat", latitude)
                        .queryParam("lng", longitude)
                        .queryParam("rad", 25)
                        .queryParam("sort", "dist")
                        .queryParam("type", "all")
                        .queryParam("apikey", apiKey)
                        .build())
                .retrieve()
                .body(StationsList.class)
                .stations();
    }
}
