package org.example.backend.service;

import org.example.backend.exception.GeminiServiceUnavailableException;
import org.example.backend.exception.GeminiTechSpecsNotOkResponseException;
import org.example.backend.exception.MobileDeException;
import org.example.backend.exception.MobileDeUnavailableException;
import org.example.backend.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CarService {

    private static final Pattern BRAND_PATTERN = Pattern.compile("[A-Za-z0-9][A-Za-z0-9 ._-]*");

    public CarService(RestClient.Builder restClientBuilder, ObjectMapper objectMapper, @Value("${geminiAi.api.key}") String apiKey) {
        this.objectMapper = objectMapper;
        this.mobileDeClient = restClientBuilder.clone()
                .baseUrl("https://services.mobile.de/refdata/classes/Car/makes")
                .build();
        this.geminiAiClient = restClientBuilder.clone()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent")
                .build();
        this.apiKey = apiKey;
    }

    private final RestClient mobileDeClient;
    private final RestClient geminiAiClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public List<MobileDeEntity> getMobileDeEntities(String q) {
        if (!q.isEmpty() && !BRAND_PATTERN.matcher(q).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid car brand");
        }
        try {
            MobileDeResponse response = mobileDeClient.get()
                    .uri(uriBuilder -> q.isEmpty()
                            ? uriBuilder.build()
                            : uriBuilder.pathSegment(q, "models").build())
                    .header("Accept", "application/vnd.de.mobile.api+json")
                    .retrieve()
                    .body(MobileDeResponse.class);

            if (response == null || response.values() == null || response.values().isEmpty()) {
                throw new MobileDeException("Mobile.de returned no brands or models");
            }
            return response.values();
        } catch (RestClientException e) {
            throw new MobileDeUnavailableException(e.getMessage());
        }
    }

    public List<TechSpec> getTechSpecs(Car car) {
        String prompt = String.format("""
                Provide engine power, tank volume and fuel consumption (city mode) for:
                Brand: %s
                Model: %s
                Year: %s
                
                List all available engine variants for the requested model in this year.
                Tank volume in liters, consumption in l/100km, fuel type can be BENZIN or DIESEL.
                Indicate explicitly Benzin or Diesel as part of value for "engine" field.
                If specs are found, return:
                {"status":"ok","specs":[{"engine":"EngineModel / 110 kW / 150 PS / Benzin", "fuelType": "BENZIN", "tankVolume":70, "consumption":7.5}]}
                
                Otherwise return:
                {"status":"not_ok","message":"Reason"}
                
                If the reason related to irrelevant year of production, indicate possible time frames when this model has been produced.
                Return JSON only.
                """, car.brand(), car.model(), car.yearOfProduction());

        String RESPONSE_SCHEMA = """
        {
          "type": "OBJECT",
          "properties": {
            "status": {
              "type": "STRING",
              "enum": ["ok", "not_ok"]
            },
            "message": {
              "type": "STRING"
            },
            "specs": {
              "type": "ARRAY",
              "items": {
                "type": "OBJECT",
                "properties": {
                  "engine": {"type": "STRING"},
                  "fuelType": {
                    "type": "STRING",
                    "enum": ["BENZIN", "DIESEL"]
                  },
                  "tankVolume": {"type": "INTEGER"},
                  "consumption": {"type": "NUMBER"}
                },
                "required": [
                  "engine",
                  "fuelType",
                  "tankVolume",
                  "consumption"
                ]
              }
            }
          },
          "required": ["status"]
        }
        """;

        JsonNode schema = objectMapper.readTree(RESPONSE_SCHEMA);

        try {

            GeminiAiResponse response = geminiAiClient
                    .post()
                    .header("x-goog-api-key", apiKey)
                    .body(new GeminiAiRequest(prompt, schema))
                    .retrieve()
                    .body(GeminiAiResponse.class);
            if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
                throw new GeminiServiceUnavailableException("Gemini returned no candidates");
            }
            String json = response.candidates().getFirst()
                    .content().parts().stream()
                    .map(part -> part.text())
                    .filter(text -> text != null)
                    .collect(Collectors.joining());

            TechSpecsResponse techSpecsResponse = objectMapper.readValue(json, TechSpecsResponse.class);

            if (techSpecsResponse.status().equals("not_ok"))
                throw new GeminiTechSpecsNotOkResponseException(techSpecsResponse.message());

            return techSpecsResponse.specs();

        } catch (RestClientException e) {
            throw new GeminiServiceUnavailableException(e.getMessage());
        }
    }
}
