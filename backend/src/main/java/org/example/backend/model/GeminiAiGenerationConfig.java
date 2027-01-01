package org.example.backend.model;

import tools.jackson.databind.JsonNode;

public record GeminiAiGenerationConfig(String responseMimeType, JsonNode responseSchema) {
}
