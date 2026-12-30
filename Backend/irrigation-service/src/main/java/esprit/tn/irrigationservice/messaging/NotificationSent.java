package esprit.tn.irrigationservice.messaging;

public record NotificationSent(Long notificationId, String userId, Long recommendationId) {
}
