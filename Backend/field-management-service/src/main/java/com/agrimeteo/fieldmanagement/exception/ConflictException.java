package com.agrimeteo.fieldmanagement.exception;

/** Traduite en 409 Conflict. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
