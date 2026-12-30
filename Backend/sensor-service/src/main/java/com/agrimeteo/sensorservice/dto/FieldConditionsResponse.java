package com.agrimeteo.sensorservice.dto;

import java.time.Instant;

/** Dernieres mesures d'une parcelle ; une valeur est null s'il n'y a pas de capteur actif de ce type. */
public record FieldConditionsResponse(String fieldId, Double soilMoisture, Double soilTemperature,
                                      Double airHumidity, Double airTemperature, Instant measuredAt) {
}
