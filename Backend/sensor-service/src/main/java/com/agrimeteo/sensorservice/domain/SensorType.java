package com.agrimeteo.sensorservice.domain;

public enum SensorType {
    HUMIDITE_SOL("%"),
    TEMPERATURE_SOL("°C");

    private final String unit;

    SensorType(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }
}
