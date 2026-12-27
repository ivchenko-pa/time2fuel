package org.example.backend.exception;

public class GeminiTechSpecsNotOkResponseException extends RuntimeException {
    public GeminiTechSpecsNotOkResponseException(String message) {
        super(message);
    }
}
