package com.agrimeteo.weather.messaging;

import com.agrimeteo.weather.model.TrackedField;
import com.agrimeteo.weather.repository.TrackedFieldRepository;
import com.agrimeteo.weather.service.FieldWeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** L'acquittement est envoye seulement si la methode se termine sans exception. */
@Service
public class FieldEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(FieldEventsConsumer.class);

    private final ProcessedEventRepository processed;
    private final TrackedFieldRepository fields;
    private final FieldWeatherService weather;

    public FieldEventsConsumer(ProcessedEventRepository processed, TrackedFieldRepository fields,
                               FieldWeatherService weather) {
        this.processed = processed;
        this.fields = fields;
        this.weather = weather;
    }

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.FIELD_CONFIGURED)
    public void onFieldConfigured(EventEnvelope<FieldConfigured> event) {
        if (processed.existsById(event.eventId())) {
            log.info("Doublon ignore : {}", event.eventId());
            return;
        }
        FieldConfigured data = event.data();
        TrackedField field = fields.findById(data.fieldId()).orElseGet(TrackedField::new);
        field.setFieldId(data.fieldId());
        field.setUserId(data.userId());
        field.setName(data.name());
        field.setLocation(data.location());
        field.setLatitude(data.latitude());
        field.setLongitude(data.longitude());
        field.setCropType(data.cropType());
        weather.actualiser(fields.save(field));
        processed.save(new ProcessedEvent(event.eventId()));
        log.info("FieldConfigured traite : parcelle {}", data.fieldId());
    }

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.FIELD_DELETED)
    public void onFieldDeleted(EventEnvelope<FieldDeleted> event) {
        weather.arreterSuivi(event.data().fieldId());
    }
}
