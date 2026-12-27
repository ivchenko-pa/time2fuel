package org.example.backend.model;

import tools.jackson.databind.JsonNode;

import java.util.Collections;
import java.util.List;

public record GeminiAiRequest(List<GeminiAiContent> contents, GeminiAiGenerationConfig generationConfig) {

    public GeminiAiRequest(String message, JsonNode responseSchema) {
        this(Collections.singletonList(new GeminiAiContent(message)),
                new GeminiAiGenerationConfig("application/json", responseSchema));
    }
}
