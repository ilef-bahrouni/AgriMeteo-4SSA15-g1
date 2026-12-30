package com.agrimeteo.notificationservice.messaging;

import java.time.Instant;
import java.util.UUID;

/** Enveloppe commune a tous les evenements AgriMeteo. eventId sert a ignorer les doublons. */
public record EventEnvelope<T>(String eventId, String eventType, Instant timestamp, int version, T data) {

    public static <T> EventEnvelope<T> of(String eventType, T data) {
        return new EventEnvelope<>(UUID.randomUUID().toString(), eventType, Instant.now(), 1, data);
    }
}
