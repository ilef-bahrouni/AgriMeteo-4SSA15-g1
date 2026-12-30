package com.agrimeteo.sensorservice.messaging;

public record SensorReadingRecorded(Long sensorId, String type, String fieldId, String userId, double value, String unit, java.time.Instant measuredAt) {
}
