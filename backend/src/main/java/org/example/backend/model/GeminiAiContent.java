package org.example.backend.model;

import java.util.Collections;
import java.util.List;

public record GeminiAiContent(List<GeminiAiPart> parts) {

    public GeminiAiContent(String message) {
        this(Collections.singletonList(new GeminiAiPart(message)));
    }
}
