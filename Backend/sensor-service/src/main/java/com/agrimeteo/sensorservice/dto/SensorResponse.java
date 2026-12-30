package com.agrimeteo.sensorservice.dto;

import com.agrimeteo.sensorservice.domain.Sensor;
import com.agrimeteo.sensorservice.domain.SensorStatus;
import com.agrimeteo.sensorservice.domain.SensorType;

import java.time.LocalDate;

public record SensorResponse(
        Long id,
        String code,
        SensorType type,
        String unit,
        String fieldId,
        SensorStatus status,
        LocalDate installedAt
) {
    public static SensorResponse from(Sensor s) {
        return new SensorResponse(s.getId(), s.getCode(), s.getType(), s.getType().getUnit(),
                s.getFieldId(), s.getStatus(), s.getInstalledAt());
    }
}
