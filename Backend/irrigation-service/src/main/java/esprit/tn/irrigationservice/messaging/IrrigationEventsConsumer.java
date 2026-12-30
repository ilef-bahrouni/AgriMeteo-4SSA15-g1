package esprit.tn.irrigationservice.messaging;

import esprit.tn.irrigationservice.Domain.FieldContext;
import esprit.tn.irrigationservice.Services.RecommendationEngine;
import esprit.tn.irrigationservice.repository.FieldContextRepository;
import esprit.tn.irrigationservice.repository.IIrrigationRecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IrrigationEventsConsumer {

    /** Un sol sec ne declenche qu'une alerte par periode, meme si le capteur mesure toutes les 30 s. */
    private static final Duration DRY_ALERT_PERIOD = Duration.ofHours(6);

    private final ProcessedEventRepository processed;
    private final FieldContextRepository contexts;
    private final IIrrigationRecommendationRepository recommendations;
    private final RecommendationEngine engine;

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.PEST_RISK)
    public void onPestRiskAssessed(EventEnvelope<PestRiskAssessed> event) {
        if (alreadyProcessed(event)) {
            return;
        }
        PestRiskAssessed data = event.data();
        FieldContext context = context(data.fieldId(), data.userId());
        context.setFieldName(data.fieldName());
        context.setCropType(data.cropType());
        context.setTemperature(data.temperature());
        context.setHumidity(data.humidity());
        context.setRainfall(data.rainfall() + data.forecastRainfall());
        context.setPestRiskLevel(data.pestRiskLevel());
        context.setPestType(data.pestType());
        context.setTreatmentInformation(data.treatmentInformation());
        context.setSprayBlockedUntil(data.sprayBlockedUntil());
        engine.recommend(contexts.save(context), "METEO", data.weatherAlerts() == null ? List.of() : data.weatherAlerts());
        log.info("PestRiskAssessed traite : parcelle {}", data.fieldId());
    }

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.SENSOR_READING)
    public void onSensorReading(EventEnvelope<SensorReadingRecorded> event) {
        SensorReadingRecorded data = event.data();
        if (!"HUMIDITE_SOL".equals(data.type()) || alreadyProcessed(event)) {
            return;
        }
        FieldContext context = context(data.fieldId(), data.userId());
        context.setSoilMoisture(data.value());
        Instant last = context.getLastDryAlertAt();
        if (engine.isSoilDry(context) && (last == null || last.isBefore(Instant.now().minus(DRY_ALERT_PERIOD)))) {
            context.setLastDryAlertAt(Instant.now());
            engine.recommend(context, "CAPTEUR", List.of());
            log.info("Sol sec detecte : parcelle {} ({} %)", data.fieldId(), data.value());
        }
        contexts.save(context);
    }

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.NOTIFICATION_SENT)
    public void onNotificationSent(EventEnvelope<NotificationSent> event) {
        Long id = event.data().recommendationId();
        if (id != null) {
            recommendations.findById(id).ifPresent(r -> r.setNotified(true));
        }
    }

    private boolean alreadyProcessed(EventEnvelope<?> event) {
        if (processed.existsById(event.eventId())) {
            log.info("Doublon ignore : {}", event.eventId());
            return true;
        }
        processed.save(new ProcessedEvent(event.eventId()));
        return false;
    }

    private FieldContext context(String fieldId, String userId) {
        FieldContext context = contexts.findById(fieldId).orElseGet(FieldContext::new);
        context.setFieldId(fieldId);
        context.setUserId(userId);
        return context;
    }
}
