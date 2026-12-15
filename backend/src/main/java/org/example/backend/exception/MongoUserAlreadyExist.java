package org.example.backend.exception;

public class MongoUserAlreadyExist extends RuntimeException {

    public MongoUserAlreadyExist(String message) {
        super(message);
    }
}
