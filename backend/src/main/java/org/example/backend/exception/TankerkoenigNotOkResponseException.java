package org.example.backend.exception;

public class TankerkoenigNotOkResponseException extends RuntimeException {
    public TankerkoenigNotOkResponseException(String message) {
        super(message);
    }
}
