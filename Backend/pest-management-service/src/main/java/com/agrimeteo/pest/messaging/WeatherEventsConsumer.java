package com.agrimeteo.pest.messaging;

import com.agrimeteo.pest.service.RiskAssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherEventsConsumer {

    private final ProcessedEventRepository processed;
    private final RiskAssessmentService assessments;

    @Transactional
    @RabbitListener(queues = RabbitQueuesConfig.WEATHER_UPDATED)
    public void onWeatherUpdated(EventEnvelope<FieldWeatherUpdated> event) {
        if (processed.existsById(event.eventId())) {
            log.info("Doublon ignore : {}", event.eventId());
            return;
        }
        assessments.assess(event.data());
        processed.save(new ProcessedEvent(event.eventId()));
        log.info("FieldWeatherUpdated traite : parcelle {}", event.data().fieldId());
    }
}
