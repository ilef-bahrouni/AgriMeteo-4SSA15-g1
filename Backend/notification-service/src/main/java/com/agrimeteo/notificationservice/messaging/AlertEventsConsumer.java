package com.agrimeteo.notificationservice.messaging;

import com.agrimeteo.notificationservice.domain.NotificationType;
import com.agrimeteo.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertEventsConsumer {

    private final ProcessedEventRepository processed;
    private final NotificationService notifications;
    private final EventPublisher publisher;

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.ALERT_READY)
    public void onAlertReady(EventEnvelope<AlertReadyToSend> event) {
        if (alreadyProcessed(event)) {
            return;
        }
        AlertReadyToSend a = event.data();
        notifications.deliver(a.userId(), a.fieldId(), NotificationType.IRRIGATION_RECOMMENDATION,
                        "Irrigation - " + a.fieldName(), a.irrigationRecommendation(), a.priority())
                .ifPresent(n -> publisher.publish("notification.sent", "NotificationSent",
                        new NotificationSent(n.getId(), n.getUserId(), a.recommendationId())));
        if (a.pestAlert() != null) {
            notifications.deliver(a.userId(), a.fieldId(), NotificationType.PEST_ALERT,
                    "Ravageurs - " + a.fieldName(), a.pestAlert(), a.priority());
        }
        if (a.weatherAlerts() != null && !a.weatherAlerts().isEmpty()) {
            notifications.deliver(a.userId(), a.fieldId(), NotificationType.WEATHER_ALERT,
                    "Alerte meteo - " + a.fieldName(), String.join(", ", a.weatherAlerts()), "HIGH");
        }
        log.info("AlertReadyToSend traite : utilisateur {}", a.userId());
    }

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.SENSOR_STATUS)
    public void onSensorStatusChanged(EventEnvelope<SensorStatusChanged> event) {
        if (alreadyProcessed(event)) {
            return;
        }
        SensorStatusChanged s = event.data();
        notifications.deliver(s.userId(), s.fieldId(), NotificationType.SENSOR_ALERT, "Capteur " + s.code(),
                "Le capteur " + s.code() + " est passe de " + s.oldStatus() + " a " + s.newStatus() + ".",
                "ACTIF".equals(s.newStatus()) ? "LOW" : "HIGH");
    }

    private boolean alreadyProcessed(EventEnvelope<?> event) {
        if (processed.existsById(event.eventId())) {
            log.info("Doublon ignore : {}", event.eventId());
            return true;
        }
        processed.save(new ProcessedEvent(event.eventId()));
        return false;
    }
}
