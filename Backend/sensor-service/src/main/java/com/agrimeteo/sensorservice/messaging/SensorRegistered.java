package com.agrimeteo.sensorservice.messaging;

public record SensorRegistered(Long sensorId, String code, String type, String fieldId, String userId) {
}
