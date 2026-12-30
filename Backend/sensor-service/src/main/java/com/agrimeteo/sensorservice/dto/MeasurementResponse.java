package com.agrimeteo.sensorservice.dto;

import com.agrimeteo.sensorservice.domain.Measurement;
import com.agrimeteo.sensorservice.domain.SensorType;

import java.time.Instant;

public record MeasurementResponse(
        Long id,
        Long sensorId,
        String fieldId,
        SensorType type,
        double value,
        String unit,
        Instant measuredAt
) {
    public static MeasurementResponse from(Measurement m) {
        return new MeasurementResponse(m.getId(), m.getSensor().getId(), m.getFieldId(),
                m.getSensor().getType(), m.getValue(), m.getUnit(), m.getMeasuredAt());
    }
}
