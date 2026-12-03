package com.agrimeteo.fieldmanagement.exception;

public class ParcelNotFoundException extends RuntimeException {

    public ParcelNotFoundException(String id) {
        super("Parcel not found with ID: " + id);
    }
}