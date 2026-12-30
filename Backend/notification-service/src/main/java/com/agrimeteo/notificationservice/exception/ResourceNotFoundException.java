package com.agrimeteo.notificationservice.exception;

/** Traduite en 404 Not Found. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
