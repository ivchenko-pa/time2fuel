package org.example.backend.exception;

public class GeminiServiceUnavailableException extends RuntimeException {
    public GeminiServiceUnavailableException(String message) {
        super(message);
    }
}
