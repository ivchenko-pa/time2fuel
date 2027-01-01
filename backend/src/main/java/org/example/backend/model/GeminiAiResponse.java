package org.example.backend.model;

import java.util.List;

public record GeminiAiResponse(List<GeminiAiResponseCandidate> candidates) {
}
