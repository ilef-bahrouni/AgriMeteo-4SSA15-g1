package com.agrimeteo.weather.messaging;

public record FieldConfigured(String fieldId, String userId, String name, String location,
                              Double latitude, Double longitude, String cropType, Double surfaceHectares) {
}
