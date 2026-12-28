package org.example.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.example.backend.exception.OsrmInvalidResponseException;
import org.example.backend.exception.TankerkoenigNotOkResponseException;
import org.example.backend.model.OsrmTableResponse;
import org.example.backend.model.Station;
import org.example.backend.model.StationsListResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.*;


@Slf4j
@Service
public class SearchStationsService {

    public SearchStationsService(RestClient.Builder restClientBuilder) {
        this.tankerkoenigClient = restClientBuilder.clone()
                .baseUrl("https://creativecommons.tankerkoenig.de/json/list.php")
                .build();
        this.osrmClient = restClientBuilder.clone()
                .baseUrl("https://router.project-osrm.org/table/v1/driving")
                .build();
    }

    private final RestClient tankerkoenigClient;
    private final RestClient osrmClient;

    @Value("${tankerkoenig.api.key}")
    private String apiKey;

    public List<Station> getStationsAround(Double latitude, Double longitude, boolean withDrivingInfo) {

        StationsListResponse stationsListResponse = tankerkoenigClient.get()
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

        List<Station> stationsList = stationsListResponse.stations();

        if (!withDrivingInfo || stationsList.isEmpty()) {
            return stationsList;
        }

        try {
            Map<String, List<Double>> drivingInfo = computeDrivingTimeAndDistance(stationsList, latitude, longitude);
            List<Double> distances = drivingInfo.get("Distances");
            List<Double> durations = drivingInfo.get("Durations");

            List<Station> stationsWithDrivingDistanceAndDuration = new ArrayList<>();
            for (int i = 0; i < stationsList.size(); i++) {
                stationsWithDrivingDistanceAndDuration.add(stationsList.get(i)
                        .withDrivingDist(distances.get(i))
                        .withDrivingDuration(durations.get(i)));
            }
            return stationsWithDrivingDistanceAndDuration;
        } catch (OsrmInvalidResponseException e) {
            log.warn("OSRM returned an unusable response, returning stations without driving info: {}", e.getMessage());
            return stationsList;
        } catch (RestClientResponseException e) {
            log.warn("OSRM responded with {}: {}, returning stations without driving info",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return stationsList;
        } catch (RestClientException e) {
            log.warn("OSRM request failed, returning stations without driving info: {}", e.getMessage());
            return stationsList;
        }
    }

    private Map<String,List<Double>> computeDrivingTimeAndDistance(List<Station> rawStations, Double sourceLatitude, Double sourceLongitude) {

        List<String> coordinates = new ArrayList<>();

        // Source (user): longitude, latitude
        coordinates.add(sourceLongitude + "," + sourceLatitude);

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
                // Request an uncompressed body: a gzip-compressed response would otherwise fail JSON parsing
                .header("Accept-Encoding", "identity")
                .retrieve()
                .body(OsrmTableResponse.class);

        if (response == null
                || !"Ok".equals(response.code())
                || response.distances() == null
                || response.durations() == null) {
            throw new OsrmInvalidResponseException(response == null
                    ? "empty response body"
                    : "code=" + response.code()
                        + ", distances " + (response.distances() == null ? "missing" : "present")
                        + ", durations " + (response.durations() == null ? "missing" : "present"));
        }

        List<Double> distances = response.distances().get(0);
        List<Double> durations = response.durations().get(0);
        var drivingTimeAndDistance = new HashMap<String, List<Double>>();
        //distances[0] and duration[0] are the numbers from source (user) to itself, i.a. 0
        drivingTimeAndDistance.put("Distances", distances.subList(1,distances.size()));
        drivingTimeAndDistance.put("Durations", durations.subList(1,durations.size()));

        return drivingTimeAndDistance;
    }
}
