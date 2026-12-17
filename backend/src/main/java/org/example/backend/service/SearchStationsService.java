package org.example.backend.service;

import org.example.backend.exception.TankerkoenigNotOkResponseException;
import org.example.backend.model.OsrmTableResponse;
import org.example.backend.model.Station;
import org.example.backend.model.StationsListResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Service
public class SearchStationsService {

    public SearchStationsService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl("https://creativecommons.tankerkoenig.de/json/list.php")
                .build();
        this.osrmClient = restClientBuilder
                .baseUrl("https://router.project-osrm.org/table/v1/driving")
                .build();
    }

    private final RestClient restClient;
    private final RestClient osrmClient;

    @Value("${tankerkoenig.api.key}")
    private String apiKey;

    public List<Station> getStationsAround(Double latitude, Double longitude) {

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

        List<Station> rawStations = stationsListResponse.stations();
        List<Station> preparedStation = computeDrivingTimeAndDistance(rawStations, latitude, longitude);
        //return stationsListResponse.stations();
        return preparedStation;
    }

    public List<Station> computeDrivingTimeAndDistance(List<Station> rawStations, Double latitude, Double longitude) {

        if (rawStations.isEmpty()) {
            return rawStations;
        }

        List<String> coordinates = new ArrayList<>();

        // Source (user): longitude, latitude
        coordinates.add(longitude + "," + latitude);

        // Destinations (stations): longitude, latitude
        rawStations.forEach(station ->
                coordinates.add(station.lng() + "," + station.lat())
        );

        String coordinatesPath = String.join(";", coordinates);

        String uri = "/"
                + coordinatesPath
                + "?annotations=distance,duration&sources=0&destinations=all";

        OsrmTableResponse response = osrmClient.get()
                .uri(uri)
                .header("Accept-Encoding", "identity")
                .retrieve()
                .body(OsrmTableResponse.class);

        if (response == null
                || !"Ok".equals(response.code())
                || response.distances() == null
                || response.durations() == null) {
            throw new IllegalStateException("OSRM calculation failed");
        }

        List<Double> distances = response.distances().get(0);
        List<Double> durations = response.durations().get(0);

        //distances[0] and duration[0] are the numbers from source (user) to itself, e.a. 0
        List<Station> updatedStations = new ArrayList<>();
        for(int i = 0; i < rawStations.size(); i++){
            updatedStations.add(
                rawStations.get(i)
                        .withDrivingDist(distances.get(i+1))
                        .withDrivingDuration(durations.get(i+1))
            );
        }

        return updatedStations;
    }
}
