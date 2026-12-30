package com.agrimeteo.sensorservice.messaging;

public record SensorStatusChanged(Long sensorId, String code, String fieldId, String userId, String oldStatus, String newStatus) {
}
