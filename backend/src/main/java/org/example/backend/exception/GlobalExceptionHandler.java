package org.example.backend.exception;

import lombok.extern.slf4j.Slf4j;
import org.example.backend.model.ErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;

import java.time.Instant;

@Slf4j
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
        log.warn("External API request failed: {}", e.getMessage());
        return new ErrorMessage("External service is currently unavailable", Instant.now());
    }

    @ExceptionHandler(MongoUserAlreadyExist.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorMessage handleMongoUserAlreadyExistException(MongoUserAlreadyExist e) {
        return new ErrorMessage(e.getMessage(), Instant.now());
    }

    @ExceptionHandler(GeminiTechSpecsNotOkResponseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorMessage handleGeminiTechSpecsNotOkResponseException(GeminiTechSpecsNotOkResponseException e) {
        return new ErrorMessage(e.getMessage(), Instant.now());
    }

    @ExceptionHandler(GeminiServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorMessage handleGeminiServiceUnavailableException(GeminiServiceUnavailableException e) {
        log.warn(e.getMessage());
        return new ErrorMessage("AI assistant is struggling currently to provide valid response.", Instant.now());
    }

    @ExceptionHandler(MobileDeException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorMessage handleMobileDeException(MobileDeException e) {
        log.warn(e.getMessage());
        return new ErrorMessage("Brands/Models provider returned invalid response", Instant.now());
    }

    @ExceptionHandler(MobileDeUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorMessage handleMobileDeUnavailableException(MobileDeUnavailableException e) {
        log.warn(e.getMessage());
        return new ErrorMessage("Brands/Models provider is currently unavailable", Instant.now());
    }
}
