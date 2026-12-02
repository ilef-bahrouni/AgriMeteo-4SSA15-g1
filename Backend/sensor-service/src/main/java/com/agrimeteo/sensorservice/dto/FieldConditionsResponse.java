package com.agrimeteo.sensorservice.dto;

import java.time.Instant;

/**
 * Reponse de GET /api/measurements/latest/{fieldId}, appelee par Irrigation Service (OpenFeign).
 * Une valeur est null si la parcelle n'a pas de capteur actif de ce type.
 * >>> Format a valider avec Ilef avant de le figer. <<<
 */
public record FieldConditionsResponse(
        Long fieldId,
        Double soilMoisture,
        Double soilTemperature,
        Instant measuredAt
) {
}
