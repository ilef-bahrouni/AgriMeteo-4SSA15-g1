package com.agrimeteo.notificationservice.messaging;

public record NotificationSent(Long notificationId, String userId, Long recommendationId) {
}
