package com.agrimeteo.notificationservice.messaging;

import java.util.List;

public record AlertReadyToSend(String userId, String fieldId, String fieldName, Long recommendationId,
                               String irrigationRecommendation, String pestAlert, List<String> weatherAlerts,
                               String priority) {
}
