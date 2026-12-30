package com.agrimeteo.notificationservice.messaging;

public record SensorStatusChanged(Long sensorId, String code, String fieldId, String userId, String oldStatus,
                                  String newStatus) {
}
