package com.agrimeteo.fieldmanagement.messaging;

/** Publie a chaque creation ou modification d'une parcelle. */
public record FieldConfigured(String fieldId, String userId, String name, String location,
                              Double latitude, Double longitude, String cropType, Double surfaceHectares) {
}
