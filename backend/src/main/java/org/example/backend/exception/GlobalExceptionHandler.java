package org.example.backend.exception;

import org.example.backend.model.ErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TankerkoenigNotOkResponseException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorMessage handleTankerkoenigApiException(TankerkoenigNotOkResponseException e) {
        return new ErrorMessage(e.getMessage(), Instant.now());
    }

    @ExceptionHandler(RestClientException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorMessage handleRestClientException(RestClientException e) {
        return new ErrorMessage("Fuel price service is currently unavailable", Instant.now());
    }

    @ExceptionHandler(MongoUserAlreadyExist.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorMessage handleMongoUserAlreadyExistException(MongoUserAlreadyExist e) {
        return new ErrorMessage(e.getMessage(), Instant.now());
    }

}

