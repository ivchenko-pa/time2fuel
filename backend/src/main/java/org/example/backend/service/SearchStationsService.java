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
//        System.out.println(TK_API_KEY);
//        return new StationsList(List.of(new Station(
//                "196d6a02-b44f-435e-b49c-a6eab994e8d9",
//                "bft-willer Station 1812",
//                "bft-willer",
//                "Dreilanden",
//                "Sankt Peter-Ording",
//                54.3238,
//                8.6121,
//                18.4,
//                2.039,
//                1.999,
//                1.999,
//                false,
//                "7",
//                25826
//        )));
//    }

}
