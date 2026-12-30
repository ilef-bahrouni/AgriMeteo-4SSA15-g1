package com.agrimeteo.notificationservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Producer : publie vers l'exchange, apres le commit en base s'il y a une transaction en cours. */
@Service
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public EventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(String routingKey, String eventType, Object data) {
        EventEnvelope<Object> event = EventEnvelope.of(eventType, data);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(routingKey, event);
                }
            });
        } else {
            send(routingKey, event);
        }
    }

    private void send(String routingKey, EventEnvelope<Object> event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConverterConfig.EXCHANGE, routingKey, event);
            log.info("Evenement publie : {} [{}] eventId={}", event.eventType(), routingKey, event.eventId());
        } catch (AmqpException e) {
            // Limite connue : sans outbox, l'evenement est perdu si le broker est arrete a cet instant.
            log.error("Evenement NON publie : {} eventId={} : {}", event.eventType(), event.eventId(), e.getMessage());
        }
    }
}
