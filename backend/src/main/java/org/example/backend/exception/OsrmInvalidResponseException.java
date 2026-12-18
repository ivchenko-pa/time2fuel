package org.example.backend.exception;

public class OsrmInvalidResponseException extends RuntimeException {
    public OsrmInvalidResponseException(String message) {
        super(message);
    }
}
